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
import com.example.data.SakinaPreferencesRepository
import com.example.domain.PrayerTimeCalculator
import com.example.model.PrayerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SakinaAllPrayersWidgetProvider : AppWidgetProvider() {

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
        val launchPi =
          PendingIntent.getActivity(
            context,
            7101,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
          )

        val fajr =
          schedule.entries.firstOrNull { it.type == PrayerType.FAJR }?.formattedTime ?: "--:--"
        val dhuhr =
          schedule.entries.firstOrNull { it.type == PrayerType.DHUHR }?.formattedTime ?: "--:--"
        val asr =
          schedule.entries.firstOrNull { it.type == PrayerType.ASR }?.formattedTime ?: "--:--"
        val maghrib =
          schedule.entries.firstOrNull { it.type == PrayerType.MAGHRIB }?.formattedTime ?: "--:--"
        val isha =
          schedule.entries.firstOrNull { it.type == PrayerType.ISHA }?.formattedTime ?: "--:--"

        val nextName =
          when (schedule.nextPrayer.type) {
            PrayerType.FAJR -> "الفجر"
            PrayerType.SUNRISE -> "الشروق"
            PrayerType.DHUHR -> "الظهر"
            PrayerType.ASR -> "العصر"
            PrayerType.MAGHRIB -> "المغرب"
            PrayerType.ISHA -> "العشاء"
          }
        val remaining =
          PrayerTimeCalculator.formatCountdown(schedule.remainingMillis).let(::toArabicWidgetDigits)

        for (widgetId in appWidgetIds) {
          val views =
            RemoteViews(context.packageName, R.layout.widget_sakina_all_prayers).apply {
              setTextViewText(R.id.widget_all_city, "سَكِينة • ${state.selectedCity.arabicName}")
              setTextViewText(R.id.widget_all_countdown, "القادمة: $nextName ($remaining)")
              setTextViewText(R.id.time_fajr, toArabicWidgetDigits(fajr))
              setTextViewText(R.id.time_dhuhr, toArabicWidgetDigits(dhuhr))
              setTextViewText(R.id.time_asr, toArabicWidgetDigits(asr))
              setTextViewText(R.id.time_maghrib, toArabicWidgetDigits(maghrib))
              setTextViewText(R.id.time_isha, toArabicWidgetDigits(isha))

              setInt(
                R.id.slot_fajr,
                "setBackgroundResource",
                if (schedule.nextPrayer.type == PrayerType.FAJR) R.drawable.widget_slot_next
                else R.drawable.widget_slot_normal,
              )
              setInt(
                R.id.slot_dhuhr,
                "setBackgroundResource",
                if (schedule.nextPrayer.type == PrayerType.DHUHR) R.drawable.widget_slot_next
                else R.drawable.widget_slot_normal,
              )
              setInt(
                R.id.slot_asr,
                "setBackgroundResource",
                if (schedule.nextPrayer.type == PrayerType.ASR) R.drawable.widget_slot_next
                else R.drawable.widget_slot_normal,
              )
              setInt(
                R.id.slot_maghrib,
                "setBackgroundResource",
                if (schedule.nextPrayer.type == PrayerType.MAGHRIB) R.drawable.widget_slot_next
                else R.drawable.widget_slot_normal,
              )
              setInt(
                R.id.slot_isha,
                "setBackgroundResource",
                if (schedule.nextPrayer.type == PrayerType.ISHA) R.drawable.widget_slot_next
                else R.drawable.widget_slot_normal,
              )
              setOnClickPendingIntent(R.id.widget_all_root, launchPi)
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
      val component = ComponentName(context, SakinaAllPrayersWidgetProvider::class.java)
      val ids = manager.getAppWidgetIds(component)
      if (ids.isNotEmpty()) {
        val intent =
          Intent(context, SakinaAllPrayersWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
          }
        context.sendBroadcast(intent)
      }
    }
  }
}
