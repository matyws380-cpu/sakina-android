package com.example.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream

object IslamicCardGenerator {

  fun shareCard(
    context: Context,
    title: String,
    mainText: String,
    sourceText: String,
  ) {
    val bitmap = renderCardBitmap(context, title, mainText, sourceText)
    val cardsDir = File(context.cacheDir, "cards").apply { mkdirs() }
    val outFile = File(cardsDir, "sakina_share_${System.currentTimeMillis()}.png")
    FileOutputStream(outFile).use { stream ->
      bitmap.compress(Bitmap.CompressFormat.PNG, 96, stream)
    }
    bitmap.recycle()

    val uri =
      FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        outFile,
      )

    val shareIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, "$mainText\n($sourceText)\n\nعبر تطبيق سكينة")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(Intent.createChooser(shareIntent, "مشاركة البطاقة الإسلامية"))
  }

  private fun renderCardBitmap(
    context: Context,
    title: String,
    mainText: String,
    sourceText: String,
  ): Bitmap {
    val width = 1080
    val height = 1350
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Deep Royal Emerald gradient matching Sakina visual system
    val bgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          LinearGradient(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            intArrayOf(
              Color.parseColor("#041D16"),
              Color.parseColor("#093B2C"),
              Color.parseColor("#0E4535"),
              Color.parseColor("#041D16"),
            ),
            null,
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // Soft radial emerald-gold aura behind central calligraphy
    val auraPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          RadialGradient(
            width / 2f,
            height * 0.44f,
            480f,
            intArrayOf(Color.parseColor("#2EE3BD5C"), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawCircle(width / 2f, height * 0.44f, 480f, auraPaint)

    // Brushed gold outer and inner ornamental frames
    val goldOuter =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4.5f
        shader =
          LinearGradient(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            Color.parseColor("#F0D48B"),
            Color.parseColor("#9C7628"),
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRoundRect(RectF(44f, 44f, width - 44f, height - 44f), 42f, 42f, goldOuter)

    val goldInner =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = Color.parseColor("#88C8A252")
      }
    canvas.drawRoundRect(RectF(66f, 66f, width - 66f, height - 66f), 32f, 32f, goldInner)

    // Double corner arabesque brackets
    val cornerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
        strokeCap = Paint.Cap.ROUND
        color = Color.parseColor("#F0D48B")
      }
    val inset = 86f
    val arm = 68f
    // Top-left
    canvas.drawLine(inset, inset, inset + arm, inset, cornerPaint)
    canvas.drawLine(inset, inset, inset, inset + arm, cornerPaint)
    // Top-right
    canvas.drawLine(width - inset, inset, width - inset - arm, inset, cornerPaint)
    canvas.drawLine(width - inset, inset, width - inset, inset + arm, cornerPaint)
    // Bottom-left
    canvas.drawLine(inset, height - inset, inset + arm, height - inset, cornerPaint)
    canvas.drawLine(inset, height - inset, inset, height - inset - arm, cornerPaint)
    // Bottom-right
    canvas.drawLine(width - inset, height - inset, width - inset - arm, height - inset, cornerPaint)
    canvas.drawLine(width - inset, height - inset, width - inset, height - inset - arm, cornerPaint)

    val amiriTypeface: Typeface =
      runCatching { ResourcesCompat.getFont(context, R.font.amiri) }.getOrNull() ?: Typeface.SERIF
    val cairoTypeface: Typeface =
      runCatching { ResourcesCompat.getFont(context, R.font.cairo) }.getOrNull() ?: Typeface.SANS_SERIF

    // Header badge
    val headerPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = cairoTypeface
        textSize = 38f
        color = Color.parseColor("#F0D48B")
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText("✦  $title  ✦", width / 2f, 170f, headerPaint)

    val linePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#99C8A252")
        strokeWidth = 2.5f
      }
    canvas.drawLine(250f, 208f, width - 250f, 208f, linePaint)

    // Main text centered in generous whitespace
    val fontSize =
      when {
        mainText.length < 90 -> 68f
        mainText.length < 180 -> 55f
        mainText.length < 320 -> 45f
        else -> 36f
      }
    val mainPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = amiriTypeface
        textSize = fontSize
        color = Color.parseColor("#FCF8EE")
      }
    val textWidth = width - 210
    val staticLayout =
      StaticLayout.Builder.obtain(mainText, 0, mainText.length, mainPaint, textWidth)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setLineSpacing(16f, 1.16f)
        .build()

    val centerAreaTop = 250f
    val centerAreaBottom = height - 295f
    val yOffset =
      (centerAreaTop + ((centerAreaBottom - centerAreaTop - staticLayout.height) / 2f))
        .coerceAtLeast(centerAreaTop)

    canvas.save()
    canvas.translate(105f, yOffset)
    staticLayout.draw(canvas)
    canvas.restore()

    // Source reference
    val sourcePaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = cairoTypeface
        textSize = 34f
        color = Color.parseColor("#F0D48B")
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(sourceText, width / 2f, height - 210f, sourcePaint)

    // Gold-bordered "سَكِينة" branding pill
    val pillRect = RectF(width / 2f - 255f, height - 154f, width / 2f + 255f, height - 90f)
    val pillBgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2AC8A252")
      }
    val pillBorderPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = Color.parseColor("#C8A252")
      }
    canvas.drawRoundRect(pillRect, 32f, 32f, pillBgPaint)
    canvas.drawRoundRect(pillRect, 32f, 32f, pillBorderPaint)

    val brandPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = cairoTypeface
        textSize = 27f
        color = Color.parseColor("#FDF8EC")
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText("سَكِينة • منصة إسلامية متكاملة", width / 2f, height - 112f, brandPaint)

    return bitmap
  }
}
