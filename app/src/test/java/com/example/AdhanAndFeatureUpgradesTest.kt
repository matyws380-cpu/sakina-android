package com.example

import com.example.adhan.AdhanOemReliabilityHelper
import com.example.adhan.DeviceOemFamily
import com.example.adhan.PrayerAlarmScheduler
import com.example.data.FullProphetsCatalog
import com.example.data.FullQuranicStoriesCatalog
import com.example.data.FullSahabaCatalog
import com.example.data.ProphetsSahabaRepository
import com.example.data.SeerahHistoryStoriesRepository
import com.example.domain.HijriCalendarHelper
import com.example.domain.SunnahCatalog
import com.example.model.PrayerTimeEntry
import com.example.model.PrayerType
import com.example.ui.SakinaUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdhanAndFeatureUpgradesTest {

  @Test
  fun autoKhushuOnPrayer_defaultsToEnabled() {
    val defaultState = SakinaUiState()
    assertTrue(
      "Auto Khushu on prayer must default to true",
      defaultState.persisted.autoKhushuOnPrayer,
    )
  }

  @Test
  fun computeUpcomingPrayerSlots_skipsSunriseDisabledAndPastAndReturnsUpToFive() {
    val now = 1_000_000_000L
    val today =
      listOf(
        PrayerTimeEntry(PrayerType.FAJR, "٠٥:٠٠ ص", now - 60_000L, false),
        PrayerTimeEntry(PrayerType.SUNRISE, "٠٦:٢٠ ص", now + 100_000L, false),
        PrayerTimeEntry(PrayerType.DHUHR, "١٢:٠٥ م", now + 200_000L, true),
        PrayerTimeEntry(PrayerType.ASR, "٠٣:٣٠ م", now + 300_000L, false), // disabled below
        PrayerTimeEntry(PrayerType.MAGHRIB, "٠٦:٠٠ م", now + 400_000L, false),
        PrayerTimeEntry(PrayerType.ISHA, "٠٧:٢٠ م", now + 500_000L, false),
      )
    val tomorrow =
      listOf(
        PrayerTimeEntry(PrayerType.FAJR, "٠٥:٠٠ ص", now + 600_000L, false),
        PrayerTimeEntry(PrayerType.DHUHR, "١٢:٠٥ م", now + 700_000L, false),
        PrayerTimeEntry(PrayerType.MAGHRIB, "٠٦:٠٠ م", now + 800_000L, false),
      )

    val slots =
      PrayerAlarmScheduler.computeUpcomingPrayerSlots(
        todayEntries = today,
        tomorrowEntries = tomorrow,
        disabledPrayerAlerts = setOf(PrayerType.ASR.name),
        nowMillis = now,
        maxCount = 5,
      )

    assertEquals(5, slots.size)
    assertEquals(
      listOf(
        PrayerType.DHUHR,
        PrayerType.MAGHRIB,
        PrayerType.ISHA,
        PrayerType.FAJR,
        PrayerType.DHUHR,
      ),
      slots.map { it.prayerType },
    )
    assertTrue(slots.zipWithNext().all { (a, b) -> a.triggerAtMillis < b.triggerAtMillis })
  }

  @Test
  fun computeNextIqamahTarget_selectsActiveEnteredPrayerBeforeNextPrayer() {
    val now = 2_000_000_000L
    val dhuhrTime = now - 5 * 60_000L // Dhuhr entered 5 min ago
    val asrTime = now + 180 * 60_000L
    val today =
      listOf(
        PrayerTimeEntry(PrayerType.DHUHR, "١٢:٠٠ م", dhuhrTime, false),
        PrayerTimeEntry(PrayerType.ASR, "٠٣:٣٠ م", asrTime, false),
      )

    val target =
      PrayerAlarmScheduler.computeNextIqamahTarget(
        todayEntries = today,
        tomorrowEntries = emptyList(),
        disabledPrayerAlerts = emptySet(),
        nowMillis = now,
        iqamahDelayMinutes = 15,
      )

    assertNotNull(target)
    assertEquals(PrayerType.DHUHR, target!!.prayerType)
    assertEquals(dhuhrTime + 15 * 60_000L, target.triggerAtMillis)
  }

  @Test
  fun oemFamilyDetection_identifiesMajorAndroidManufacturers() {
    assertEquals(DeviceOemFamily.XIAOMI, AdhanOemReliabilityHelper.detectOemFamily("Xiaomi", "Redmi"))
    assertEquals(DeviceOemFamily.XIAOMI, AdhanOemReliabilityHelper.detectOemFamily("Xiaomi", "POCO"))
    assertEquals(DeviceOemFamily.OPPO_REALME, AdhanOemReliabilityHelper.detectOemFamily("OPPO", "realme"))
    assertEquals(DeviceOemFamily.OPPO_REALME, AdhanOemReliabilityHelper.detectOemFamily("OnePlus", "OnePlus"))
    assertEquals(DeviceOemFamily.VIVO, AdhanOemReliabilityHelper.detectOemFamily("vivo", "iQOO"))
    assertEquals(DeviceOemFamily.HUAWEI, AdhanOemReliabilityHelper.detectOemFamily("HUAWEI", "HONOR"))
    assertEquals(DeviceOemFamily.SAMSUNG, AdhanOemReliabilityHelper.detectOemFamily("samsung", "samsung"))
    assertEquals(DeviceOemFamily.STANDARD, AdhanOemReliabilityHelper.detectOemFamily("Google", "Pixel"))
  }

  @Test
  fun fullStoriesAndBiographies_allExpandedWithRichDetailsAndLessons() {
    assertEquals(25, FullProphetsCatalog.prophets.size)
    assertEquals(25, ProphetsSahabaRepository.prophets.size)
    FullProphetsCatalog.prophets.forEach { prophet ->
      assertTrue("Prophet ${prophet.id} summary too short", prophet.summary.length >= 180)
      assertTrue("Prophet ${prophet.id} missing sourceRef", prophet.sourceRef.isNotBlank())
      assertTrue("Prophet ${prophet.id} missing lessons", prophet.lessons.isNotEmpty())
    }

    assertEquals(16, FullSahabaCatalog.sahaba.size)
    assertEquals(16, ProphetsSahabaRepository.sahaba.size)
    FullSahabaCatalog.sahaba.forEach { companion ->
      assertTrue("Companion ${companion.id} summary too short", companion.summary.length >= 180)
      assertTrue("Companion ${companion.id} missing sourceRef", companion.sourceRef.isNotBlank())
      assertTrue("Companion ${companion.id} missing lessons", companion.lessons.isNotEmpty())
    }

    assertEquals(10, SeerahHistoryStoriesRepository.seerahChapters.size)
    SeerahHistoryStoriesRepository.seerahChapters.forEach { chapter ->
      assertTrue("Seerah ${chapter.id} details too short", chapter.details.length >= 180)
      assertTrue("Seerah ${chapter.id} readingMinutes must be >= 4", chapter.readingMinutes >= 4)
    }

    assertEquals(12, FullQuranicStoriesCatalog.quranicStories12.size)
    assertEquals(12, SeerahHistoryStoriesRepository.quranicStories12.size)
    FullQuranicStoriesCatalog.quranicStories12.forEach { story ->
      assertTrue("Quran story ${story.id} summary too short", story.summary.length >= 180)
      assertTrue("Quran story ${story.id} missing surahRef", story.surahRef.isNotBlank())
      assertTrue("Quran story ${story.id} missing lessons", story.lessons.isNotEmpty())
    }
  }

  @Test
  fun hijriGregorianConverter_roundTripsAccuratelyAndFridaySunnahsAreDistinct() {
    val sampleGregorian = listOf(Triple(2025, 1, 1), Triple(2025, 6, 26), Triple(2026, 3, 20), Triple(2024, 12, 15))
    sampleGregorian.forEach { (y, m, d) ->
      val hijri = HijriCalendarHelper.convertGregorianToHijri(y, m, d)
      assertTrue(hijri.year in 1445..1448)
      assertTrue(hijri.month1Based in 1..12)
      assertTrue(hijri.day in 1..30)
      assertTrue(hijri.monthNameArabic.isNotBlank())
      assertTrue(hijri.weekdayArabic.isNotBlank())

      val backToGreg = HijriCalendarHelper.convertHijriToGregorian(hijri.year, hijri.month1Based, hijri.day)
      assertEquals(y, backToGreg.year)
      assertEquals(m, backToGreg.month1Based)
      assertEquals(d, backToGreg.day)
    }

    assertEquals(8, SunnahCatalog.fridaySunnahs.size)
    assertEquals(8, SunnahCatalog.fridaySunnahs.map { it.id }.toSet().size)
  }
}
