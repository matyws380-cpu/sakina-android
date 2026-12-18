package com.example.adhan

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.SakinaSpeechTemplates
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AdhanPlaybackService : Service() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var mediaPlayer: MediaPlayer? = null
  private var wakeLock: PowerManager.WakeLock? = null
  private var tts: TextToSpeech? = null
  private var iqamahTimeoutJob: Job? = null
  private var prepareTimeoutJob: Job? = null
  private var audioFocusRequest: AudioFocusRequest? = null
  private var previousAlarmVolume: Int? = null

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP) {
      stopPlayerAndSelf()
      return START_NOT_STICKY
    }

    if (intent?.action == ACTION_SPEAK_REMINDER) {
      val title = intent.getStringExtra(EXTRA_REMINDER_TITLE) ?: "تذكير سكينة"
      val spokenText = intent.getStringExtra(EXTRA_SPEECH_TEXT).orEmpty()
      ensureReminderChannel()
      val reminderNotif = buildGentleReminderNotification(title, spokenText)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        startForeground(
          REMINDER_NOTIF_ID,
          reminderNotif,
          ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
        )
      } else {
        startForeground(REMINDER_NOTIF_ID, reminderNotif)
      }
      playGentleSpokenReminder(spokenText)
      return START_NOT_STICKY
    }

    val prayerName = intent?.getStringExtra(EXTRA_PRAYER_NAME) ?: "الصلاة"
    val muezzinId = intent?.getStringExtra(EXTRA_MUEZZIN_ID) ?: "makkah"
    val isPreview = intent?.getBooleanExtra(EXTRA_IS_PREVIEW, false) ?: false
    val isIqamah = intent?.action == ACTION_IQAMAH
    val bypassSilent = intent?.getBooleanExtra(EXTRA_BYPASS_SILENT, true) ?: true
    val vibrate = intent?.getBooleanExtra(EXTRA_VIBRATE, true) ?: true

    ensureChannels(bypassSilent)
    acquireServiceWakeLock()
    requestAlarmAudioFocus(bypassSilent)

    val notification =
      if (isIqamah) {
        buildIqamahNotification(prayerName)
      } else {
        buildAdhanNotification(prayerName, muezzinId, isPreview)
      }

    val notifId = if (isIqamah) IQAMAH_NOTIF_ID else NOTIF_ID
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      startForeground(
        notifId,
        notification,
        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
      )
    } else {
      startForeground(notifId, notification)
    }

    if (isIqamah) {
      if (vibrate) startAlarmVibration(repeating = false)
      playIqamahAnnouncement(prayerName)
    } else {
      if (vibrate) startAlarmVibration(repeating = true)
      playAdhanAudio(muezzinId)
    }
    return START_NOT_STICKY
  }

  private fun acquireServiceWakeLock() {
    runCatching {
      if (wakeLock == null) {
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        wakeLock =
          pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "sakina:adhan_iqamah_wake_lock")?.apply {
            setReferenceCounted(false)
          }
      }
      if (wakeLock?.isHeld == false) {
        wakeLock?.acquire(5 * 60_000L)
      }
    }
  }

  private fun releaseServiceWakeLock() {
    runCatching {
      if (wakeLock?.isHeld == true) {
        wakeLock?.release()
      }
    }
  }

  private fun requestAlarmAudioFocus(bypassSilent: Boolean) {
    val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
    if (bypassSilent) {
      runCatching {
        val curAlarmVol = am.getStreamVolume(AudioManager.STREAM_ALARM)
        val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)
        val minAudibleTarget = (maxVol * 0.65f).roundToInt().coerceAtLeast(1)
        if (curAlarmVol < minAudibleTarget) {
          previousAlarmVolume = curAlarmVol
          am.setStreamVolume(AudioManager.STREAM_ALARM, minAudibleTarget, 0)
        }
      }
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val req =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ALARM)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build()
          )
          .build()
      audioFocusRequest = req
      runCatching { am.requestAudioFocus(req) }
    }
  }

  private fun abandonAlarmAudioFocus() {
    val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      audioFocusRequest?.let { req -> runCatching { am.abandonAudioFocusRequest(req) } }
      audioFocusRequest = null
    }
    previousAlarmVolume?.let { origVol ->
      runCatching { am.setStreamVolume(AudioManager.STREAM_ALARM, origVol, 0) }
      previousAlarmVolume = null
    }
  }

  private fun resolveVibrator(): Vibrator? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
      vm?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
  }

  private fun startAlarmVibration(repeating: Boolean) {
    val vibrator = resolveVibrator() ?: return
    if (!vibrator.hasVibrator()) return
    runCatching {
      val timings =
        if (repeating) longArrayOf(0L, 450L, 350L, 450L, 2800L)
        else longArrayOf(0L, 400L, 250L, 400L, 250L, 550L)
      val repeatIdx = if (repeating) 0 else -1
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val effect = VibrationEffect.createWaveform(timings, repeatIdx)
        val attrs =
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        @Suppress("DEPRECATION")
        vibrator.vibrate(effect, attrs)
      } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(timings, repeatIdx)
      }
    }
  }

  private fun stopAlarmVibration() {
    runCatching { resolveVibrator()?.cancel() }
  }

  private fun playIqamahAnnouncement(prayerName: String) {
    iqamahTimeoutJob?.cancel()
    releaseMediaPlayer()
    releaseTts()

    // Play a soft distinctive chime first on ALARM stream, then speak Iqamah in Arabic
    serviceScope.launch {
      playSoftIqamahChime()
      delay(450L)
      var finishedOrStarted = false
      iqamahTimeoutJob =
        serviceScope.launch {
          delay(12_000L)
          stopPlayerAndSelf()
        }

      tts =
        TextToSpeech(applicationContext) { status ->
          if (status == TextToSpeech.SUCCESS) {
            val engine = tts ?: return@TextToSpeech
            val arLocale = Locale("ar")
            val res = engine.setLanguage(arLocale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
              finishIqamahWithFallbackChime()
              return@TextToSpeech
            }
            engine.setSpeechRate(0.92f)
            engine.setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            )
            engine.setOnUtteranceProgressListener(
              object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                  finishedOrStarted = true
                }

                override fun onDone(utteranceId: String?) {
                  serviceScope.launch { stopPlayerAndSelf() }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                  serviceScope.launch { finishIqamahWithFallbackChime() }
                }
              }
            )
            val speechText = SakinaSpeechTemplates.iqamahCallText(prayerName)
            val params =
              Bundle().apply {
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
              }
            val speakCode =
              engine.speak(speechText, TextToSpeech.QUEUE_FLUSH, params, "sakina_iqamah_utt")
            if (speakCode != TextToSpeech.SUCCESS) {
              finishIqamahWithFallbackChime()
            } else {
              finishedOrStarted = true
            }
          } else if (!finishedOrStarted) {
            finishIqamahWithFallbackChime()
          }
        }
    }
  }

  private fun playSoftIqamahChime() {
    runCatching {
      val tg = ToneGenerator(AudioManager.STREAM_ALARM, 78)
      tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 360)
      serviceScope.launch {
        delay(500L)
        runCatching { tg.release() }
      }
    }
  }

  private fun finishIqamahWithFallbackChime() {
    serviceScope.launch {
      playSoftIqamahChime()
      delay(900L)
      playSoftIqamahChime()
      delay(1200L)
      stopPlayerAndSelf()
    }
  }

  private fun playGentleSpokenReminder(spokenText: String) {
    iqamahTimeoutJob?.cancel()
    releaseMediaPlayer()
    releaseTts()

    val clean = spokenText.trim()
    if (clean.isEmpty()) {
      stopPlayerAndSelf()
      return
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      if (am != null) {
        val req =
          AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            )
            .build()
        audioFocusRequest = req
        runCatching { am.requestAudioFocus(req) }
      }
    }

    iqamahTimeoutJob =
      serviceScope.launch {
        delay(9_500L)
        stopPlayerAndSelf()
      }

    tts =
      TextToSpeech(applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          val engine = tts ?: return@TextToSpeech
          val res = engine.setLanguage(Locale("ar"))
          if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            playGentleReminderChimeAndFinish()
            return@TextToSpeech
          }
          engine.setSpeechRate(0.94f)
          engine.setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build()
          )
          engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
              override fun onStart(utteranceId: String?) = Unit

              override fun onDone(utteranceId: String?) {
                serviceScope.launch { stopPlayerAndSelf() }
              }

              @Deprecated("Deprecated in Java")
              override fun onError(utteranceId: String?) {
                serviceScope.launch { playGentleReminderChimeAndFinish() }
              }
            }
          )
          val params =
            Bundle().apply {
              putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
            }
          val speakCode =
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, params, "sakina_reminder_utt")
          if (speakCode != TextToSpeech.SUCCESS) {
            playGentleReminderChimeAndFinish()
          }
        } else {
          playGentleReminderChimeAndFinish()
        }
      }
  }

  private fun playGentleReminderChimeAndFinish() {
    serviceScope.launch {
      runCatching {
        val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55)
        tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
        delay(450L)
        runCatching { tg.release() }
      }
      stopPlayerAndSelf()
    }
  }

  private fun playAdhanAudio(muezzinId: String) {
    iqamahTimeoutJob?.cancel()
    prepareTimeoutJob?.cancel()
    releaseTts()
    releaseMediaPlayer()

    val muezzin = AdhanMuezzinCatalog.findById(muezzinId)
    val cached = AdhanMuezzinCatalog.cachedFile(applicationContext, muezzin.id)

    val player =
      MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        )
        runCatching { setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK) }
        setOnCompletionListener { stopPlayerAndSelf() }
        setOnErrorListener { _, _, _ ->
          prepareTimeoutJob?.cancel()
          fallbackToBundledOffline()
          true
        }
      }

    mediaPlayer = player

    runCatching {
      when {
        cached.exists() && cached.length() > 10_000L -> {
          player.setDataSource(cached.absolutePath)
          player.prepare()
          player.start()
        }
        muezzin.isBundledOffline -> {
          playRawFallback(player)
        }
        else -> {
          var prepared = false
          prepareTimeoutJob =
            serviceScope.launch {
              delay(6_000L)
              if (!prepared) {
                fallbackToBundledOffline()
              }
            }
          player.setDataSource(muezzin.audioUrl)
          player.setOnPreparedListener {
            prepared = true
            prepareTimeoutJob?.cancel()
            it.start()
          }
          player.prepareAsync()
        }
      }
    }.onFailure {
      prepareTimeoutJob?.cancel()
      fallbackToBundledOffline()
    }
  }

  private fun fallbackToBundledOffline() {
    prepareTimeoutJob?.cancel()
    runCatching {
      mediaPlayer?.release()
      val fallback =
        MediaPlayer().apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ALARM)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          runCatching { setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK) }
          setOnCompletionListener { stopPlayerAndSelf() }
          setOnErrorListener { _, _, _ ->
            stopPlayerAndSelf()
            true
          }
        }
      mediaPlayer = fallback
      playRawFallback(fallback)
    }.onFailure { stopPlayerAndSelf() }
  }

  private fun playRawFallback(player: MediaPlayer) {
    val afd = resources.openRawResourceFd(R.raw.adhan_makkah)
    afd.use {
      player.setDataSource(it.fileDescriptor, it.startOffset, it.length)
      player.prepare()
      player.start()
    }
  }

  private fun ensureChannels(bypassSilent: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val nm = getSystemService(NotificationManager::class.java) ?: return
      val adhanChannel =
        NotificationChannel(
          CHANNEL_ID,
          "تشغيل الأذان الكامل",
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "يرفع صوت الأذان المختار عند دخول وقت الصلاة ويتجاوز الوضع الصامت عند التفعيل"
          setSound(null, null)
          enableVibration(false)
          if (bypassSilent) setBypassDnd(true)
        }
      nm.createNotificationChannel(adhanChannel)

      val iqamahChannel =
        NotificationChannel(
          IQAMAH_CHANNEL_ID,
          "تنبيه إقامة الصلاة",
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "ينبه وينادي لإقامة الصلاة بعد الأذان"
          setSound(null, null)
          enableVibration(false)
          if (bypassSilent) setBypassDnd(true)
        }
      nm.createNotificationChannel(iqamahChannel)
    }
  }

  private fun ensureReminderChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val nm = getSystemService(NotificationManager::class.java) ?: return
      val reminderChannel =
        NotificationChannel(
          REMINDER_SPEECH_CHANNEL_ID,
          "نطق الذكر والتذكير اللطيف",
          NotificationManager.IMPORTANCE_LOW,
        ).apply {
          description = "قناة مؤقتة لنطق الذكر العائم وتنبيه ما قبل الصلاة"
          setSound(null, null)
          enableVibration(false)
        }
      nm.createNotificationChannel(reminderChannel)
    }
  }

  private fun buildAdhanNotification(
    prayerName: String,
    muezzinId: String,
    isPreview: Boolean,
  ): Notification {
    val muezzinName = AdhanMuezzinCatalog.findById(muezzinId).arabicName
    val openIntent =
      PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    val stopIntent =
      PendingIntent.getService(
        this,
        1,
        Intent(this, AdhanPlaybackService::class.java).apply { action = ACTION_STOP },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    val title =
      if (isPreview) "تجربة صوت: $muezzinName"
      else "حان الآن موعد صلاة $prayerName"
    val body =
      if (isPreview) "اضغط إيقاف لإنهاء تجربة الأذان"
      else "$muezzinName • حيّ على الصلاة"

    val fullScreenIntent =
      if (!isPreview) {
        PendingIntent.getActivity(
          this,
          10,
          AdhanAlertActivity.createIntent(
            context = this,
            prayerName = prayerName,
            muezzinName = muezzinName,
            isIqamah = false,
          ),
          PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
      } else null

    val builder =
      NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(body)
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setOngoing(true)
        .setContentIntent(openIntent)
        .addAction(android.R.drawable.ic_media_pause, "إيقاف الأذان", stopIntent)

    if (fullScreenIntent != null) {
      builder.setFullScreenIntent(fullScreenIntent, true)
    }
    return builder.build()
  }

  private fun buildIqamahNotification(prayerName: String): Notification {
    val openIntent =
      PendingIntent.getActivity(
        this,
        2,
        Intent(this, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    val stopIntent =
      PendingIntent.getService(
        this,
        3,
        Intent(this, AdhanPlaybackService::class.java).apply { action = ACTION_STOP },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    val fullScreenIntent =
      PendingIntent.getActivity(
        this,
        11,
        AdhanAlertActivity.createIntent(
          context = this,
          prayerName = prayerName,
          muezzinName = "إقامة الصلاة",
          isIqamah = true,
        ),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    return NotificationCompat.Builder(this, IQAMAH_CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle("حان الآن وقت إقامة صلاة $prayerName")
      .setContentText("قد قامت الصلاة • حيّ على الفلاح")
      .setPriority(NotificationCompat.PRIORITY_MAX)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setOngoing(true)
      .setFullScreenIntent(fullScreenIntent, true)
      .setContentIntent(openIntent)
      .addAction(android.R.drawable.ic_media_pause, "إيقاف التنبيه", stopIntent)
      .build()
  }

  private fun buildGentleReminderNotification(title: String, body: String): Notification {
    val openIntent =
      PendingIntent.getActivity(
        this,
        4,
        Intent(this, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    return NotificationCompat.Builder(this, REMINDER_SPEECH_CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle(title)
      .setContentText(body)
      .setPriority(NotificationCompat.PRIORITY_LOW)
      .setSilent(true)
      .setContentIntent(openIntent)
      .build()
  }

  private fun releaseMediaPlayer() {
    mediaPlayer?.run {
      runCatching { stop() }
      release()
    }
    mediaPlayer = null
  }

  private fun releaseTts() {
    tts?.run {
      runCatching { stop() }
      runCatching { shutdown() }
    }
    tts = null
  }

  private fun stopPlayerAndSelf() {
    iqamahTimeoutJob?.cancel()
    prepareTimeoutJob?.cancel()
    stopAlarmVibration()
    releaseMediaPlayer()
    releaseTts()
    abandonAlarmAudioFocus()
    releaseServiceWakeLock()
    stopForeground(STOP_FOREGROUND_REMOVE)
    stopSelf()
  }

  override fun onDestroy() {
    iqamahTimeoutJob?.cancel()
    prepareTimeoutJob?.cancel()
    stopAlarmVibration()
    releaseMediaPlayer()
    releaseTts()
    abandonAlarmAudioFocus()
    releaseServiceWakeLock()
    serviceScope.cancel()
    super.onDestroy()
  }

  companion object {
    private const val CHANNEL_ID = "sakina_adhan_playback_v2"
    private const val IQAMAH_CHANNEL_ID = "sakina_iqamah_channel_v1"
    private const val REMINDER_SPEECH_CHANNEL_ID = "sakina_reminder_speech_v1"
    private const val NOTIF_ID = 5210
    private const val IQAMAH_NOTIF_ID = 5211
    private const val REMINDER_NOTIF_ID = 5212
    const val ACTION_STOP = "com.example.adhan.STOP_ADHAN"
    const val ACTION_IQAMAH = "com.example.adhan.START_IQAMAH"
    const val ACTION_SPEAK_REMINDER = "com.example.adhan.SPEAK_REMINDER"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_MUEZZIN_ID = "extra_muezzin_id"
    const val EXTRA_IS_PREVIEW = "extra_is_preview"
    const val EXTRA_BYPASS_SILENT = "extra_bypass_silent"
    const val EXTRA_VIBRATE = "extra_vibrate"
    const val EXTRA_REMINDER_TITLE = "extra_reminder_title"
    const val EXTRA_SPEECH_TEXT = "extra_speech_text"

    fun startAdhan(
      context: Context,
      prayerName: String,
      muezzinId: String,
      isPreview: Boolean = false,
      bypassSilent: Boolean = true,
      vibrate: Boolean = true,
    ) {
      val intent =
        Intent(context, AdhanPlaybackService::class.java).apply {
          putExtra(EXTRA_PRAYER_NAME, prayerName)
          putExtra(EXTRA_MUEZZIN_ID, muezzinId)
          putExtra(EXTRA_IS_PREVIEW, isPreview)
          putExtra(EXTRA_BYPASS_SILENT, bypassSilent)
          putExtra(EXTRA_VIBRATE, vibrate)
        }
      ContextCompat.startForegroundService(context, intent)
    }

    fun startIqamah(
      context: Context,
      prayerName: String,
      bypassSilent: Boolean = true,
      vibrate: Boolean = true,
    ) {
      val intent =
        Intent(context, AdhanPlaybackService::class.java).apply {
          action = ACTION_IQAMAH
          putExtra(EXTRA_PRAYER_NAME, prayerName)
          putExtra(EXTRA_BYPASS_SILENT, bypassSilent)
          putExtra(EXTRA_VIBRATE, vibrate)
        }
      ContextCompat.startForegroundService(context, intent)
    }

    fun speakReminder(
      context: Context,
      title: String,
      spokenText: String,
    ) {
      if (spokenText.isBlank()) return
      val intent =
        Intent(context, AdhanPlaybackService::class.java).apply {
          action = ACTION_SPEAK_REMINDER
          putExtra(EXTRA_REMINDER_TITLE, title)
          putExtra(EXTRA_SPEECH_TEXT, spokenText)
        }
      runCatching { ContextCompat.startForegroundService(context, intent) }
    }

    fun stopAdhan(context: Context) {
      val intent = Intent(context, AdhanPlaybackService::class.java).apply { action = ACTION_STOP }
      context.startService(intent)
    }
  }
}
