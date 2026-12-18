package com.example.adhan

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.domain.PrayerTimeCalculator
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.PrayerTimeEntry
import com.example.model.PrayerType
import java.util.Calendar
import java.util.TimeZone

data class AdhanSystemStatus(
  val notificationsEnabled: Boolean,
  val exactAlarmsPermitted: Boolean,
  val ignoringBatteryOptimizations: Boolean,
)

data class IqamahTarget(
  val prayerName: String,
  val prayerType: PrayerType,
  val triggerAtMillis: Long,
)

data class ScheduledPrayerSlot(
  val prayerType: PrayerType,
  val triggerAtMillis: Long,
  val slotIndex: Int,
)

object PrayerAlarmScheduler {

  private const val LEGACY_REQUEST_CODE = 5101
  private const val LEGACY_PRE_PRAYER_REQUEST_CODE = 5102
  private const val ADHAN_SLOT_BASE_CODE = 5110
  private const val PRE_PRAYER_SLOT_BASE_CODE = 5120
  private const val MAX_PRAYER_SLOTS = 5
  private const val MORNING_AZKAR_REQUEST_CODE = 5103
  private const val EVENING_AZKAR_REQUEST_CODE = 5104
  private const val SEASONAL_REQUEST_CODE = 5105
  private const val IQAMAH_REQUEST_CODE = 5106

  const val EXTRA_PRAYER_NAME = "extra_prayer_name"
  const val EXTRA_IS_PRE_PRAYER = "extra_is_pre_prayer"
  const val EXTRA_REMINDER_KIND = "extra_reminder_kind"

  const val KIND_ADHAN = "adhan"
  const val KIND_PRE_PRAYER = "pre_prayer"
  const val KIND_IQAMAH = "iqamah"
  const val KIND_MORNING_AZKAR = "morning_azkar"
  const val KIND_EVENING_AZKAR = "evening_azkar"
  const val KIND_SEASONAL = "seasonal"

  /**
   * Pure JVM helper returning the next [maxCount] chronological enabled Fard prayer times
   * across today and tomorrow so alarms stay scheduled across multi-day Doze windows.
   */
  fun computeUpcomingPrayerSlots(
    todayEntries: List<PrayerTimeEntry>,
    tomorrowEntries: List<PrayerTimeEntry>,
    disabledPrayerAlerts: Set<String>,
    nowMillis: Long,
    maxCount: Int = MAX_PRAYER_SLOTS,
  ): List<ScheduledPrayerSlot> {
    return (todayEntries + tomorrowEntries)
      .asSequence()
      .filter {
        it.type != PrayerType.SUNRISE &&
          !disabledPrayerAlerts.contains(it.type.name) &&
          it.timeMillis > nowMillis + 2_000L
      }
      .sortedBy { it.timeMillis }
      .take(maxCount.coerceAtLeast(1))
      .mapIndexed { index, entry ->
        ScheduledPrayerSlot(
          prayerType = entry.type,
          triggerAtMillis = entry.timeMillis,
          slotIndex = index,
        )
      }
      .toList()
  }

  /**
   * Pure JVM helper selecting the nearest future Iqamah timestamp:
   * if an enabled Fard prayer has already entered and its Iqamah window hasn't elapsed yet,
   * returns that prayer's Iqamah; otherwise returns the next upcoming prayer's Iqamah.
   */
  fun computeNextIqamahTarget(
    todayEntries: List<PrayerTimeEntry>,
    tomorrowEntries: List<PrayerTimeEntry>,
    disabledPrayerAlerts: Set<String>,
    nowMillis: Long,
    iqamahDelayMinutes: Int,
  ): IqamahTarget? {
    val safeDelayMs = iqamahDelayMinutes.coerceIn(5, 30) * 60_000L
    val candidates =
      (todayEntries + tomorrowEntries)
        .filter { it.type != PrayerType.SUNRISE && !disabledPrayerAlerts.contains(it.type.name) }
        .map { entry ->
          IqamahTarget(
            prayerName = entry.type.arabicName,
            prayerType = entry.type,
            triggerAtMillis = entry.timeMillis + safeDelayMs,
          )
        }
        .filter { it.triggerAtMillis > nowMillis + 2_000L }
    return candidates.minByOrNull { it.triggerAtMillis }
  }

  fun scheduleNextPrayer(
    context: Context,
    city: CityLocation,
    method: CalculationMethod,
    enabled: Boolean,
    disabledPrayerAlerts: Set<String> = emptySet(),
    offsetsMinutes: Map<String, Int> = emptyMap(),
    prePrayerReminderEnabled: Boolean = false,
    smartAzkarRemindersEnabled: Boolean = true,
    seasonalRemindersEnabled: Boolean = true,
    iqamahAlertEnabled: Boolean = true,
    iqamahDelayMinutes: Int = 15,
  ) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val baseIntent = Intent(context, PrayerAlarmReceiver::class.java)

    // Always clean up legacy single-shot request codes
    cancelAlarm(context, alarmManager, LEGACY_REQUEST_CODE, baseIntent)
    cancelAlarm(context, alarmManager, LEGACY_PRE_PRAYER_REQUEST_CODE, baseIntent)

    if (!enabled) {
      for (i in 0 until MAX_PRAYER_SLOTS) {
        cancelAlarm(context, alarmManager, ADHAN_SLOT_BASE_CODE + i, baseIntent)
        cancelAlarm(context, alarmManager, PRE_PRAYER_SLOT_BASE_CODE + i, baseIntent)
      }
      cancelAlarm(context, alarmManager, IQAMAH_REQUEST_CODE, baseIntent)
    } else {
      val now = System.currentTimeMillis()
      val schedule = PrayerTimeCalculator.calculateSchedule(city, method, now, offsetsMinutes)
      val tomorrowSchedule =
        PrayerTimeCalculator.calculateSchedule(city, method, now + 86_400_000L, offsetsMinutes)

      val upcomingSlots =
        computeUpcomingPrayerSlots(
          todayEntries = schedule.entries,
          tomorrowEntries = tomorrowSchedule.entries,
          disabledPrayerAlerts = disabledPrayerAlerts,
          nowMillis = now,
          maxCount = MAX_PRAYER_SLOTS,
        )

      for (slotIndex in 0 until MAX_PRAYER_SLOTS) {
        val slot = upcomingSlots.getOrNull(slotIndex)
        val adhanReqCode = ADHAN_SLOT_BASE_CODE + slotIndex
        val preReqCode = PRE_PRAYER_SLOT_BASE_CODE + slotIndex
        if (slot != null) {
          val intent =
            Intent(context, PrayerAlarmReceiver::class.java).apply {
              putExtra(EXTRA_PRAYER_NAME, slot.prayerType.arabicName)
              putExtra(EXTRA_IS_PRE_PRAYER, false)
              putExtra(EXTRA_REMINDER_KIND, KIND_ADHAN)
            }
          val pi =
            PendingIntent.getBroadcast(
              context,
              adhanReqCode,
              intent,
              PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
          scheduleAlarmSafe(context, alarmManager, slot.triggerAtMillis, pi, useAlarmClock = true)

          val preMillis = slot.triggerAtMillis - 10L * 60_000L
          if (prePrayerReminderEnabled && preMillis > now + 2_000L) {
            val preIntent =
              Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_NAME, slot.prayerType.arabicName)
                putExtra(EXTRA_IS_PRE_PRAYER, true)
                putExtra(EXTRA_REMINDER_KIND, KIND_PRE_PRAYER)
              }
            val prePi =
              PendingIntent.getBroadcast(
                context,
                preReqCode,
                preIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
              )
            scheduleAlarmSafe(context, alarmManager, preMillis, prePi, useAlarmClock = false)
          } else {
            cancelAlarm(context, alarmManager, preReqCode, baseIntent)
          }
        } else {
          cancelAlarm(context, alarmManager, adhanReqCode, baseIntent)
          cancelAlarm(context, alarmManager, preReqCode, baseIntent)
        }
      }

      val iqamahTarget =
        if (iqamahAlertEnabled) {
          computeNextIqamahTarget(
            todayEntries = schedule.entries,
            tomorrowEntries = tomorrowSchedule.entries,
            disabledPrayerAlerts = disabledPrayerAlerts,
            nowMillis = now,
            iqamahDelayMinutes = iqamahDelayMinutes,
          )
        } else null

      if (iqamahTarget != null) {
        val iqamahIntent =
          Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, iqamahTarget.prayerName)
            putExtra(EXTRA_IS_PRE_PRAYER, false)
            putExtra(EXTRA_REMINDER_KIND, KIND_IQAMAH)
          }
        val iqamahPi =
          PendingIntent.getBroadcast(
            context,
            IQAMAH_REQUEST_CODE,
            iqamahIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
          )
        scheduleAlarmSafe(context, alarmManager, iqamahTarget.triggerAtMillis, iqamahPi, useAlarmClock = true)
      } else {
        cancelAlarm(context, alarmManager, IQAMAH_REQUEST_CODE, baseIntent)
      }
    }

    scheduleSmartAzkarAlarms(context, alarmManager, city, method, offsetsMinutes, smartAzkarRemindersEnabled)
    scheduleSeasonalCheckAlarm(context, alarmManager, city, seasonalRemindersEnabled)
  }

  private fun scheduleSmartAzkarAlarms(
    context: Context,
    alarmManager: AlarmManager,
    city: CityLocation,
    method: CalculationMethod,
    offsetsMinutes: Map<String, Int>,
    enabled: Boolean,
  ) {
    val baseIntent = Intent(context, PrayerAlarmReceiver::class.java)
    if (!enabled) {
      cancelAlarm(context, alarmManager, MORNING_AZKAR_REQUEST_CODE, baseIntent)
      cancelAlarm(context, alarmManager, EVENING_AZKAR_REQUEST_CODE, baseIntent)
      return
    }

    val now = System.currentTimeMillis()
    val todaySchedule = PrayerTimeCalculator.calculateSchedule(city, method, now, offsetsMinutes)
    val tomorrowSchedule = PrayerTimeCalculator.calculateSchedule(city, method, now + 86_400_000L, offsetsMinutes)

    val todayMorning =
      todaySchedule.entries.firstOrNull { it.type == PrayerType.FAJR }?.timeMillis?.plus(25L * 60_000L)
    val tomorrowMorning =
      tomorrowSchedule.entries.firstOrNull { it.type == PrayerType.FAJR }?.timeMillis?.plus(25L * 60_000L)
    val targetMorning = if (todayMorning != null && todayMorning > now) todayMorning else tomorrowMorning

    if (targetMorning != null) {
      val morningIntent =
        Intent(context, PrayerAlarmReceiver::class.java).apply {
          putExtra(EXTRA_REMINDER_KIND, KIND_MORNING_AZKAR)
        }
      val pi =
        PendingIntent.getBroadcast(
          context,
          MORNING_AZKAR_REQUEST_CODE,
          morningIntent,
          PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
      scheduleAlarmSafe(context, alarmManager, targetMorning, pi, useAlarmClock = false)
    }

    val todayEvening =
      todaySchedule.entries.firstOrNull { it.type == PrayerType.ASR }?.timeMillis?.plus(25L * 60_000L)
    val tomorrowEvening =
      tomorrowSchedule.entries.firstOrNull { it.type == PrayerType.ASR }?.timeMillis?.plus(25L * 60_000L)
    val targetEvening = if (todayEvening != null && todayEvening > now) todayEvening else tomorrowEvening

    if (targetEvening != null) {
      val eveningIntent =
        Intent(context, PrayerAlarmReceiver::class.java).apply {
          putExtra(EXTRA_REMINDER_KIND, KIND_EVENING_AZKAR)
        }
      val pi =
        PendingIntent.getBroadcast(
          context,
          EVENING_AZKAR_REQUEST_CODE,
          eveningIntent,
          PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
      scheduleAlarmSafe(context, alarmManager, targetEvening, pi, useAlarmClock = false)
    }
  }

  private fun scheduleSeasonalCheckAlarm(
    context: Context,
    alarmManager: AlarmManager,
    city: CityLocation,
    enabled: Boolean,
  ) {
    val baseIntent = Intent(context, PrayerAlarmReceiver::class.java)
    if (!enabled) {
      cancelAlarm(context, alarmManager, SEASONAL_REQUEST_CODE, baseIntent)
      return
    }
    val now = System.currentTimeMillis()
    val tz = TimeZone.getTimeZone(city.timeZoneId)
    val cal =
      Calendar.getInstance(tz).apply {
        timeInMillis = now
        set(Calendar.HOUR_OF_DAY, 20)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= now + 60_000L) {
          add(Calendar.DAY_OF_YEAR, 1)
        }
      }
    val intent =
      Intent(context, PrayerAlarmReceiver::class.java).apply {
        putExtra(EXTRA_REMINDER_KIND, KIND_SEASONAL)
      }
    val pi =
      PendingIntent.getBroadcast(
        context,
        SEASONAL_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    scheduleAlarmSafe(context, alarmManager, cal.timeInMillis, pi, useAlarmClock = false)
  }

  private fun scheduleAlarmSafe(
    context: Context,
    alarmManager: AlarmManager,
    triggerAtMillis: Long,
    pendingIntent: PendingIntent,
    useAlarmClock: Boolean,
  ) {
    val canExact =
      Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    if (canExact) {
      try {
        if (useAlarmClock) {
          val showIntent =
            PendingIntent.getActivity(
              context,
              5100,
              Intent(context, MainActivity::class.java),
              PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
          alarmManager.setAlarmClock(
            AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
            pendingIntent,
          )
          return
        }
        alarmManager.setExactAndAllowWhileIdle(
          AlarmManager.RTC_WAKEUP,
          triggerAtMillis,
          pendingIntent,
        )
        return
      } catch (_: SecurityException) {
        // Fallback safely to inexact allow-while-idle if system revokes exact privilege
      }
    }
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
  }

  fun inspectSystemStatus(context: Context): AdhanSystemStatus {
    val notificationsEnabled =
      runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }
        .getOrDefault(true)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
    val exactPermitted =
      if (alarmManager == null) {
        false
      } else {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
      }
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val ignoringBattery =
      if (pm == null) {
        false
      } else {
        runCatching { pm.isIgnoringBatteryOptimizations(context.packageName) }.getOrDefault(false)
      }
    return AdhanSystemStatus(
      notificationsEnabled = notificationsEnabled,
      exactAlarmsPermitted = exactPermitted,
      ignoringBatteryOptimizations = ignoringBattery,
    )
  }

  private fun cancelAlarm(
    context: Context,
    alarmManager: AlarmManager,
    requestCode: Int,
    baseIntent: Intent,
  ) {
    val pi =
      PendingIntent.getBroadcast(
        context,
        requestCode,
        baseIntent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE,
      )
    if (pi != null) {
      alarmManager.cancel(pi)
    }
  }
}
