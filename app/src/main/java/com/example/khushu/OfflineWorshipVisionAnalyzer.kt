package com.example.khushu

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

enum class DetectedWorshipObject(val arabicName: String) {
  NONE("غير محدد"),
  MUSHAF("المصحف الشريف"),
  PRAYER_MAT("المُصلّية (سجادة الصلاة)"),
}

enum class VerificationSource(val arabicBadge: String) {
  AI_CLOUD("تحقق الذكاء الاصطناعي"),
  OFFLINE_VISION("التحقق الذكي بدون إنترنت"),
}

data class WorshipVisionVerdict(
  val verified: Boolean,
  val detectedObject: DetectedWorshipObject,
  val confidence: Float,
  val source: VerificationSource,
  val reasonAr: String,
  val isScreenSpoof: Boolean = false,
  val isDarkOrCovered: Boolean = false,
)

/**
 * Multi-stage offline computer-vision analyzer ("نظام التحقق بدون إنترنت").
 * Runs 100% locally on pixel matrices without network calls:
 * 1. Illumination & dynamic-range gate (rejects covered lens / blank walls / darkness).
 * 2. Specular backlight glare gate (flags flat bright LCD/OLED screen spoofs).
 * 3. Mushaf classifier (parchment/paper chromatic ratio + Arabic script row periodicity + ornate cover motifs).
 * 4. Prayer Mat classifier (woven warp/weft edge density + quadrant continuity + Islamic rug palette + lateral symmetry).
 */
object OfflineWorshipVisionAnalyzer {

  private const val ANALYSIS_GRID = 96

  fun downscaleForVerification(source: Bitmap, maxDimension: Int = 960): Bitmap {
    val w = source.width
    val h = source.height
    if (w <= maxDimension && h <= maxDimension) return source
    val scale = maxDimension.toFloat() / max(w, h).toFloat()
    val targetW = max(1, (w * scale).toInt())
    val targetH = max(1, (h * scale).toInt())
    return Bitmap.createScaledBitmap(source, targetW, targetH, true)
  }

  fun analyzeBitmap(bitmap: Bitmap): WorshipVisionVerdict {
    val scaled = Bitmap.createScaledBitmap(bitmap, ANALYSIS_GRID, ANALYSIS_GRID, true)
    val pixels = IntArray(ANALYSIS_GRID * ANALYSIS_GRID)
    scaled.getPixels(pixels, 0, ANALYSIS_GRID, 0, 0, ANALYSIS_GRID, ANALYSIS_GRID)
    if (scaled !== bitmap) {
      scaled.recycle()
    }
    return analyzePixels(pixels, ANALYSIS_GRID, ANALYSIS_GRID)
  }

  /**
   * Fast pre-flight gate before sending images to online Gemini Vision so pitch-black or
   * lens-covered captures fail instantaneously without unnecessary bandwidth.
   */
  fun checkQualityGate(bitmap: Bitmap): WorshipVisionVerdict? {
    val verdict = analyzeBitmap(bitmap)
    return if (verdict.isDarkOrCovered) verdict else null
  }

  fun analyzePixels(argb: IntArray, width: Int, height: Int): WorshipVisionVerdict {
    if (width < 16 || height < 16 || argb.size < width * height) {
      return WorshipVisionVerdict(
        verified = false,
        detectedObject = DetectedWorshipObject.NONE,
        confidence = 0f,
        source = VerificationSource.OFFLINE_VISION,
        reasonAr = "تعذر قراءة الصورة من الكاميرا، أعد المحاولة.",
        isDarkOrCovered = true,
      )
    }

    val total = width * height
    val lum = FloatArray(total)
    val sat = FloatArray(total)

    var lumSum = 0.0
    var satSum = 0.0
    var darkCount = 0
    var clippedWhiteCount = 0
    var paperPixelCount = 0
    var ornateGoldCount = 0
    var prayerPaletteCount = 0

    for (i in 0 until total) {
      val c = argb[i]
      val r = (c ushr 16) and 0xFF
      val g = (c ushr 8) and 0xFF
      val b = c and 0xFF

      val y = 0.299f * r + 0.587f * g + 0.114f * b
      lum[i] = y
      lumSum += y

      val maxRgb = max(r, max(g, b))
      val minRgb = min(r, min(g, b))
      val s = if (maxRgb == 0) 0f else (maxRgb - minRgb).toFloat() / maxRgb.toFloat()
      sat[i] = s
      satSum += s

      if (y < 28f) darkCount++
      if (r > 244 && g > 244 && b > 244) clippedWhiteCount++

      // Mushaf cream / parchment / white printed paper detection
      val isCreamPaper =
        y in 135f..246f &&
          s < 0.34f &&
          r >= b - 8 &&
          abs(r - g) <= 40
      if (isCreamPaper) {
        paperPixelCount++
      }

      // Gold / amber illuminated border & leather embossing detection
      val isOrnateGold =
        r > 135 && g in 95..220 && b < 130 && (r - b) > 45 && s in 0.25f..0.85f
      if (isOrnateGold) {
        ornateGoldCount++
      }

      // Islamic prayer mat palette: emerald green, crimson/burgundy, navy blue, ochre gold, turquoise, warm beige weave
      val isEmerald = g > r + 14 && g >= b && g in 55..210
      val isBurgundy = r > g + 26 && r > b + 20 && r in 75..225
      val isNavyOrTeal = b > r + 16 && (b >= g || g > r + 10) && maxRgb in 55..215
      val isWarmRugBeige = y in 115f..220f && s in 0.16f..0.48f && r > b + 15
      if (isEmerald || isBurgundy || isNavyOrTeal || isWarmRugBeige || isOrnateGold) {
        prayerPaletteCount++
      }
    }

    val meanLum = (lumSum / total).toFloat()
    val meanSat = (satSum / total).toFloat()

    var lumVarSum = 0.0
    for (i in 0 until total) {
      val d = lum[i] - meanLum
      lumVarSum += d * d
    }
    val stdLum = sqrt(lumVarSum / total).toFloat()

    val darkRatio = darkCount.toFloat() / total.toFloat()
    val clippedRatio = clippedWhiteCount.toFloat() / total.toFloat()
    val paperRatio = paperPixelCount.toFloat() / total.toFloat()
    val goldRatio = ornateGoldCount.toFloat() / total.toFloat()
    val prayerPaletteRatio = prayerPaletteCount.toFloat() / total.toFloat()

    // Gate 1: Covered camera / pitch black / extremely uniform wall
    if (meanLum < 38f || darkRatio > 0.78f) {
      return WorshipVisionVerdict(
        verified = false,
        detectedObject = DetectedWorshipObject.NONE,
        confidence = 0f,
        source = VerificationSource.OFFLINE_VISION,
        reasonAr = "الإضاءة خافتة جداً أو العدسة مغطاة — وجّه الكاميرا في ضوء واضح نحو المصحف أو المصلّية.",
        isDarkOrCovered = true,
      )
    }

    if (stdLum < 12f) {
      return WorshipVisionVerdict(
        verified = false,
        detectedObject = DetectedWorshipObject.NONE,
        confidence = 0.1f,
        source = VerificationSource.OFFLINE_VISION,
        reasonAr = "لا تظهر تفاصيل واضحة لصفحات المصحف أو نسيج المصلّية؛ قرّب الكاميرا قليلاً.",
        isDarkOrCovered = true,
      )
    }

    // Compute spatial gradients & quadrant edge richness in central ROI (10%..90%)
    val xStart = (width * 0.10f).toInt().coerceAtLeast(1)
    val xEnd = (width * 0.90f).toInt().coerceAtMost(width - 2)
    val yStart = (height * 0.10f).toInt().coerceAtLeast(1)
    val yEnd = (height * 0.90f).toInt().coerceAtMost(height - 2)
    val midX = width / 2
    val midY = height / 2

    val quadEdges = IntArray(4)
    val quadCounts = IntArray(4)
    val rowHorizEdgeDensity = FloatArray(height)
    var strongEdges = 0
    var sampleCount = 0

    for (y in yStart until yEnd) {
      var rowEdgeSum = 0f
      for (x in xStart until xEnd) {
        val idx = y * width + x
        val gx = abs(lum[idx + 1] - lum[idx - 1])
        val gy = abs(lum[idx + width] - lum[idx - width])
        val grad = gx + gy
        rowEdgeSum += gx
        sampleCount++

        val qIdx = (if (y >= midY) 2 else 0) + (if (x >= midX) 1 else 0)
        quadCounts[qIdx]++
        if (grad > 28f) {
          strongEdges++
          quadEdges[qIdx]++
        }
      }
      val rowWidth = max(1, xEnd - xStart)
      rowHorizEdgeDensity[y] = rowEdgeSum / rowWidth.toFloat()
    }

    val centralEdgeDensity = strongEdges.toFloat() / max(1, sampleCount).toFloat()
    var activeQuadrants = 0
    for (q in 0 until 4) {
      val qDensity = quadEdges[q].toFloat() / max(1, quadCounts[q]).toFloat()
      if (qDensity >= 0.08f) activeQuadrants++
    }

    // Gate 2: Specular digital screen spoof check (unnatural flat washed-out screen glare)
    if (clippedRatio > 0.45f && meanSat < 0.09f && centralEdgeDensity < 0.14f) {
      return WorshipVisionVerdict(
        verified = false,
        detectedObject = DetectedWorshipObject.NONE,
        confidence = 0.2f,
        source = VerificationSource.OFFLINE_VISION,
        reasonAr = "يبدو أنك تصوّر شاشة مضيئة أو سطحاً أملس؛ يرجى تصوير المصحف أو المصلّية الحقيقية.",
        isScreenSpoof = true,
      )
    }

    // Arabic script row periodicity (count alternating peaks and valleys across central rows)
    var rowSum = 0f
    for (y in yStart until yEnd) rowSum += rowHorizEdgeDensity[y]
    val meanRowEdge = rowSum / max(1, yEnd - yStart).toFloat()

    var lineBandTransitions = 0
    var inPeakBand = false
    for (y in yStart until yEnd) {
      val v = rowHorizEdgeDensity[y]
      if (!inPeakBand && v > meanRowEdge * 1.18f && v > 7.5f) {
        inPeakBand = true
        lineBandTransitions++
      } else if (inPeakBand && v < meanRowEdge * 0.88f) {
        inPeakBand = false
      }
    }

    // Horizontal mirror symmetry (strong signal on woven prayer mat borders & mihrab arch)
    var symScoreSum = 0.0
    var symSamples = 0
    for (y in yStart until yEnd step 2) {
      for (dx in 4 until (width / 2 - 4) step 2) {
        val leftIdx = y * width + dx
        val rightIdx = y * width + (width - 1 - dx)
        val lumDiff = abs(lum[leftIdx] - lum[rightIdx]) / 255f
        val satDiff = abs(sat[leftIdx] - sat[rightIdx])
        val similarity = (1f - (lumDiff * 0.65f + satDiff * 0.35f)).coerceIn(0f, 1f)
        symScoreSum += similarity
        symSamples++
      }
    }
    val horizontalSymmetry = (symScoreSum / max(1, symSamples)).toFloat()

    // Compute calibrated confidence scores for Mushaf vs Prayer Mat
    var mushafScore = 0f
    if (paperRatio >= 0.24f) {
      mushafScore += (paperRatio.coerceAtMost(0.65f) / 0.65f) * 0.36f
    }
    if (lineBandTransitions >= 3) {
      mushafScore += (lineBandTransitions.coerceAtMost(10).toFloat() / 10f) * 0.40f
    }
    if (centralEdgeDensity in 0.10f..0.62f) {
      mushafScore += 0.16f
    }
    if (goldRatio >= 0.03f) {
      mushafScore += (goldRatio.coerceAtMost(0.18f) / 0.18f) * 0.14f
    }
    if (activeQuadrants >= 2 && stdLum >= 20f) {
      mushafScore += 0.08f
    }
    mushafScore = mushafScore.coerceIn(0f, 1f)

    var prayerMatScore = 0f
    if (activeQuadrants >= 3) {
      prayerMatScore += 0.22f
    }
    if (centralEdgeDensity >= 0.13f) {
      prayerMatScore += (centralEdgeDensity.coerceAtMost(0.45f) / 0.45f) * 0.30f
    }
    if (prayerPaletteRatio >= 0.18f) {
      prayerMatScore += (prayerPaletteRatio.coerceAtMost(0.65f) / 0.65f) * 0.26f
    }
    if (horizontalSymmetry >= 0.50f) {
      prayerMatScore += ((horizontalSymmetry - 0.42f) / 0.45f).coerceIn(0f, 1f) * 0.22f
    }
    if (meanSat >= 0.15f) {
      prayerMatScore += 0.10f
    }
    prayerMatScore = prayerMatScore.coerceIn(0f, 1f)

    val mushafQualified =
      mushafScore >= 0.56f &&
        ((paperRatio >= 0.25f && lineBandTransitions >= 4) ||
          (paperRatio >= 0.32f && goldRatio >= 0.05f && centralEdgeDensity >= 0.10f))

    val prayerMatQualified =
      prayerMatScore >= 0.58f &&
        activeQuadrants >= 3 &&
        centralEdgeDensity >= 0.14f &&
        (prayerPaletteRatio >= 0.20f || (meanSat >= 0.16f && horizontalSymmetry >= 0.54f))

    return when {
      mushafQualified && (!prayerMatQualified || mushafScore >= prayerMatScore) ->
        WorshipVisionVerdict(
          verified = true,
          detectedObject = DetectedWorshipObject.MUSHAF,
          confidence = mushafScore,
          source = VerificationSource.OFFLINE_VISION,
          reasonAr = "تم التعرّف محلياً بدون إنترنت على المصحف الشريف • فُتح القفل تقبّل الله طاعتك.",
        )

      prayerMatQualified ->
        WorshipVisionVerdict(
          verified = true,
          detectedObject = DetectedWorshipObject.PRAYER_MAT,
          confidence = prayerMatScore,
          source = VerificationSource.OFFLINE_VISION,
          reasonAr = "تم التعرّف محلياً بدون إنترنت على المصلّية (سجادة الصلاة) • تقبّل الله صلاتك.",
        )

      else ->
        WorshipVisionVerdict(
          verified = false,
          detectedObject = DetectedWorshipObject.NONE,
          confidence = max(mushafScore, prayerMatScore),
          source = VerificationSource.OFFLINE_VISION,
          reasonAr =
            "لم يتم التعرّف على مصحف أو مصلّية بوضوح؛ اجعل المصحف مفتوحاً أو المصلّية كاملةً داخل الإطار في إضاءة واضحة.",
        )
    }
  }
}
