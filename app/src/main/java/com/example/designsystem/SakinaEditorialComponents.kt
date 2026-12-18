package com.example.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.LocalSakinaDarkMode
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.RoyalEmeraldSurface
import kotlin.math.roundToInt

enum class BookCoverPalette(
  val topColor: Color,
  val bottomColor: Color,
  val spineColor: Color,
  val accentColor: Color,
) {
  ROYAL_EMERALD(
    topColor = Color(0xFF0A4D39),
    bottomColor = Color(0xFF042218),
    spineColor = Color(0xFF031710),
    accentColor = GoldBright,
  ),
  ANTIQUE_GOLD_DARK(
    topColor = Color(0xFF19392C),
    bottomColor = Color(0xFF0B1E17),
    spineColor = Color(0xFF06110D),
    accentColor = GoldCore,
  ),
  MIDNIGHT_SAPPHIRE(
    topColor = Color(0xFF112C43),
    bottomColor = Color(0xFF071624),
    spineColor = Color(0xFF040D16),
    accentColor = GoldBright,
  ),
  WARM_MAHOGANY(
    topColor = Color(0xFF4C261A),
    bottomColor = Color(0xFF28120B),
    spineColor = Color(0xFF1A0A06),
    accentColor = GoldBright,
  ),
}

/**
 * Reusable Royal Editorial Section Header with clean hierarchy and optional trailing action.
 */
@Composable
fun SakinaSectionHeader(
  title: String,
  subtitle: String? = null,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalSakinaDarkMode.current
  Row(
    modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (!actionLabel.isNullOrBlank() && onAction != null) {
      TextButton(
        onClick = onAction,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = if (isDark) GoldBright else RoyalEmeraldMid,
        )
      }
    }
  }
}

/**
 * Unified Loading Skeleton Card for Loading states across tabs.
 */
@Composable
fun SakinaLoadingState(
  message: String = "جاري التحميل بهدوء...",
  cardCount: Int = 3,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalSakinaDarkMode.current
  val baseColor = if (isDark) Color(0xFF13201B) else Color(0xFFECE4D2)
  val highlight = if (isDark) Color(0xFF1D332B) else Color(0xFFF9F4E8)
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    repeat(cardCount.coerceIn(1, 5)) { idx ->
      ShimmerLoadingCard(
        baseColor = baseColor,
        highlightColor = highlight,
        height = if (idx == 0) 112.dp else 78.dp,
      )
    }
  }
}

/**
 * Ornate 3D-styled Islamic hardcover book card inspired by the Royal Sakina library boards.
 */
@Composable
fun SakinaEditorialBookCover(
  title: String,
  subtitle: String,
  palette: BookCoverPalette,
  badgeText: String? = null,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  height: Dp = 186.dp,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val shape = RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp, topEnd = 8.dp, bottomEnd = 8.dp)

  Box(
    modifier =
      modifier
        .height(height)
        .clip(shape)
        .background(Brush.verticalGradient(listOf(palette.topColor, palette.bottomColor)))
        .border(1.2.dp, palette.accentColor.copy(alpha = 0.72f), shape)
        .clickable(
          interactionSource = interactionSource,
          indication = androidx.compose.material3.ripple(),
          onClick = onClick,
        )
        .sakinaPressScale(interactionSource, pressedScale = 0.97f),
  ) {
    // Embossed Spine + Ornamental Double Gold Border + Center Medallion
    Canvas(modifier = Modifier.fillMaxSize()) {
      val spineW = 14.dp.toPx()
      // Right-hand Arabic book spine shadow
      drawRect(
        color = palette.spineColor,
        topLeft = Offset(size.width - spineW, 0f),
        size = Size(spineW, size.height),
      )
      drawLine(
        color = palette.accentColor.copy(alpha = 0.55f),
        start = Offset(size.width - spineW, 0f),
        end = Offset(size.width - spineW, size.height),
        strokeWidth = 1.dp.toPx(),
      )

      val leftMargin = 10.dp.toPx()
      val rightMargin = size.width - spineW - 8.dp.toPx()
      val topMargin = 10.dp.toPx()
      val bottomMargin = size.height - 10.dp.toPx()
      val frameW = (rightMargin - leftMargin).coerceAtLeast(10f)
      val frameH = (bottomMargin - topMargin).coerceAtLeast(10f)

      // Outer gilded rectangle
      drawRoundRect(
        color = palette.accentColor.copy(alpha = 0.68f),
        topLeft = Offset(leftMargin, topMargin),
        size = Size(frameW, frameH),
        cornerRadius = CornerRadius(10.dp.toPx()),
        style = Stroke(width = 1.1.dp.toPx()),
      )
      // Inner filigree rectangle
      drawRoundRect(
        color = palette.accentColor.copy(alpha = 0.34f),
        topLeft = Offset(leftMargin + 5.dp.toPx(), topMargin + 5.dp.toPx()),
        size = Size((frameW - 10.dp.toPx()).coerceAtLeast(4f), (frameH - 10.dp.toPx()).coerceAtLeast(4f)),
        cornerRadius = CornerRadius(7.dp.toPx()),
        style = Stroke(width = 0.8.dp.toPx()),
      )

      // Subtle diamond medallion behind title
      val cx = leftMargin + frameW / 2f
      val cy = size.height * 0.44f
      val r = (frameW * 0.30f).coerceAtMost(44.dp.toPx())
      val diamond =
        Path().apply {
          moveTo(cx, cy - r)
          lineTo(cx + r, cy)
          lineTo(cx, cy + r)
          lineTo(cx - r, cy)
          close()
        }
      drawPath(diamond, color = palette.accentColor.copy(alpha = 0.14f))
      drawPath(diamond, color = palette.accentColor.copy(alpha = 0.55f), style = Stroke(width = 1.dp.toPx()))
    }

    Column(
      modifier = Modifier.fillMaxSize().padding(start = 18.dp, end = 24.dp, top = 18.dp, bottom = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      if (!badgeText.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(50),
          color = palette.accentColor.copy(alpha = 0.18f),
          modifier = Modifier.border(0.7.dp, palette.accentColor.copy(alpha = 0.6f), RoundedCornerShape(50)),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = palette.accentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      } else {
        Spacer(modifier = Modifier.height(6.dp))
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = title,
          fontFamily = AmiriFontFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.titleLarge,
          color = palette.accentColor,
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFFE7DFCF),
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Box(
        modifier =
          Modifier.fillMaxWidth(0.55f)
            .height(2.dp)
            .clip(CircleShape)
            .background(palette.accentColor.copy(alpha = 0.45f)),
      )
    }
  }
}

/**
 * Editorial circular progress & worship summary card matching Sakina's luxury home dashboard.
 */
@Composable
fun SakinaWorshipProgressCard(
  progressPercent: Int,
  prayersDone: Int,
  azkarProgressLabel: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalSakinaDarkMode.current
  val safePercent = progressPercent.coerceIn(0, 100)
  val fraction = safePercent / 100f

  SakinaQuietCard(
    cornerRadius = 22.dp,
    onClick = onClick,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.size(70.dp)) {
        val trackColor = GoldCore.copy(alpha = 0.22f)
        val arcColor = if (isDark) GoldBright else RoyalEmeraldMid
        Canvas(modifier = Modifier.fillMaxSize()) {
          val strokeW = 7.dp.toPx()
          drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = strokeW, cap = StrokeCap.Round),
          )
          drawArc(
            brush = Brush.sweepGradient(listOf(arcColor, GoldCore, arcColor)),
            startAngle = -90f,
            sweepAngle = 360f * fraction,
            useCenter = false,
            style = Stroke(width = strokeW, cap = StrokeCap.Round),
          )
        }
        Text(
          text = "$safePercent%",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = sakinaCardAccentInk(),
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "تقدم عباداتك اليوم",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
          Text(
            text = "$prayersDone/٥ فروض",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardAccentInk(),
          )
        }
        LinearProgressIndicator(
          progress = { fraction },
          modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
          color = if (isDark) GoldBright else RoyalEmeraldMid,
          trackColor = GoldCore.copy(alpha = 0.20f),
        )
        Text(
          text = azkarProgressLabel,
          style = MaterialTheme.typography.labelSmall,
          color = sakinaCardMutedInk(),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun SakinaMetricTile(
  icon: ImageVector,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  SakinaQuietCard(cornerRadius = 18.dp, modifier = modifier) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = GoldCore,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = sakinaCardInk(),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = sakinaCardMutedInk(),
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
