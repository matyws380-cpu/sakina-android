package com.example.dhikr

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object FloatingDhikrScheduler {

  private const val REQUEST_CODE_FLOATING_DHIKR = 6201

  fun scheduleNext(
    context: Context,
    enabled: Boolean,
    intervalMinutes: Int,
  ) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val baseIntent =
      Intent(context, FloatingDhikrReceiver::class.java).apply {
        action = FloatingDhikrReceiver.ACTION_TRIGGER_FLOATING_DHIKR
      }

    if (!enabled) {
      val existing =
        PendingIntent.getBroadcast(
          context,
          REQUEST_CODE_FLOATING_DHIKR,
          baseIntent,
          PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE,
        )
      if (existing != null) {
        alarmManager.cancel(existing)
      }
      return
    }

    val safeMinutes = intervalMinutes.coerceIn(15, 240)
    val triggerAt = System.currentTimeMillis() + safeMinutes * 60_000L
    val pi =
      PendingIntent.getBroadcast(
        context,
        REQUEST_CODE_FLOATING_DHIKR,
        baseIntent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
  }

  fun triggerNow(context: Context) {
    val intent =
      Intent(context, FloatingDhikrReceiver::class.java).apply {
        action = FloatingDhikrReceiver.ACTION_TRIGGER_FLOATING_DHIKR
        putExtra(FloatingDhikrReceiver.EXTRA_IS_MANUAL_PREVIEW, true)
      }
    context.sendBroadcast(intent)
  }
}
