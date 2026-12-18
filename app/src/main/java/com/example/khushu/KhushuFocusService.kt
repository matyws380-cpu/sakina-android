package com.example.khushu

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.SakinaPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class KhushuFocusService : Service() {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private var monitorJob: Job? = null
  private var lastRedirectedPackage: String? = null
  private var lastRedirectTimeMs: Long = 0L

  override fun onCreate() {
    super.onCreate()
    createNotificationChannel()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    val notification = buildNotification("درع الخشوع مفعّل لحمايتك وقت الصلاة")
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      startForeground(
        NOTIFICATION_ID,
        notification,
        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
      )
    } else {
      startForeground(NOTIFICATION_ID, notification)
    }

    startMonitoring()
    return START_STICKY
  }

  private fun startMonitoring() {
    monitorJob?.cancel()
    val repo = SakinaPreferencesRepository(applicationContext)
    val essentialPackages = KhushuFocusManager.resolveEssentialAllowedPackages(applicationContext)

    monitorJob =
      scope.launch {
        var wasActive = false
        while (true) {
          val state = repo.stateFlow.first()
          val now = System.currentTimeMillis()
          if (state.khushuEndTimeMillis <= now) {
            if (wasActive && state.khushuEndTimeMillis > 0L) {
              repo.setKhushuSession(0L, state.khushuDurationMinutes)
              repo.addKhushuMinutes(state.khushuDurationMinutes)
              notifySessionUnlocked()
            }
            stopSelf()
            break
          }
          wasActive = true

          val remainingMins = (((state.khushuEndTimeMillis - now) / 60_000L) + 1).coerceAtLeast(1)
          updateNotification("درع الخشوع: جميع التطبيقات مقفلة • متبقي $remainingMins دقيقة")

          if (
            KhushuFocusManager.hasUsageStatsPermission(applicationContext) &&
              KhushuFocusManager.hasOverlayPermission(applicationContext)
          ) {
            val foregroundPkg = detectForegroundPackage(applicationContext)
            val isBlocked =
              foregroundPkg != null &&
                foregroundPkg != packageName &&
                !essentialPackages.contains(foregroundPkg)

            if (isBlocked && foregroundPkg != null) {
              val shouldLaunch =
                foregroundPkg != lastRedirectedPackage || (now - lastRedirectTimeMs) > 1200L
              if (shouldLaunch) {
                lastRedirectedPackage = foregroundPkg
                lastRedirectTimeMs = now
                val lockIntent =
                  Intent(applicationContext, KhushuLockActivity::class.java).apply {
                    addFlags(
                      Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                    )
                    putExtra(EXTRA_END_TIME, state.khushuEndTimeMillis)
                  }
                startActivity(lockIntent)
              }
            }
          }
          delay(450L)
        }
      }
  }

  private fun notifySessionUnlocked() {
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
    ) {
      return
    }
    val nm = getSystemService(NotificationManager::class.java) ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val ch =
        NotificationChannel(
          UNLOCK_CHANNEL_ID,
          "انتهاء وقت الخشوع",
          NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = "إشعار فتح التطبيقات تلقائياً بعد انتهاء وقت الصلاة" }
      nm.createNotificationChannel(ch)
    }

    val openIntent =
      PendingIntent.getActivity(
        this,
        1,
        Intent(this, MainActivity::class.java).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
          putExtra(EXTRA_OPEN_AZKAR_CATEGORY, "after_prayer")
        },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    val notification =
      NotificationCompat.Builder(this, UNLOCK_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("تقبّل الله صلاتك")
        .setContentText("فُتحت التطبيقات تلقائياً • اضغط لقراءة أذكار ما بعد الصلاة")
        .setAutoCancel(true)
        .setContentIntent(openIntent)
        .build()

    nm.notify(UNLOCK_NOTIFICATION_ID, notification)
  }

  private fun detectForegroundPackage(context: Context): String? {
    val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return null
    val end = System.currentTimeMillis()
    val begin = end - 10_000L
    val events = usm.queryEvents(begin, end) ?: return null
    val event = UsageEvents.Event()
    var lastPkg: String? = null
    while (events.hasNextEvent()) {
      events.getNextEvent(event)
      if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
        lastPkg = event.packageName
      }
    }
    if (lastPkg != null) return lastPkg

    val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, end - 60_000L, end)
    return stats?.maxByOrNull { it.lastTimeUsed }?.packageName
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel =
        NotificationChannel(
          CHANNEL_ID,
          "جلسات الخشوع",
          NotificationManager.IMPORTANCE_LOW,
        ).apply { description = "متابعة وقت الخشوع وحجب التطبيقات الملهية" }
      val nm = getSystemService(NotificationManager::class.java)
      nm?.createNotificationChannel(channel)
    }
  }

  private fun buildNotification(text: String): Notification {
    val openIntent =
      PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setContentTitle(getString(R.string.app_name))
      .setContentText(text)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setOngoing(true)
      .setContentIntent(openIntent)
      .build()
  }

  private fun updateNotification(text: String) {
    val nm = getSystemService(NotificationManager::class.java)
    nm?.notify(NOTIFICATION_ID, buildNotification(text))
  }

  override fun onDestroy() {
    monitorJob?.cancel()
    scope.cancel()
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null

  companion object {
    private const val CHANNEL_ID = "sakina_khushu_channel"
    private const val UNLOCK_CHANNEL_ID = "sakina_khushu_unlock_channel"
    private const val NOTIFICATION_ID = 4102
    private const val UNLOCK_NOTIFICATION_ID = 4103
    const val EXTRA_END_TIME = "extra_end_time"
    const val EXTRA_OPEN_AZKAR_CATEGORY = "extra_open_azkar_category"
  }
}
