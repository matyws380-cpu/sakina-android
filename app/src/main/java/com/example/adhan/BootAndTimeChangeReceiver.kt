package com.example.adhan

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.os.UserManagerCompat
import com.example.data.SakinaPreferencesRepository
import com.example.dhikr.FloatingDhikrScheduler
import com.example.widget.SakinaAllPrayersWidgetProvider
import com.example.widget.SakinaPrayerWidgetProvider
import com.example.widget.SakinaQuickTasbihWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Restores prayer alarms, smart Azkar reminders, floating dhikr schedule, and home widgets
 * after device reboot, quick boot, user unlock, app update, manual clock changes, or timezone shifts.
 */
class BootAndTimeChangeReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent) {
    val action = intent.action ?: return
    val supported =
      action == Intent.ACTION_BOOT_COMPLETED ||
        action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
        action == Intent.ACTION_USER_UNLOCKED ||
        action == ACTION_QUICKBOOT_POWERON ||
        action == ACTION_HTC_QUICKBOOT_POWERON ||
        action == Intent.ACTION_MY_PACKAGE_REPLACED ||
        action == Intent.ACTION_TIME_CHANGED ||
        action == Intent.ACTION_TIMEZONE_CHANGED
    if (!supported) return

    val appContext = context.applicationContext
    // DataStore lives in credential-encrypted storage; wait cleanly for USER_UNLOCKED / BOOT_COMPLETED if still locked.
    if (!UserManagerCompat.isUserUnlocked(appContext)) {
      return
    }

    val pendingResult = goAsync()
    val pm = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val wakeLock =
      runCatching {
        pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "sakina:boot_reschedule_wake")?.apply {
          setReferenceCounted(false)
          acquire(25_000L)
        }
      }.getOrNull()

    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        val state = runCatching { SakinaPreferencesRepository(appContext).stateFlow.first() }.getOrNull()
          ?: return@launch
        PrayerAlarmScheduler.scheduleNextPrayer(
          context = appContext,
          city = state.selectedCity,
          method = state.calculationMethod,
          enabled = state.adhanAlertsEnabled,
          disabledPrayerAlerts = state.disabledPrayerAlerts,
          offsetsMinutes = state.prayerOffsetsMinutes,
          prePrayerReminderEnabled = state.prePrayerReminderEnabled,
          smartAzkarRemindersEnabled = state.smartAzkarRemindersEnabled,
          seasonalRemindersEnabled = state.seasonalRemindersEnabled,
          iqamahAlertEnabled = state.iqamahAlertEnabled,
          iqamahDelayMinutes = state.iqamahDelayMinutes,
        )
        FloatingDhikrScheduler.scheduleNext(
          context = appContext,
          enabled = state.floatingDhikrEnabled,
          intervalMinutes = state.floatingDhikrIntervalMinutes,
        )
        if (state.khushuEndTimeMillis > System.currentTimeMillis()) {
          com.example.khushu.KhushuFocusManager.startFocusService(appContext)
        }
        SakinaPrayerWidgetProvider.requestUpdateAll(appContext)
        SakinaAllPrayersWidgetProvider.requestUpdateAll(appContext)
        SakinaQuickTasbihWidgetProvider.requestUpdateAll(appContext)
        com.example.widget.SakinaDailyCardWidgetProvider.requestUpdateAll(appContext)
      } finally {
        runCatching {
          if (wakeLock?.isHeld == true) wakeLock.release()
        }
        pendingResult.finish()
      }
    }
  }

  private companion object {
    const val ACTION_QUICKBOOT_POWERON = "android.intent.action.QUICKBOOT_POWERON"
    const val ACTION_HTC_QUICKBOOT_POWERON = "com.htc.intent.action.QUICKBOOT_POWERON"
  }
}
