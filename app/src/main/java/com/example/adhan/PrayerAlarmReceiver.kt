package com.example.adhan

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.icu.util.IslamicCalendar
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.SakinaSpeechTemplates
import com.example.data.SakinaPreferencesRepository
import com.example.khushu.KhushuFocusManager
import com.example.khushu.KhushuFocusService
import com.example.widget.SakinaAllPrayersWidgetProvider
import com.example.widget.SakinaPrayerWidgetProvider
import com.example.widget.SakinaQuickTasbihWidgetProvider
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent) {
    val prayerName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
    val isPrePrayer = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_PRAYER, false)
    val kind =
      intent.getStringExtra(PrayerAlarmScheduler.EXTRA_REMINDER_KIND)
        ?: if (isPrePrayer) PrayerAlarmScheduler.KIND_PRE_PRAYER else PrayerAlarmScheduler.KIND_ADHAN
    val pendingResult = goAsync()
    val appContext = context.applicationContext
    val pm = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val wakeLock =
      runCatching {
        pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "sakina:prayer_receiver_wake")?.apply {
          setReferenceCounted(false)
          acquire(30_000L)
        }
      }.getOrNull()

    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = SakinaPreferencesRepository(appContext)
        val state = repo.stateFlow.first()

        when (kind) {
          PrayerAlarmScheduler.KIND_PRE_PRAYER -> {
            if (state.adhanAlertsEnabled && state.prePrayerReminderEnabled) {
              showPrePrayerNotification(context, prayerName, state.adhanVibrateEnabled)
              if (state.dhikrSoundEnabled) {
                AdhanPlaybackService.speakReminder(
                  context = context.applicationContext,
                  title = "اقترب أذان $prayerName",
                  spokenText = SakinaSpeechTemplates.prePrayerReminderText(prayerName),
                )
              }
            }
            return@launch
          }

          PrayerAlarmScheduler.KIND_MORNING_AZKAR -> {
            if (state.smartAzkarRemindersEnabled) {
              showAzkarReminderNotification(
                context = context,
                title = "حان وقت أذكار الصباح",
                body = "حصّن يومك بذكر الله • افتح قسم أذكار الصباح الآن",
                azkarCategoryId = "morning",
                notifId = MORNING_AZKAR_NOTIF_ID,
              )
            }
            rescheduleAll(context.applicationContext, state)
            return@launch
          }

          PrayerAlarmScheduler.KIND_EVENING_AZKAR -> {
            if (state.smartAzkarRemindersEnabled) {
              showAzkarReminderNotification(
                context = context,
                title = "حان وقت أذكار المساء",
                body = "ختام نهارٍ مبارك بذكر الله وطمأنينة القلب",
                azkarCategoryId = "evening",
                notifId = EVENING_AZKAR_NOTIF_ID,
              )
            }
            rescheduleAll(context.applicationContext, state)
            return@launch
          }

          PrayerAlarmScheduler.KIND_SEASONAL -> {
            if (state.seasonalRemindersEnabled) {
              buildSeasonalSunnahReminder()?.let { (title, body) ->
                showSeasonalNotification(context, title, body)
              }
            }
            rescheduleAll(context.applicationContext, state)
            return@launch
          }

          PrayerAlarmScheduler.KIND_IQAMAH -> {
            if (state.adhanAlertsEnabled && state.iqamahAlertEnabled) {
              AdhanPlaybackService.startIqamah(
                context = context.applicationContext,
                prayerName = prayerName,
                bypassSilent = state.adhanBypassSilentEnabled,
                vibrate = state.adhanVibrateEnabled,
              )
            }
            rescheduleAll(context.applicationContext, state)
            return@launch
          }
        }

        if (state.adhanAlertsEnabled) {
          val resolvedMuezzinId =
            if (prayerName == com.example.model.PrayerType.FAJR.arabicName) {
              state.fajrMuezzinId
            } else {
              state.selectedMuezzinId
            }
          if (state.adhanFullSoundEnabled) {
            AdhanPlaybackService.startAdhan(
              context = context.applicationContext,
              prayerName = prayerName,
              muezzinId = resolvedMuezzinId,
              isPreview = false,
              bypassSilent = state.adhanBypassSilentEnabled,
              vibrate = state.adhanVibrateEnabled,
            )
          } else {
            showPrayerNotification(
              context = context,
              prayerName = prayerName,
              bypassSilent = state.adhanBypassSilentEnabled,
              vibrate = state.adhanVibrateEnabled,
            )
          }
          rescheduleAll(context.applicationContext, state)
        }

        val isObligatoryPrayer =
          prayerName != com.example.model.PrayerType.SUNRISE.arabicName
        if (isObligatoryPrayer) {
          val duration = state.khushuDurationMinutes.coerceAtLeast(25)
          val proposedEnd = System.currentTimeMillis() + duration * 60_000L
          val targetEnd = maxOf(state.khushuEndTimeMillis, proposedEnd)
          repo.setAutoKhushuOnPrayer(true)
          repo.setKhushuBlockAllMode(true)
          repo.setKhushuSession(targetEnd, duration)
          KhushuFocusManager.startFocusService(appContext)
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

  private fun rescheduleAll(context: Context, state: com.example.data.SakinaPersistedState) {
    PrayerAlarmScheduler.scheduleNextPrayer(
      context = context,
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
  }

  private fun buildSeasonalSunnahReminder(): Pair<String, String>? {
    val tomorrowGreg = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
    val tomorrowDow = tomorrowGreg.get(Calendar.DAY_OF_WEEK)
    val tomorrowHijri =
      IslamicCalendar().apply {
        calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
        timeInMillis = tomorrowGreg.timeInMillis
      }
    val hMonth = tomorrowHijri.get(android.icu.util.Calendar.MONTH)
    val hDay = tomorrowHijri.get(android.icu.util.Calendar.DAY_OF_MONTH)

    return when {
      hMonth == 11 && hDay == 9 ->
        "غداً يوم عرفة المبارك" to "صيامه يكفّر سنتين • لا تنسَ النية والإكثار من الدعاء"
      hMonth == 0 && hDay == 10 ->
        "غداً يوم عاشوراء" to "صيامه يكفّر السنة الماضية بإذن الله"
      hMonth == 8 && hDay in 20..29 ->
        "ليالي العشر الأواخر من رمضان" to "أحيِ ليلتك بالدعاء والقيام والتمس ليلة القدر"
      tomorrowDow == Calendar.FRIDAY ->
        "ليلة الجمعة وغداً يوم الجمعة" to "تذكّر قراءة سورة الكهف والإكثار من الصلاة على النبي ﷺ"
      hDay in 13..15 ->
        "غداً من الأيام البيض ($hDay هـ)" to "يُستحب صيام الأيام البيض من كل شهر هجري"
      tomorrowDow == Calendar.MONDAY || tomorrowDow == Calendar.THURSDAY -> {
        val dayName = if (tomorrowDow == Calendar.MONDAY) "الاثنين" else "الخميس"
        "سنة صيام غداً ($dayName)" to "تُعرض الأعمال يومي الاثنين والخميس؛ نوِّت الصيام إن استطعت"
      }
      else -> null
    }
  }

  private fun hasNotifPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
      PackageManager.PERMISSION_GRANTED

  private fun showAzkarReminderNotification(
    context: Context,
    title: String,
    body: String,
    azkarCategoryId: String,
    notifId: Int,
  ) {
    if (!hasNotifPermission(context)) return
    val nm = context.getSystemService(NotificationManager::class.java) ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
      val ch =
        NotificationChannel(
          AZKAR_CHANNEL_ID,
          "تنبيهات الأذكار والسنن",
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "تذكير ذكي بصوت بأذكار الصباح والمساء والسنن الموسمية"
          enableVibration(true)
          setSound(
            soundUri,
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_NOTIFICATION)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build(),
          )
        }
      nm.createNotificationChannel(ch)
    }

    val openIntent =
      PendingIntent.getActivity(
        context,
        notifId,
        Intent(context, MainActivity::class.java).apply {
          putExtra(KhushuFocusService.EXTRA_OPEN_AZKAR_CATEGORY, azkarCategoryId)
        },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    val notification =
      NotificationCompat.Builder(context, AZKAR_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(body)
        .setAutoCancel(true)
        .setContentIntent(openIntent)
        .build()

    nm.notify(notifId, notification)
  }

  private fun showSeasonalNotification(context: Context, title: String, body: String) {
    if (!hasNotifPermission(context)) return
    val nm = context.getSystemService(NotificationManager::class.java) ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
      val ch =
        NotificationChannel(
          AZKAR_CHANNEL_ID,
          "تنبيهات الأذكار والسنن",
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "تذكير ذكي بصوت بأذكار الصباح والمساء والسنن الموسمية"
          enableVibration(true)
          setSound(
            soundUri,
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_NOTIFICATION)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build(),
          )
        }
      nm.createNotificationChannel(ch)
    }

    val openIntent =
      PendingIntent.getActivity(
        context,
        SEASONAL_NOTIF_ID,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    val notification =
      NotificationCompat.Builder(context, AZKAR_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setAutoCancel(true)
        .setContentIntent(openIntent)
        .build()

    nm.notify(SEASONAL_NOTIF_ID, notification)
  }

  private fun showPrePrayerNotification(
    context: Context,
    prayerName: String,
    vibrate: Boolean,
  ) {
    if (!hasNotifPermission(context)) return
    val nm = context.getSystemService(NotificationManager::class.java) ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
      val ch =
        NotificationChannel(
          PRE_CHANNEL_ID,
          "التنبيه الصوتي قبل الأذان",
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "تذكير بصوت للاستعداد والوضوء قبل دخول وقت الصلاة بـ ١٠ دقائق"
          enableVibration(vibrate)
          setSound(
            soundUri,
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_NOTIFICATION)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build(),
          )
        }
      nm.createNotificationChannel(ch)
    }

    val openIntent =
      PendingIntent.getActivity(
        context,
        2,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    val notification =
      NotificationCompat.Builder(context, PRE_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("اقترب أذان $prayerName (بعد ١٠ دقائق)")
        .setContentText("توضأ واستعد للوقوف بين يدي الله بسكينة")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setAutoCancel(true)
        .setContentIntent(openIntent)
        .build()

    nm.notify(PRE_NOTIF_ID, notification)
  }

  private fun showPrayerNotification(
    context: Context,
    prayerName: String,
    bypassSilent: Boolean,
    vibrate: Boolean,
  ) {
    if (!hasNotifPermission(context)) return

    val nm = context.getSystemService(NotificationManager::class.java) ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
      val channel =
        NotificationChannel(
          CHANNEL_ID,
          "تنبيهات مواقيت الصلاة",
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "إشعارات دخول وقت الصلاة"
          enableVibration(vibrate)
          if (bypassSilent) setBypassDnd(true)
          setSound(
            soundUri,
            AudioAttributes.Builder()
              .setUsage(if (bypassSilent) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build(),
          )
        }
      nm.createNotificationChannel(channel)
    }

    val openIntent =
      PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    val fullScreenIntent =
      PendingIntent.getActivity(
        context,
        5209,
        AdhanAlertActivity.createIntent(
          context = context,
          prayerName = prayerName,
          muezzinName = "تنبيه سكينة",
          isIqamah = false,
        ),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("حان الآن موعد صلاة $prayerName")
        .setContentText("حيّ على الصلاة • افتح سكينة للأذكار أو وضع الخشوع")
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setAutoCancel(true)
        .setFullScreenIntent(fullScreenIntent, true)
        .setContentIntent(openIntent)
        .build()

    nm.notify(NOTIF_ID, notification)
  }

  companion object {
    private const val CHANNEL_ID = "sakina_adhan_channel_v2"
    private const val PRE_CHANNEL_ID = "sakina_pre_prayer_channel_v2"
    private const val AZKAR_CHANNEL_ID = "sakina_azkar_seasonal_channel_v2"
    private const val NOTIF_ID = 5201
    private const val PRE_NOTIF_ID = 5202
    private const val MORNING_AZKAR_NOTIF_ID = 5203
    private const val EVENING_AZKAR_NOTIF_ID = 5204
    private const val SEASONAL_NOTIF_ID = 5205
  }
}
