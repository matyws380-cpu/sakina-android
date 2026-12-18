package com.example

import com.example.data.ContentAttributionRegistry
import com.example.data.ProphetsSahabaRepository
import com.example.data.SeerahHistoryStoriesRepository
import com.example.ui.components.PrayerAtmosphereWindow
import com.example.ui.components.StoryArtworkMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoryArtworkMapperAndSourcesTest {

  @Test
  fun storyArtworkMapper_coversAllStoriesWithVisualVariety() {
    val allIds =
      ProphetsSahabaRepository.prophets.map { it.id } +
        ProphetsSahabaRepository.sahaba.map { it.id } +
        SeerahHistoryStoriesRepository.seerahChapters.map { it.id } +
        SeerahHistoryStoriesRepository.historyEpochs.map { it.id } +
        SeerahHistoryStoriesRepository.scholars.map { it.id } +
        SeerahHistoryStoriesRepository.quranicStories12.map { it.id }

    assertTrue(allIds.isNotEmpty())
    val mappedDrawables = allIds.map { id -> StoryArtworkMapper.drawableForStoryId(id) }
    assertTrue(mappedDrawables.all { it != 0 })
    assertTrue(
      "Expected rich visual diversity across stories (>= 6 drawables)",
      mappedDrawables.toSet().size >= 6,
    )
  }

  @Test
  fun prayerAtmosphereWindows_eachHaveDistinctArtwork() {
    val drawables =
      PrayerAtmosphereWindow.entries.map { StoryArtworkMapper.drawableForPrayerWindow(it) }
    assertEquals(PrayerAtmosphereWindow.entries.size, drawables.toSet().size)
  }

  @Test
  fun contentAttributionRegistry_documentsAllReligiousDomains() {
    val expectedDomains =
      setOf(
        "quran",
        "tafsir",
        "hadith",
        "azkar",
        "seerah_stories",
        "fiqh_aqeeda",
        "dreams",
        "radio_audio",
      )
    val actualIds = ContentAttributionRegistry.all.map { it.id }.toSet()
    assertEquals(expectedDomains, actualIds)

    ContentAttributionRegistry.all.forEach { entry ->
      assertTrue(entry.domainTitle.isNotBlank())
      assertTrue(entry.primarySources.isNotBlank())
      assertTrue(entry.authorityOrReference.isNotBlank())
      assertTrue(entry.verificationNote.isNotBlank())
    }
  }
}
