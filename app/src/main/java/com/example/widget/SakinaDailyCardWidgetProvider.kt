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
import com.example.data.FloatingDhikrCatalog
import com.example.data.FloatingDhikrMode
import com.example.data.SakinaPreferencesRepository
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SakinaDailyCardWidgetProvider : AppWidgetProvider() {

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
        val hijri = toArabicDigits(PrayerTimeCalculator.formatHijriDateArabic(now))
        val ayah = AzkarRepository.getDailyAyah()
        val (dhikrEntry, _) =
          FloatingDhikrCatalog.pickAtIndex(
            modeId = state.floatingDhikrMode,
            index = ((now / 3_600_000L) % 64L).toInt(),
          )

        val launchPi =
          PendingIntent.getActivity(
            context,
            404,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
          )

        for (widgetId in appWidgetIds) {
          val views =
            RemoteViews(context.packageName, R.layout.widget_sakina_daily_card).apply {
              setTextViewText(R.id.daily_widget_header, "سَكِينة • آية وذكر اليوم")
              setTextViewText(R.id.daily_widget_hijri, hijri)
              setTextViewText(R.id.daily_widget_ayah, "﴿ ${ayah.text} ﴾")
              setTextViewText(R.id.daily_widget_ayah_ref, ayah.surahRef)
              setTextViewText(
                R.id.daily_widget_dhikr,
                "${dhikrEntry.text} (${dhikrEntry.virtue})",
              )
              setOnClickPendingIntent(R.id.daily_widget_root, launchPi)
            }
          appWidgetManager.updateAppWidget(widgetId, views)
        }
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    private fun toArabicDigits(raw: String): String {
      val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
      return raw.map { ch -> if (ch in '0'..'9') digits[ch - '0'] else ch }.joinToString("")
    }

    fun requestUpdateAll(context: Context) {
      val manager = AppWidgetManager.getInstance(context)
      val component = ComponentName(context, SakinaDailyCardWidgetProvider::class.java)
      val ids = manager.getAppWidgetIds(component)
      if (ids.isNotEmpty()) {
        val intent =
          Intent(context, SakinaDailyCardWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
          }
        context.sendBroadcast(intent)
      }
    }
  }
}
