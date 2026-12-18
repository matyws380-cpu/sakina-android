package com.example.dhikr

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.adhan.AdhanPlaybackService
import com.example.data.FloatingDhikrCatalog
import com.example.data.FloatingDhikrEntry
import com.example.data.SakinaPreferencesRepository
import com.example.widget.SakinaQuickTasbihWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FloatingDhikrReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent) {
    val pendingResult = goAsync()
    val appCtx = context.applicationContext
    val action = intent.action ?: ACTION_TRIGGER_FLOATING_DHIKR
    val isManualPreview = intent.getBooleanExtra(EXTRA_IS_MANUAL_PREVIEW, false)

    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = SakinaPreferencesRepository(appCtx)
        val state = repo.stateFlow.first()

        when (action) {
          ACTION_COMPLETE_DHIKR -> {
            repo.incrementTasbih()
            SakinaQuickTasbihWidgetProvider.requestUpdateAll(appCtx)
            cancelFloatingNotification(appCtx)
          }

          ACTION_NEXT_DHIKR -> {
            val (entry, nextIdx) =
              FloatingDhikrCatalog.pickAtIndex(state.floatingDhikrMode, state.floatingDhikrNextIndex)
            repo.setFloatingDhikrNextIndex(nextIdx)
            showFloatingHeadsUpNotification(appCtx, entry)
            if (state.dhikrSoundEnabled) {
              AdhanPlaybackService.speakReminder(
                context = appCtx,
                title = "اذكر الله • ${entry.mode.arabicLabel}",
                spokenText = entry.text,
              )
            }
          }

          else -> {
            if (!state.floatingDhikrEnabled && !isManualPreview) {
              return@launch
            }
            val (entry, nextIdx) =
              FloatingDhikrCatalog.pickAtIndex(state.floatingDhikrMode, state.floatingDhikrNextIndex)
            repo.setFloatingDhikrNextIndex(nextIdx)

            val canDrawOverlay =
              state.floatingDhikrOverlayEnabled && Settings.canDrawOverlays(appCtx)
            if (canDrawOverlay) {
              FloatingDhikrOverlayService.showEntry(appCtx, entry)
            } else {
              showFloatingHeadsUpNotification(appCtx, entry)
            }
            if (!isManualPreview && state.dhikrSoundEnabled) {
              AdhanPlaybackService.speakReminder(
                context = appCtx,
                title = "اذكر الله • ${entry.mode.arabicLabel}",
                spokenText = entry.text,
              )
            }

            if (state.floatingDhikrEnabled) {
              FloatingDhikrScheduler.scheduleNext(
                context = appCtx,
                enabled = true,
                intervalMinutes = state.floatingDhikrIntervalMinutes,
              )
            }
          }
        }
      } finally {
        pendingResult.finish()
      }
    }
  }

  private fun cancelFloatingNotification(context: Context) {
    val nm = context.getSystemService(NotificationManager::class.java) ?: return
    nm.cancel(NOTIF_ID)
  }

  private fun showFloatingHeadsUpNotification(context: Context, entry: FloatingDhikrEntry) {
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
    ) {
      return
    }
    val nm = context.getSystemService(NotificationManager::class.java) ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
      val channel =
        NotificationChannel(
          CHANNEL_ID,
          "الذِّكْر العائم والتذكير بالصلاة على النبي ﷺ",
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "إشعارات عائمة بصوت لطيف تذكّر بالصلاة على النبي ﷺ والتسبيح والاستغفار"
          enableVibration(true)
          setSound(
            soundUri,
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_NOTIFICATION)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build(),
          )
        }
      nm.createNotificationChannel(channel)
    }

    val openAppPi =
      PendingIntent.getActivity(
        context,
        6210,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    val completePi =
      PendingIntent.getBroadcast(
        context,
        6211,
        Intent(context, FloatingDhikrReceiver::class.java).apply {
          action = ACTION_COMPLETE_DHIKR
        },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    val nextPi =
      PendingIntent.getBroadcast(
        context,
        6212,
        Intent(context, FloatingDhikrReceiver::class.java).apply {
          action = ACTION_NEXT_DHIKR
        },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("اذكر الله • ${entry.mode.arabicLabel}")
        .setContentText(entry.text)
        .setStyle(
          NotificationCompat.BigTextStyle()
            .bigText("${entry.text}\n${entry.virtue} (${entry.reference})")
        )
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setAutoCancel(true)
        .setTimeoutAfter(14_000L)
        .setContentIntent(openAppPi)
        .addAction(0, "ذَكرتُ الله (+١)", completePi)
        .addAction(0, "ذكر آخر", nextPi)
        .build()

    nm.notify(NOTIF_ID, notification)
  }

  companion object {
    const val ACTION_TRIGGER_FLOATING_DHIKR = "com.example.dhikr.ACTION_TRIGGER_FLOATING_DHIKR"
    const val ACTION_COMPLETE_DHIKR = "com.example.dhikr.ACTION_COMPLETE_DHIKR"
    const val ACTION_NEXT_DHIKR = "com.example.dhikr.ACTION_NEXT_DHIKR"
    const val EXTRA_IS_MANUAL_PREVIEW = "extra_is_manual_preview"
    private const val CHANNEL_ID = "sakina_floating_dhikr_channel_v2"
    private const val NOTIF_ID = 6209
  }
}
