package com.example.khushu

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.MainActivity
import com.example.R
import com.example.ai.KhushuVisionVerifier
import com.example.data.SakinaPreferencesRepository
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.domain.PrayerTimeCalculator
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.SakinaTheme
import com.example.ui.theme.quranTextStyle
import java.util.concurrent.Executors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class KhushuLockActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val extraEndMillis = intent.getLongExtra(KhushuFocusService.EXTRA_END_TIME, 0L)
    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        SakinaTheme(darkTheme = true) {
          KhushuLockScreen(
            initialEndTimeMillis = extraEndMillis,
            onOpenSakinaWorship = {
              startActivity(
                Intent(this, MainActivity::class.java).apply {
                  addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
              )
              finish()
            },
            onUnlockCompleted = {
              finishAndRemoveTask()
            },
          )
        }
      }
    }
  }
}

@Composable
private fun KhushuLockScreen(
  initialEndTimeMillis: Long,
  onOpenSakinaWorship: () -> Unit,
  onUnlockCompleted: () -> Unit,
) {
  // Back button/gesture cannot dismiss the prayer lock screen.
  BackHandler(enabled = true) {}

  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()

  var activeEndTimeMillis by remember { mutableLongStateOf(initialEndTimeMillis) }
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  var activePrayerLabel by remember { mutableStateOf("وقت الصلاة") }
  var isOnline by remember { mutableStateOf(KhushuVisionVerifier.isInternetConnected(context)) }
  var hasCameraPerm by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  var cameraHardwareUnavailable by remember { mutableStateOf(false) }
  var isAnalyzing by remember { mutableStateOf(false) }
  var lastVerdict by remember { mutableStateOf<WorshipVisionVerdict?>(null) }
  var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
  var cameraRef by remember { mutableStateOf<Camera?>(null) }
  var hasFlashUnit by remember { mutableStateOf(false) }
  var torchEnabled by remember { mutableStateOf(false) }

  // Hardware-free offline safety fallback ONLY when the device has no physical camera sensor
  var noCamIstighfarCount by remember { mutableIntStateOf(0) }
  var lastTapTimeMs by remember { mutableLongStateOf(0L) }

  val cameraPermLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasCameraPerm = granted
    }

  val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
  DisposableEffect(Unit) {
    onDispose {
      runCatching { cameraRef?.cameraControl?.enableTorch(false) }
      cameraExecutor.shutdown()
    }
  }

  LaunchedEffect(Unit) {
    val repo = SakinaPreferencesRepository(context.applicationContext)
    val state = repo.stateFlow.first()
    if (state.khushuEndTimeMillis > activeEndTimeMillis) {
      activeEndTimeMillis = state.khushuEndTimeMillis
    }
    runCatching {
      val now = System.currentTimeMillis()
      val schedule =
        PrayerTimeCalculator.calculateSchedule(
          city = state.selectedCity,
          method = state.calculationMethod,
          nowMillis = now,
          offsetsMinutes = state.prayerOffsetsMinutes,
        )
      val currentPrayer =
        schedule.entries
          .filter { it.type != com.example.model.PrayerType.SUNRISE && it.timeMillis <= now }
          .maxByOrNull { it.timeMillis }
      if (currentPrayer != null) {
        activePrayerLabel = "صلاة ${currentPrayer.type.arabicName}"
      }
    }
    if (!hasCameraPerm) {
      cameraPermLauncher.launch(Manifest.permission.CAMERA)
    }
    while (true) {
      val now = System.currentTimeMillis()
      nowMillis = now
      isOnline = KhushuVisionVerifier.isInternetConnected(context)
      if (activeEndTimeMillis > 0L && now >= activeEndTimeMillis) {
        unlockAndClearSession(context)
        onUnlockCompleted()
        break
      }
      delay(1000L)
    }
  }

  val remaining = (activeEndTimeMillis - nowMillis).coerceAtLeast(0L)

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              Color(0xFF05130E),
              RoyalEmeraldDeep.copy(alpha = 0.72f),
              Color(0xFF060807),
            )
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 18.dp, vertical = 14.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(46.dp)
              .clip(CircleShape)
              .background(Color(0x28C8A252))
              .border(1.2.dp, SakinaGoldBorderBrush, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = stringResource(R.string.khushu_lock_headline),
            tint = GoldBright,
            modifier = Modifier.size(22.dp),
          )
        }
        Column {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = stringResource(R.string.khushu_lock_headline),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = GoldBright,
            )
            Surface(
              shape = RoundedCornerShape(50),
              color = Color(0x28F2D47E),
              modifier = Modifier.border(0.8.dp, GoldCore.copy(alpha = 0.5f), RoundedCornerShape(50)),
            ) {
              Text(
                text = activePrayerLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = GoldBright,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
          if (remaining > 0L) {
            Text(
              text =
                "${stringResource(R.string.remaining_time_prefix)} ${PrayerTimeCalculator.formatCountdown(remaining)}",
              style = MaterialTheme.typography.labelLarge,
              color = Color(0xFFFDF8EC),
            )
          }
        }
      }

      Text(
        text = "﴿ قَدْ أَفْلَحَ الْمُؤْمِنُونَ ۝ الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ ﴾",
        style = quranTextStyle(19),
        color = Color(0xFFF6F1E3),
        textAlign = TextAlign.Center,
      )

      // Online AI / Offline Vision mode pill
      Surface(
        shape = RoundedCornerShape(50),
        color = RoyalEmeraldSurface,
        modifier = Modifier.border(1.dp, GoldCore.copy(alpha = 0.45f), RoundedCornerShape(50)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = if (isOnline) Icons.Filled.Wifi else Icons.Filled.CloudOff,
            contentDescription = null,
            tint = GoldBright,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text =
              if (isOnline) "التحقق بالذكاء الاصطناعي + وضع عدم الاتصال جاهز"
              else "وضع التحقق الذكي بدون إنترنت نشط",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = GoldBright,
          )
        }
      }

      // Live CameraX Viewfinder Container
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0A1410),
        modifier =
          Modifier.fillMaxWidth()
            .height(290.dp)
            .border(1.4.dp, SakinaGoldBorderBrush, RoundedCornerShape(22.dp)),
      ) {
        when {
          hasCameraPerm && !cameraHardwareUnavailable -> {
            Box(modifier = Modifier.fillMaxSize()) {
              AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                  val previewView =
                    PreviewView(ctx).apply {
                      scaleType = PreviewView.ScaleType.FILL_CENTER
                      implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    }
                  val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                  cameraProviderFuture.addListener(
                    {
                      runCatching {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview =
                          Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                          }
                        val capture =
                          ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()
                        val selector =
                          when {
                            cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                              CameraSelector.DEFAULT_BACK_CAMERA
                            cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                              CameraSelector.DEFAULT_FRONT_CAMERA
                            else -> null
                          }
                        if (selector == null) {
                          cameraHardwareUnavailable = true
                        } else {
                          cameraProvider.unbindAll()
                          val boundCamera =
                            cameraProvider.bindToLifecycle(
                              lifecycleOwner,
                              selector,
                              preview,
                              capture,
                            )
                          cameraRef = boundCamera
                          hasFlashUnit = boundCamera.cameraInfo.hasFlashUnit()
                          imageCaptureRef = capture
                        }
                      }.onFailure { err ->
                        Log.e("KhushuCameraX", "Camera bind failed", err)
                        cameraHardwareUnavailable = true
                      }
                    },
                    ContextCompat.getMainExecutor(ctx),
                  )
                  previewView
                },
              )

              // Framing guide overlay
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .padding(24.dp)
                    .border(1.5.dp, GoldBright.copy(alpha = 0.72f), RoundedCornerShape(16.dp)),
              )

              if (hasFlashUnit) {
                Surface(
                  shape = CircleShape,
                  color = if (torchEnabled) GoldBright else Color(0xAA04120D),
                  modifier =
                    Modifier.align(Alignment.TopEnd)
                      .padding(12.dp)
                      .border(1.dp, GoldCore.copy(alpha = 0.65f), CircleShape),
                ) {
                  IconButton(
                    onClick = {
                      val nextTorch = !torchEnabled
                      runCatching { cameraRef?.cameraControl?.enableTorch(nextTorch) }
                      torchEnabled = nextTorch
                    },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("khushu_torch_toggle_btn"),
                  ) {
                    Icon(
                      imageVector =
                        if (torchEnabled) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                      contentDescription = if (torchEnabled) "إطفاء الفلاش" else "تشغيل الفلاش",
                      tint = if (torchEnabled) RoyalEmeraldDeep else GoldBright,
                    )
                  }
                }
              }

              Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xAA04120D),
                modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp),
              ) {
                Text(
                  text = "وجّه الكاميرا نحو المصحف الشريف أو المصلّية",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color(0xFFFDF8EC),
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
              }

              if (isAnalyzing) {
                Box(
                  modifier = Modifier.fillMaxSize().background(Color(0x9904100C)),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    CircularProgressIndicator(color = GoldBright)
                    Text(
                      text =
                        if (isOnline) "جاري التحقق من الصورة بالذكاء الاصطناعي..."
                        else "جاري الفحص المحلي بدون إنترنت...",
                      style = MaterialTheme.typography.labelLarge,
                      color = GoldBright,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }
          }

          !hasCameraPerm -> {
            Column(
              modifier = Modifier.fillMaxSize().padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(44.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "لفتح التطبيقات قبل انتهاء وقت الصلاة، يلزم السماح للكاميرا بتصوير المصحف أو المصلّية.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFF6F1E3),
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(12.dp))
              SakinaGoldButton(
                onClick = {
                  val shouldPrompt =
                    runCatching { cameraPermLauncher.launch(Manifest.permission.CAMERA) }.isSuccess
                  if (!shouldPrompt) {
                    val intent =
                      Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${context.packageName}"),
                      ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    runCatching { context.startActivity(intent) }
                  }
                },
                modifier = Modifier.testTag("khushu_grant_camera_btn"),
              ) {
                Text("تفعيل الكاميرا للتصوير")
              }
            }
          }

          else -> {
            // Only reached if the device genuinely lacks camera hardware
            Column(
              modifier = Modifier.fillMaxSize().padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = "لم يُعثر على كاميرا متاحة • أتمّ ٣٣ استغفارة بتمهّل لفتح القفل (${noCamIstighfarCount}/33)",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFF6F1E3),
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(12.dp))
              SakinaGoldButton(
                onClick = {
                  val now = System.currentTimeMillis()
                  if (now - lastTapTimeMs >= 850L) {
                    lastTapTimeMs = now
                    noCamIstighfarCount++
                    if (noCamIstighfarCount >= 33) {
                      scope.launch {
                        unlockAndClearSession(context)
                        onUnlockCompleted()
                      }
                    }
                  }
                },
                modifier = Modifier.testTag("khushu_nocam_istighfar_btn"),
              ) {
                Text("أستغفر الله العظيم (${noCamIstighfarCount}/33)")
              }
            }
          }
        }
      }

      // Verdict feedback card
      lastVerdict?.let { verdict ->
        Surface(
          shape = RoundedCornerShape(16.dp),
          color =
            if (verdict.verified) Color(0x331B5E20)
            else Color(0x338C2D19),
          modifier =
            Modifier.fillMaxWidth()
              .border(
                1.dp,
                if (verdict.verified) GoldBright else Color(0xFFE57373),
                RoundedCornerShape(16.dp),
              ),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector =
                if (verdict.verified) Icons.Filled.Verified else Icons.Filled.ErrorOutline,
              contentDescription = null,
              tint = if (verdict.verified) GoldBright else Color(0xFFFFB4A9),
              modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = verdict.source.arabicBadge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (verdict.verified) GoldBright else Color(0xFFFFB4A9),
              )
              Text(
                text = verdict.reasonAr,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFDF8EC),
              )
            }
          }
        }
      }

      if (hasCameraPerm && !cameraHardwareUnavailable) {
        SakinaGoldButton(
          onClick = {
            val capture = imageCaptureRef ?: return@SakinaGoldButton
            if (isAnalyzing) return@SakinaGoldButton
            isAnalyzing = true
            capture.takePicture(
              cameraExecutor,
              object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                  val rotatedBitmap =
                    runCatching { image.toUprightBitmap() }.getOrNull()
                  image.close()
                  if (rotatedBitmap == null) {
                    scope.launch {
                      isAnalyzing = false
                      lastVerdict =
                        WorshipVisionVerdict(
                          verified = false,
                          detectedObject = DetectedWorshipObject.NONE,
                          confidence = 0f,
                          source = VerificationSource.OFFLINE_VISION,
                          reasonAr = "تعذر التقاط الصورة، جرّب مجدداً.",
                        )
                    }
                    return
                  }
                  scope.launch {
                    val result =
                      KhushuVisionVerifier.verifyWorshipObject(context, rotatedBitmap)
                    if (!rotatedBitmap.isRecycled) rotatedBitmap.recycle()
                    lastVerdict = result
                    isAnalyzing = false
                    if (result.verified) {
                      unlockAndClearSession(context)
                      delay(900L)
                      onUnlockCompleted()
                    }
                  }
                }

                override fun onError(exception: ImageCaptureException) {
                  Log.e("KhushuCameraX", "Image capture failed", exception)
                  scope.launch {
                    isAnalyzing = false
                    lastVerdict =
                      WorshipVisionVerdict(
                        verified = false,
                        detectedObject = DetectedWorshipObject.NONE,
                        confidence = 0f,
                        source = VerificationSource.OFFLINE_VISION,
                        reasonAr = "تعذر التقاط الصورة من الكاميرا، أعد المحاولة.",
                      )
                  }
                }
              },
            )
          },
          enabled = !isAnalyzing && imageCaptureRef != null,
          modifier = Modifier.fillMaxWidth().testTag("khushu_capture_verify_btn"),
        ) {
          Icon(
            imageVector = Icons.Filled.CameraAlt,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            if (isAnalyzing) "جاري التحقق..." else "تصوير المصحف أو المصلّية لفتح القفل"
          )
        }
      }

      // Worship access inside Sakina remains always allowed
      OutlinedButton(
        onClick = onOpenSakinaWorship,
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("khushu_open_sakina_btn"),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFDF8EC)),
      ) {
        Icon(
          imageVector = Icons.Filled.MenuBook,
          contentDescription = null,
          tint = GoldBright,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = stringResource(R.string.khushu_back_to_sakina))
      }
    }
  }
}

private fun ImageProxy.toUprightBitmap(): Bitmap {
  val raw = toBitmap()
  val rotation = imageInfo.rotationDegrees
  if (rotation == 0) return raw
  val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
  val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
  if (rotated !== raw) raw.recycle()
  return rotated
}

private suspend fun unlockAndClearSession(context: Context) {
  val appContext = context.applicationContext
  val repo = SakinaPreferencesRepository(appContext)
  val state = repo.stateFlow.first()
  repo.setKhushuSession(0L, state.khushuDurationMinutes)
  repo.addKhushuMinutes(state.khushuDurationMinutes.coerceAtLeast(1))
  KhushuFocusManager.stopFocusService(appContext)
}
