package com.example.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonInk
import com.example.ui.theme.GoldCore
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.LocalSakinaDarkMode
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentCreamWarm
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.ParchmentMutedInk
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.RoyalEmeraldSurface
import kotlin.math.cos
import kotlin.math.sin

val SakinaGoldBorderBrush =
  Brush.linearGradient(
    colors =
      listOf(
        GoldBright,
        GoldCore.copy(alpha = 0.92f),
        GoldDeep.copy(alpha = 0.78f),
        GoldBright.copy(alpha = 0.85f),
      )
  )

val SakinaGoldPillBrush =
  Brush.horizontalGradient(
    colors = listOf(Color(0xFFF6DE96), GoldBright, GoldCore, GoldBright)
  )

val SakinaEmeraldGradientBrush =
  Brush.verticalGradient(
    colors = listOf(RoyalEmeraldSurface, RoyalEmeraldMid, RoyalEmeraldDeep)
  )

val SakinaParchmentBrush =
  Brush.verticalGradient(
    colors = listOf(Color(0xFFFFFDF8), ParchmentCream, ParchmentCreamWarm)
  )

val SakinaNightCardBrush =
  Brush.verticalGradient(
    colors = listOf(Color(0xFF141E1A), Color(0xFF0C1310), Color(0xFF070B09))
  )

@Composable
@ReadOnlyComposable
fun sakinaCardInk(): Color =
  if (LocalSakinaDarkMode.current) Color(0xFFF6F1E5) else ParchmentInk

@Composable
@ReadOnlyComposable
fun sakinaCardMutedInk(): Color =
  if (LocalSakinaDarkMode.current) Color(0xFFB7C8BF) else ParchmentMutedInk

@Composable
@ReadOnlyComposable
fun sakinaCardAccentInk(): Color =
  if (LocalSakinaDarkMode.current) GoldBright else RoyalEmeraldDeep

@Composable
fun SakinaEmeraldHeroCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 22.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val isDark = LocalSakinaDarkMode.current
  val shape = RoundedCornerShape(cornerRadius)
  val heroBrush =
    if (isDark) {
      Brush.linearGradient(
        colors = listOf(Color(0xFF15251F), Color(0xFF0B1411), Color(0xFF050807))
      )
    } else {
      Brush.linearGradient(
        colors = listOf(Color(0xFF12614B), RoyalEmeraldSurface, RoyalEmeraldMid, RoyalEmeraldDeep)
      )
    }
  val interactionSource = remember { MutableInteractionSource() }
  val baseModifier =
    modifier
      .fillMaxWidth()
      .clip(shape)
      .background(heroBrush)
      .border(width = 1.25.dp, brush = SakinaGoldBorderBrush, shape = shape)
      .let {
        if (onClick != null) {
          it.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = onClick,
          ).sakinaPressScale(interactionSource, pressedScale = 0.985f)
        } else it
      }

  Box(modifier = baseModifier) {
    // Soft ambient radial jewel glow + top champagne-gold crown reflection
    Box(
      modifier =
        Modifier.matchParentSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(GoldBright.copy(alpha = 0.13f), Color.Transparent, Color(0x24000000))
            )
          )
    )
    content()
  }
}

@Composable
fun SakinaParchmentCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 20.dp,
  showCornerArabesque: Boolean = true,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val isDark = LocalSakinaDarkMode.current
  val shape = RoundedCornerShape(cornerRadius)
  val interactionSource = remember { MutableInteractionSource() }
  val borderBrush =
    if (isDark) {
      Brush.linearGradient(
        listOf(GoldBright.copy(alpha = 0.52f), GoldCore.copy(alpha = 0.25f), GoldBright.copy(alpha = 0.42f))
      )
    } else {
      Brush.linearGradient(
        listOf(GoldCore.copy(alpha = 0.72f), GoldDeep.copy(alpha = 0.42f), GoldBright.copy(alpha = 0.65f))
      )
    }
  val baseModifier =
    modifier
      .fillMaxWidth()
      .clip(shape)
      .background(if (isDark) SakinaNightCardBrush else SakinaParchmentBrush)
      .border(width = 1.dp, brush = borderBrush, shape = shape)
      .let {
        if (onClick != null) {
          it.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = onClick,
          ).sakinaPressScale(interactionSource, pressedScale = 0.985f)
        } else it
      }

  Box(modifier = baseModifier) {
    if (isDark) {
      // Subtle top smoked glass specular sheen
      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.verticalGradient(
                listOf(Color(0x10FFFFFF), Color.Transparent, Color.Transparent)
              )
            )
      )
    }
    if (showCornerArabesque) {
      ParchmentArabesqueFrame(
        modifier = Modifier.matchParentSize(),
        accentColor = if (isDark) GoldBright.copy(alpha = 0.28f) else GoldDeep.copy(alpha = 0.34f),
      )
    }
    CompositionLocalProvider(LocalContentColor provides sakinaCardInk()) {
      content()
    }
  }
}

@Composable
fun ParchmentArabesqueFrame(
  modifier: Modifier = Modifier,
  accentColor: Color = GoldDeep.copy(alpha = 0.35f),
) {
  Canvas(modifier = modifier) {
    val inset = 8.dp.toPx()
    val cornerLen = 18.dp.toPx()
    val stroke = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)

    // Top-left & Top-right & Bottom-left & Bottom-right brackets
    val corners =
      listOf(
        Triple(Offset(inset, inset), Offset(inset + cornerLen, inset), Offset(inset, inset + cornerLen)),
        Triple(
          Offset(size.width - inset, inset),
          Offset(size.width - inset - cornerLen, inset),
          Offset(size.width - inset, inset + cornerLen),
        ),
        Triple(
          Offset(inset, size.height - inset),
          Offset(inset + cornerLen, size.height - inset),
          Offset(inset, size.height - inset - cornerLen),
        ),
        Triple(
          Offset(size.width - inset, size.height - inset),
          Offset(size.width - inset - cornerLen, size.height - inset),
          Offset(size.width - inset, size.height - inset - cornerLen),
        ),
      )

    corners.forEach { (origin, hEnd, vEnd) ->
      drawLine(accentColor, origin, hEnd, strokeWidth = stroke.width, cap = StrokeCap.Round)
      drawLine(accentColor, origin, vEnd, strokeWidth = stroke.width, cap = StrokeCap.Round)
      drawCircle(accentColor.copy(alpha = 0.55f), radius = 2.dp.toPx(), center = origin)
    }
  }
}

@Composable
fun SakinaGoldButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  cornerRadius: Dp = 18.dp,
  content: @Composable RowScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val shape = RoundedCornerShape(cornerRadius)
  Box(
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(shape)
        .background(
          brush =
            if (enabled) SakinaGoldPillBrush
            else Brush.horizontalGradient(listOf(Color(0xFF9C9076), Color(0xFF8C816B)))
        )
        .border(1.dp, GoldBright.copy(alpha = 0.7f), shape)
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = androidx.compose.material3.ripple(),
          onClick = onClick,
        )
        .sakinaPressScale(interactionSource)
        .padding(horizontal = 20.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    ProvideTextStyle(
      value = MaterialTheme.typography.titleSmall.copy(
        fontWeight = FontWeight.Bold,
        color = GoldButtonInk,
      )
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
      )
    }
  }
}

@Composable
fun GoldenScalesEmblem(
  modifier: Modifier = Modifier,
  goldColor: Color = GoldBright,
  darkGold: Color = GoldCore,
) {
  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val topY = size.height * 0.14f
    val barY = size.height * 0.30f
    val baseY = size.height * 0.86f
    val span = size.width * 0.32f

    // Pillar
    drawLine(
      color = goldColor,
      start = Offset(cx, topY),
      end = Offset(cx, baseY),
      strokeWidth = 3.2.dp.toPx(),
      cap = StrokeCap.Round,
    )
    // Crown finial
    drawCircle(color = goldColor, radius = 5.dp.toPx(), center = Offset(cx, topY))
    // Base pedestal
    drawLine(
      color = darkGold,
      start = Offset(cx - span * 0.6f, baseY),
      end = Offset(cx + span * 0.6f, baseY),
      strokeWidth = 4.5.dp.toPx(),
      cap = StrokeCap.Round,
    )
    // Balance beam
    drawLine(
      color = goldColor,
      start = Offset(cx - span, barY),
      end = Offset(cx + span, barY),
      strokeWidth = 3.dp.toPx(),
      cap = StrokeCap.Round,
    )
    // Two pans
    listOf(cx - span, cx + span).forEach { px ->
      val panY = size.height * 0.64f
      val panHalf = size.width * 0.13f
      drawLine(darkGold, Offset(px, barY), Offset(px - panHalf * 0.78f, panY), strokeWidth = 1.6.dp.toPx())
      drawLine(darkGold, Offset(px, barY), Offset(px + panHalf * 0.78f, panY), strokeWidth = 1.6.dp.toPx())
      val panPath =
        Path().apply {
          moveTo(px - panHalf, panY)
          quadraticTo(px, panY + size.height * 0.14f, px + panHalf, panY)
          close()
        }
      drawPath(panPath, color = goldColor)
    }
  }
}

@Composable
fun KaabaCompassEmblem(
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val cube = size.minDimension * 0.56f
    val half = cube / 2f

    // Glow
    drawCircle(
      brush = Brush.radialGradient(listOf(GoldBright.copy(alpha = 0.28f), Color.Transparent)),
      radius = size.minDimension * 0.5f,
      center = Offset(cx, cy),
    )

    // Kaaba dark obsidian body
    val bodyTop = cy - half * 0.9f
    drawRoundRect(
      color = Color(0xFF151716),
      topLeft = Offset(cx - half, bodyTop),
      size = Size(cube, cube * 0.96f),
      cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
    )
    // Gold Kiswah Hizam band
    drawRect(
      color = GoldBright,
      topLeft = Offset(cx - half, bodyTop + cube * 0.22f),
      size = Size(cube, cube * 0.12f),
    )
    // Gold door (Bab al-Kaaba)
    drawRect(
      color = GoldCore,
      topLeft = Offset(cx + half * 0.14f, bodyTop + cube * 0.44f),
      size = Size(cube * 0.22f, cube * 0.34f),
    )
    // Subtle gold border around Kaaba
    drawRoundRect(
      color = GoldCore.copy(alpha = 0.75f),
      topLeft = Offset(cx - half, bodyTop),
      size = Size(cube, cube * 0.96f),
      cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
      style = Stroke(width = 1.2.dp.toPx()),
    )
  }
}

@Composable
fun RoyalWoodenTasbihRing(
  currentCount: Int,
  target: Int,
  modifier: Modifier = Modifier,
) {
  val totalBeads = 33
  val activeBeadIndex =
    if (target > 0) ((currentCount % totalBeads.coerceAtLeast(1)))
    else (currentCount % totalBeads)

  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height * 0.455f
    val ringRadius = size.minDimension * 0.365f

    // Braided gold cord connecting all beads
    drawCircle(
      color = GoldCore.copy(alpha = 0.72f),
      radius = ringRadius,
      center = Offset(cx, cy),
      style = Stroke(width = 2.4.dp.toPx()),
    )

    // Soft ambient emerald-gold aura behind center medallion
    drawCircle(
      brush =
        Brush.radialGradient(
          listOf(GoldBright.copy(alpha = 0.16f), Color.Transparent)
        ),
      radius = ringRadius * 0.88f,
      center = Offset(cx, cy),
    )

    // Hanging Golden Tassel (الشُرّابة) at the 6 o'clock position
    val tasselTopY = cy + ringRadius + 7.dp.toPx()
    val tasselBottomY = (tasselTopY + 38.dp.toPx()).coerceAtMost(size.height - 4.dp.toPx())
    val knotRadius = 5.2.dp.toPx()

    // Golden bead cap & knot
    drawLine(
      color = GoldCore,
      start = Offset(cx, cy + ringRadius),
      end = Offset(cx, tasselTopY + knotRadius),
      strokeWidth = 3.dp.toPx(),
      cap = StrokeCap.Round,
    )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0xFFFFF0BA), GoldCore, GoldDeep),
          center = Offset(cx - knotRadius * 0.25f, tasselTopY - knotRadius * 0.25f),
          radius = knotRadius * 1.4f,
        ),
      radius = knotRadius,
      center = Offset(cx, tasselTopY),
    )

    // Fan of golden tassel threads
    val threadFanAngles = listOf(-18f, -11f, -4f, 4f, 11f, 18f)
    val threadLength = (tasselBottomY - tasselTopY).coerceAtLeast(14f)
    threadFanAngles.forEachIndexed { idx, deg ->
      val rad = Math.toRadians(90.0 + deg)
      val endX = cx + (threadLength * cos(rad)).toFloat()
      val endY = tasselTopY + (threadLength * sin(rad)).toFloat()
      drawLine(
        brush =
          Brush.linearGradient(
            colors =
              if (idx % 2 == 0) listOf(GoldBright, GoldCore, GoldDeep)
              else listOf(GoldCore, GoldBright, Color(0xFF8C6214)),
            start = Offset(cx, tasselTopY + knotRadius * 0.5f),
            end = Offset(endX, endY),
          ),
        start = Offset(cx, tasselTopY + knotRadius * 0.45f),
        end = Offset(endX, endY),
        strokeWidth = 2.1.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }

    // Draw beads starting from top (12 o'clock) clockwise
    for (i in 0 until totalBeads) {
      val angleRad = Math.toRadians((i * 360.0 / totalBeads) - 90.0)
      val bx = cx + (ringRadius * cos(angleRad)).toFloat()
      val by = cy + (ringRadius * sin(angleRad)).toFloat()
      val isDividerBead = i == 0 || i == 11 || i == 22
      val isCurrent = currentCount > 0 && i == activeBeadIndex
      val isCounted = currentCount > 0 && i < activeBeadIndex
      val beadRadius =
        when {
          isCurrent -> 11.2.dp.toPx()
          isDividerBead -> 9.6.dp.toPx()
          else -> 7.9.dp.toPx()
        }

      if (isCurrent) {
        drawCircle(
          brush = Brush.radialGradient(listOf(GoldBright.copy(alpha = 0.72f), Color.Transparent)),
          radius = beadRadius * 2.0f,
          center = Offset(bx, by),
        )
      }

      // Alternating champagne gold & royal emerald stones matching the editorial boards
      val beadBrush =
        when {
          isCurrent || isDividerBead ->
            Brush.radialGradient(
              colors = listOf(Color(0xFFFFF1BD), GoldBright, GoldDeep),
              center = Offset(bx - beadRadius * 0.3f, by - beadRadius * 0.3f),
              radius = beadRadius * 1.45f,
            )
          isCounted && i % 2 == 0 ->
            Brush.radialGradient(
              colors = listOf(Color(0xFF47B88E), Color(0xFF156A4D), Color(0xFF062C1E)),
              center = Offset(bx - beadRadius * 0.3f, by - beadRadius * 0.3f),
              radius = beadRadius * 1.45f,
            )
          isCounted ->
            Brush.radialGradient(
              colors = listOf(Color(0xFFFFE594), GoldCore, Color(0xFF7B5712)),
              center = Offset(bx - beadRadius * 0.3f, by - beadRadius * 0.3f),
              radius = beadRadius * 1.45f,
            )
          i % 3 == 0 ->
            Brush.radialGradient(
              colors = listOf(Color(0xFF8C6B29), Color(0xFF4C360E), Color(0xFF211604)),
              center = Offset(bx - beadRadius * 0.3f, by - beadRadius * 0.3f),
              radius = beadRadius * 1.45f,
            )
          else ->
            Brush.radialGradient(
              colors = listOf(Color(0xFF215D47), Color(0xFF0D3527), Color(0xFF041710)),
              center = Offset(bx - beadRadius * 0.3f, by - beadRadius * 0.3f),
              radius = beadRadius * 1.45f,
            )
        }

      drawCircle(
        brush = beadBrush,
        radius = beadRadius,
        center = Offset(bx, by),
      )
      // Specular glass highlight
      drawCircle(
        color = Color(0x55FFFFFF),
        radius = beadRadius * 0.27f,
        center = Offset(bx - beadRadius * 0.32f, by - beadRadius * 0.32f),
      )
    }
  }
}

/**
 * Calm editorial surface for reading-heavy screens (Azkar, Stories, Tafsir, Hadith),
 * replacing repetitive heavy green/gold boxes with clean breathable paper & muted slate.
 */
@Composable
fun SakinaQuietCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 18.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val isDark = LocalSakinaDarkMode.current
  val shape = RoundedCornerShape(cornerRadius)
  val interactionSource = remember { MutableInteractionSource() }
  val bgBrush =
    if (isDark) {
      Brush.verticalGradient(listOf(Color(0xFF101916), Color(0xFF0A100E)))
    } else {
      Brush.verticalGradient(listOf(Color(0xFFFFFEFA), Color(0xFFF9F4E8)))
    }
  val border = if (isDark) GoldBright.copy(alpha = 0.28f) else GoldCore.copy(alpha = 0.22f)
  val baseModifier =
    modifier
      .fillMaxWidth()
      .clip(shape)
      .background(bgBrush)
      .border(1.dp, border, shape)
      .let {
        if (onClick != null) {
          it.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = onClick,
          ).sakinaPressScale(interactionSource, pressedScale = 0.985f)
        } else it
      }

  Box(modifier = baseModifier) {
    CompositionLocalProvider(LocalContentColor provides sakinaCardInk()) {
      content()
    }
  }
}

@Composable
fun SakinaEditorialHeader(
  eyebrow: String,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalSakinaDarkMode.current
  Column(
    modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(
      text = eyebrow,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = if (isDark) GoldBright else GoldDeep,
    )
    Text(
      text = title,
      style = MaterialTheme.typography.headlineMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onBackground,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
fun SakinaSourceAttributionChip(
  sourceText: String,
  isScholarlyReviewed: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalSakinaDarkMode.current
  Surface(
    shape = RoundedCornerShape(50),
    color = if (isDark) Color(0x22C8A252) else Color(0x14075B46),
    modifier = modifier.border(0.8.dp, GoldCore.copy(alpha = 0.35f), RoundedCornerShape(50)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = if (isScholarlyReviewed) Icons.Outlined.Verified else Icons.Outlined.Info,
        contentDescription = null,
        tint = if (isDark) GoldBright else RoyalEmeraldDeep,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = sourceText,
        style = MaterialTheme.typography.labelSmall,
        color = if (isDark) Color(0xFFEBD9A5) else RoyalEmeraldDeep,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun SakinaEmptyState(
  icon: ImageVector,
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  SakinaQuietCard(modifier = modifier) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier.size(56.dp)
            .clip(CircleShape)
            .background(GoldCore.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = sakinaCardAccentInk(),
          modifier = Modifier.size(28.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = sakinaCardInk(),
        textAlign = TextAlign.Center,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = sakinaCardMutedInk(),
        textAlign = TextAlign.Center,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedButton(
          onClick = onAction,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text(actionLabel)
        }
      }
    }
  }
}

@Composable
fun SakinaErrorState(
  icon: ImageVector,
  title: String,
  details: String,
  retryLabel: String = "إعادة المحاولة",
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SakinaQuietCard(modifier = modifier) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(32.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = sakinaCardInk(),
        textAlign = TextAlign.Center,
      )
      Text(
        text = details,
        style = MaterialTheme.typography.bodySmall,
        color = sakinaCardMutedInk(),
        textAlign = TextAlign.Center,
      )
      Button(
        onClick = onRetry,
        modifier = Modifier.minimumInteractiveComponentSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
      ) {
        Text(retryLabel)
      }
    }
  }
}

