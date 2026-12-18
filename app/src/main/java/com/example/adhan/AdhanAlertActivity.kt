package com.example.adhan

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.MainActivity
import com.example.data.SakinaPreferencesRepository
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.khushu.KhushuFocusManager
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonInk
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.SakinaTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AdhanAlertActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureLockScreenWindow()
    enableEdgeToEdge()

    val prayerName = intent?.getStringExtra(EXTRA_PRAYER_NAME) ?: "الصلاة"
    val muezzinName = intent?.getStringExtra(EXTRA_MUEZZIN_NAME) ?: "أذان سكينة"
    val isIqamah = intent?.getBooleanExtra(EXTRA_IS_IQAMAH, false) ?: false

    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        SakinaTheme(darkTheme = true) {
          AdhanAlertScreen(
            prayerName = prayerName,
            muezzinName = muezzinName,
            isIqamah = isIqamah,
            onStopAudio = {
              AdhanPlaybackService.stopAdhan(applicationContext)
              finish()
            },
            onStopAndStartKhushu = {
              AdhanPlaybackService.stopAdhan(applicationContext)
              CoroutineScope(Dispatchers.IO).launch {
                val repo = SakinaPreferencesRepository(applicationContext)
                val state = repo.stateFlow.first()
                val duration = state.khushuDurationMinutes.coerceAtLeast(10)
                val endMillis = System.currentTimeMillis() + duration * 60_000L
                repo.setKhushuSession(endMillis, duration)
                KhushuFocusManager.startFocusService(applicationContext)
              }
              finish()
            },
            onOpenSakina = {
              startActivity(
                Intent(this, MainActivity::class.java).apply {
                  addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
              )
              finish()
            },
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
  }

  private fun configureLockScreenWindow() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(true)
      setTurnScreenOn(true)
      val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
      km?.requestDismissKeyguard(this, null)
    } else {
      @Suppress("DEPRECATION")
      window.addFlags(
        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
          WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
          WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
      )
    }
  }

  companion object {
    const val EXTRA_PRAYER_NAME = "extra_alert_prayer_name"
    const val EXTRA_MUEZZIN_NAME = "extra_alert_muezzin_name"
    const val EXTRA_IS_IQAMAH = "extra_alert_is_iqamah"

    fun createIntent(
      context: Context,
      prayerName: String,
      muezzinName: String,
      isIqamah: Boolean,
    ): Intent =
      Intent(context, AdhanAlertActivity::class.java).apply {
        addFlags(
          Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
            Intent.FLAG_ACTIVITY_SINGLE_TOP
        )
        putExtra(EXTRA_PRAYER_NAME, prayerName)
        putExtra(EXTRA_MUEZZIN_NAME, muezzinName)
        putExtra(EXTRA_IS_IQAMAH, isIqamah)
      }
  }
}

@Composable
private fun AdhanAlertScreen(
  prayerName: String,
  muezzinName: String,
  isIqamah: Boolean,
  onStopAudio: () -> Unit,
  onStopAndStartKhushu: () -> Unit,
  onOpenSakina: () -> Unit,
) {
  val pulseTransition = rememberInfiniteTransition(label = "adhan_pulse")
  val scale by
    pulseTransition.animateFloat(
      initialValue = 0.96f,
      targetValue = 1.07f,
      animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
      label = "adhan_scale",
    )

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF040706), RoyalEmeraldDeep, Color(0xFF040706))
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Box(
        modifier =
          Modifier.size(104.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(GoldCore.copy(alpha = 0.16f))
            .border(1.5.dp, SakinaGoldBorderBrush, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.NotificationsActive,
          contentDescription = prayerName,
          tint = GoldBright,
          modifier = Modifier.size(48.dp),
        )
      }

      Surface(
        shape = RoundedCornerShape(999.dp),
        color = GoldBright.copy(alpha = 0.14f),
      ) {
        Text(
          text = if (isIqamah) "نداء الإقامة" else "حان وقت الصلاة",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = GoldBright,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )
      }

      Text(
        text = if (isIqamah) "إقامة صلاة $prayerName" else "أذان $prayerName",
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        color = Color(0xFFFAF5E8),
        textAlign = TextAlign.Center,
      )

      Text(
        text =
          if (isIqamah) "قد قامت الصلاة • أقم صلاتك بخشوع وسكينة"
          else "$muezzinName • حيّ على الصلاة، حيّ على الفلاح",
        style = MaterialTheme.typography.bodyLarge,
        color = Color(0xFFDCEAE2),
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(10.dp))

      Button(
        onClick = onStopAudio,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = GoldBright,
            contentColor = GoldButtonInk,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("adhan_alert_stop_btn"),
      ) {
        Icon(
          imageVector = Icons.Filled.NotificationsOff,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = if (isIqamah) "إيقاف نداء الإقامة" else "إيقاف صوت الأذان",
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(start = 8.dp),
        )
      }

      OutlinedButton(
        onClick = onStopAndStartKhushu,
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("adhan_alert_khushu_btn"),
      ) {
        Icon(
          imageVector = Icons.Filled.SelfImprovement,
          contentDescription = null,
          tint = GoldBright,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "إسكات الأذان وتفعيل وضع الخشوع",
          color = GoldBright,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(start = 8.dp),
        )
      }

      TextButton(
        onClick = onOpenSakina,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("adhan_alert_open_app_btn"),
      ) {
        Text("فتح تطبيق سكينة", color = Color(0xFFDCEAE2))
      }
    }
  }
}
