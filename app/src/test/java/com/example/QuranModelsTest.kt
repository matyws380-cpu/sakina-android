package com.example

import com.example.adhan.AdhanMuezzinCatalog
import com.example.data.AllahNamesRepository
import com.example.data.HadithBookId
import com.example.data.ProphetsSahabaRepository
import com.example.data.RuqyahDuasRepository
import com.example.domain.SunnahCatalog
import com.example.model.MoshafInfo
import com.example.model.QuranRiwayah
import com.example.model.SurahCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranModelsTest {

  @Test
  fun surahCatalog_containsAll114Surahs() {
    assertEquals(114, SurahCatalog.all.size)
    assertEquals("الفاتحة", SurahCatalog.find(1).arabicName)
    assertEquals("الناس", SurahCatalog.find(114).arabicName)
  }

  @Test
  fun moshafUrlBuilder_padsSurahNumberTo3Digits() {
    val moshaf =
      MoshafInfo(
        id = 1,
        name = "حفص عن عاصم",
        server = "https://server8.mp3quran.net/afs",
        surahTotal = 114,
        availableSurahs = (1..114).toSet(),
      )
    assertEquals("https://server8.mp3quran.net/afs/001.mp3", moshaf.buildSurahUrl(1))
    assertEquals("https://server8.mp3quran.net/afs/018.mp3", moshaf.buildSurahUrl(18))
    assertEquals("https://server8.mp3quran.net/afs/114.mp3", moshaf.buildSurahUrl(114))
  }

  @Test
  fun riwayatList_includesHafsWarshQaloonDooriSoosi() {
    val ids = QuranRiwayah.entries.map { it.id }.toSet()
    assertEquals(
      setOf("hafs", "warsh", "qaloon", "doori", "soosi", "simple"),
      ids,
    )
  }

  @Test
  fun allahNames_containsAll99Names() {
    assertEquals(99, AllahNamesRepository.all.size)
    assertEquals("الله", AllahNamesRepository.all.first().name)
    assertEquals("الصبور", AllahNamesRepository.all.last().name)
  }

  @Test
  fun adhanMuezzins_andRuqyahAndSunnah_arePopulated() {
    assertTrue(AdhanMuezzinCatalog.list.size >= 6)
    assertTrue(AdhanMuezzinCatalog.findById("makkah").isBundledOffline)
    assertTrue(RuqyahDuasRepository.items.isNotEmpty())
    assertTrue(SunnahCatalog.dailyHabits.size >= 5)
  }

  @Test
  fun islamicLibrary_containsExpandedHadithBooksAndProphetsAndSahaba() {
    assertEquals(14, HadithBookId.entries.size)
    assertEquals(25, ProphetsSahabaRepository.prophets.size)
    assertTrue(ProphetsSahabaRepository.sahaba.size >= 16)
    assertTrue(ProphetsSahabaRepository.khatmQuranDua.isNotBlank())
    assertTrue(com.example.data.AzkarRepository.categories.size >= 15)
    assertTrue(RuqyahDuasRepository.categories.size >= 13)
    assertTrue(com.example.data.SeerahHistoryStoriesRepository.seerahChapters.size >= 10)
    assertTrue(com.example.data.SeerahHistoryStoriesRepository.quranicStories12.size >= 12)
    assertTrue(com.example.data.FiqhAqeedaRepository.fiqhIssues.size >= 8)
  }

  @Test
  fun stripLeadingBasmala_handlesAllSurahEdgeCasesAndShaddaVariants() {
    // 1:1 preserves Basmala as the first verse of Al-Fatiha while stripping BOM
    assertEquals(
      "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
      com.example.data.QuranRepository.stripLeadingBasmala(
        "\uFEFFبِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
        surahNumber = 1,
        verseNumber = 1,
      ),
    )
    // 2:1 strips duplicated leading Basmala
    assertEquals(
      "الٓمٓ",
      com.example.data.QuranRepository.stripLeadingBasmala(
        "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ الٓمٓ",
        surahNumber = 2,
        verseNumber = 1,
      ),
    )
    // 95:1 and 97:1 use shadda on Ba (بِّسْمِ) — verify clean removal
    assertEquals(
      "وَٱلتِّينِ وَٱلزَّيْتُونِ",
      com.example.data.QuranRepository.stripLeadingBasmala(
        "بِّسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ وَٱلتِّينِ وَٱلزَّيْتُونِ",
        surahNumber = 95,
        verseNumber = 1,
      ),
    )
    assertEquals(
      "إِنَّآ أَنزَلْنَٰهُ فِى لَيْلَةِ ٱلْقَدْرِ",
      com.example.data.QuranRepository.stripLeadingBasmala(
        "بِّسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ إِنَّآ أَنزَلْنَٰهُ فِى لَيْلَةِ ٱلْقَدْرِ",
        surahNumber = 97,
        verseNumber = 1,
      ),
    )
    // 27:30 preserves internal Basmala inside Surah An-Naml
    val naml30 = "إِنَّهُۥ مِن سُلَيْمَٰنَ وَإِنَّهُۥ بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
    assertEquals(
      naml30,
      com.example.data.QuranRepository.stripLeadingBasmala(naml30, surahNumber = 27, verseNumber = 30),
    )
  }

  @Test
  fun mushafPaperTheme_resolvesAutoToMidnightOrParchment() {
    assertEquals(
      com.example.ui.screens.MushafPaperTheme.MIDNIGHT,
      com.example.ui.screens.MushafPaperTheme.resolve("auto", isSystemDark = true),
    )
    assertEquals(
      com.example.ui.screens.MushafPaperTheme.PARCHMENT,
      com.example.ui.screens.MushafPaperTheme.resolve("auto", isSystemDark = false),
    )
    assertEquals(
      com.example.ui.screens.MushafPaperTheme.MIDNIGHT,
      com.example.ui.screens.MushafPaperTheme.resolve("midnight", isSystemDark = false),
    )
    assertTrue(com.example.ui.screens.MushafPaperTheme.MIDNIGHT.isDark)
    assertTrue(!com.example.ui.screens.MushafPaperTheme.PARCHMENT.isDark)
  }
}
