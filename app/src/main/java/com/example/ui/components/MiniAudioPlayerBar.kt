package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.designsystem.AudioWaveformBars
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniAudioPlayerBar(
  audioState: AudioPlaybackState,
  onTogglePlayPause: () -> Unit,
  onSeek: (Long) -> Unit,
  onSkipBy: (Long) -> Unit,
  onSelectSpeed: (Float) -> Unit,
  onToggleRepeat: () -> Unit,
  onSelectSleepTimer: (Int) -> Unit,
  onStop: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!audioState.isVisible) return

  var showExpandedSheet by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = RoyalEmeraldDeep,
    tonalElevation = 8.dp,
    shadowElevation = 8.dp,
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 6.dp)
        .border(1.1.dp, SakinaGoldBorderBrush, RoundedCornerShape(24.dp))
        .clip(RoundedCornerShape(24.dp))
        .clickable { showExpandedSheet = true },
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(CircleShape)
              .background(Color(0x33C8A252))
              .border(1.dp, GoldBright, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          if (audioState.isBuffering) {
            CircularProgressIndicator(
              color = GoldBright,
              strokeWidth = 2.dp,
              modifier = Modifier.size(20.dp),
            )
          } else {
            AudioWaveformBars(
              isPlaying = audioState.isPlaying,
              barColor = GoldBright,
              barCount = 4,
              maxHeight = 18.dp,
            )
          }
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = audioState.title,
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFFF9F3E3),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          val extraInfo =
            buildString {
              append(audioState.errorMessage ?: audioState.subtitle)
              if (audioState.sleepTimerRemainingSec > 0) {
                append(" • مؤقت ${formatDuration(audioState.sleepTimerRemainingSec * 1000L)}")
              }
            }
          Text(
            text = extraInfo,
            style = MaterialTheme.typography.labelSmall,
            color =
              if (audioState.errorMessage != null) MaterialTheme.colorScheme.error
              else GoldBright.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        IconButton(
          onClick = onTogglePlayPause,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("mini_player_toggle"),
        ) {
          Box(
            modifier =
              Modifier.size(36.dp)
                .clip(CircleShape)
                .background(GoldBright),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector =
                if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
              contentDescription =
                stringResource(
                  if (audioState.isPlaying) R.string.mini_player_pause
                  else R.string.mini_player_play
                ),
              tint = RoyalEmeraldDeep,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        IconButton(
          onClick = onStop,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("mini_player_stop"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = stringResource(R.string.mini_player_stop),
            tint = Color(0xFFD5E3DD),
          )
        }
      }

      if (!audioState.isLiveStream && audioState.durationMs > 0L) {
        val ratio =
          (audioState.positionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
        Slider(
          value = ratio,
          onValueChange = { frac -> onSeek((frac * audioState.durationMs).toLong()) },
          colors =
            SliderDefaults.colors(
              thumbColor = GoldBright,
              activeTrackColor = GoldCore,
              inactiveTrackColor = Color(0x33FFFFFF),
            ),
          modifier = Modifier.fillMaxWidth().height(26.dp),
        )
      }
    }
  }

  if (showExpandedSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showExpandedSheet = false },
      sheetState = sheetState,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier =
            Modifier.size(72.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          AudioWaveformBars(
            isPlaying = audioState.isPlaying,
            barColor = MaterialTheme.colorScheme.primary,
            barCount = 6,
            maxHeight = 32.dp,
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = audioState.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = audioState.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }

        if (!audioState.isLiveStream && audioState.durationMs > 0L) {
          val ratio =
            (audioState.positionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
          Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
              value = ratio,
              onValueChange = { frac -> onSeek((frac * audioState.durationMs).toLong()) },
              modifier = Modifier.fillMaxWidth(),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = formatDuration(audioState.positionMs),
                style = MaterialTheme.typography.labelSmall,
              )
              Text(
                text = formatDuration(audioState.durationMs),
                style = MaterialTheme.typography.labelSmall,
              )
            }
          }
        }

        // Main transport controls
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          if (!audioState.isLiveStream) {
            IconButton(
              onClick = { onSkipBy(-15_000L) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Replay10, contentDescription = "رجوع ١٥ ثانية")
            }
          }

          FilledIconButton(
            onClick = onTogglePlayPause,
            colors =
              IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.size(64.dp),
          ) {
            Icon(
              imageVector =
                if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
              contentDescription = "تشغيل أو إيقاف",
              modifier = Modifier.size(34.dp),
            )
          }

          if (!audioState.isLiveStream) {
            IconButton(
              onClick = { onSkipBy(15_000L) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Forward10, contentDescription = "تقديم ١٥ ثانية")
            }

            IconButton(
              onClick = onToggleRepeat,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Filled.Repeat,
                contentDescription = "تكرار السورة",
                tint =
                  if (audioState.repeatOne) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        if (!audioState.isLiveStream) {
          HorizontalDivider()
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              Icons.Filled.Speed,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text("سرعة التلاوة:", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.width(4.dp))
            listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { spd ->
              FilterChip(
                selected = kotlin.math.abs(audioState.playbackSpeed - spd) < 0.05f,
                onClick = { onSelectSpeed(spd) },
                label = { Text("${spd}x") },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        HorizontalDivider()
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            Icons.Filled.Bedtime,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp),
          )
          Text("مؤقت النوم:", style = MaterialTheme.typography.labelLarge)
          listOf(0 to "إيقاف", 15 to "١٥د", 30 to "٣٠د", 60 to "٦٠د").forEach { (mins, label) ->
            val selected =
              if (mins == 0) audioState.sleepTimerRemainingSec == 0
              else audioState.sleepTimerRemainingSec > (mins - 15) * 60 &&
                audioState.sleepTimerRemainingSec <= mins * 60
            FilterChip(
              selected = selected,
              onClick = { onSelectSleepTimer(mins) },
              label = { Text(label) },
              modifier = Modifier.weight(1f),
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

private fun formatDuration(ms: Long): String {
  val totalSec = (ms / 1000L).coerceAtLeast(0L)
  val mins = totalSec / 60L
  val secs = totalSec % 60L
  return String.format(Locale.US, "%02d:%02d", mins, secs)
}
