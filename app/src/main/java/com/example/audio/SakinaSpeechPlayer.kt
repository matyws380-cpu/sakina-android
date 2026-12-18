package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request

object SakinaSpeechTemplates {
  const val STARTUP_SALAWAT = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى النبي مُحَمَّدٍ"

  private val startupSalawatVariants =
    listOf(
      "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى النبي مُحَمَّدٍ، عليه أفضل الصلاة والسلام",
      "صلِّ على النبي المصطفى محمدٍ، صلى اللهُ عليهِ وسلَّم",
      "صلِّ على النبي محمدٍ، عليهِ أفضلُ الصلاةِ وأتمُّ التسليم",
    )

  fun pickStartupSalawatPhrase(seedMillis: Long = System.currentTimeMillis()): String {
    val index = ((seedMillis / 60_000L) % startupSalawatVariants.size).toInt().coerceIn(0, startupSalawatVariants.lastIndex)
    return startupSalawatVariants[index]
  }

  fun prePrayerReminderText(prayerName: String): String =
    "اقترب الآن موعد أذان $prayerName بعد عشر دقائق، توضأ واستعد للصلاة"

  fun iqamahCallText(prayerName: String): String =
    "حيَّ على الصلاة، حيَّ على الفلاح، قد قامت الصلاة، قد قامت الصلاة، حان الآن موعد إقامة صلاة $prayerName"
}

object SakinaSpeechPlayer {

  private val mainHandler = Handler(Looper.getMainLooper())
  private val playbackToken = AtomicLong(0L)
  private var activeTts: TextToSpeech? = null
  private var activeFocusRequest: AudioFocusRequest? = null
  private var activeTimeoutRunnable: Runnable? = null
  private var activeMediaPlayer: MediaPlayer? = null
  @Volatile private var activeFetchCall: Call? = null

  private val httpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(10, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .build()
  }

  fun speakStartupSalawat(context: Context, isPreview: Boolean = false) {
    val appCtx = context.applicationContext
    val customAudio = File(appCtx.filesDir, "audio/startup_salawat.mp3")
    if (customAudio.exists() && customAudio.length() > 1024L) {
      playAudioFile(appCtx, customAudio, fallbackText = SakinaSpeechTemplates.STARTUP_SALAWAT)
      return
    }
    val phrase =
      if (isPreview) SakinaSpeechTemplates.STARTUP_SALAWAT
      else SakinaSpeechTemplates.pickStartupSalawatPhrase()
    playBundledRawResource(
      context = appCtx,
      rawResId = R.raw.salawat_human,
      fallbackText = phrase,
      maxDurationMs = 20_000L,
    )
  }

  fun speakDhikrHuman(
    context: Context,
    dhikrId: String,
    text: String,
    maxDurationMs: Long = 60_000L,
    onFinished: () -> Unit = {},
  ) {
    val appCtx = context.applicationContext
    val cleanText = text.trim()
    val source = AzkarHumanAudioCatalog.resolve(dhikrId)
    if (source == null) {
      speakArabicGentle(
        context = appCtx,
        text = cleanText,
        maxDurationMs = maxDurationMs.coerceAtMost(35_000L),
        onFinished = onFinished,
      )
      return
    }

    if (source.kind == HumanAudioKind.BUNDLED_SALAWAT) {
      playBundledRawResource(
        context = appCtx,
        rawResId = R.raw.salawat_human,
        fallbackText = cleanText,
        maxDurationMs = maxDurationMs,
        onFinished = onFinished,
      )
      return
    }

    val cacheDir = File(appCtx.filesDir, "azkar_audio").apply { mkdirs() }
    val cachedFile = File(cacheDir, "${source.cacheKey}.mp3")
    if (cachedFile.exists() && cachedFile.length() > 1024L) {
      playAudioFile(
        context = appCtx,
        file = cachedFile,
        fallbackText = cleanText,
        maxDurationMs = maxDurationMs,
        onFinished = onFinished,
      )
      return
    }

    val url = source.url
    if (url.isNullOrBlank() || !isNetworkAvailable(appCtx)) {
      speakArabicGentle(
        context = appCtx,
        text = cleanText,
        maxDurationMs = maxDurationMs.coerceAtMost(35_000L),
        onFinished = onFinished,
      )
      return
    }

    val requestToken = playbackToken.incrementAndGet()
    mainHandler.post { stopActiveMediaAndTtsOnly(appCtx) }

    Thread(
      {
        val partFile = File(cacheDir, "${source.cacheKey}.mp3.part")
        var downloaded = false
        try {
          val req = Request.Builder().url(url).build()
          val call = httpClient.newCall(req)
          activeFetchCall = call
          call.execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            val body = resp.body ?: error("Empty response")
            body.byteStream().use { input ->
              FileOutputStream(partFile).use { output ->
                val buf = ByteArray(8192)
                var read: Int
                while (input.read(buf).also { read = it } != -1) {
                  if (playbackToken.get() != requestToken) return@use
                  output.write(buf, 0, read)
                }
              }
            }
          }
          if (playbackToken.get() == requestToken && partFile.length() > 1024L) {
            if (!partFile.renameTo(cachedFile)) {
              partFile.copyTo(cachedFile, overwrite = true)
              partFile.delete()
            }
            downloaded = true
          }
        } catch (_: Exception) {
          // Falls back gracefully to Arabic TTS below
        } finally {
          activeFetchCall = null
          if (!downloaded) {
            partFile.delete()
          }
        }

        if (playbackToken.get() != requestToken) return@Thread
        if (downloaded && cachedFile.exists() && cachedFile.length() > 1024L) {
          playAudioFile(
            context = appCtx,
            file = cachedFile,
            fallbackText = cleanText,
            maxDurationMs = maxDurationMs,
            expectedToken = requestToken,
            onFinished = onFinished,
          )
        } else {
          speakArabicGentle(
            context = appCtx,
            text = cleanText,
            maxDurationMs = maxDurationMs.coerceAtMost(35_000L),
            expectedToken = requestToken,
            onFinished = onFinished,
          )
        }
      },
      "sakina-azkar-human-audio",
    ).apply {
      isDaemon = true
      start()
    }
  }

  private fun playBundledRawResource(
    context: Context,
    rawResId: Int,
    fallbackText: String,
    maxDurationMs: Long = 20_000L,
    onFinished: () -> Unit = {},
  ) {
    val token = playbackToken.incrementAndGet()
    mainHandler.post {
      if (playbackToken.get() != token) return@post
      stopActiveMediaAndTtsOnly(context)
      val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      val focusReq = requestTransientFocus(am)
      val completed = AtomicBoolean(false)
      val finishOnce: () -> Unit = {
        if (completed.compareAndSet(false, true)) {
          mainHandler.post {
            activeTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
            activeTimeoutRunnable = null
            abandonFocus(am, focusReq)
            onFinished()
          }
        }
      }

      val timeoutRunnable = Runnable {
        stopActiveMediaAndTtsOnly(context)
        finishOnce()
      }
      activeTimeoutRunnable = timeoutRunnable
      mainHandler.postDelayed(timeoutRunnable, maxDurationMs.coerceIn(4_000L, 120_000L))

      val started = runCatching {
        val afd = context.resources.openRawResourceFd(rawResId)
          ?: error("Missing raw resource $rawResId")
        val player = MediaPlayer()
        try {
          player.setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build()
          )
          player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        } finally {
          runCatching { afd.close() }
        }
        player.setOnCompletionListener { mp ->
          runCatching { mp.release() }
          if (activeMediaPlayer === mp) activeMediaPlayer = null
          finishOnce()
        }
        player.setOnErrorListener { mp, _, _ ->
          runCatching { mp.release() }
          if (activeMediaPlayer === mp) activeMediaPlayer = null
          finishOnce()
          true
        }
        player.prepare()
        player.start()
        activeMediaPlayer = player
        true
      }.getOrDefault(false)

      if (!started) {
        activeTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        activeTimeoutRunnable = null
        abandonFocus(am, focusReq)
        speakArabicGentle(
          context = context,
          text = fallbackText,
          speechRate = 0.88f,
          pitch = 0.95f,
          maxDurationMs = 12_000L,
          expectedToken = token,
          onFinished = onFinished,
        )
      }
    }
  }

  private fun playAudioFile(
    context: Context,
    file: File,
    fallbackText: String,
    maxDurationMs: Long = 60_000L,
    expectedToken: Long? = null,
    onFinished: () -> Unit = {},
  ) {
    val token = expectedToken ?: playbackToken.incrementAndGet()
    mainHandler.post {
      if (playbackToken.get() != token) return@post
      stopActiveMediaAndTtsOnly(context)
      val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      val focusReq = requestTransientFocus(am)
      val completed = AtomicBoolean(false)
      val finishOnce: () -> Unit = {
        if (completed.compareAndSet(false, true)) {
          mainHandler.post {
            activeTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
            activeTimeoutRunnable = null
            abandonFocus(am, focusReq)
            onFinished()
          }
        }
      }

      val timeoutRunnable = Runnable {
        stopActiveMediaAndTtsOnly(context)
        finishOnce()
      }
      activeTimeoutRunnable = timeoutRunnable
      mainHandler.postDelayed(timeoutRunnable, maxDurationMs.coerceIn(4_000L, 180_000L))

      runCatching {
        val player =
          MediaPlayer().apply {
            setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            )
            setDataSource(file.absolutePath)
            setOnCompletionListener { mp ->
              runCatching { mp.release() }
              if (activeMediaPlayer === mp) activeMediaPlayer = null
              finishOnce()
            }
            setOnErrorListener { mp, _, _ ->
              runCatching { mp.release() }
              if (activeMediaPlayer === mp) activeMediaPlayer = null
              finishOnce()
              true
            }
            prepare()
            start()
          }
        activeMediaPlayer = player
      }.onFailure {
        activeTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        activeTimeoutRunnable = null
        abandonFocus(am, focusReq)
        speakArabicGentle(
          context = context,
          text = fallbackText,
          speechRate = 0.88f,
          pitch = 0.95f,
          expectedToken = token,
          onFinished = onFinished,
        )
      }
    }
  }

  private fun requestTransientFocus(am: AudioManager?): AudioFocusRequest? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || am == null) return null
    return AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
          .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
          .build()
      )
      .build()
      .also { req ->
        activeFocusRequest = req
        runCatching { am.requestAudioFocus(req) }
      }
  }

  private fun abandonFocus(am: AudioManager?, focusReq: AudioFocusRequest?) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && am != null) {
      val req = focusReq ?: activeFocusRequest
      req?.let { runCatching { am.abandonAudioFocusRequest(it) } }
    }
    if (focusReq == null || activeFocusRequest === focusReq) {
      activeFocusRequest = null
    }
  }

  fun speakArabicGentle(
    context: Context,
    text: String,
    speechRate: Float = 0.92f,
    pitch: Float = 0.96f,
    utteranceId: String = "sakina_gentle_tts",
    maxDurationMs: Long = 8_500L,
    expectedToken: Long? = null,
    onFinished: () -> Unit = {},
  ) {
    val appCtx = context.applicationContext
    val clean = text.trim()
    if (clean.isEmpty()) {
      onFinished()
      return
    }
    val token = expectedToken ?: playbackToken.incrementAndGet()

    mainHandler.post {
      if (playbackToken.get() != token) return@post
      stopActiveMediaAndTtsOnly(appCtx)

      val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      val focusReq = requestTransientFocus(am)

      val released = AtomicBoolean(false)
      val releaseAll: () -> Unit = {
        if (released.compareAndSet(false, true)) {
          mainHandler.post {
            activeTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
            activeTimeoutRunnable = null
            activeTts?.run {
              runCatching { stop() }
              runCatching { shutdown() }
            }
            activeTts = null
            abandonFocus(am, focusReq)
            onFinished()
          }
        }
      }

      val timeoutRunnable = Runnable { releaseAll() }
      activeTimeoutRunnable = timeoutRunnable
      mainHandler.postDelayed(timeoutRunnable, maxDurationMs.coerceIn(4_000L, 300_000L))

      var engineRef: TextToSpeech? = null
      engineRef =
        TextToSpeech(appCtx) { status ->
          val engine = engineRef ?: return@TextToSpeech
          if (status != TextToSpeech.SUCCESS) {
            playSoftChimeFallback()
            mainHandler.postDelayed(releaseAll, 600L)
            return@TextToSpeech
          }
          val langRes = engine.setLanguage(Locale("ar"))
          if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
            playSoftChimeFallback()
            mainHandler.postDelayed(releaseAll, 600L)
            return@TextToSpeech
          }
          selectBestArabicVoice(appCtx, engine)?.let { preferredVoice ->
            runCatching { engine.voice = preferredVoice }
          }
          engine.setPitch(pitch.coerceIn(0.75f, 1.15f))
          engine.setSpeechRate(speechRate.coerceIn(0.7f, 1.25f))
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
                releaseAll()
              }

              @Deprecated("Deprecated in Java")
              override fun onError(utteranceId: String?) {
                releaseAll()
              }
            }
          )
          val params =
            Bundle().apply {
              putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
            }
          val chunk = clean.take(3600)
          val speakCode = engine.speak(chunk, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
          if (speakCode != TextToSpeech.SUCCESS) {
            playSoftChimeFallback()
            mainHandler.postDelayed(releaseAll, 600L)
          }
        }
      activeTts = engineRef
    }
  }

  private fun selectBestArabicVoice(context: Context, engine: TextToSpeech): Voice? {
    val voices = runCatching { engine.voices }.getOrNull()?.filterNotNull().orEmpty()
    val arabicVoices =
      voices.filter { v ->
        v.locale?.language.equals("ar", ignoreCase = true)
      }
    if (arabicVoices.isEmpty()) return null
    val isOnline = isNetworkAvailable(context)
    return arabicVoices
      .sortedWith(
        compareByDescending<Voice> { v ->
          val name = v.name.lowercase()
          when {
            isOnline && (name.contains("wavenet") || name.contains("neural") || name.contains("natural")) -> 4
            !v.isNetworkConnectionRequired && (name.contains("enhanced") || name.contains("local") || v.quality >= Voice.QUALITY_HIGH) -> 3
            !v.isNetworkConnectionRequired -> 2
            isOnline -> 1
            else -> 0
          }
        }
          .thenByDescending { it.quality }
          .thenByDescending { v ->
            val country = v.locale?.country.orEmpty().uppercase()
            when (country) {
              "SA" -> 3
              "EG" -> 2
              else -> 1
            }
          }
      )
      .firstOrNull()
  }

  private fun isNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val net = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(net) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  fun stopSpeaking(context: Context? = null) {
    playbackToken.incrementAndGet()
    runCatching { activeFetchCall?.cancel() }
    activeFetchCall = null
    mainHandler.post {
      stopActiveMediaAndTtsOnly(context)
    }
  }

  private fun stopActiveMediaAndTtsOnly(context: Context? = null) {
    activeTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
    activeTimeoutRunnable = null
    activeMediaPlayer?.run {
      runCatching {
        if (isPlaying) stop()
        release()
      }
    }
    activeMediaPlayer = null
    activeTts?.run {
      runCatching { stop() }
      runCatching { shutdown() }
    }
    activeTts = null
    val am = context?.applicationContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    abandonFocus(am, null)
  }

  private fun playSoftChimeFallback() {
    runCatching {
      val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55)
      tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
      mainHandler.postDelayed({ runCatching { tg.release() } }, 450L)
    }
  }
}
