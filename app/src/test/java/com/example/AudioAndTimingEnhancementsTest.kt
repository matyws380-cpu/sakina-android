package com.example

import com.example.audio.AzkarHumanAudioCatalog
import com.example.audio.HumanAudioKind
import com.example.data.AyahTimingEntry
import com.example.data.SurahAyahTimingResolver
import com.example.model.QuranVerse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioAndTimingEnhancementsTest {

  @Test
  fun azkarHumanAudioCatalog_resolvesBundledSalawatAndRemoteMp3Urls() {
    val startupSalawat = AzkarHumanAudioCatalog.resolve("salawat_1")
    assertNotNull(startupSalawat)
    assertEquals(HumanAudioKind.BUNDLED_SALAWAT, startupSalawat?.kind)
    assertNull(startupSalawat?.url)

    val eveningSalawat = AzkarHumanAudioCatalog.resolve("e_salawat")
    assertNotNull(eveningSalawat)
    assertEquals(HumanAudioKind.BUNDLED_SALAWAT, eveningSalawat?.kind)

    val kursi = AzkarHumanAudioCatalog.resolve("m_kursi")
    assertNotNull(kursi)
    assertEquals(HumanAudioKind.REMOTE_MP3, kursi?.kind)
    assertTrue(kursi?.url?.startsWith("https://www.hisnmuslim.com/audio/ar/") == true)

    val ikhlas = AzkarHumanAudioCatalog.resolve("m_ikhlas")
    assertNotNull(ikhlas)
    assertEquals(HumanAudioKind.REMOTE_MP3, ikhlas?.kind)
    assertEquals("https://server8.mp3quran.net/afs/112.mp3", ikhlas?.url)

    val unmapped = AzkarHumanAudioCatalog.resolve("unknown_custom_dhikr")
    assertNull(unmapped)
  }

  @Test
  fun parseAyahTimingsJson_parsesSortedEntriesAndSkipsBasmalaOrInvalid() {
    val json =
      """
      [
        {"ayah": 0, "start_time": 0, "end_time": 3400, "page": 1},
        {"ayah": 2, "start_time": 8200, "end_time": 12400, "page": "1"},
        {"ayah": 1, "start_time": 3500, "end_time": 8100, "page": 1}
      ]
      """
        .trimIndent()

    val entries = SurahAyahTimingResolver.parseAyahTimingsJson(json)
    assertEquals(2, entries.size)
    assertEquals(1, entries[0].ayah)
    assertEquals(3500L, entries[0].startMs)
    assertEquals(8100L, entries[0].endMs)
    assertEquals(2, entries[1].ayah)
    assertEquals(1, entries[1].page)
  }

  @Test
  fun findActiveAyah_handlesLeadGapsExactMatchesAndEndBounds() {
    val timings =
      listOf(
        AyahTimingEntry(ayah = 1, startMs = 3000L, endMs = 7000L, page = 1),
        AyahTimingEntry(ayah = 2, startMs = 7500L, endMs = 12000L, page = 1),
        AyahTimingEntry(ayah = 3, startMs = 12500L, endMs = 18000L, page = 1),
      )

    assertEquals(1, SurahAyahTimingResolver.findActiveAyah(timings, 0L))
    assertEquals(1, SurahAyahTimingResolver.findActiveAyah(timings, 5000L))
    // Gap between ayah 1 and 2 falls back to latest started ayah
    assertEquals(1, SurahAyahTimingResolver.findActiveAyah(timings, 7250L))
    assertEquals(2, SurahAyahTimingResolver.findActiveAyah(timings, 9000L))
    assertEquals(3, SurahAyahTimingResolver.findActiveAyah(timings, 16000L))
    assertEquals(3, SurahAyahTimingResolver.findActiveAyah(timings, 25000L))
    assertNull(SurahAyahTimingResolver.findActiveAyah(timings, -1L))
    assertNull(SurahAyahTimingResolver.findActiveAyah(emptyList(), 1000L))
  }

  @Test
  fun buildProportionalTimings_distributesDurationsAcrossVersesMonotonically() {
    val verses =
      listOf(
        QuranVerse(chapter = 112, verse = 1, text = "قُلْ هُوَ اللَّهُ أَحَدٌ"),
        QuranVerse(chapter = 112, verse = 2, text = "اللَّهُ الصَّمَدُ"),
        QuranVerse(chapter = 112, verse = 3, text = "لَمْ يَلِدْ وَلَمْ يُولَدْ"),
        QuranVerse(chapter = 112, verse = 4, text = "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ"),
      )

    val timings = SurahAyahTimingResolver.buildProportionalTimings(verses, durationMs = 20_000L)
    assertEquals(4, timings.size)
    assertEquals(2200L, timings.first().startMs)
    assertEquals(20_000L, timings.last().endMs)

    for (i in 1 until timings.size) {
      assertTrue(timings[i].startMs >= timings[i - 1].endMs)
      assertTrue(timings[i].endMs > timings[i].startMs)
    }

    assertEquals(1, SurahAyahTimingResolver.findActiveAyah(timings, 500L))
    assertEquals(4, SurahAyahTimingResolver.findActiveAyah(timings, 19_500L))
  }
}
