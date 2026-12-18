package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material3.LinearProgressIndicator
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.adhan.AdhanMuezzinCatalog
import com.example.core.LocalReduceMotion
import com.example.data.ContentAttributionRegistry
import com.example.data.FloatingDhikrMode
import com.example.designsystem.KaabaCompassEmblem
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.SakinaSourceAttributionChip
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.hardware.CompassAccuracy
import com.example.hardware.CompassReading
import com.example.hardware.observeCompassAzimuth
import com.example.model.CalculationMethod
import com.example.model.PrayerType
import com.example.model.ThemeMode
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonInk
import com.example.ui.theme.GoldCore
import com.example.ui.theme.LocalSakinaDarkMode
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.prayerCountdownStyle
import com.example.ui.theme.quranTextStyle
import com.example.update.UpdateCheckState
import com.example.update.UpdateManifest
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun QiblaCompassSection(
  uiState: SakinaUiState,
  onShowMessage: (String) -> Unit = {},
) {
  val context = LocalContext.current
  val reduceMotion = LocalReduceMotion.current

  val compassFlow = remember(context) { observeCompassAzimuth(context) }
  val compass by
    compassFlow.collectAsStateWithLifecycle(initialValue = CompassReading(null, true))

  val qiblaBearing = uiState.qiblaBearingDegrees.toFloat()
  val azimuth = compass.azimuthDegrees ?: 0f
  val rawNeedleRotation = qiblaBearing - azimuth

  val smoothDialRotation by
    animateFloatAsState(
      targetValue = -azimuth,
      animationSpec = if (reduceMotion) tween(0) else spring(stiffness = Spring.StiffnessLow),
      label = "compassDialRot",
    )
  val smoothNeedleRotation by
    animateFloatAsState(
      targetValue = rawNeedleRotation,
      animationSpec = if (reduceMotion) tween(0) else spring(stiffness = Spring.StiffnessMediumLow),
      label = "compassNeedleRot",
    )

  val normalizedDelta = (((rawNeedleRotation % 360f) + 540f) % 360f) - 180f
  val isAligned = compass.hasSensor && compass.azimuthDegrees != null && abs(normalizedDelta) <= 6f

  val calcStamp =
    remember(uiState.prayerSchedule.calculatedAtMillis) {
      SimpleDateFormat("HH:mm • dd/MM/yyyy", Locale("ar"))
        .format(Date(uiState.prayerSchedule.calculatedAtMillis))
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      SakinaEmeraldHeroCard {
        Box(modifier = Modifier.fillMaxWidth()) {
          Image(
            painter = painterResource(id = R.drawable.img_mosque_golden_sky),
            contentDescription = stringResource(R.string.qibla_art_desc),
            contentScale = ContentScale.Crop,
            alpha = 0.16f,
            modifier = Modifier.matchParentSize(),
          )

          Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(
              text = uiState.persisted.selectedCity.arabicName,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = GoldBright,
            )

            Box(contentAlignment = Alignment.Center) {
              QiblaCompassDial(
                dialRotationDeg = smoothDialRotation,
                qiblaNeedleRotationDeg = smoothNeedleRotation,
                isAligned = isAligned,
              )
              KaabaCompassEmblem(modifier = Modifier.size(56.dp))
            }

            Text(
              text = "${qiblaBearing.roundToInt()}°",
              style = prayerCountdownStyle(38),
              fontWeight = FontWeight.Bold,
              color = Color(0xFFFDF8EC),
            )

            if (!compass.hasSensor) {
              Surface(
                shape = RoundedCornerShape(50),
                color = Color(0x30C8A252),
                modifier = Modifier.border(1.dp, GoldCore.copy(alpha = 0.5f), RoundedCornerShape(50)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = stringResource(R.string.qibla_no_sensor),
                    tint = GoldBright,
                  )
                  Text(
                    text = stringResource(R.string.qibla_no_sensor),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFDF8EC),
                  )
                }
              }
            } else {
              Surface(
                shape = RoundedCornerShape(50),
                color = if (isAligned) Color(0xFF1A6B4A) else Color(0x28FFFFFF),
                modifier = Modifier.border(1.dp, GoldCore.copy(alpha = 0.55f), RoundedCornerShape(50)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector =
                      if (isAligned) Icons.Filled.CheckCircle else Icons.Filled.Explore,
                    contentDescription = null,
                    tint = if (isAligned) Color(0xFF8FF5BE) else GoldBright,
                  )
                  Text(
                    text =
                      if (isAligned) "تم تحديد الاتجاه بدقة نحو الكعبة"
                      else stringResource(R.string.qibla_turn_hint),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFFDF8EC),
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SakinaGoldButton(
                onClick = {
                  val hint =
                    if (compass.accuracy.needsCalibration)
                      "الدقة الحالية (${compass.accuracy.arabicLabel}): حرّك الهاتف على شكل رقم 8 في الهواء بعيداً عن المعادن"
                    else
                      "الموقع الحالي (${uiState.persisted.selectedCity.arabicName}) • البوصلة بدقة ${compass.accuracy.arabicLabel}"
                  onShowMessage(hint)
                },
                modifier = Modifier.weight(1f).testTag("qibla_calibrate_btn"),
              ) {
                Icon(imageVector = Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("الموقع والمعايرة")
              }

              OutlinedButton(
                onClick = {
                  val city = uiState.persisted.selectedCity
                  val geoUri =
                    android.net.Uri.parse(
                      "geo:${city.latitude},${city.longitude}?q=${android.net.Uri.encode("مسجد")}"
                    )
                  val opened =
                    runCatching {
                      context.startActivity(
                        android.content.Intent(android.content.Intent.ACTION_VIEW, geoUri)
                      )
                    }.isSuccess
                  if (!opened) {
                    val webUri =
                      android.net.Uri.parse(
                        "https://www.google.com/maps/search/?api=1&query=${android.net.Uri.encode("مسجد")}&center=${city.latitude},${city.longitude}"
                      )
                    if (
                      runCatching {
                        context.startActivity(
                          android.content.Intent(android.content.Intent.ACTION_VIEW, webUri)
                        )
                      }.isFailure
                    ) {
                      onShowMessage("تعذر فتح تطبيق الخرائط على هذا الجهاز")
                    }
                  }
                },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("qibla_nearest_mosques_btn"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Map,
                  contentDescription = null,
                  tint = GoldBright,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("الخريطة والمساجد", color = GoldBright, fontWeight = FontWeight.Bold)
              }
            }

            if (compass.hasSensor) {
              val accColor =
                when (compass.accuracy) {
                  CompassAccuracy.HIGH -> Color(0xFF8FF5BE)
                  CompassAccuracy.MEDIUM -> GoldBright
                  CompassAccuracy.LOW, CompassAccuracy.UNRELIABLE -> Color(0xFFFFB74D)
                }
              Text(
                text = "دقة المستشعر: ${compass.accuracy.arabicLabel}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = accColor,
                modifier = Modifier.testTag("qibla_sensor_accuracy_label"),
              )
            }

            Text(
              text = "حساب فلكي محلي بدون نت • آخر تحديث: $calcStamp",
              style = MaterialTheme.typography.labelSmall,
              color = GoldBright.copy(alpha = 0.85f),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaSettingsScreen(
  uiState: SakinaUiState,
  onSelectCalculationMethod: (CalculationMethod) -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onToggleHaptics: (Boolean) -> Unit,
  onToggleReduceMotion: (Boolean) -> Unit = {},
  onToggleAdhanAlerts: (Boolean) -> Unit,
  onToggleAdhanFullSound: (Boolean) -> Unit,
  onSelectMuezzin: (String) -> Unit,
  onSelectFajrMuezzin: (String) -> Unit = {},
  onCacheAllMuezzins: () -> Unit = {},
  onPreviewMuezzin: (String) -> Unit,
  onPreviewIqamah: () -> Unit = {},
  onTogglePrePrayerReminder: (Boolean) -> Unit = {},
  onToggleIqamahAlert: (Boolean) -> Unit = {},
  onSelectIqamahDelay: (Int) -> Unit = {},
  onToggleAdhanBypassSilent: (Boolean) -> Unit = {},
  onToggleAdhanVibrate: (Boolean) -> Unit = {},
  onToggleAutoAdvanceSurah: (Boolean) -> Unit = {},
  onToggleStartupSalawatSound: (Boolean) -> Unit = {},
  onToggleDhikrSound: (Boolean) -> Unit = {},
  onTogglePrayerAlertEnabled: (String) -> Unit = {},
  onAdjustPrayerOffset: (String, Int) -> Unit = { _, _ -> },
  onToggleFloatingDhikr: (Boolean) -> Unit = {},
  onSelectFloatingDhikrInterval: (Int) -> Unit = {},
  onSelectFloatingDhikrMode: (String) -> Unit = {},
  onToggleFloatingDhikrOverlay: (Boolean) -> Unit = {},
  onTestFloatingDhikr: () -> Unit = {},
  onToggleSmartAzkarReminders: (Boolean) -> Unit = {},
  onToggleSeasonalReminders: (Boolean) -> Unit = {},
  onRefreshStorage: () -> Unit = {},
  onClearStorageCategory: (String) -> Int = { 0 },
  onExportBackupJson: () -> String = { "" },
  onImportBackupJson: (String, (Result<Unit>) -> Unit) -> Unit = { _, _ -> },
  onClearAllData: () -> Unit = {},
  onToggleDataSaver: (Boolean) -> Unit = {},
  onCheckForUpdates: () -> Unit = {},
  onDownloadAndVerifyUpdate: (UpdateManifest) -> Unit = {},
  onOpenUpdateReleasePage: (UpdateManifest?) -> Boolean = { false },
  onInstallVerifiedUpdate: (File) -> Boolean = { false },
  onCancelUpdateDownload: () -> Unit = {},
  onDismissUpdateNotice: () -> Unit = {},
  onFontSizeChange: (Int) -> Unit = {},
  onOpenQuietWorship: () -> Unit = {},
  onShowMessage: (String) -> Unit = {},
) {
  val context = LocalContext.current
  var showMuezzinSheet by remember { mutableStateOf(false) }
  var selectingMuezzinForFajr by remember { mutableStateOf(false) }
  var showStorageSheet by remember { mutableStateOf(false) }
  var showPrivacySheet by remember { mutableStateOf(false) }
  var showClearAllConfirm by remember { mutableStateOf(false) }

  val selectedMuezzin = AdhanMuezzinCatalog.findById(uiState.persisted.selectedMuezzinId)
  val fajrMuezzin = AdhanMuezzinCatalog.findById(uiState.persisted.fajrMuezzinId)
  val isPreviewingSelected = uiState.previewingMuezzinId == selectedMuezzin.id
  val isPreviewingFajr = uiState.previewingMuezzinId == fajrMuezzin.id

  val exportBackupLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      if (uri != null) {
        val result = runCatching {
          val json = onExportBackupJson()
          context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(json.toByteArray(Charsets.UTF_8))
          } ?: error("تعذر فتح الملف للحفظ")
        }
        if (result.isSuccess) {
          onShowMessage("تم تصدير النسخة الاحتياطية بنجاح")
        } else {
          onShowMessage("تعذر حفظ النسخة الاحتياطية")
        }
      }
    }

  val importBackupLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        val rawResult = runCatching {
          context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: error("تعذر قراءة الملف")
        }
        rawResult.fold(
          onSuccess = { rawJson ->
            onImportBackupJson(rawJson) { parseRes ->
              parseRes.fold(
                onSuccess = { onShowMessage("تم استعادة الإعدادات والختمة والمفضلات بنجاح") },
                onFailure = { onShowMessage("ملف النسخة الاحتياطية غير صالح أو تالف") },
              )
            }
          },
          onFailure = { onShowMessage("تعذر قراءة ملف النسخة الاحتياطية") },
        )
      }
    }

  val parchmentSwitchColors =
    SwitchDefaults.colors(
      checkedThumbColor = GoldBright,
      checkedTrackColor = RoyalEmeraldDeep,
      uncheckedThumbColor = sakinaCardMutedInk(),
      uncheckedTrackColor = GoldCore.copy(alpha = 0.2f),
    )

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Royal Header & Floating Dhikr Showcase Card
      SakinaEmeraldHeroCard {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier =
                  Modifier.size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0x28C8A252))
                    .border(1.dp, GoldBright.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.AutoAwesome,
                  contentDescription = "الذِّكْر العائم",
                  tint = GoldBright,
                  modifier = Modifier.size(22.dp),
                )
              }
              Column {
                Text(
                  text = "الذِّكْر العائم التلقائي",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                )
                Text(
                  text = "تذكير لطيف بالصلاة على النبي ﷺ والتسبيح والاستغفار",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFDCEAE2),
                )
              }
            }

            Switch(
              checked = uiState.persisted.floatingDhikrEnabled,
              onCheckedChange = onToggleFloatingDhikr,
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = GoldButtonInk,
                  checkedTrackColor = GoldBright,
                  uncheckedThumbColor = Color(0xFFDCEAE2),
                  uncheckedTrackColor = RoyalEmeraldSurface,
                ),
              modifier = Modifier.testTag("floating_dhikr_switch"),
            )
          }

          Text(
            text = "التكرار التلقائي:",
            style = MaterialTheme.typography.labelMedium,
            color = GoldBright.copy(alpha = 0.9f),
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              15 to "كل ١٥ د",
              30 to "كل ٣٠ د",
              60 to "كل ساعة",
              120 to "كل ساعتين",
            ).forEach { (mins, label) ->
              val selected = uiState.persisted.floatingDhikrIntervalMinutes == mins
              FilterChip(
                selected = selected,
                onClick = { onSelectFloatingDhikrInterval(mins) },
                label = {
                  Text(
                    text = label,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldBright,
                    selectedLabelColor = GoldButtonInk,
                    containerColor = RoyalEmeraldSurface,
                    labelColor = Color(0xFFFDF8EC),
                  ),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("floating_dhikr_interval_$mins"),
              )
            }
          }

          Text(
            text = "نوع الأذكار العائمة:",
            style = MaterialTheme.typography.labelMedium,
            color = GoldBright.copy(alpha = 0.9f),
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FloatingDhikrMode.entries.forEach { mode ->
              val selected = uiState.persisted.floatingDhikrMode == mode.id
              FilterChip(
                selected = selected,
                onClick = { onSelectFloatingDhikrMode(mode.id) },
                label = {
                  Text(
                    text = mode.arabicLabel,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldBright,
                    selectedLabelColor = GoldButtonInk,
                    containerColor = RoyalEmeraldSurface,
                    labelColor = Color(0xFFFDF8EC),
                  ),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("floating_dhikr_mode_${mode.id}"),
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0x22FFFFFF),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, GoldCore.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "عرض البطاقة العائمة للذِّكْر",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFFFDF8EC),
                )
                Text(
                  text = "يعرض تذكير الذكر بلطف أثناء الاستخدام؛ وتعمل التنبيهات الصوتية والإشعارات دائماً",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFDCEAE2),
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Switch(
                checked = uiState.persisted.floatingDhikrOverlayEnabled,
                onCheckedChange = onToggleFloatingDhikrOverlay,
                colors =
                  SwitchDefaults.colors(
                    checkedThumbColor = GoldButtonInk,
                    checkedTrackColor = GoldBright,
                    uncheckedThumbColor = Color(0xFFDCEAE2),
                    uncheckedTrackColor = RoyalEmeraldSurface,
                  ),
                modifier = Modifier.testTag("floating_dhikr_overlay_switch"),
              )
            }
          }

          SakinaGoldButton(
            onClick = {
              onTestFloatingDhikr()
              onShowMessage("تم إرسال معاينة الذكر العائم الآن")
            },
            modifier = Modifier.fillMaxWidth().testTag("test_floating_dhikr_btn"),
          ) {
            Icon(
              imageVector = Icons.Filled.NotificationsActive,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Text("معاينة الذكر العائم الآن")
          }
        }
      }

      // Section Header
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Tune,
          contentDescription = stringResource(R.string.settings_section_title),
          tint = GoldCore,
        )
        Text(
          text = stringResource(R.string.settings_section_title),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      // Theme Mode, Typography Scale, Quiet Worship Entry, Haptics & Adhan Settings Card
      SakinaParchmentCard(cornerRadius = 20.dp, showCornerArabesque = true) {
        val isCurrentlyDark = LocalSakinaDarkMode.current
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.theme_mode_label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              ThemeMode.SYSTEM to R.string.theme_system,
              ThemeMode.LIGHT to R.string.theme_light,
              ThemeMode.DARK to R.string.theme_dark,
            ).forEach { (mode, labelRes) ->
              val selected = uiState.persisted.themeMode == mode
              FilterChip(
                selected = selected,
                onClick = { onSelectThemeMode(mode) },
                label = {
                  Text(
                    stringResource(labelRes),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalEmeraldDeep,
                    selectedLabelColor = GoldBright,
                    labelColor = sakinaCardInk(),
                  ),
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("theme_mode_${mode.id}"),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Filled.Brightness4,
                contentDescription = null,
                tint = sakinaCardAccentInk(),
              )
              Text(
                text = "الوضع الليلي الفوري",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
            }
            Switch(
              checked = isCurrentlyDark,
              onCheckedChange = { goDark ->
                onSelectThemeMode(if (goDark) ThemeMode.DARK else ThemeMode.LIGHT)
              },
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("settings_night_mode_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          // Editorial Typography Size Control + Live Preview ("الخط وحجم النص")
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Filled.FormatSize,
                  contentDescription = null,
                  tint = sakinaCardAccentInk(),
                )
                Column {
                  Text(
                    text = "الخط وحجم النص",
                    style = MaterialTheme.typography.bodyLarge,
                    color = sakinaCardInk(),
                  )
                  Text(
                    text = "حجم نص القراءة والأذكار: ${toArabicDigits(uiState.persisted.azkarFontSizeSp)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = sakinaCardMutedInk(),
                  )
                }
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { onFontSizeChange(uiState.persisted.azkarFontSizeSp - 2) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("settings_font_minus"),
                ) {
                  Icon(Icons.Filled.Remove, contentDescription = "تصغير الخط", tint = sakinaCardAccentInk())
                }
                IconButton(
                  onClick = { onFontSizeChange(uiState.persisted.azkarFontSizeSp + 2) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("settings_font_plus"),
                ) {
                  Icon(Icons.Filled.Add, contentDescription = "تكبير الخط", tint = sakinaCardAccentInk())
                }
              }
            }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = GoldCore.copy(alpha = 0.10f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                style = quranTextStyle(uiState.persisted.azkarFontSizeSp.coerceIn(16, 28)),
                color = sakinaCardInk(),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          // Direct Quiet Worship Mode Entry Row ("وضع السكينة")
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenQuietWorship)
                .padding(vertical = 4.dp)
                .testTag("settings_open_quiet_worship"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Filled.SelfImprovement,
                contentDescription = null,
                tint = sakinaCardAccentInk(),
              )
              Column {
                Text(
                  text = "وضع السكينة",
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = sakinaCardInk(),
                )
                Text(
                  text = "واجهة هادئة ومؤقت تأمل للقراءة والذكر",
                  style = MaterialTheme.typography.labelSmall,
                  color = sakinaCardMutedInk(),
                )
              }
            }
            OutlinedButton(
              onClick = onOpenQuietWorship,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("فتح", color = sakinaCardAccentInk())
            }
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.haptic_feedback_label),
              style = MaterialTheme.typography.bodyLarge,
              color = sakinaCardInk(),
              modifier = Modifier.weight(1f),
            )
            Switch(
              checked = uiState.persisted.hapticsEnabled,
              onCheckedChange = onToggleHaptics,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("haptics_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "تقليل الحركة (Reduce Motion)",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "يهدئ الانتقالات والزخارف المتحركة لراحة العين وتوفير البطارية",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            Switch(
              checked = uiState.persisted.reduceMotion,
              onCheckedChange = onToggleReduceMotion,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("reduce_motion_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "وضع توفير الإنترنت الذكي (أقل استهلاك باقة)",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "يحفظ القوائم والأخبار محلياً لأطول فترة ويستخدم جودة تلاوة اقتصادية (٦٤ ك.ب/ث)",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            Switch(
              checked = uiState.persisted.dataSaverEnabled,
              onCheckedChange = onToggleDataSaver,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("data_saver_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "تنبيهات الأذان ومواقيت الصلاة",
              style = MaterialTheme.typography.bodyLarge,
              color = sakinaCardInk(),
              modifier = Modifier.weight(1f),
            )
            Switch(
              checked = uiState.persisted.adhanAlertsEnabled,
              onCheckedChange = onToggleAdhanAlerts,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("adhan_alerts_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "نطق «صلِّ على النبي ﷺ» عند فتح التطبيق",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "نغمة ذهبية هادئة ونطق عربي عذب بالصلاة على النبي ﷺ فور الدخول",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            IconButton(
              onClick = { com.example.audio.SakinaSpeechPlayer.speakStartupSalawat(context, isPreview = true) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("preview_startup_salawat_btn"),
            ) {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "تجربة نطق الصلاة على النبي",
                tint = sakinaCardAccentInk(),
              )
            }
            Switch(
              checked = uiState.persisted.startupSalawatSoundEnabled,
              onCheckedChange = onToggleStartupSalawatSound,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("startup_salawat_sound_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "نطق وصوت الذكر العائم والتذكير قبل الصلاة",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "نغمة هادئة ونطق عربي واضح لتنبيهات الأذكار والتهيؤ للصلاة",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            Switch(
              checked = uiState.persisted.dhikrSoundEnabled,
              onCheckedChange = onToggleDhikrSound,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("dhikr_sound_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "تنبيه الاستعداد قبل الأذان (١٠ دقائق)",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "إشعار صوتي لتذكيرك بالوضوء والتهيؤ قبل دخول وقت الصلاة",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            Switch(
              checked = uiState.persisted.prePrayerReminderEnabled,
              onCheckedChange = onTogglePrePrayerReminder,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("pre_prayer_reminder_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "تذكير أذكار الصباح والمساء الذكي",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "إشعار تلقائي بعد الفجر والعصر بـ ٢٥ دقيقة لقراءة الأذكار",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            Switch(
              checked = uiState.persisted.smartAzkarRemindersEnabled,
              onCheckedChange = onToggleSmartAzkarReminders,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("smart_azkar_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "التنبيه بالسنن الموسمية",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "تذكير بصيام الاثنين والخميس والأيام البيض وسورة الكهف يوم الجمعة",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            Switch(
              checked = uiState.persisted.seasonalRemindersEnabled,
              onCheckedChange = onToggleSeasonalReminders,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("seasonal_reminders_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "تشغيل صوت الأذان كاملاً عند كل صلاة",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "يرفع الأذان بصوت المؤذن المختار تلقائياً عند دخول الوقت",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            Switch(
              checked = uiState.persisted.adhanFullSoundEnabled,
              onCheckedChange = onToggleAdhanFullSound,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("adhan_full_sound_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .clickable {
                  selectingMuezzinForFajr = false
                  showMuezzinSheet = true
                }
                .padding(vertical = 4.dp)
                .testTag("muezzin_picker_row"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "صوت المؤذن (باقي الصلوات)",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = selectedMuezzin.arabicName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = sakinaCardAccentInk(),
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              IconButton(
                onClick = { onPreviewMuezzin(selectedMuezzin.id) },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("preview_selected_muezzin"),
              ) {
                Icon(
                  imageVector =
                    if (isPreviewingSelected) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                  contentDescription = "تجربة الأذان",
                  tint = sakinaCardAccentInk(),
                )
              }
              OutlinedButton(
                onClick = {
                  selectingMuezzinForFajr = false
                  showMuezzinSheet = true
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Text("تغيير", color = sakinaCardAccentInk())
              }
            }
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .clickable {
                  selectingMuezzinForFajr = true
                  showMuezzinSheet = true
                }
                .padding(vertical = 4.dp)
                .testTag("fajr_muezzin_picker_row"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "مؤذن صلاة الفجر المخصص",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "${fajrMuezzin.arabicName} • «الصلاة خير من النوم»",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = sakinaCardAccentInk(),
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              IconButton(
                onClick = { onPreviewMuezzin(fajrMuezzin.id) },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("preview_fajr_muezzin"),
              ) {
                Icon(
                  imageVector =
                    if (isPreviewingFajr) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                  contentDescription = "تجربة أذان الفجر",
                  tint = sakinaCardAccentInk(),
                )
              }
              OutlinedButton(
                onClick = {
                  selectingMuezzinForFajr = true
                  showMuezzinSheet = true
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Text("تغيير", color = sakinaCardAccentInk())
              }
            }
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "تجاوز الوضع الصامت وكتم الصوت للأذان",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "يرفع الأذان والإقامة عبر قناة التنبيه الصوتي حتى لو كان الهاتف على الوضع الصامت",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            Switch(
              checked = uiState.persisted.adhanBypassSilentEnabled,
              onCheckedChange = onToggleAdhanBypassSilent,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("adhan_bypass_silent_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "اهتزاز الهاتف مع الأذان والإقامة",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "نبضات اهتزاز واضحة متزامنة مع دخول وقت الصلاة والإقامة",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            Switch(
              checked = uiState.persisted.adhanVibrateEnabled,
              onCheckedChange = onToggleAdhanVibrate,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("adhan_vibrate_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "منبّه الإقامة الناطق بعد الأذان",
                  style = MaterialTheme.typography.bodyLarge,
                  color = sakinaCardInk(),
                )
                Text(
                  text = "ينطق نداء «حان الآن موعد إقامة الصلاة» مع تنبيه صوتي واهتزاز بعد الأذان",
                  style = MaterialTheme.typography.labelSmall,
                  color = sakinaCardMutedInk(),
                )
              }
              Switch(
                checked = uiState.persisted.iqamahAlertEnabled,
                onCheckedChange = onToggleIqamahAlert,
                colors = parchmentSwitchColors,
                modifier = Modifier.testTag("iqamah_alert_switch"),
              )
            }
            if (uiState.persisted.iqamahAlertEnabled) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                listOf(10, 15, 20).forEach { mins ->
                  val selected = uiState.persisted.iqamahDelayMinutes == mins
                  FilterChip(
                    selected = selected,
                    onClick = { onSelectIqamahDelay(mins) },
                    label = { Text("${toArabicDigits(mins)} د") },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalEmeraldDeep,
                        selectedLabelColor = GoldBright,
                        labelColor = sakinaCardInk(),
                      ),
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .testTag("iqamah_delay_$mins"),
                  )
                }
                Spacer(modifier = Modifier.weight(1f))
                OutlinedButton(
                  onClick = onPreviewIqamah,
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .testTag("preview_iqamah_btn"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.RecordVoiceOver,
                    contentDescription = null,
                    tint = sakinaCardAccentInk(),
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("تجربة الإقامة", color = sakinaCardAccentInk())
                }
              }
            }
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "التشغيل التلقائي للسورة التالية",
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
              Text(
                text = "ينتقل تلقائياً لتلاوة السورة التالية فور انتهاء السورة الحالية",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
            Switch(
              checked = uiState.persisted.autoAdvanceSurahEnabled,
              onCheckedChange = onToggleAutoAdvanceSurah,
              colors = parchmentSwitchColors,
              modifier = Modifier.testTag("auto_advance_surah_switch"),
            )
          }

          HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

          Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "درع الخشوع مفعّل أساسياً عند كل صلاة",
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.SemiBold,
              color = sakinaCardInk(),
            )
            Text(
              text = "يقفل تطبيقات الهاتف تلقائياً وقت الأذان ويُفتح بتصوير المصحف الشريف أو المصلّية (يعمل بالذكاء الاصطناعي وكذلك بدون إنترنت)",
              style = MaterialTheme.typography.labelSmall,
              color = sakinaCardMutedInk(),
            )
          }
        }
      }

      // Per-Prayer Alert Toggle & Minute Offset Card
      SakinaParchmentCard(cornerRadius = 20.dp, showCornerArabesque = false) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Schedule,
              contentDescription = null,
              tint = sakinaCardAccentInk(),
            )
            Column {
              Text(
                text = "ضبط وتنبيه كل صلاة على حدة",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = sakinaCardInk(),
              )
              Text(
                text = "تحكم في تفعيل الأذان أو تعديل الدقائق (±١٥ د) لكل صلاة",
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
            }
          }

          val fardPrayers =
            listOf(
              PrayerType.FAJR,
              PrayerType.DHUHR,
              PrayerType.ASR,
              PrayerType.MAGHRIB,
              PrayerType.ISHA,
            )
          fardPrayers.forEachIndexed { idx, pType ->
            val enabled = !uiState.persisted.disabledPrayerAlerts.contains(pType.name)
            val offset = uiState.persisted.prayerOffsetsMinutes[pType.name] ?: 0
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
              ) {
                Switch(
                  checked = enabled,
                  onCheckedChange = { onTogglePrayerAlertEnabled(pType.name) },
                  colors = parchmentSwitchColors,
                  modifier = Modifier.testTag("prayer_alert_switch_${pType.name}"),
                )
                Text(
                  text = pType.arabicName,
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = FontWeight.Medium,
                  color = sakinaCardInk(),
                )
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                IconButton(
                  onClick = { onAdjustPrayerOffset(pType.name, -1) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("prayer_offset_minus_${pType.name}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "إنقاص دقيقة",
                    tint = sakinaCardAccentInk(),
                  )
                }
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = GoldCore.copy(alpha = 0.14f),
                  modifier = Modifier.border(0.8.dp, GoldCore.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                ) {
                  Text(
                    text = if (offset > 0) "+$offset د" else "$offset د",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = sakinaCardInk(),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                IconButton(
                  onClick = { onAdjustPrayerOffset(pType.name, 1) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("prayer_offset_plus_${pType.name}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "زيادة دقيقة",
                    tint = sakinaCardAccentInk(),
                  )
                }
              }
            }
            if (idx < fardPrayers.lastIndex) {
              HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))
            }
          }
        }
      }

      // Prayer Calculation Method Card
      SakinaParchmentCard(cornerRadius = 20.dp, showCornerArabesque = false) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(R.string.calculation_method_label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
            modifier = Modifier.padding(bottom = 4.dp),
          )
          CalculationMethod.entries.forEach { method ->
            val selected = uiState.persisted.calculationMethod == method
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(MaterialTheme.shapes.small)
                  .clickable { onSelectCalculationMethod(method) }
                  .padding(vertical = 6.dp, horizontal = 4.dp)
                  .testTag("calc_method_${method.id}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              RadioButton(
                selected = selected,
                onClick = { onSelectCalculationMethod(method) },
                colors =
                  RadioButtonDefaults.colors(
                    selectedColor = sakinaCardAccentInk(),
                    unselectedColor = sakinaCardMutedInk(),
                  ),
              )
              Text(
                text = method.arabicName,
                style = MaterialTheme.typography.bodyLarge,
                color = sakinaCardInk(),
              )
            }
          }
        }
      }

      // App Version & Free GitHub Releases Updates Card
      SakinaQuietCard(cornerRadius = 20.dp) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.SystemUpdate,
                contentDescription = null,
                tint = sakinaCardAccentInk(),
              )
              Column {
                Text(
                  text = "إصدار التطبيق والتحديثات",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
                Text(
                  text = "الإصدار الحالي: ${BuildConfig.VERSION_NAME} (بناء ${BuildConfig.VERSION_CODE})",
                  style = MaterialTheme.typography.labelSmall,
                  color = sakinaCardMutedInk(),
                )
              }
            }
            OutlinedButton(
              onClick = onCheckForUpdates,
              enabled =
                uiState.updateCheckState !is UpdateCheckState.Checking &&
                  uiState.updateCheckState !is UpdateCheckState.Downloading,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("check_updates_btn"),
            ) {
              Text("فحص التحديث")
            }
          }

          when (val upState = uiState.updateCheckState) {
            UpdateCheckState.Idle -> {
              Text(
                text = "يفحص التطبيق التحديثات تلقائياً عند التشغيل مجاناً عبر صفحة سكينة الرسمية، ويمكنك الفحص يدوياً في أي وقت.",
                style = MaterialTheme.typography.bodySmall,
                color = sakinaCardMutedInk(),
              )
            }

            UpdateCheckState.Checking -> {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Text(
                  text = "جاري التحقق من توفر إصدار جديد...",
                  style = MaterialTheme.typography.bodySmall,
                  color = sakinaCardInk(),
                )
              }
            }

            is UpdateCheckState.UpToDate -> {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = RoyalEmeraldDeep,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "تطبيق سكينة محدّث إلى آخر إصدار متاح (${upState.currentVersionName}).",
                  style = MaterialTheme.typography.bodySmall,
                  color = sakinaCardInk(),
                )
              }
            }

            is UpdateCheckState.Available -> {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val sizeLabel = com.example.update.ApkIntegrityVerifier.formatFileSize(upState.manifest.fileSizeBytes)
                Text(
                  text =
                    buildString {
                      append(
                        if (upState.isMandatory) "تحديث مهم متاح: ${upState.manifest.versionName}"
                        else "إصدار جديد متاح: ${upState.manifest.versionName}"
                      )
                      if (sizeLabel.isNotEmpty()) append(" • $sizeLabel")
                    },
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardAccentInk(),
                )
                if (upState.manifest.releaseNotesAr.isNotBlank()) {
                  Text(
                    text = upState.manifest.releaseNotesAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = sakinaCardInk(),
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  SakinaGoldButton(
                    onClick = { onDownloadAndVerifyUpdate(upState.manifest) },
                    modifier = Modifier.weight(1f).testTag("open_update_action_btn"),
                  ) {
                    Text(
                      if (upState.selfApkDownloadAllowed) "تنزيل وتثبيت الآن"
                      else "تنزيل وتحديث الآن",
                    )
                  }
                  if (!upState.selfApkDownloadAllowed) {
                    OutlinedButton(
                      onClick = { onOpenUpdateReleasePage(upState.manifest) },
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Text("صفحة الإصدار")
                    }
                  }
                  TextButton(
                    onClick = onDismissUpdateNotice,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Text("إخفاء")
                  }
                }
              }
            }

            is UpdateCheckState.Downloading -> {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val dlSize = com.example.update.ApkIntegrityVerifier.formatFileSize(upState.downloadedBytes)
                val totSize = com.example.update.ApkIntegrityVerifier.formatFileSize(
                  upState.totalBytes.takeIf { it > 0L } ?: upState.manifest.fileSizeBytes
                )
                val sizeDetail =
                  when {
                    dlSize.isNotEmpty() && totSize.isNotEmpty() -> " ($dlSize / $totSize)"
                    totSize.isNotEmpty() -> " ($totSize)"
                    else -> ""
                  }
                Text(
                  text = "جاري تنزيل التحديث (${(upState.progress * 100).roundToInt()}%)$sizeDetail • سيثبّت تلقائياً فور التحقق والأمان...",
                  style = MaterialTheme.typography.bodySmall,
                  color = sakinaCardInk(),
                )
                LinearProgressIndicator(
                  progress = { upState.progress },
                  modifier = Modifier.fillMaxWidth(),
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End,
                ) {
                  TextButton(
                    onClick = onCancelUpdateDownload,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("cancel_update_download_btn"),
                  ) {
                    Text("إلغاء التنزيل")
                  }
                }
              }
            }

            is UpdateCheckState.ReadyToInstall -> {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "التحديث ${upState.manifest.versionName} جاهز للتثبيت فوق النسخة الحالية.",
                  style = MaterialTheme.typography.bodySmall,
                  color = sakinaCardInk(),
                )
                SakinaGoldButton(
                  onClick = { onInstallVerifiedUpdate(upState.apkFile) },
                  modifier = Modifier.fillMaxWidth().testTag("install_verified_update_btn"),
                ) {
                  Text("تثبيت التحديث الآن")
                }
              }
            }

            is UpdateCheckState.Error -> {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = upState.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.error,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedButton(
                    onClick = { onOpenUpdateReleasePage(null) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Text("فتح صفحة الإصدارات")
                  }
                  TextButton(
                    onClick = onDismissUpdateNotice,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Text("إغلاق")
                  }
                }
              }
            }
          }
        }
      }

      // Offline Storage, JSON Backup & Privacy Card
      SakinaParchmentCard(cornerRadius = 20.dp, showCornerArabesque = false) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.VerifiedUser,
              contentDescription = null,
              tint = sakinaCardAccentInk(),
            )
            Text(
              text = "التخزين المحلي والنسخ الاحتياطي والخصوصية",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = sakinaCardInk(),
            )
          }
          Text(
            text = "جميع بياناتك ومفضلاتك وملاحظاتك محفوظة محلياً على جهازك دون أي تتبع خارجي.",
            style = MaterialTheme.typography.bodySmall,
            color = sakinaCardMutedInk(),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                exportBackupLauncher.launch("sakina_backup_${System.currentTimeMillis() / 1000}.json")
              },
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("export_backup_btn"),
            ) {
              Icon(imageVector = Icons.Filled.Backup, contentDescription = null, tint = sakinaCardAccentInk(), modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("تصدير نسخة", color = sakinaCardInk())
            }
            OutlinedButton(
              onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("import_backup_btn"),
            ) {
              Icon(imageVector = Icons.Filled.Restore, contentDescription = null, tint = sakinaCardAccentInk(), modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("استيراد نسخة", color = sakinaCardInk())
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { showStorageSheet = true },
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("storage_manager_btn"),
            ) {
              Icon(imageVector = Icons.Filled.Storage, contentDescription = null, tint = sakinaCardAccentInk(), modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("إدارة التخزين", color = sakinaCardInk())
            }
            OutlinedButton(
              onClick = { showPrivacySheet = true },
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("privacy_sources_btn"),
            ) {
              Icon(imageVector = Icons.Filled.PrivacyTip, contentDescription = null, tint = sakinaCardAccentInk(), modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("الخصوصية والمصادر", color = sakinaCardInk())
            }
          }

          TextButton(
            onClick = { showClearAllConfirm = true },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("clear_all_data_btn"),
          ) {
            Icon(imageVector = Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("إعادة ضبط التطبيق ومسح جميع البيانات الشخصية")
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }

  if (showMuezzinSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showMuezzinSheet = false },
      sheetState = sheetState,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.RecordVoiceOver,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = if (selectingMuezzinForFajr) "اختر مؤذن صلاة الفجر" else "اختر صوت المؤذن",
            style = MaterialTheme.typography.titleLarge,
          )
        }
        Text(
          text = "استمع لتجربة الصوت واختر المؤذن المفضل، وسيُحفظ على جهازك للعمل بدون نت",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SakinaGoldButton(
          onClick = onCacheAllMuezzins,
          modifier = Modifier.fillMaxWidth().testTag("cache_all_muezzins_btn"),
        ) {
          Icon(imageVector = Icons.Filled.DownloadDone, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("تجهيز جميع أصوات الأذان للعمل بدون نت")
        }

        val currentMuezzinTarget =
          if (selectingMuezzinForFajr) uiState.persisted.fajrMuezzinId
          else uiState.persisted.selectedMuezzinId

        AdhanMuezzinCatalog.list.forEach { muezzin ->
          val isSelected = currentMuezzinTarget == muezzin.id
          val isPreviewing = uiState.previewingMuezzinId == muezzin.id
          val isCaching = uiState.cachingMuezzinId == muezzin.id
          val isOfflineReady = AdhanMuezzinCatalog.isAvailableOffline(context, muezzin)
          val applyMuezzin = {
            if (selectingMuezzinForFajr) onSelectFajrMuezzin(muezzin.id)
            else onSelectMuezzin(muezzin.id)
          }

          Surface(
            shape = MaterialTheme.shapes.medium,
            color =
              if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier =
              Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable { applyMuezzin() }
                .testTag("muezzin_option_${muezzin.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                RadioButton(
                  selected = isSelected,
                  onClick = { applyMuezzin() },
                )
                Column {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(text = muezzin.arabicName, style = MaterialTheme.typography.titleSmall)
                    if (isOfflineReady) {
                      Icon(
                        imageVector = Icons.Filled.DownloadDone,
                        contentDescription = "متاح بدون نت",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                  Text(
                    text = muezzin.locationLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              if (isCaching) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
              } else {
                IconButton(
                  onClick = { onPreviewMuezzin(muezzin.id) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("muezzin_play_${muezzin.id}"),
                ) {
                  Icon(
                    imageVector = if (isPreviewing) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = if (isPreviewing) "إيقاف" else "تشغيل",
                    tint =
                      if (isPreviewing) MaterialTheme.colorScheme.error
                      else MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  if (showStorageSheet) {
    LaunchedEffect(Unit) { onRefreshStorage() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showStorageSheet = false },
      sheetState = sheetState,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "إدارة التخزين والملفات المحمّلة",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "اعرف مساحة التلاوات وكتب الحديث والتفاسير المحفوظة أو امسح ما لا تحتاجه.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        uiState.storageCategories.forEach { cat ->
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = cat.title, style = MaterialTheme.typography.titleSmall)
                Text(
                  text = cat.subtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = "${cat.fileCount} ملف • ${cat.formattedSize}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              if (cat.fileCount > 0) {
                TextButton(
                  onClick = {
                    val deleted = onClearStorageCategory(cat.id)
                    onShowMessage("تم مسح $deleted ملف من ${cat.title}")
                  },
                  colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                  Text("مسح")
                }
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  if (showPrivacySheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showPrivacySheet = false },
      sheetState = sheetState,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "الخصوصية وتوثيق المصادر الدينية",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text =
            "تطبيق سكينة يعمل محلياً دون إنشاء حسابات ودون أي إعلانات أو تتبع. يُستخدم الموقع الجغرافي على جهازك فقط لحساب مواقيت الصلاة واتجاه القبلة، وتعمل جلسات الخشوع محلياً لحجب الملهيات وقت الصلاة فقط.",
          style = MaterialTheme.typography.bodyMedium,
        )

        HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

        Text(
          text = "سجل المصادر المعتمدة والضوابط",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )

        ContentAttributionRegistry.all.forEach { entry ->
          SakinaQuietCard(cornerRadius = 16.dp) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = entry.domainTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                  modifier = Modifier.weight(1f),
                )
                SakinaSourceAttributionChip(
                  sourceText = entry.status.arabicLabel,
                  isScholarlyReviewed =
                    entry.status != com.example.data.ContentVerificationStatus.GUIDANCE_REFERENCE,
                )
              }
              Text(
                text = entry.primarySources,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = sakinaCardAccentInk(),
              )
              Text(
                text = entry.authorityOrReference,
                style = MaterialTheme.typography.labelSmall,
                color = sakinaCardMutedInk(),
              )
              Text(
                text = entry.verificationNote,
                style = MaterialTheme.typography.bodySmall,
                color = sakinaCardInk(),
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  if (showClearAllConfirm) {
    AlertDialog(
      onDismissRequest = { showClearAllConfirm = false },
      title = { Text("مسح جميع البيانات الشخصية؟") },
      text = {
        Text("سيتم حذف المفضلات، الملاحظات على الآيات، سجل الختمة والتسبيح وإعادة الإعدادات الافتراضية. يُنصح بتصدير نسخة احتياطية أولاً.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            showClearAllConfirm = false
            onClearAllData()
            onShowMessage("تم مسح البيانات وإعادة ضبط التطبيق")
          },
          colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
          Text("نعم، مسح الكل")
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearAllConfirm = false }) { Text("إلغاء") }
      },
    )
  }
}

@Composable
private fun QiblaCompassDial(
  dialRotationDeg: Float,
  qiblaNeedleRotationDeg: Float,
  isAligned: Boolean,
) {
  val primaryColor = RoyalEmeraldMid
  val goldColor = GoldBright
  val surfaceColor = RoyalEmeraldDeep

  Box(
    modifier =
      Modifier.size(216.dp)
        .clip(CircleShape)
        .background(Brush.radialGradient(listOf(RoyalEmeraldMid, RoyalEmeraldDeep, Color(0xFF02110C))))
        .border(
          width = if (isAligned) 3.dp else 1.8.dp,
          color = if (isAligned) Color(0xFF8FF5BE) else goldColor.copy(alpha = 0.72f),
          shape = CircleShape,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val outerRadius = size.minDimension / 2f - 10.dp.toPx()
      val innerRadius = outerRadius * 0.74f

      rotate(degrees = dialRotationDeg, pivot = center) {
        drawCircle(
          color = GoldCore.copy(alpha = 0.35f),
          radius = outerRadius,
          center = center,
          style = Stroke(width = 1.6.dp.toPx()),
        )
        drawCircle(
          color = GoldCore.copy(alpha = 0.22f),
          radius = innerRadius,
          center = center,
          style = Stroke(width = 1.dp.toPx()),
        )
        // 24 subtle degree ticks around compass bezel
        for (tick in 0 until 24) {
          val degRad = Math.toRadians(tick * 15.0)
          val isCardinal = tick % 6 == 0
          val startR = if (isCardinal) outerRadius - 9.dp.toPx() else outerRadius - 5.dp.toPx()
          val cosA = kotlin.math.cos(degRad).toFloat()
          val sinA = kotlin.math.sin(degRad).toFloat()
          drawLine(
            color = if (isCardinal) GoldBright else GoldCore.copy(alpha = 0.45f),
            start = Offset(center.x + startR * cosA, center.y + startR * sinA),
            end = Offset(center.x + outerRadius * cosA, center.y + outerRadius * sinA),
            strokeWidth = if (isCardinal) 2.2.dp.toPx() else 1.2.dp.toPx(),
          )
        }
        // North indicator dot
        drawCircle(
          color = Color(0xFF8FF5BE),
          radius = 4.5.dp.toPx(),
          center = Offset(center.x, center.y - outerRadius + 3.dp.toPx()),
        )
      }

      rotate(degrees = qiblaNeedleRotationDeg, pivot = center) {
        val needlePath =
          Path().apply {
            moveTo(center.x, center.y - outerRadius + 12.dp.toPx())
            lineTo(center.x - 13.dp.toPx(), center.y + 10.dp.toPx())
            lineTo(center.x, center.y - 2.dp.toPx())
            lineTo(center.x + 13.dp.toPx(), center.y + 10.dp.toPx())
            close()
          }
        drawPath(
          path = needlePath,
          brush =
            Brush.verticalGradient(
              colors =
                if (isAligned) listOf(Color(0xFF8FF5BE), GoldBright)
                else listOf(GoldBright, Color(0xFF916B0B))
            ),
        )
        drawCircle(
          color = surfaceColor,
          radius = 5.dp.toPx(),
          center = center,
        )
      }
    }
  }
}
