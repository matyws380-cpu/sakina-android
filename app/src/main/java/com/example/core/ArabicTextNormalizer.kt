package com.example.core

object ArabicTextNormalizer {
  private val diacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

  fun normalize(input: String): String {
    if (input.isEmpty()) return ""
    return input
      .replace(diacriticsRegex, "")
      .replace('أ', 'ا')
      .replace('إ', 'ا')
      .replace('آ', 'ا')
      .replace('ٱ', 'ا')
      .replace('ة', 'ه')
      .replace('ى', 'ي')
      .replace('ؤ', 'و')
      .replace('ئ', 'ي')
      .lowercase()
      .trim()
  }

  fun normalizeForSearch(input: String): String = normalize(input)

  fun matches(haystack: String, normalizedQuery: String): Boolean {
    if (normalizedQuery.isEmpty()) return false
    return normalize(haystack).contains(normalizedQuery)
  }

  /**
   * Returns character index ranges in the original (possibly vocalized) [original] string
   * that correspond to matches of [rawQuery] ignoring diacritics.
   */
  fun findMatchRanges(original: String, rawQuery: String): List<IntRange> {
    val normQuery = normalize(rawQuery)
    if (normQuery.length < 2 || original.isEmpty()) return emptyList()

    val normChars = StringBuilder(original.length)
    val origIndexMap = ArrayList<Int>(original.length)
    for (idx in original.indices) {
      val ch = original[idx]
      if (ch.code in 0x064B..0x065F || ch.code == 0x0670 || ch.code in 0x06D6..0x06ED || ch.code == 0x0640) {
        continue
      }
      val mapped =
        when (ch) {
          'أ', 'إ', 'آ', 'ٱ' -> 'ا'
          'ة' -> 'ه'
          'ى' -> 'ي'
          'ؤ' -> 'و'
          'ئ' -> 'ي'
          else -> ch.lowercaseChar()
        }
      normChars.append(mapped)
      origIndexMap.add(idx)
    }

    val haystack = normChars.toString()
    val ranges = mutableListOf<IntRange>()
    var searchStart = 0
    while (searchStart < haystack.length) {
      val found = haystack.indexOf(normQuery, searchStart)
      if (found < 0) break
      val startOrig = origIndexMap[found]
      var endOrig = origIndexMap[found + normQuery.length - 1]
      while (endOrig + 1 < original.length &&
        (original[endOrig + 1].code in 0x064B..0x065F || original[endOrig + 1].code == 0x0670)
      ) {
        endOrig++
      }
      ranges.add(startOrig..endOrig)
      searchStart = found + normQuery.length
    }
    return ranges
  }
}
