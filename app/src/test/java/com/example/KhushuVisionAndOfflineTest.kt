package com.example

import com.example.khushu.DetectedWorshipObject
import com.example.khushu.OfflineWorshipVisionAnalyzer
import com.example.khushu.VerificationSource
import com.example.ui.SakinaUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KhushuVisionAndOfflineTest {

  private fun rgb(r: Int, g: Int, b: Int): Int =
    (0xFF shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)

  @Test
  fun offlineVision_rejectsDarkCoveredCameraFrame() {
    val size = 96
    val darkPixels = IntArray(size * size) { rgb(8, 8, 8) }
    val verdict = OfflineWorshipVisionAnalyzer.analyzePixels(darkPixels, size, size)
    assertFalse(verdict.verified)
    assertTrue(verdict.isDarkOrCovered)
    assertEquals(DetectedWorshipObject.NONE, verdict.detectedObject)
    assertEquals(VerificationSource.OFFLINE_VISION, verdict.source)
  }

  @Test
  fun offlineVision_rejectsFlatUniformWallOrScreenSpoof() {
    val size = 96
    val blankWall = IntArray(size * size) { rgb(210, 210, 210) }
    val wallVerdict = OfflineWorshipVisionAnalyzer.analyzePixels(blankWall, size, size)
    assertFalse(wallVerdict.verified)

    val glarePixels =
      IntArray(size * size) { idx ->
        val x = idx % size
        val y = idx / size
        if (x in 12..84 && y in 12..84) rgb(252, 252, 252) else rgb(35, 35, 35)
      }
    val spoofVerdict = OfflineWorshipVisionAnalyzer.analyzePixels(glarePixels, size, size)
    assertFalse(spoofVerdict.verified)
  }

  @Test
  fun offlineVision_detectsOpenMushafWithCreamParchmentAndArabicScriptRows() {
    val size = 96
    val mushafPixels =
      IntArray(size * size) { idx ->
        val x = idx % size
        val y = idx / size
        val isOrnateBorder =
          x in 6..9 || x in 86..89 || y in 6..9 || y in 86..89
        val isLineBand = (y in 16..78) && ((y - 16) % 6 < 3) && (x in 14..82)
        val isWordStroke = isLineBand && ((x * 3 + y) % 5 < 3)
        when {
          isOrnateBorder -> rgb(198, 152, 62) // ornate gold frame
          isWordStroke -> rgb(38, 32, 24) // dark ink calligraphy
          else -> rgb(236, 224, 194) // warm Mushaf parchment paper
        }
      }

    val verdict = OfflineWorshipVisionAnalyzer.analyzePixels(mushafPixels, size, size)
    assertTrue("Expected offline analyzer to verify synthetic Mushaf frame: ${verdict.reasonAr}", verdict.verified)
    assertEquals(DetectedWorshipObject.MUSHAF, verdict.detectedObject)
    assertEquals(VerificationSource.OFFLINE_VISION, verdict.source)
  }

  @Test
  fun offlineVision_detectsSymmetricWovenPrayerMat() {
    val size = 96
    val matPixels =
      IntArray(size * size) { idx ->
        val x = idx % size
        val y = idx / size
        val mirrorX = minOf(x, size - 1 - x)
        val isOuterBorder = mirrorX in 4..10 || y in 4..10 || y in 85..91
        val isGoldMotif = (mirrorX + y) % 7 == 0 && (mirrorX in 12..44)
        val isWeaveDiamond = ((mirrorX / 4) + (y / 4)) % 2 == 0
        when {
          isOuterBorder && (x + y) % 2 == 0 -> rgb(208, 168, 72) // gold woven trim
          isOuterBorder -> rgb(142, 32, 42) // crimson border
          isGoldMotif -> rgb(214, 178, 86) // warm mihrab detail
          isWeaveDiamond -> rgb(14, 96, 68) // deep emerald rug weave
          else -> rgb(24, 128, 92) // alternating emerald weave
        }
      }

    val verdict = OfflineWorshipVisionAnalyzer.analyzePixels(matPixels, size, size)
    assertTrue("Expected offline analyzer to verify synthetic Prayer Mat frame: ${verdict.reasonAr}", verdict.verified)
    assertEquals(DetectedWorshipObject.PRAYER_MAT, verdict.detectedObject)
    assertEquals(VerificationSource.OFFLINE_VISION, verdict.source)
  }

  @Test
  fun coreKhushuMode_isAlwaysAutoEnabledWithBlockAll() {
    val defaults = SakinaUiState().persisted
    assertTrue(defaults.autoKhushuOnPrayer)
    assertTrue(defaults.khushuBlockAllMode)
  }
}
