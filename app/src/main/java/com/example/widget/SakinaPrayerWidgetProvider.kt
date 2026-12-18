package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AzkarRepository
import com.example.data.SakinaPreferencesRepository
import com.example.domain.PrayerTimeCalculator
import com.example.model.PrayerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SakinaPrayerWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = SakinaPreferencesRepository(context.applicationContext)
        val state = repo.stateFlow.first()
        val now = System.currentTimeMillis()
        val schedule =
          PrayerTimeCalculator.calculateSchedule(
            city = state.selectedCity,
            method = state.calculationMethod,
            nowMillis = now,
            offsetsMinutes = state.prayerOffsetsMinutes,
          )
        val hijri = PrayerTimeCalculator.formatHijriDateArabic(now)
        val ayah = AzkarRepository.getDailyAyah()
        val remainingText =
          PrayerTimeCalculator.formatCountdown(schedule.remainingMillis).let(::toArabicWidgetDigits)

        val prayerName =
          when (schedule.nextPrayer.type) {
            PrayerType.FAJR -> "الفجر"
            PrayerType.SUNRISE -> "الشروق"
            PrayerType.DHUHR -> "الظهر"
            PrayerType.ASR -> "العصر"
            PrayerType.MAGHRIB -> "المغرب"
            PrayerType.ISHA -> "العشاء"
          }

        val launchPi =
          PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
          )

        for (widgetId in appWidgetIds) {
          val views =
            RemoteViews(context.packageName, R.layout.widget_sakina_prayer).apply {
              setTextViewText(
                R.id.widget_app_city,
                "سَكِينة • ${state.selectedCity.arabicName}",
              )
              setTextViewText(R.id.widget_hijri_date, toArabicWidgetDigits(hijri))
              setTextViewText(R.id.widget_next_prayer_label, "الصلاة القادمة: $prayerName")
              setTextViewText(R.id.widget_countdown, "متبقي $remainingText")
              setTextViewText(
                R.id.widget_next_prayer_time,
                toArabicWidgetDigits(schedule.nextPrayer.formattedTime),
              )
              setTextViewText(R.id.widget_daily_ayah, "﴿ ${ayah.text} ﴾")
              setOnClickPendingIntent(R.id.widget_root, launchPi)
            }
          appWidgetManager.updateAppWidget(widgetId, views)
        }
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    private fun toArabicWidgetDigits(raw: String): String {
      val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
      return raw.map { ch -> if (ch in '0'..'9') digits[ch - '0'] else ch }.joinToString("")
    }

    fun requestUpdateAll(context: Context) {
      val manager = AppWidgetManager.getInstance(context)
      val component = ComponentName(context, SakinaPrayerWidgetProvider::class.java)
      val ids = manager.getAppWidgetIds(component)
      if (ids.isNotEmpty()) {
        val intent =
          Intent(context, SakinaPrayerWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
          }
        context.sendBroadcast(intent)
      }
    }
  }
}
