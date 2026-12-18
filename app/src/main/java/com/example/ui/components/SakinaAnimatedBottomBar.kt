package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalReduceMotion
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.RoyalEmeraldSurface

data class AnimatedNavTabItem<T>(
  val key: T,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun <T> SakinaAnimatedBottomBar(
  items: List<AnimatedNavTabItem<T>>,
  selectedKey: T,
  isDarkTheme: Boolean,
  hapticsEnabled: Boolean,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (items.isEmpty()) return
  val reduceMotion = LocalReduceMotion.current
  val haptics = LocalHapticFeedback.current
  val selectedIndex = items.indexOfFirst { it.key == selectedKey }.coerceAtLeast(0)

  val capsuleBrush =
    if (isDarkTheme) {
      Brush.verticalGradient(listOf(Color(0xFF131D19), Color(0xFF0A110E), Color(0xFF060A08)))
    } else {
      Brush.verticalGradient(listOf(Color(0xFF0C523F), RoyalEmeraldMid, RoyalEmeraldDeep))
    }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 12.dp, vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = Color.Transparent,
      shadowElevation = 16.dp,
      modifier =
        Modifier.widthIn(max = 580.dp)
          .fillMaxWidth()
          .height(68.dp)
          .clip(RoundedCornerShape(28.dp))
          .background(capsuleBrush)
          .border(1.15.dp, SakinaGoldBorderBrush, RoundedCornerShape(28.dp)),
    ) {
      BoxWithConstraints(
        modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 6.dp),
      ) {
        val slotWidth = maxWidth / items.size
        val indicatorOffset by
          animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec =
              if (reduceMotion) tween(0)
              else spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
            label = "bottomBarPillOffset",
          )

        // Animated sliding emerald-gold pill with top luminous gold beam
        Box(
          modifier =
            Modifier.offset(x = indicatorOffset)
              .width(slotWidth)
              .fillMaxHeight()
              .padding(horizontal = 2.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(
                Brush.verticalGradient(
                  listOf(
                    GoldBright.copy(alpha = 0.26f),
                    RoyalEmeraldSurface.copy(alpha = 0.90f),
                    GoldCore.copy(alpha = 0.16f),
                  )
                )
              )
              .border(1.dp, GoldBright.copy(alpha = 0.62f), RoundedCornerShape(20.dp)),
          contentAlignment = Alignment.TopCenter,
        ) {
          Box(
            modifier =
              Modifier.padding(top = 2.dp)
                .width(28.dp)
                .height(2.8.dp)
                .clip(CircleShape)
                .background(GoldBright)
          )
        }

        Row(
          modifier = Modifier.fillMaxSize(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          items.forEach { item ->
            val selected = item.key == selectedKey
            val interactionSource = remember { MutableInteractionSource() }
            val iconScale by
              animateFloatAsState(
                targetValue =
                  when {
                    reduceMotion -> 1f
                    selected -> 1.16f
                    else -> 0.96f
                  },
                animationSpec =
                  if (reduceMotion) tween(0)
                  else spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
                label = "bottomNavIconScale_${item.testTag}",
              )
            val tint by
              animateColorAsState(
                targetValue = if (selected) GoldBright else Color(0xFFAAC0B7),
                animationSpec = tween(durationMillis = if (reduceMotion) 0 else 200, easing = FastOutSlowInEasing),
                label = "bottomNavTint_${item.testTag}",
              )

            Column(
              modifier =
                Modifier.weight(1f)
                  .fillMaxHeight()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(20.dp))
                  .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                  ) {
                    if (!selected && hapticsEnabled) {
                      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onSelect(item.key)
                  }
                  .testTag(item.testTag),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Box(contentAlignment = Alignment.Center) {
                if (selected) {
                  Box(
                    modifier =
                      Modifier.size(28.dp)
                        .clip(CircleShape)
                        .background(GoldBright.copy(alpha = 0.14f))
                  )
                }
                Icon(
                  imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                  contentDescription = item.label,
                  tint = tint,
                  modifier = Modifier.size(22.dp).scale(iconScale),
                )
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = item.label,
                fontSize = if (selected) 11.sp else 10.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}
