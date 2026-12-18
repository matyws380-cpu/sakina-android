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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SakinaQuickTasbihWidgetProvider : AppWidgetProvider() {

  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action == ACTION_WIDGET_INCREMENT_TASBIH) {
      val pendingResult = goAsync()
      val appCtx = context.applicationContext
      CoroutineScope(Dispatchers.IO).launch {
        try {
          val repo = SakinaPreferencesRepository(appCtx)
          repo.incrementTasbih()
          val updated = repo.stateFlow.first()
          val manager = AppWidgetManager.getInstance(appCtx)
          val ids =
            manager.getAppWidgetIds(ComponentName(appCtx, SakinaQuickTasbihWidgetProvider::class.java))
          updateWidgets(appCtx, manager, ids, updated.tasbihSelectedDhikr, updated.tasbihCurrentCount, updated.tasbihTarget, updated.tasbihTotalLifetime)
        } finally {
          pendingResult.finish()
        }
      }
      return
    }
    super.onReceive(context, intent)
  }

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val pendingResult = goAsync()
    val appCtx = context.applicationContext
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = SakinaPreferencesRepository(appCtx)
        val state = repo.stateFlow.first()
        updateWidgets(
          appCtx,
          appWidgetManager,
          appWidgetIds,
          state.tasbihSelectedDhikr,
          state.tasbihCurrentCount,
          state.tasbihTarget,
          state.tasbihTotalLifetime,
        )
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    const val ACTION_WIDGET_INCREMENT_TASBIH = "com.example.widget.ACTION_WIDGET_INCREMENT_TASBIH"

    private fun toArabicWidgetDigits(raw: String): String {
      val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
      return raw.map { ch -> if (ch in '0'..'9') digits[ch - '0'] else ch }.joinToString("")
    }

    private fun updateWidgets(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetIds: IntArray,
      selectedDhikr: String,
      count: Int,
      target: Int,
      lifetime: Long,
    ) {
      val launchPi =
        PendingIntent.getActivity(
          context,
          7201,
          Intent(context, MainActivity::class.java),
          PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
      val incrementPi =
        PendingIntent.getBroadcast(
          context,
          7202,
          Intent(context, SakinaQuickTasbihWidgetProvider::class.java).apply {
            action = ACTION_WIDGET_INCREMENT_TASBIH
          },
          PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

      val countText =
        if (target > 0) "${toArabicWidgetDigits(count.toString())} / ${toArabicWidgetDigits(target.toString())}"
        else toArabicWidgetDigits(count.toString())
      val lifetimeText = "الإجمالي: ${toArabicWidgetDigits(lifetime.toString())}"

      for (widgetId in appWidgetIds) {
        val views =
          RemoteViews(context.packageName, R.layout.widget_sakina_tasbih).apply {
            setTextViewText(R.id.widget_tasbih_label, selectedDhikr)
            setTextViewText(R.id.widget_tasbih_count, countText)
            setTextViewText(R.id.widget_tasbih_lifetime, lifetimeText)
            setOnClickPendingIntent(R.id.widget_tasbih_root, launchPi)
            setOnClickPendingIntent(R.id.widget_tasbih_increment_btn, incrementPi)
          }
        appWidgetManager.updateAppWidget(widgetId, views)
      }
    }

    fun requestUpdateAll(context: Context) {
      val manager = AppWidgetManager.getInstance(context)
      val component = ComponentName(context, SakinaQuickTasbihWidgetProvider::class.java)
      val ids = manager.getAppWidgetIds(component)
      if (ids.isNotEmpty()) {
        val intent =
          Intent(context, SakinaQuickTasbihWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
          }
        context.sendBroadcast(intent)
      }
    }
  }
}
