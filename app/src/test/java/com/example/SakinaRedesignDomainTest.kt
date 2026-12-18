package com.example

import com.example.model.RecentContentItem
import com.example.model.RecentContentType
import com.example.update.ApkIntegrityVerifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SakinaRedesignDomainTest {

  @Test
  fun recentContentType_resolvesIdsAndFallsBackSafely() {
    assertEquals(RecentContentType.QURAN_SURAH, RecentContentType.fromId("quran_surah"))
    assertEquals(RecentContentType.MUSHAF_PAGE, RecentContentType.fromId("mushaf_page"))
    assertEquals(RecentContentType.HADITH_BOOK, RecentContentType.fromId("hadith_book"))
    assertEquals(RecentContentType.LIBRARY_ARTICLE, RecentContentType.fromId("library_article"))
    assertEquals(RecentContentType.RADIO_STREAM, RecentContentType.fromId("radio_stream"))
    assertEquals(RecentContentType.AZKAR_CATEGORY, RecentContentType.fromId("azkar_category"))
    assertEquals(RecentContentType.QURAN_SURAH, RecentContentType.fromId("unknown_type"))
  }

  @Test
  fun recentContentItem_storesDistinctEntries() {
    val item =
      RecentContentItem(
        id = "quran_surah:18",
        type = RecentContentType.QURAN_SURAH,
        title = "سورة الكهف",
        subtitle = "مصحف • صفحة ٢٩٣",
        routeKey = "18",
        timestampMillis = 1_765_000_000_000L,
      )
    assertEquals("quran_surah:18", item.id)
    assertEquals(RecentContentType.QURAN_SURAH, item.type)
    assertEquals("18", item.routeKey)
  }

  @Test
  fun githubUpdater_derivesApiFallbackForBoundMatywsRepo() {
    val expected = "https://api.github.com/repos/matyws380-cpu/sakina-android/releases/latest"
    val actual =
      ApkIntegrityVerifier.deriveGitHubApiFallbackUrl(
        "https://github.com/matyws380-cpu/sakina-android/releases/latest/download/latest.json"
      )
    assertEquals(expected, actual)
    assertTrue(ApkIntegrityVerifier.isTrustedHttpsUrl(expected))
  }
}
