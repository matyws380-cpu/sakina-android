package com.example.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.LocalReduceMotion
import kotlinx.coroutines.delay

fun Modifier.sakinaPressScale(
  interactionSource: MutableInteractionSource,
  pressedScale: Float = 0.97f,
): Modifier = composed {
  val reduceMotion = LocalReduceMotion.current
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (!reduceMotion && isPressed) pressedScale else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.72f),
      label = "sakinaPressScale",
    )
  this.scale(scale)
}

@Composable
fun StaggeredEntrance(
  index: Int,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val reduceMotion = LocalReduceMotion.current
  if (reduceMotion) {
    Box(modifier = modifier) { content() }
    return
  }

  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    delay((index.coerceIn(0, 8) * 35L))
    visible = true
  }

  AnimatedVisibility(
    visible = visible,
    enter =
      fadeIn(tween(durationMillis = 260, easing = FastOutSlowInEasing)) +
        slideInVertically(
          animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
          initialOffsetY = { it / 6 },
        ),
    modifier = modifier,
  ) {
    content()
  }
}

@Composable
fun AudioWaveformBars(
  isPlaying: Boolean,
  barColor: Color,
  modifier: Modifier = Modifier,
  barCount: Int = 5,
  maxHeight: Dp = 20.dp,
) {
  val reduceMotion = LocalReduceMotion.current
  val infinite = rememberInfiniteTransition(label = "audioWaveform")
  val phases =
    List(barCount) { i ->
      if (!isPlaying || reduceMotion) {
        remember(isPlaying) { mutableStateOf(if (isPlaying) 0.55f + (i % 2) * 0.25f else 0.22f) }
      } else {
        infinite.animateFloat(
          initialValue = 0.22f,
          targetValue = 1.0f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 420 + (i * 110), easing = FastOutSlowInEasing),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "wave_$i",
        )
      }
    }

  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(2.5.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    phases.forEach { fracState ->
      Box(
        modifier =
          Modifier.width(3.dp)
            .height(maxHeight * fracState.value.coerceIn(0.18f, 1f))
            .clip(RoundedCornerShape(50))
            .background(barColor)
      )
    }
  }
}

@Composable
fun ShimmerLoadingCard(
  baseColor: Color,
  highlightColor: Color,
  height: Dp = 84.dp,
  modifier: Modifier = Modifier,
) {
  val reduceMotion = LocalReduceMotion.current
  val alpha =
    if (reduceMotion) {
      0.5f
    } else {
      val infinite = rememberInfiniteTransition(label = "shimmer")
      infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
          ),
        label = "shimmerAlpha",
      ).value
    }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(height)
        .clip(RoundedCornerShape(18.dp))
        .background(
          Brush.horizontalGradient(
            listOf(
              baseColor.copy(alpha = alpha),
              highlightColor.copy(alpha = alpha * 0.85f),
              baseColor.copy(alpha = alpha),
            )
          )
        )
  )
}

object SakinaMotionSpecs {
  const val TAB_TRANSITION_MS = 240
  const val CARD_REVEAL_MS = 280
  const val COMPLETION_PULSE_MS = 320
}

@Composable
fun <T> SakinaSectionTransition(
  targetState: T,
  modifier: Modifier = Modifier,
  content: @Composable (T) -> Unit,
) {
  val reduceMotion = LocalReduceMotion.current
  if (reduceMotion) {
    Box(modifier = modifier) { content(targetState) }
    return
  }
  androidx.compose.animation.AnimatedContent(
    targetState = targetState,
    transitionSpec = {
      val initialIdx = (initialState as? Enum<*>)?.ordinal ?: 0
      val targetIdx = (this.targetState as? Enum<*>)?.ordinal ?: 0
      val forward = targetIdx >= initialIdx
      androidx.compose.animation.ContentTransform(
        targetContentEnter =
          fadeIn(tween(SakinaMotionSpecs.TAB_TRANSITION_MS, easing = FastOutSlowInEasing)) +
            androidx.compose.animation.slideInHorizontally(
              animationSpec = tween(SakinaMotionSpecs.TAB_TRANSITION_MS, easing = FastOutSlowInEasing),
              initialOffsetX = { if (forward) -it / 10 else it / 10 },
            ) +
            androidx.compose.animation.scaleIn(
              initialScale = 0.985f,
              animationSpec = tween(SakinaMotionSpecs.TAB_TRANSITION_MS, easing = FastOutSlowInEasing),
            ),
        initialContentExit =
          androidx.compose.animation.fadeOut(
            tween(SakinaMotionSpecs.TAB_TRANSITION_MS / 2, easing = FastOutSlowInEasing)
          ) +
            androidx.compose.animation.slideOutHorizontally(
              animationSpec = tween(SakinaMotionSpecs.TAB_TRANSITION_MS / 2, easing = FastOutSlowInEasing),
              targetOffsetX = { if (forward) it / 14 else -it / 14 },
            ),
      )
    },
    modifier = modifier,
    label = "sakinaSectionTransition",
  ) { state ->
    content(state)
  }
}

fun Modifier.sakinaSoftPulse(
  active: Boolean,
  pulseScale: Float = 1.03f,
): Modifier = composed {
  val reduceMotion = LocalReduceMotion.current
  val scale by
    animateFloatAsState(
      targetValue = if (!reduceMotion && active) pulseScale else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.6f),
      label = "sakinaSoftPulse",
    )
  this.scale(scale)
}

