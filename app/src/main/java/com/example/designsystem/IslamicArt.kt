package com.example.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.core.LocalReduceMotion
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IslamicGeometricLattice(
  modifier: Modifier = Modifier,
  lineColor: Color = Color(0x26C6A15B),
  animateRotation: Boolean = true,
) {
  val reduceMotion = LocalReduceMotion.current
  val infinite = rememberInfiniteTransition(label = "islamicLattice")
  val driftAngle by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = if (!reduceMotion && animateRotation) 360f else 0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 65_000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "latticeDrift",
    )

  Canvas(modifier = modifier) {
    val step = 76.dp.toPx()
    val cols = (size.width / step).toInt() + 2
    val rows = (size.height / step).toInt() + 2
    val radius = step * 0.32f
    for (r in 0..rows) {
      for (c in 0..cols) {
        val cx = c * step + if (r % 2 == 1) step * 0.5f else 0f
        val cy = r * step
        rotate(degrees = driftAngle * 0.08f, pivot = Offset(cx, cy)) {
          drawEightPointStar(
            center = Offset(cx, cy),
            radius = radius,
            color = lineColor,
            strokeWidth = 1.dp.toPx(),
          )
        }
      }
    }
  }
}

@Composable
fun MosqueSkylineSilhouette(
  modifier: Modifier = Modifier,
  silhouetteColor: Color = Color(0x28C6A15B),
  accentColor: Color = Color(0x55F7E099),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val base = h * 0.92f

    // Central Dome
    val domeWidth = w * 0.28f
    val domeHeight = h * 0.42f
    val domeLeft = (w - domeWidth) / 2f
    val domePath =
      Path().apply {
        moveTo(domeLeft, base)
        lineTo(domeLeft, base - h * 0.16f)
        cubicTo(
          domeLeft,
          base - domeHeight,
          w / 2f - domeWidth * 0.15f,
          base - domeHeight - h * 0.12f,
          w / 2f,
          base - domeHeight - h * 0.16f,
        )
        cubicTo(
          w / 2f + domeWidth * 0.15f,
          base - domeHeight - h * 0.12f,
          domeLeft + domeWidth,
          base - domeHeight,
          domeLeft + domeWidth,
          base - h * 0.16f,
        )
        lineTo(domeLeft + domeWidth, base)
        close()
      }
    drawPath(domePath, color = silhouetteColor)

    // Left & Right Minarets
    listOf(w * 0.18f, w * 0.82f).forEach { mx ->
      val mw = 14.dp.toPx()
      drawRect(
        color = silhouetteColor,
        topLeft = Offset(mx - mw / 2f, h * 0.25f),
        size = Size(mw, base - h * 0.25f),
      )
      val cap =
        Path().apply {
          moveTo(mx - mw * 0.7f, h * 0.25f)
          lineTo(mx, h * 0.10f)
          lineTo(mx + mw * 0.7f, h * 0.25f)
          close()
        }
      drawPath(cap, color = silhouetteColor)
      drawCircle(
        color = accentColor,
        radius = 3.dp.toPx(),
        center = Offset(mx, h * 0.08f),
      )
    }

    // Horizon base bar
    drawLine(
      color = accentColor,
      start = Offset(w * 0.06f, base),
      end = Offset(w * 0.94f, base),
      strokeWidth = 1.5.dp.toPx(),
    )
  }
}

@Composable
fun GoldenLanternVector(
  modifier: Modifier = Modifier,
  goldColor: Color = Color(0xFFC6A15B),
  glowColor: Color = Color(0x55F7E099),
) {
  val reduceMotion = LocalReduceMotion.current
  val infinite = rememberInfiniteTransition(label = "lanternSway")
  val swayDeg by
    infinite.animateFloat(
      initialValue = if (reduceMotion) 0f else -3.5f,
      targetValue = if (reduceMotion) 0f else 3.5f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(2600),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "swayAngle",
    )

  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    rotate(degrees = swayDeg, pivot = Offset(cx, 0f)) {
      // Chain
      drawLine(
        color = goldColor,
        start = Offset(cx, 0f),
        end = Offset(cx, size.height * 0.22f),
        strokeWidth = 1.8.dp.toPx(),
      )
      // Glow halo
      drawCircle(
        brush = Brush.radialGradient(listOf(glowColor, Color.Transparent)),
        radius = size.minDimension * 0.42f,
        center = Offset(cx, size.height * 0.56f),
      )
      // Lantern crown
      val bodyTop = size.height * 0.26f
      val bodyBottom = size.height * 0.78f
      val halfW = size.width * 0.24f
      val bodyPath =
        Path().apply {
          moveTo(cx, bodyTop - size.height * 0.06f)
          lineTo(cx + halfW, bodyTop + size.height * 0.08f)
          lineTo(cx + halfW * 0.85f, bodyBottom)
          lineTo(cx - halfW * 0.85f, bodyBottom)
          lineTo(cx - halfW, bodyTop + size.height * 0.08f)
          close()
        }
      drawPath(bodyPath, color = goldColor, style = Stroke(width = 2.dp.toPx()))
      // Inner flame diamond
      val flame =
        Path().apply {
          moveTo(cx, bodyTop + size.height * 0.14f)
          lineTo(cx + halfW * 0.32f, size.height * 0.54f)
          lineTo(cx, bodyBottom - size.height * 0.08f)
          lineTo(cx - halfW * 0.32f, size.height * 0.54f)
          close()
        }
      drawPath(flame, color = goldColor.copy(alpha = 0.85f))
      // Base finial
      drawLine(
        color = goldColor,
        start = Offset(cx, bodyBottom),
        end = Offset(cx, size.height * 0.90f),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }
  }
}

@Composable
fun CrescentAndStarsIllustration(
  modifier: Modifier = Modifier,
  goldColor: Color = Color(0xFFC6A15B),
  emeraldTint: Color = Color(0xFF075B46),
) {
  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.36f

    drawCircle(
      brush = Brush.radialGradient(listOf(goldColor.copy(alpha = 0.22f), Color.Transparent)),
      radius = r * 1.45f,
      center = Offset(cx, cy),
    )

    // Crescent via path arc approximation
    val crescent =
      Path().apply {
        addArc(Rect(cx - r, cy - r, cx + r, cy + r), 40f, 280f)
        close()
      }
    drawPath(crescent, color = goldColor)
    drawCircle(
      color = emeraldTint,
      radius = r * 0.80f,
      center = Offset(cx + r * 0.28f, cy - r * 0.12f),
    )
    // Companion eight-point star
    drawEightPointStar(
      center = Offset(cx + r * 0.45f, cy - r * 0.20f),
      radius = r * 0.22f,
      color = goldColor,
      strokeWidth = 1.6.dp.toPx(),
    )
  }
}

@Composable
fun IslamicArchFrameBorder(
  modifier: Modifier = Modifier,
  borderColor: Color = Color(0x66C6A15B),
) {
  Canvas(modifier = modifier) {
    val stroke = Stroke(width = 1.5.dp.toPx())
    val inset = 8.dp.toPx()
    val archPath =
      Path().apply {
        moveTo(inset, size.height - inset)
        lineTo(inset, size.height * 0.32f)
        quadraticTo(size.width * 0.22f, inset, size.width * 0.5f, inset)
        quadraticTo(size.width * 0.78f, inset, size.width - inset, size.height * 0.32f)
        lineTo(size.width - inset, size.height - inset)
        close()
      }
    drawPath(archPath, color = borderColor, style = stroke)
  }
}

fun DrawScope.drawEightPointStar(
  center: Offset,
  radius: Float,
  color: Color,
  strokeWidth: Float,
) {
  val side = radius * 1.414f
  val topLeft = Offset(center.x - side / 2f, center.y - side / 2f)
  drawRect(
    color = color,
    topLeft = topLeft,
    size = Size(side, side),
    style = Stroke(width = strokeWidth),
  )
  rotate(degrees = 45f, pivot = center) {
    drawRect(
      color = color,
      topLeft = topLeft,
      size = Size(side, side),
      style = Stroke(width = strokeWidth),
    )
  }
}

fun DrawScope.drawMushafEmblem(
  center: Offset,
  radius: Float,
  gold: Color,
  ink: Color,
) {
  val pts = 12
  val path = Path()
  for (i in 0 until pts) {
    val angle = Math.toRadians((i * 360.0 / pts) - 90.0)
    val r = if (i % 2 == 0) radius else radius * 0.78f
    val x = center.x + (r * cos(angle)).toFloat()
    val y = center.y + (r * sin(angle)).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path, color = gold.copy(alpha = 0.25f))
  drawPath(path, color = gold, style = Stroke(width = 1.5.dp.toPx()))
  drawCircle(color = ink, radius = radius * 0.58f, center = center, style = Stroke(width = 1.dp.toPx()))
}
