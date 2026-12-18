package com.example

import com.example.audio.SakinaSpeechTemplates
import com.example.core.SakinaBackupPayload
import com.example.data.HajjUmrahAndKidsCatalog
import com.example.domain.PrayerTimeCalculator
import com.example.model.CalculationMethod
import com.example.model.PresetCities
import com.example.model.QuranRiwayah
import com.example.model.ThemeMode
import com.example.ui.SakinaUiState
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UserUpgradesVerificationTest {

  @Test
  fun prayerSchedule_computesImsakAndIslamicMidnight() {
    val makkah = PresetCities.findById("makkah")
    val cal =
      Calendar.getInstance(TimeZone.getTimeZone(makkah.timeZoneId)).apply {
        set(2026, Calendar.MAY, 1, 10, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val schedule =
      PrayerTimeCalculator.calculateSchedule(
        city = makkah,
        method = CalculationMethod.UMM_AL_QURA,
        nowMillis = cal.timeInMillis,
      )
    assertTrue("Imsak time should be populated", schedule.imsakFormattedTime.isNotBlank())
    assertTrue("Islamic midnight time should be populated", schedule.midnightFormattedTime.isNotBlank())
  }

  @Test
  fun startupSalawatPhrases_areRichAuthenticAndVaried() {
    val p0 = SakinaSpeechTemplates.pickStartupSalawatPhrase(0L)
    val p1 = SakinaSpeechTemplates.pickStartupSalawatPhrase(60_000L)
    assertTrue(p0.contains("صَلِّ") || p0.contains("صلِّ"))
    assertTrue(p1.contains("محمد"))
    assertTrue(SakinaSpeechTemplates.STARTUP_SALAWAT.contains("النبي"))
  }

  @Test
  fun hajjUmrahAndKidsCatalog_hasCompleteAuthenticContent() {
    assertEquals(5, HajjUmrahAndKidsCatalog.umrahSteps.size)
    assertEquals(5, HajjUmrahAndKidsCatalog.hajjSteps.size)
    assertEquals(7, HajjUmrahAndKidsCatalog.tawafLaps.size)
    assertTrue(HajjUmrahAndKidsCatalog.kidsLessons.size >= 8)

    HajjUmrahAndKidsCatalog.umrahSteps.forEach { step ->
      assertTrue(step.title.isNotBlank())
      assertTrue(step.authenticDhikr.isNotBlank())
      assertTrue(step.reference.isNotBlank())
    }
    HajjUmrahAndKidsCatalog.kidsLessons.forEach { lesson ->
      assertTrue(lesson.arabicText.isNotBlank())
      assertTrue(lesson.explanationForKids.isNotBlank())
      assertTrue(lesson.rewardStars >= 1)
    }
  }

  @Test
  fun persistedStateAndBackupPayload_trackFajrMuezzinAndReadQuranPages() {
    val state =
      SakinaUiState().persisted.copy(
        fajrMuezzinId = "mishary",
        readQuranPages = setOf(1, 2, 42, 604),
        kidsCompletedLessonIds = setOf("kid_basmala", "kid_parents"),
      )
    assertEquals("mishary", state.fajrMuezzinId)
    assertEquals(4, state.readQuranPages.size)
    assertTrue(state.kidsCompletedLessonIds.contains("kid_parents"))

    val payload =
      SakinaBackupPayload(
        themeModeId = ThemeMode.DARK.id,
        calculationMethodId = CalculationMethod.EGYPTIAN.id,
        selectedCityId = "cairo",
        hapticsEnabled = true,
        reduceMotion = false,
        azkarFontSizeSp = 22,
        selectedRiwayahId = QuranRiwayah.HAFS_UTHMANI.id,
        lastReadSurah = 1,
        lastReadPage = 42,
        khatmaTargetDays = 30,
        userDisplayName = "",
        completedSurahs = setOf(1),
        bookmarkedAyahs = emptySet(),
        ayahNotes = emptyMap(),
        favoriteHadiths = emptySet(),
        favoriteStories = emptySet(),
        favoriteDuas = emptySet(),
        customTasbihDhikrs = emptyList(),
        tasbihTotalLifetime = 0L,
        dashboardCardOrder = emptyList(),
        hiddenDashboardCards = emptySet(),
        prayerOffsetsMinutes = emptyMap(),
        disabledPrayerAlerts = emptySet(),
        fajrMuezzinId = state.fajrMuezzinId,
        readQuranPages = state.readQuranPages,
      )
    assertEquals("mishary", payload.fajrMuezzinId)
    assertEquals(setOf(1, 2, 42, 604), payload.readQuranPages)
  }
}
