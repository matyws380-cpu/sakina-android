package com.example.data

import com.example.model.QuranVerse
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlin.math.roundToLong

data class AyahTimingEntry(
  val ayah: Int,
  val startMs: Long,
  val endMs: Long,
  val page: Int = 0,
)

/**
 * Pure Kotlin helper for parsing MP3Quran v3 ayah timing payloads, resolving active verses
 * during ExoPlayer playback, and generating word-weighted proportional timings when an offline
 * or unmapped reciter lacks remote verse-timing metadata.
 */
object SurahAyahTimingResolver {

  private val moshi = Moshi.Builder().build()
  private val listType =
    Types.newParameterizedType(
      List::class.java,
      Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java),
    )
  private val timingListAdapter = moshi.adapter<List<Map<String, Any?>>>(listType)

  fun parseAyahTimingsJson(rawJson: String): List<AyahTimingEntry> {
    val clean = rawJson.trim()
    if (!clean.startsWith("[")) return emptyList()
    return runCatching {
      val items = timingListAdapter.fromJson(clean).orEmpty()
      val out = ArrayList<AyahTimingEntry>(items.size)
      for (obj in items) {
        val ayah =
          (obj["ayah"] as? Number)?.toInt() ?: obj["ayah"]?.toString()?.trim()?.toIntOrNull() ?: -1
        val start =
          (obj["start_time"] as? Number)?.toLong()
            ?: obj["start_time"]?.toString()?.trim()?.toLongOrNull()
            ?: -1L
        val end =
          (obj["end_time"] as? Number)?.toLong()
            ?: obj["end_time"]?.toString()?.trim()?.toLongOrNull()
            ?: -1L
        val page =
          (obj["page"] as? Number)?.toInt()
            ?: obj["page"]?.toString()?.trim()?.toIntOrNull()
            ?: 0
        if (ayah > 0 && start >= 0L && end >= start) {
          out.add(AyahTimingEntry(ayah = ayah, startMs = start, endMs = end, page = page))
        }
      }
      out.sortedBy { it.startMs }
    }.getOrDefault(emptyList())
  }

  fun findActiveAyah(timings: List<AyahTimingEntry>, positionMs: Long): Int? {
    if (timings.isEmpty() || positionMs < 0L) return null
    val first = timings.first()
    if (positionMs < first.startMs) return first.ayah

    var candidate: AyahTimingEntry? = null
    for (entry in timings) {
      if (positionMs >= entry.startMs && positionMs <= entry.endMs) {
        return entry.ayah
      }
      if (entry.startMs <= positionMs) {
        candidate = entry
      } else {
        break
      }
    }
    return candidate?.ayah ?: timings.last().ayah
  }

  fun buildProportionalTimings(
    verses: List<QuranVerse>,
    durationMs: Long,
  ): List<AyahTimingEntry> {
    if (verses.isEmpty() || durationMs <= 0L) return emptyList()
    val weights = verses.map { v -> v.text.length.coerceAtLeast(12).toDouble() }
    val totalWeight = weights.sum().coerceAtLeast(1.0)
    // Reserve small opening lead (e.g. Ta'awwudh/Basmala in surahs > 1) up to 2.5s
    val firstChapter = verses.first().chapter
    val leadMs =
      if (firstChapter != 1 && firstChapter != 9 && durationMs > 12_000L) 2_200L else 0L
    val usableMs = (durationMs - leadMs).coerceAtLeast(durationMs / 2L)

    val out = ArrayList<AyahTimingEntry>(verses.size)
    var cursorMs = leadMs
    var accumulatedWeight = 0.0
    for (i in verses.indices) {
      accumulatedWeight += weights[i]
      val targetEnd =
        if (i == verses.lastIndex) durationMs
        else leadMs + ((accumulatedWeight / totalWeight) * usableMs).roundToLong()
      val endMs = targetEnd.coerceAtLeast(cursorMs + 1L).coerceAtMost(durationMs)
      out.add(
        AyahTimingEntry(
          ayah = verses[i].verse,
          startMs = cursorMs,
          endMs = endMs,
        )
      )
      cursorMs = endMs
    }
    return out
  }
}
