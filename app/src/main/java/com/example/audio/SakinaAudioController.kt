package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AudioPlaybackState(
  val isVisible: Boolean = false,
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val isLiveStream: Boolean = false,
  val title: String = "",
  val subtitle: String = "",
  val currentUrl: String = "",
  val positionMs: Long = 0L,
  val durationMs: Long = 0L,
  val playbackSpeed: Float = 1.0f,
  val repeatOne: Boolean = false,
  val sleepTimerRemainingSec: Int = 0,
  val errorMessage: String? = null,
  val playbackCompletedCount: Int = 0,
)

class SakinaAudioController(private val context: Context) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var controllerFuture: ListenableFuture<MediaController>? = null
  private var controller: MediaController? = null
  private var progressJob: Job? = null
  private var sleepTimerJob: Job? = null

  private val _state = MutableStateFlow(AudioPlaybackState())
  val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

  private val playerListener =
    object : Player.Listener {
      override fun onIsPlayingChanged(isPlaying: Boolean) {
        _state.value = _state.value.copy(isPlaying = isPlaying, errorMessage = null)
        if (isPlaying) startProgressLoop() else stopProgressLoop()
      }

      override fun onPlaybackStateChanged(playbackState: Int) {
        val buffering = playbackState == Player.STATE_BUFFERING
        val ended = playbackState == Player.STATE_ENDED
        _state.value =
          _state.value.copy(
            isBuffering = buffering,
            isPlaying = if (ended) false else _state.value.isPlaying,
            playbackCompletedCount =
              if (ended) _state.value.playbackCompletedCount + 1
              else _state.value.playbackCompletedCount,
          )
      }

      override fun onPlayerError(error: PlaybackException) {
        _state.value =
          _state.value.copy(
            isPlaying = false,
            isBuffering = false,
            errorMessage = "تعذر تشغيل الصوت، تحقق من الاتصال بالإنترنت",
          )
      }
    }

  private fun withController(action: (MediaController) -> Unit) {
    val existing = controller
    if (existing != null) {
      action(existing)
      return
    }
    val token = SessionToken(context, ComponentName(context, SakinaAudioService::class.java))
    val future =
      controllerFuture
        ?: MediaController.Builder(context, token).buildAsync().also { controllerFuture = it }
    future.addListener(
      {
        val built = runCatching { future.get() }.getOrNull()
        if (built != null) {
          controller = built
          built.addListener(playerListener)
          action(built)
        }
      },
      ContextCompat.getMainExecutor(context),
    )
  }

  fun playStream(url: String, title: String, subtitle: String, isLiveStream: Boolean) {
    val speed = if (isLiveStream) 1.0f else _state.value.playbackSpeed
    val repeatOne = if (isLiveStream) false else _state.value.repeatOne
    _state.value =
      AudioPlaybackState(
        isVisible = true,
        isPlaying = true,
        isBuffering = true,
        isLiveStream = isLiveStream,
        title = title,
        subtitle = subtitle,
        currentUrl = url,
        positionMs = 0L,
        durationMs = 0L,
        playbackSpeed = speed,
        repeatOne = repeatOne,
        sleepTimerRemainingSec = _state.value.sleepTimerRemainingSec,
        errorMessage = null,
      )
    withController { player ->
      val metadata =
        MediaMetadata.Builder()
          .setTitle(title)
          .setArtist(subtitle)
          .build()
      val mediaItem =
        MediaItem.Builder()
          .setUri(Uri.parse(url))
          .setMediaMetadata(metadata)
          .build()
      player.setMediaItem(mediaItem)
      player.setPlaybackSpeed(speed)
      player.repeatMode = if (repeatOne) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
      player.prepare()
      player.play()
    }
  }

  fun togglePlayPause() {
    withController { player ->
      if (player.isPlaying) {
        player.pause()
      } else {
        if (player.playbackState == Player.STATE_IDLE && _state.value.currentUrl.isNotBlank()) {
          playStream(
            url = _state.value.currentUrl,
            title = _state.value.title,
            subtitle = _state.value.subtitle,
            isLiveStream = _state.value.isLiveStream,
          )
        } else {
          player.play()
        }
      }
    }
  }

  fun seekTo(positionMs: Long) {
    withController { player ->
      if (!_state.value.isLiveStream) {
        val dur = _state.value.durationMs
        val clamped =
          if (dur > 0L) positionMs.coerceIn(0L, dur) else positionMs.coerceAtLeast(0L)
        player.seekTo(clamped)
        _state.value = _state.value.copy(positionMs = clamped)
      }
    }
  }

  fun skipBy(deltaMs: Long) {
    if (_state.value.isLiveStream) return
    withController { player ->
      val current = player.currentPosition.coerceAtLeast(0L)
      val dur = player.duration.coerceAtLeast(0L)
      val target =
        if (dur > 0L) (current + deltaMs).coerceIn(0L, dur) else (current + deltaMs).coerceAtLeast(0L)
      player.seekTo(target)
      _state.value = _state.value.copy(positionMs = target)
    }
  }

  fun setSpeed(speed: Float) {
    val safeSpeed = speed.coerceIn(0.75f, 1.5f)
    _state.value = _state.value.copy(playbackSpeed = safeSpeed)
    if (!_state.value.isLiveStream) {
      withController { player -> player.setPlaybackSpeed(safeSpeed) }
    }
  }

  fun toggleRepeat() {
    if (_state.value.isLiveStream) return
    val next = !_state.value.repeatOne
    _state.value = _state.value.copy(repeatOne = next)
    withController { player ->
      player.repeatMode = if (next) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }
  }

  fun setSleepTimer(minutes: Int) {
    sleepTimerJob?.cancel()
    if (minutes <= 0) {
      _state.value = _state.value.copy(sleepTimerRemainingSec = 0)
      return
    }
    var remaining = minutes * 60
    _state.value = _state.value.copy(sleepTimerRemainingSec = remaining)
    sleepTimerJob =
      scope.launch {
        while (remaining > 0) {
          delay(1000L)
          remaining -= 1
          _state.value = _state.value.copy(sleepTimerRemainingSec = remaining)
        }
        controller?.pause()
        _state.value = _state.value.copy(sleepTimerRemainingSec = 0)
      }
  }

  fun stop() {
    stopProgressLoop()
    sleepTimerJob?.cancel()
    withController { player ->
      player.stop()
      player.clearMediaItems()
    }
    _state.value = AudioPlaybackState(isVisible = false)
  }

  private fun startProgressLoop() {
    progressJob?.cancel()
    progressJob =
      scope.launch {
        while (true) {
          val player = controller
          if (player != null) {
            val pos = player.currentPosition.coerceAtLeast(0L)
            val dur = player.duration.coerceAtLeast(0L)
            _state.value = _state.value.copy(positionMs = pos, durationMs = dur)
          }
          delay(500L)
        }
      }
  }

  private fun stopProgressLoop() {
    progressJob?.cancel()
    progressJob = null
  }

  fun release() {
    stopProgressLoop()
    sleepTimerJob?.cancel()
    controller?.removeListener(playerListener)
    controllerFuture?.let { MediaController.releaseFuture(it) }
    controllerFuture = null
    controller = null
  }
}
