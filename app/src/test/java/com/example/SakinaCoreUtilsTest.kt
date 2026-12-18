package com.example

import com.example.core.ArabicTextNormalizer
import com.example.core.SakinaBackupManager
import com.example.data.DreamInterpretationRepository
import com.example.data.ExpandedHadithCatalog
import com.example.data.FatimiTasbihSequence
import com.example.data.FloatingDhikrCatalog
import com.example.data.FloatingDhikrMode
import com.example.data.IslamicQuizRepository
import com.example.data.QuizCategory
import com.example.data.QuranInsightsRepository
import com.example.domain.PrayerTimeCalculator
import com.example.model.CalculationMethod
import com.example.model.DreamAiAnalysisResult
import com.example.model.DreamCategory
import com.example.model.DreamJournalEntry
import com.example.model.PrayerType
import com.example.model.PresetCities
import com.example.model.QuranMushafIndex
import com.example.model.QuranRiwayah
import com.example.model.ThemeMode
import com.example.network.SakinaNetworkCache
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SakinaCoreUtilsTest {

  @Test
  fun arabicTextNormalizer_stripsDiacriticsAndUnifiesLetters() {
    val raw = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
    val normalized = ArabicTextNormalizer.normalizeForSearch(raw)
    assertEquals("بسم الله الرحمن الرحيم", normalized)

    assertEquals("الايمان والصلاه والموسسه", ArabicTextNormalizer.normalize("الإِيمَانُ وَالصَّلَاةُ وَالمُؤَسَّسَةُ"))
    assertTrue(ArabicTextNormalizer.matches("إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ", "الاعمال بالنيات"))
    assertFalse(ArabicTextNormalizer.matches("قُلْ هُوَ اللَّهُ أَحَدٌ", ""))
  }

  @Test
  fun arabicTextNormalizer_findMatchRanges_mapsBackToVocalizedText() {
    val original = "قُلْ هُوَ اللَّهُ أَحَدٌ"
    val ranges = ArabicTextNormalizer.findMatchRanges(original, "الله احد")
    assertEquals(1, ranges.size)
    val matchedSlice = original.substring(ranges.first().first, ranges.first().last + 1)
    assertTrue(matchedSlice.contains("الل"))
    assertTrue(matchedSlice.contains("د"))
  }

  @Test
  fun quranMushafIndex_resolvesPagesAndJuzCorrectly() {
    val page1 = QuranMushafIndex.getPageEntry(1)
    assertEquals(1, page1.surah)
    assertEquals(1, page1.juz)

    val page2 = QuranMushafIndex.getPageEntry(2)
    assertEquals(2, page2.surah)
    assertEquals(1, page2.verse)

    val lastPage = QuranMushafIndex.getPageEntry(604)
    assertTrue(lastPage.surah >= 112)
    assertEquals(30, lastPage.juz)

    assertEquals(1, QuranMushafIndex.findPageForVerse(1, 1))
    assertEquals(42, QuranMushafIndex.findPageForVerse(2, 255))
    assertEquals(604, QuranMushafIndex.findPageForVerse(114, 1))
  }

  @Test
  fun prayerTimeCalculator_appliesPerPrayerOffsets() {
    val cairo = PresetCities.findById("cairo")
    val cal =
      Calendar.getInstance(TimeZone.getTimeZone(cairo.timeZoneId)).apply {
        set(2026, Calendar.MAY, 15, 10, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }

    val baseline =
      PrayerTimeCalculator.calculateSchedule(
        city = cairo,
        method = CalculationMethod.EGYPTIAN,
        nowMillis = cal.timeInMillis,
      )

    val shifted =
      PrayerTimeCalculator.calculateSchedule(
        city = cairo,
        method = CalculationMethod.EGYPTIAN,
        nowMillis = cal.timeInMillis,
        offsetsMinutes = mapOf(PrayerType.FAJR.name to 5, PrayerType.MAGHRIB.name to -3),
      )

    val baseFajr = baseline.entries.first { it.type == PrayerType.FAJR }.timeMillis
    val shiftedFajr = shifted.entries.first { it.type == PrayerType.FAJR }.timeMillis
    assertEquals(5L * 60_000L, shiftedFajr - baseFajr)

    val baseMaghrib = baseline.entries.first { it.type == PrayerType.MAGHRIB }.timeMillis
    val shiftedMaghrib = shifted.entries.first { it.type == PrayerType.MAGHRIB }.timeMillis
    assertEquals(-3L * 60_000L, shiftedMaghrib - baseMaghrib)
  }

  @Test
  fun expandedHadithCatalog_topicsAndCuratedBooksWorkOffline() {
    assertEquals(16, ExpandedHadithCatalog.topics16.size)
    assertTrue(ExpandedHadithCatalog.matchesTopic("توضأ فأحسن الوضوء", "purity"))
    assertTrue(ExpandedHadithCatalog.curatedAhmadSelections.isNotEmpty())
    assertTrue(ExpandedHadithCatalog.curatedRiyadSelections.isNotEmpty())
    assertTrue(ExpandedHadithCatalog.curatedBulughSelections.isNotEmpty())
    assertTrue(ExpandedHadithCatalog.curatedAdabSelections.isNotEmpty())
  }

  @Test
  fun presetCities_defaultForTimeZoneAndNearestCity_resolveAccurately() {
    val (riyadhCity, riyadhMethod) = PresetCities.defaultForTimeZone("Asia/Riyadh")
    assertEquals("riyadh", riyadhCity.id)
    assertEquals(CalculationMethod.UMM_AL_QURA, riyadhMethod)

    val (dubaiCity, dubaiMethod) = PresetCities.defaultForTimeZone("Asia/Dubai")
    assertEquals("dubai", dubaiCity.id)
    assertEquals(CalculationMethod.UMM_AL_QURA, dubaiMethod)

    val (cairoCity, cairoMethod) = PresetCities.defaultForTimeZone("Africa/Cairo")
    assertEquals("cairo", cairoCity.id)
    assertEquals(CalculationMethod.EGYPTIAN, cairoMethod)

    val (_, isnaMethod) = PresetCities.defaultForTimeZone("America/New_York")
    assertEquals(CalculationMethod.ISNA, isnaMethod)

    val nearestMakkah = PresetCities.findNearestCity(21.4225, 39.8262)
    assertEquals("makkah", nearestMakkah.id)

    val nearestCairo = PresetCities.findNearestCity(30.05, 31.25)
    assertEquals("cairo", nearestCairo.id)
  }

  @Test
  fun islamicQuizRepository_providesVerifiedCategorizedQuestions() {
    val allQuestions = IslamicQuizRepository.forCategory(QuizCategory.ALL)
    assertTrue(allQuestions.size >= 20)

    QuizCategory.entries.forEach { category ->
      val items = IslamicQuizRepository.forCategory(category)
      assertTrue("Category ${category.name} should not be empty", items.isNotEmpty())
    }

    allQuestions.forEach { q ->
      assertEquals(4, q.options.size)
      assertTrue(q.correctIndex in 0..3)
      assertTrue(q.question.isNotBlank())
      assertTrue(q.explanation.isNotBlank())
      assertTrue(q.sourceRef.isNotBlank())
    }
  }

  @Test
  fun floatingDhikrCatalog_filtersByModeAndWrapsIndex() {
    assertEquals(FloatingDhikrCatalog.entries.size, FloatingDhikrCatalog.filterByMode(FloatingDhikrMode.ALL).size)

    val salawat = FloatingDhikrCatalog.filterByMode(FloatingDhikrMode.SALAWAT)
    assertTrue(salawat.isNotEmpty())
    assertTrue(salawat.all { it.mode == FloatingDhikrMode.SALAWAT })

    val (firstPick, nextIdx) = FloatingDhikrCatalog.pickAtIndex(FloatingDhikrMode.SALAWAT.id, salawat.size)
    assertEquals(salawat.first().id, firstPick.id)
    assertEquals(1 % salawat.size, nextIdx)
  }

  @Test
  fun quranInsightsRepository_resolvesExactAndSurahInsights() {
    val kursi = QuranInsightsRepository.findInsight(2, 255)
    assertNotNull(kursi)
    assertTrue(kursi!!.title.contains("آية الكرسي"))
    assertFalse(kursi.asbabAlNuzul.isNullOrBlank())

    val ikhlas = QuranInsightsRepository.findInsight(112, 1)
    assertNotNull(ikhlas)
    assertTrue(ikhlas!!.mutashabihat.isNotEmpty())

    val mulkFallback = QuranInsightsRepository.findInsight(67, 15)
    assertNotNull(mulkFallback)
    assertTrue(mulkFallback!!.title.contains("الملك"))
  }

  @Test
  fun sakinaPersistedStateAndFloatingDhikrModes_defaultValuesAreSafe() {
    val payload =
      com.example.core.SakinaBackupPayload(
        themeModeId = ThemeMode.DARK.id,
        calculationMethodId = CalculationMethod.EGYPTIAN.id,
        selectedCityId = "cairo",
        hapticsEnabled = true,
        reduceMotion = false,
        azkarFontSizeSp = 22,
        selectedRiwayahId = QuranRiwayah.HAFS_UTHMANI.id,
        lastReadSurah = 18,
        lastReadPage = 293,
        khatmaTargetDays = 30,
        userDisplayName = "",
        completedSurahs = setOf(1, 18),
        bookmarkedAyahs = setOf("2:255"),
        ayahNotes = emptyMap(),
        favoriteHadiths = emptySet(),
        favoriteStories = emptySet(),
        favoriteDuas = emptySet(),
        customTasbihDhikrs = emptyList(),
        tasbihTotalLifetime = 99L,
        dashboardCardOrder = emptyList(),
        hiddenDashboardCards = emptySet(),
        prayerOffsetsMinutes = mapOf("FAJR" to 2),
        disabledPrayerAlerts = emptySet(),
        floatingDhikrEnabled = true,
        floatingDhikrIntervalMinutes = 60,
        floatingDhikrMode = FloatingDhikrMode.SALAWAT.id,
        smartAzkarRemindersEnabled = false,
        seasonalRemindersEnabled = true,
        personalDuas = listOf("اللهم اغفر لي ولوالدي"),
        qadaPrayers = mapOf("FAJR" to 3, "ASR" to 1),
        qadaFastingDays = 5,
      )

    assertTrue(payload.floatingDhikrEnabled)
    assertEquals(60, payload.floatingDhikrIntervalMinutes)
    assertEquals(FloatingDhikrMode.SALAWAT, FloatingDhikrMode.fromId(payload.floatingDhikrMode))
    assertEquals(FloatingDhikrMode.ALL, FloatingDhikrMode.fromId("unknown_mode"))
    assertFalse(payload.smartAzkarRemindersEnabled)
    assertTrue(payload.seasonalRemindersEnabled)
    assertEquals(listOf("اللهم اغفر لي ولوالدي"), payload.personalDuas)
    assertEquals(3, payload.qadaPrayers["FAJR"])
    assertEquals(1, payload.qadaPrayers["ASR"])
    assertEquals(5, payload.qadaFastingDays)
  }

  @Test
  fun dreamInterpretationRepository_providesSymbolsEtiquetteAndOfflineMatching() {
    assertTrue(DreamInterpretationRepository.symbols.size >= 40)
    assertTrue(DreamInterpretationRepository.etiquetteRules.isNotEmpty())

    val kaabaHits = DreamInterpretationRepository.searchSymbols("الكعبة", DreamCategory.WORSHIP)
    assertTrue(kaabaHits.any { it.id == "kaaba" })

    val offline =
      DreamInterpretationRepository.analyzeOffline("رأيت أنني أصلي في الكعبة والمطر ينزل")
    assertEquals("رؤيا صالحة", offline.classification)
    assertTrue(offline.matchedSymbols.isNotEmpty())
    assertFalse(offline.isFromAi)
    assertTrue(offline.summary.isNotBlank())
    assertTrue(offline.etiquetteReminder.isNotBlank())
  }

  @Test
  fun dreamModelsAndDataSaver_defaultsAreValid() {
    val journal =
      DreamJournalEntry(
        id = "d1",
        title = "رؤيا طيبة",
        dreamText = "رأيت نوراً وبحراً هادئاً",
        interpretationSummary = "بشارة خير وسكينة",
        classification = "رؤيا صالحة",
        hijriDate = "١٤ رمضان ١٤٤٧",
        createdAtMillis = 123456L,
      )
    assertFalse(journal.isAiAssisted)

    val aiRes =
      DreamAiAnalysisResult(
        summary = "بشارة بالخير",
        classification = "رؤيا صالحة",
        matchedSymbols = listOf("النور" to "الهداية والسكينة"),
        practicalAdvice = "احمد الله",
        etiquetteReminder = "لا تحدث بها إلا من تحب",
        isFromAi = true,
      )
    assertFalse(aiRes.isFromCache)
    assertTrue(aiRes.isFromAi)
    assertTrue(SakinaNetworkCache.isDataSaverEnabled)
    assertTrue(DreamCategory.entries.size >= 6)
  }

  @Test
  fun fatimiTasbihSequence_rotates33_33_34Cleanly() {
    assertEquals(3, FatimiTasbihSequence.steps.size)
    assertEquals(33, FatimiTasbihSequence.steps[0].target)
    assertEquals(33, FatimiTasbihSequence.steps[1].target)
    assertEquals(34, FatimiTasbihSequence.steps[2].target)
    assertEquals(100, FatimiTasbihSequence.steps.sumOf { it.target })

    val step2 = FatimiTasbihSequence.nextStep("سبحان الله")
    assertEquals("الحمد لله", step2.dhikr)
    assertEquals(33, step2.target)

    val step3 = FatimiTasbihSequence.nextStep("الحمد لله")
    assertEquals("الله أكبر", step3.dhikr)
    assertEquals(34, step3.target)

    val wrapped = FatimiTasbihSequence.nextStep("الله أكبر")
    assertEquals("سبحان الله", wrapped.dhikr)
    assertEquals(33, wrapped.target)
  }

  @Test
  fun sakinaSpeechTemplates_andSoundBackupDefaults_areWellFormed() {
    assertTrue(com.example.audio.SakinaSpeechTemplates.STARTUP_SALAWAT.contains("النبي"))
    assertTrue(com.example.audio.SakinaSpeechTemplates.prePrayerReminderText("الفجر").contains("الفجر"))
    assertTrue(com.example.audio.SakinaSpeechTemplates.iqamahCallText("العصر").contains("إقامة صلاة العصر"))

    val payload =
      com.example.core.SakinaBackupPayload(
        themeModeId = ThemeMode.DARK.id,
        calculationMethodId = CalculationMethod.EGYPTIAN.id,
        selectedCityId = "cairo",
        hapticsEnabled = true,
        reduceMotion = false,
        azkarFontSizeSp = 22,
        selectedRiwayahId = QuranRiwayah.HAFS_UTHMANI.id,
        lastReadSurah = 1,
        lastReadPage = 1,
        khatmaTargetDays = 30,
        userDisplayName = "",
        completedSurahs = emptySet(),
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
      )
    assertTrue(payload.startupSalawatSoundEnabled)
    assertTrue(payload.dhikrSoundEnabled)
  }
}

