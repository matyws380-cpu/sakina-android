package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.io.File
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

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
  private var activeTts: TextToSpeech? = null
  private var activeFocusRequest: AudioFocusRequest? = null
  private var activeTimeoutRunnable: Runnable? = null

  private var activeMediaPlayer: MediaPlayer? = null

  fun speakStartupSalawat(context: Context, isPreview: Boolean = false) {
    val appCtx = context.applicationContext
    val customAudio = File(appCtx.filesDir, "audio/startup_salawat.mp3")
    if (customAudio.exists() && customAudio.length() > 1024L) {
      playAudioFile(appCtx, customAudio)
      return
    }
    val phrase =
      if (isPreview) SakinaSpeechTemplates.STARTUP_SALAWAT
      else SakinaSpeechTemplates.pickStartupSalawatPhrase()

    // Play a gentle warm chime before neural Arabic Salawat voice
    playWarmGoldenPrelude()
    mainHandler.postDelayed(
      {
        speakArabicGentle(
          context = appCtx,
          text = phrase,
          speechRate = 0.86f,
          pitch = 0.94f,
          utteranceId = "sakina_startup_salawat",
          maxDurationMs = 9_500L,
        )
      },
      360L,
    )
  }

  private fun playAudioFile(context: Context, file: File) {
    mainHandler.post {
      stopActive()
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
            }
            setOnErrorListener { mp, _, _ ->
              runCatching { mp.release() }
              if (activeMediaPlayer === mp) activeMediaPlayer = null
              true
            }
            prepare()
            start()
          }
        activeMediaPlayer = player
      }.onFailure {
        speakArabicGentle(context, SakinaSpeechTemplates.STARTUP_SALAWAT, speechRate = 0.86f, pitch = 0.94f)
      }
    }
  }

  fun speakArabicGentle(
    context: Context,
    text: String,
    speechRate: Float = 0.92f,
    pitch: Float = 0.96f,
    utteranceId: String = "sakina_gentle_tts",
    maxDurationMs: Long = 8_500L,
    onFinished: () -> Unit = {},
  ) {
    val appCtx = context.applicationContext
    val clean = text.trim()
    if (clean.isEmpty()) {
      onFinished()
      return
    }

    mainHandler.post {
      stopActive()

      val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      val focusReq =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && am != null) {
          AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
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
        } else {
          null
        }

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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && am != null) {
              focusReq?.let { runCatching { am.abandonAudioFocusRequest(it) } }
            }
            activeFocusRequest = null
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

  private fun playWarmGoldenPrelude() {
    Thread(
      {
        runCatching {
          val sampleRate = 22050
          val durationSec = 0.72
          val sampleCount = (sampleRate * durationSec).toInt()
          val pcm = ShortArray(sampleCount)
          // D4 (293.66 Hz), A4 (440 Hz), D5 (587.33 Hz) warm spiritual chime chord
          val f1 = 293.66
          val f2 = 440.0
          val f3 = 587.33
          val twoPi = 2.0 * PI
          for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.035).coerceIn(0.0, 1.0)
            val decay = exp(-t * 4.2)
            val env = attack * decay
            val wave =
              0.46 * sin(twoPi * f1 * t) +
                0.34 * sin(twoPi * f2 * (t - 0.03).coerceAtLeast(0.0)) +
                0.20 * sin(twoPi * f3 * (t - 0.06).coerceAtLeast(0.0))
            pcm[i] = (wave * env * 11_000.0).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
          }
          val minBuf =
            AudioTrack.getMinBufferSize(
              sampleRate,
              AudioFormat.CHANNEL_OUT_MONO,
              AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(pcm.size * 2)
          val track =
            AudioTrack.Builder()
              .setAudioAttributes(
                AudioAttributes.Builder()
                  .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                  .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                  .build()
              )
              .setAudioFormat(
                AudioFormat.Builder()
                  .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                  .setSampleRate(sampleRate)
                  .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                  .build()
              )
              .setBufferSizeInBytes(minBuf)
              .setTransferMode(AudioTrack.MODE_STATIC)
              .build()
          track.write(pcm, 0, pcm.size)
          track.play()
          Thread.sleep(780L)
          runCatching {
            track.stop()
            track.release()
          }
        }
      },
      "sakina-salawat-chime",
    ).apply {
      isDaemon = true
      start()
    }
  }

  fun stopSpeaking(context: Context? = null) {
    mainHandler.post {
      stopActive()
      val am = context?.applicationContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && am != null) {
        activeFocusRequest?.let { runCatching { am.abandonAudioFocusRequest(it) } }
      }
      activeFocusRequest = null
    }
  }

  private fun stopActive() {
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
  }

  private fun playSoftChimeFallback() {
    runCatching {
      val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55)
      tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
      mainHandler.postDelayed({ runCatching { tg.release() } }, 450L)
    }
  }
}
