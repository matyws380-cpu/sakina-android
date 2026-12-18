package com.example.data

import android.content.Context
import android.text.Html
import com.example.core.ArabicTextNormalizer
import com.example.model.MoshafInfo
import com.example.model.QuranMushafIndex
import com.example.model.QuranRadioStation
import com.example.model.QuranRiwayah
import com.example.model.QuranTranslationOption
import com.example.model.QuranVerse
import com.example.model.ReciterInfo
import com.example.model.TafsirSource
import com.example.network.QuranNetworkClient
import com.example.network.SakinaNetworkCache
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class TafsirComparisonResult(
  val source: TafsirSource,
  val text: String,
  val isOfflineOrCached: Boolean,
  val isFallbackMuyassar: Boolean = false,
)

data class TranslationResult(
  val option: QuranTranslationOption,
  val text: String,
  val isFromCache: Boolean,
)

class QuranRepository(private val context: Context) {

  init {
    SakinaNetworkCache.init(context)
  }

  private val cacheDir = File(context.filesDir, "quran_cache").apply { mkdirs() }
  private val tafsirCacheDir = File(context.filesDir, "tafsir_cache").apply { mkdirs() }
  private val directoryCacheDir = File(context.filesDir, "directory_cache").apply { mkdirs() }
  private val timingCacheDir = File(context.filesDir, "timing_cache").apply { mkdirs() }
  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val verseListType =
    Types.newParameterizedType(List::class.java, QuranVerse::class.java)
  private val verseListAdapter = moshi.adapter<List<QuranVerse>>(verseListType)
  private val radioListType =
    Types.newParameterizedType(List::class.java, QuranRadioStation::class.java)
  private val radioListAdapter = moshi.adapter<List<QuranRadioStation>>(radioListType)
  private val reciterListType =
    Types.newParameterizedType(List::class.java, ReciterInfo::class.java)
  private val reciterListAdapter = moshi.adapter<List<ReciterInfo>>(reciterListType)

  @Volatile private var bundledUthmaniBySurah: Map<Int, List<QuranVerse>>? = null
  @Volatile private var bundledVersesByPage: Map<Int, List<QuranVerse>>? = null
  @Volatile private var versePageLookup: Map<Long, Pair<Int, Int>>? = null // key -> (page, juz)
  @Volatile private var bundledTafsirBySurah: Map<Int, Map<Int, String>>? = null

  private fun verseKey(surah: Int, verse: Int): Long = (surah.toLong() shl 16) or verse.toLong()

  private fun ensureBundledQuranLoaded(): Map<Int, List<QuranVerse>> {
    bundledUthmaniBySurah?.let { return it }
    synchronized(this) {
      bundledUthmaniBySurah?.let { return it }
      val surahMap = HashMap<Int, List<QuranVerse>>(114)
      val pageMap = HashMap<Int, MutableList<QuranVerse>>(604)
      val metaLookup = HashMap<Long, Pair<Int, Int>>(6236)

      runCatching {
        val jsonText = context.assets.open("quran_uthmani.json").bufferedReader().use { it.readText() }
        val root = JSONObject(jsonText)
        val surahs = root.getJSONObject("data").getJSONArray("surahs")
        for (i in 0 until surahs.length()) {
          val surahObj = surahs.getJSONObject(i)
          val surahNum = surahObj.getInt("number")
          val ayahsArr = surahObj.getJSONArray("ayahs")
          val verses = ArrayList<QuranVerse>(ayahsArr.length())
          for (j in 0 until ayahsArr.length()) {
            val ayahObj = ayahsArr.getJSONObject(j)
            val numberInSurah = ayahObj.getInt("numberInSurah")
            val rawText = ayahObj.getString("text")
            val text = stripLeadingBasmala(rawText, surahNum, numberInSurah)
            val page = ayahObj.optInt("page", 1).coerceIn(1, 604)
            val juz = ayahObj.optInt("juz", 1).coerceIn(1, 30)
            val qVerse = QuranVerse(chapter = surahNum, verse = numberInSurah, text = text)
            verses.add(qVerse)
            pageMap.getOrPut(page) { ArrayList() }.add(qVerse)
            metaLookup[verseKey(surahNum, numberInSurah)] = page to juz
          }
          surahMap[surahNum] = verses.sortedBy { it.verse }
        }
      }
      bundledUthmaniBySurah = surahMap
      bundledVersesByPage = pageMap
      versePageLookup = metaLookup
      return surahMap
    }
  }

  suspend fun preloadBundledQuran() =
    withContext(Dispatchers.IO) {
      ensureBundledQuranLoaded()
    }

  private fun ensureBundledTafsirLoaded(): Map<Int, Map<Int, String>> {
    bundledTafsirBySurah?.let { return it }
    synchronized(this) {
      bundledTafsirBySurah?.let { return it }
      val parsed = parseAlQuranCloudAsset("tafsir_muyassar.json")
      val result =
        parsed.mapValues { (_, list) ->
          list.associate { (verseNum, text) -> verseNum to text }
        }
      bundledTafsirBySurah = result
      return result
    }
  }

  private fun parseAlQuranCloudAsset(assetName: String): Map<Int, List<Pair<Int, String>>> {
    return runCatching {
      val jsonText = context.assets.open(assetName).bufferedReader().use { it.readText() }
      val root = JSONObject(jsonText)
      val surahs = root.getJSONObject("data").getJSONArray("surahs")
      val map = HashMap<Int, List<Pair<Int, String>>>(114)
      for (i in 0 until surahs.length()) {
        val surahObj = surahs.getJSONObject(i)
        val surahNum = surahObj.getInt("number")
        val ayahsArr = surahObj.getJSONArray("ayahs")
        val verses = ArrayList<Pair<Int, String>>(ayahsArr.length())
        for (j in 0 until ayahsArr.length()) {
          val ayahObj = ayahsArr.getJSONObject(j)
          val numberInSurah = ayahObj.getInt("numberInSurah")
          val text = ayahObj.getString("text").trimStart('\uFEFF').trim()
          verses.add(numberInSurah to text)
        }
        map[surahNum] = verses
      }
      map
    }.getOrDefault(emptyMap())
  }

  suspend fun loadSurah(surahNumber: Int, riwayah: QuranRiwayah): Result<List<QuranVerse>> =
    withContext(Dispatchers.IO) {
      if (riwayah == QuranRiwayah.HAFS_UTHMANI) {
        val offline = ensureBundledQuranLoaded()[surahNumber]
        if (!offline.isNullOrEmpty()) {
          return@withContext Result.success(offline)
        }
      }

      val cacheFile = File(cacheDir, "${riwayah.editionKey}_$surahNumber.json")
      if (cacheFile.exists()) {
        runCatching {
          val cachedJson = cacheFile.readText()
          val parsed = verseListAdapter.fromJson(cachedJson)
          if (!parsed.isNullOrEmpty()) return@withContext Result.success(parsed)
        }
      }

      runCatching {
        val response = QuranNetworkClient.quranTextApi.getChapter(riwayah.editionKey, surahNumber)
        val verses =
          (response.chapter ?: emptyList())
            .sortedBy { it.verse }
            .map { dto ->
              QuranVerse(
                chapter = dto.chapter,
                verse = dto.verse,
                text = stripLeadingBasmala(dto.text, dto.chapter, dto.verse),
              )
            }
        if (verses.isEmpty()) error("Empty surah response")
        runCatching { cacheFile.writeText(verseListAdapter.toJson(verses)) }
        verses
      }
    }

  suspend fun loadPageVerses(page: Int): List<QuranVerse> =
    withContext(Dispatchers.IO) {
      ensureBundledQuranLoaded()
      bundledVersesByPage?.get(page.coerceIn(1, 604)).orEmpty()
    }

  fun getPageForVerse(surahNumber: Int, verseNumber: Int): Int {
    versePageLookup?.get(verseKey(surahNumber, verseNumber))?.first?.let { return it }
    return QuranMushafIndex.findPageForVerse(surahNumber, verseNumber)
  }

  fun getJuzForVerse(surahNumber: Int, verseNumber: Int): Int {
    versePageLookup?.get(verseKey(surahNumber, verseNumber))?.second?.let { return it }
    val page = QuranMushafIndex.findPageForVerse(surahNumber, verseNumber)
    return QuranMushafIndex.getPageEntry(page).juz
  }

  fun getBundledSurahVersesSync(surahNumber: Int): List<QuranVerse> =
    bundledUthmaniBySurah?.get(surahNumber).orEmpty()

  suspend fun loadSurahAyahTimings(
    surahNumber: Int,
    moshafId: Int,
    reciterName: String,
  ): List<AyahTimingEntry> =
    withContext(Dispatchers.IO) {
      val directCache = File(timingCacheDir, "timing_${moshafId}_${surahNumber}.json")
      if (directCache.exists()) {
        val cached =
          runCatching {
            SurahAyahTimingResolver.parseAyahTimingsJson(directCache.readText())
          }.getOrNull()
        if (!cached.isNullOrEmpty()) return@withContext cached
      }

      if (!SakinaNetworkCache.isNetworkConnected(context)) {
        return@withContext emptyList()
      }

      // 1. Try direct moshafId against MP3Quran ayat_timing API
      val directRaw =
        runCatching {
          QuranNetworkClient.mp3QuranApi.getAyahTimingsRaw(surahNumber, moshafId).use { it.string() }
        }.getOrNull()
      val directParsed =
        if (!directRaw.isNullOrBlank()) SurahAyahTimingResolver.parseAyahTimingsJson(directRaw)
        else emptyList()
      if (directParsed.isNotEmpty() && directRaw != null) {
        runCatching { directCache.writeText(directRaw) }
        return@withContext directParsed
      }

      // 2. Fallback: match reciter by normalized name in /api/v3/ayat_timing/reads (handles offline fallback IDs like 10201)
      val matchedReadId = resolveTimingReadIdByReciterName(reciterName) ?: return@withContext emptyList()
      if (matchedReadId != moshafId) {
        val resolvedCache = File(timingCacheDir, "timing_${matchedReadId}_${surahNumber}.json")
        if (resolvedCache.exists()) {
          val cached =
            runCatching {
              SurahAyahTimingResolver.parseAyahTimingsJson(resolvedCache.readText())
            }.getOrNull()
          if (!cached.isNullOrEmpty()) {
            runCatching { directCache.writeText(resolvedCache.readText()) }
            return@withContext cached
          }
        }
        val resolvedRaw =
          runCatching {
            QuranNetworkClient.mp3QuranApi
              .getAyahTimingsRaw(surahNumber, matchedReadId)
              .use { it.string() }
          }.getOrNull()
        val resolvedParsed =
          if (!resolvedRaw.isNullOrBlank()) SurahAyahTimingResolver.parseAyahTimingsJson(resolvedRaw)
          else emptyList()
        if (resolvedParsed.isNotEmpty() && resolvedRaw != null) {
          runCatching {
            resolvedCache.writeText(resolvedRaw)
            directCache.writeText(resolvedRaw)
          }
          return@withContext resolvedParsed
        }
      }
      emptyList()
    }

  private suspend fun resolveTimingReadIdByReciterName(reciterName: String): Int? {
    val normTarget = ArabicTextNormalizer.normalize(reciterName)
    if (normTarget.length < 3) return null
    val readsCache = File(directoryCacheDir, "ayat_timing_reads.json")
    val ttlMs = 14L * 86_400_000L
    val rawReads =
      if (readsCache.exists() && (System.currentTimeMillis() - readsCache.lastModified()) < ttlMs) {
        runCatching { readsCache.readText() }.getOrNull()
      } else {
        val fetched =
          runCatching {
            QuranNetworkClient.mp3QuranApi.getAyahTimingReadsRaw().use { it.string() }
          }.getOrNull()
        if (!fetched.isNullOrBlank() && fetched.trim().startsWith("[")) {
          runCatching { readsCache.writeText(fetched) }
          fetched
        } else {
          runCatching { if (readsCache.exists()) readsCache.readText() else null }.getOrNull()
        }
      }
    if (rawReads.isNullOrBlank()) return null

    return runCatching {
      val arr = org.json.JSONArray(rawReads.trim())
      val tokens = normTarget.split(Regex("\\s+")).filter { it.length >= 3 }
      var bestId: Int? = null
      var bestScore = 0
      for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        val id = obj.optInt("id", -1)
        val name = ArabicTextNormalizer.normalize(obj.optString("name", ""))
        if (id <= 0 || name.isEmpty()) continue
        if (name == normTarget) return id
        val score = tokens.count { token -> name.contains(token) }
        if (score > bestScore && score >= 1) {
          bestScore = score
          bestId = id
        }
      }
      bestId
    }.getOrNull()
  }

  suspend fun getTafsirForVerse(surahNumber: Int, verseNumber: Int): String =
    withContext(Dispatchers.IO) {
      ensureBundledTafsirLoaded()[surahNumber]?.get(verseNumber)
        ?: "التفسير الميسّر غير متاح لهذه الآية حالياً."
    }

  suspend fun getTafsirComparison(
    surahNumber: Int,
    verseNumber: Int,
    source: TafsirSource,
  ): TafsirComparisonResult =
    withContext(Dispatchers.IO) {
      if (source == TafsirSource.MUYASSAR) {
        return@withContext TafsirComparisonResult(
          source = source,
          text = getTafsirForVerse(surahNumber, verseNumber),
          isOfflineOrCached = true,
        )
      }

      val cacheFile = File(tafsirCacheDir, "tafsir_${source.id}_${surahNumber}_${verseNumber}.txt")
      if (cacheFile.exists()) {
        val cached = runCatching { cacheFile.readText() }.getOrNull()?.trim()
        if (!cached.isNullOrEmpty()) {
          return@withContext TafsirComparisonResult(
            source = source,
            text = cached,
            isOfflineOrCached = true,
          )
        }
      }

      val fetched =
        runCatching {
          val raw = QuranNetworkClient.quranComApi.getAyahTafsir(source.id, "$surahNumber:$verseNumber").tafsir?.text.orEmpty()
          stripHtml(raw)
        }.getOrNull()?.takeIf { it.isNotBlank() }

      if (fetched != null) {
        runCatching { cacheFile.writeText(fetched) }
        TafsirComparisonResult(
          source = source,
          text = fetched,
          isOfflineOrCached = false,
        )
      } else {
        TafsirComparisonResult(
          source = source,
          text =
            "تعذر تحميل ${source.arabicName} لعدم توفر الاتصال حالياً.\n\nالتفسير الميسّر المدمج:\n${getTafsirForVerse(surahNumber, verseNumber)}",
          isOfflineOrCached = true,
          isFallbackMuyassar = true,
        )
      }
    }

  suspend fun precacheSurahTafsir(
    surahNumber: Int,
    verseCount: Int,
    source: TafsirSource,
  ): Int =
    withContext(Dispatchers.IO) {
      if (source == TafsirSource.MUYASSAR) return@withContext verseCount
      var cachedCount = 0
      for (verseNum in 1..verseCount.coerceAtLeast(1)) {
        val cacheFile = File(tafsirCacheDir, "tafsir_${source.id}_${surahNumber}_${verseNum}.txt")
        if (cacheFile.exists() && cacheFile.length() > 10L) {
          cachedCount++
          continue
        }
        val fetched =
          runCatching {
            val raw =
              QuranNetworkClient.quranComApi
                .getAyahTafsir(source.id, "$surahNumber:$verseNum")
                .tafsir
                ?.text
                .orEmpty()
            stripHtml(raw)
          }.getOrNull()?.takeIf { it.isNotBlank() }
        if (fetched != null) {
          runCatching {
            cacheFile.writeText(fetched)
            cachedCount++
          }
        }
      }
      cachedCount
    }

  suspend fun getAyahTranslation(
    surahNumber: Int,
    verseNumber: Int,
    option: QuranTranslationOption,
  ): TranslationResult =
    withContext(Dispatchers.IO) {
      val cacheFile = File(tafsirCacheDir, "trans_${option.id}_${surahNumber}_${verseNumber}.txt")
      if (cacheFile.exists()) {
        val cached = runCatching { cacheFile.readText() }.getOrNull()?.trim()
        if (!cached.isNullOrEmpty()) {
          return@withContext TranslationResult(option = option, text = cached, isFromCache = true)
        }
      }

      val fetched =
        runCatching {
          val verseDto = QuranNetworkClient.quranComApi.getAyahTranslation("$surahNumber:$verseNumber", option.id).verse
          val raw = verseDto?.translations?.firstOrNull()?.text.orEmpty()
          val cleanedFootnotes = raw.replace(Regex("<sup[^>]*>.*?</sup>", RegexOption.DOT_MATCHES_ALL), "")
          stripHtml(cleanedFootnotes)
        }.getOrNull()?.takeIf { it.isNotBlank() }

      if (fetched != null) {
        runCatching { cacheFile.writeText(fetched) }
        TranslationResult(option = option, text = fetched, isFromCache = false)
      } else {
        TranslationResult(
          option = option,
          text = "تعذر جلب ترجمة المعاني (${option.arabicName}) — تحقق من الاتصال بالإنترنت.",
          isFromCache = false,
        )
      }
    }

  fun singleAyahAudioUrl(editionId: String, surahNumber: Int, verseNumber: Int): String {
    val globalNum = QuranMushafIndex.globalAyahNumber(surahNumber, verseNumber)
    val bitrate = if (SakinaNetworkCache.isDataSaverEnabled) 64 else 128
    return "https://cdn.islamic.network/quran/audio/$bitrate/$editionId/$globalNum.mp3"
  }

  private fun stripHtml(raw: String): String {
    if (raw.isBlank()) return ""
    return Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY)
      .toString()
      .replace(Regex("\\n{3,}"), "\n\n")
      .trim()
  }

  suspend fun searchQuran(rawQuery: String, limit: Int = 60): List<QuranVerse> =
    withContext(Dispatchers.IO) {
      val cleanQuery = ArabicTextNormalizer.normalize(rawQuery)
      if (cleanQuery.length < 2) return@withContext emptyList()
      val allSurahs = ensureBundledQuranLoaded()
      val matches = ArrayList<QuranVerse>(limit)
      for (surahNum in 1..114) {
        val verses = allSurahs[surahNum] ?: continue
        for (verse in verses) {
          if (ArabicTextNormalizer.normalize(verse.text).contains(cleanQuery)) {
            matches.add(verse)
            if (matches.size >= limit) return@withContext matches
          }
        }
      }
      matches
    }

  suspend fun loadLiveRadios(forceRefresh: Boolean = false): List<QuranRadioStation> =
    withContext(Dispatchers.IO) {
      val cacheFile = File(directoryCacheDir, "radios_ar.json")
      val ttlMs = if (SakinaNetworkCache.isDataSaverEnabled) 30L * 86_400_000L else 7L * 86_400_000L
      if (!forceRefresh && cacheFile.exists()) {
        val fresh = (System.currentTimeMillis() - cacheFile.lastModified()) < ttlMs
        if (fresh || !SakinaNetworkCache.isNetworkConnected(context)) {
          val cached = runCatching { radioListAdapter.fromJson(cacheFile.readText()) }.getOrNull()
          if (!cached.isNullOrEmpty()) return@withContext cached
        }
      }

      val fetched =
        if (!forceRefresh && SakinaNetworkCache.isDataSaverEnabled && !cacheFile.exists()) {
          // Even on first launch in Data Saver, fallbackRadios cover top 16 stations with 0 KB;
          // fetch once only if network is available, or refresh manually anytime.
          runCatching {
            QuranNetworkClient.mp3QuranApi
              .getRadios("ar")
              .radios
              .filter { it.url.isNotBlank() && it.name.isNotBlank() }
              .map { QuranRadioStation(id = it.id, name = it.name.trim(), url = it.url.trim()) }
          }.getOrNull()
        } else {
          runCatching {
            QuranNetworkClient.mp3QuranApi
              .getRadios("ar")
              .radios
              .filter { it.url.isNotBlank() && it.name.isNotBlank() }
              .map { QuranRadioStation(id = it.id, name = it.name.trim(), url = it.url.trim()) }
          }.getOrNull()
        }

      if (!fetched.isNullOrEmpty()) {
        runCatching { cacheFile.writeText(radioListAdapter.toJson(fetched)) }
        fetched
      } else {
        val staleCached = runCatching {
          if (cacheFile.exists()) radioListAdapter.fromJson(cacheFile.readText()) else null
        }.getOrNull()
        if (!staleCached.isNullOrEmpty()) staleCached else fallbackRadios
      }
    }

  suspend fun loadReciters(forceRefresh: Boolean = false): List<ReciterInfo> =
    withContext(Dispatchers.IO) {
      val cacheFile = File(directoryCacheDir, "reciters_ar.json")
      val ttlMs = if (SakinaNetworkCache.isDataSaverEnabled) 30L * 86_400_000L else 7L * 86_400_000L
      if (!forceRefresh && cacheFile.exists()) {
        val fresh = (System.currentTimeMillis() - cacheFile.lastModified()) < ttlMs
        if (fresh || !SakinaNetworkCache.isNetworkConnected(context)) {
          val cached = runCatching { reciterListAdapter.fromJson(cacheFile.readText()) }.getOrNull()
          if (!cached.isNullOrEmpty()) return@withContext cached
        }
      }

      val fetched =
        runCatching {
          QuranNetworkClient.mp3QuranApi
            .getReciters("ar")
            .reciters
            .mapNotNull { rec ->
              val validMoshafs =
                rec.moshaf
                  .filter { it.server.isNotBlank() }
                  .map { m ->
                    val surahs =
                      m.surahList
                        .split(",")
                        .mapNotNull { it.trim().toIntOrNull() }
                        .toSet()
                    MoshafInfo(
                      id = m.id,
                      name = m.name.trim(),
                      server = m.server.trim(),
                      surahTotal = m.surahTotal,
                      availableSurahs =
                        if (surahs.isNotEmpty()) surahs else (1..114).toSet(),
                    )
                  }
              if (validMoshafs.isEmpty()) null
              else
                ReciterInfo(
                  id = rec.id,
                  name = rec.name.trim(),
                  letter = rec.letter,
                  moshafs = validMoshafs,
                )
            }
        }.getOrNull()

      if (!fetched.isNullOrEmpty()) {
        runCatching { cacheFile.writeText(reciterListAdapter.toJson(fetched)) }
        fetched
      } else {
        val staleCached = runCatching {
          if (cacheFile.exists()) reciterListAdapter.fromJson(cacheFile.readText()) else null
        }.getOrNull()
        if (!staleCached.isNullOrEmpty()) staleCached else fallbackReciters
      }
    }

  companion object {
    private val leadingBasmalaRegex =
      Regex(
        "^[\\uFEFF\\s]*ب[\\u064B-\\u065F\\u0670]*س[\\u064B-\\u065F\\u0670]*م[\\u064B-\\u065F\\u0670]*\\s+" +
          "[اٱ]?ل[\\u064B-\\u065F\\u0670]*ل[\\u064B-\\u065F\\u0670]*ه[\\u064B-\\u065F\\u0670]*\\s+" +
          "[اٱ]لر[\\u064B-\\u065F\\u0670]*ح[\\u064B-\\u065F\\u0670]*م[\\u064B-\\u065F\\u0670]*ن[\\u064B-\\u065F\\u0670]*\\s+" +
          "[اٱ]لر[\\u064B-\\u065F\\u0670]*ح[\\u064B-\\u065F\\u0670]*ي[\\u064B-\\u065F\\u0670]*م[\\u064B-\\u065F\\u0670]*\\s*"
      )

    fun stripLeadingBasmala(rawText: String, surahNumber: Int, verseNumber: Int): String {
      val cleaned = rawText.trimStart('\uFEFF').trim()
      if (surahNumber == 1 || surahNumber == 9 || verseNumber != 1) return cleaned
      val stripped = cleaned.replaceFirst(leadingBasmalaRegex, "").trim()
      return if (stripped.isNotEmpty()) stripped else cleaned
    }

    val fallbackRadios: List<QuranRadioStation> =
      listOf(
        QuranRadioStation(1, "إذاعة القرآن الكريم - القاهرة", "https://n03.radiojar.com/8s5u5tpdtwzuv"),
        QuranRadioStation(11, "إذاعة القرآن الكريم - السعودية", "https://stream.radiojar.com/4wqre23fytzuv"),
        QuranRadioStation(12, "إذاعة المسجد الحرام - مكة المكرمة", "https://backup.qurango.net/radio/tarateel"),
        QuranRadioStation(13, "إذاعة التلاوات الخاشعة ٢٤ ساعة", "https://backup.qurango.net/radio/salma"),
        QuranRadioStation(14, "إذاعة القرآن الكريم - الشارقة", "https://l3.itworkscdn.net/smcquranlive/quranradiolive/icecast.audio"),
        QuranRadioStation(15, "إذاعة الرقية الشرعية والأذكار", "https://backup.qurango.net/radio/roqiah"),
        QuranRadioStation(16, "إذاعة السيرة النبوية والحديث", "https://backup.qurango.net/radio/sahabah"),
        QuranRadioStation(2, "إذاعة القارئ مشاري العفاسي", "https://backup.qurango.net/radio/mishary_alafasi"),
        QuranRadioStation(3, "إذاعة القارئ محمد صديق المنشاوي", "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi"),
        QuranRadioStation(4, "إذاعة القارئ محمود خليل الحصري", "https://backup.qurango.net/radio/mahmoud_khalil_alhussary"),
        QuranRadioStation(5, "إذاعة القارئ عبد الباسط عبد الصمد", "https://backup.qurango.net/radio/abdulbasit_abdulsamad"),
        QuranRadioStation(6, "إذاعة القارئ ماهر المعيقلي", "https://backup.qurango.net/radio/maher_al_muaiqly"),
        QuranRadioStation(7, "إذاعة القارئ ياسر الدوسري", "https://backup.qurango.net/radio/yasser_aldosari"),
        QuranRadioStation(8, "إذاعة القارئ فارس عباد", "https://backup.qurango.net/radio/fares_abbad"),
        QuranRadioStation(9, "إذاعة القارئ عبد الرحمن السديس", "https://backup.qurango.net/radio/abdulrahman_alsudaes"),
        QuranRadioStation(10, "إذاعة القارئ عمر القزابري (ورش)", "https://backup.qurango.net/radio/omar_alqazabri"),
      )

    val fallbackReciters: List<ReciterInfo> =
      listOf(
        ReciterInfo(
          id = 102,
          name = "مشاري راشد العفاسي",
          letter = "م",
          moshafs =
            listOf(
              MoshafInfo(
                id = 10201,
                name = "حفص عن عاصم - مرتل",
                server = "https://server8.mp3quran.net/afs/",
                surahTotal = 114,
                availableSurahs = (1..114).toSet(),
              )
            ),
        ),
        ReciterInfo(
          id = 112,
          name = "محمد صديق المنشاوي",
          letter = "م",
          moshafs =
            listOf(
              MoshafInfo(
                id = 11201,
                name = "حفص عن عاصم - مرتل",
                server = "https://server10.mp3quran.net/minsh/",
                surahTotal = 114,
                availableSurahs = (1..114).toSet(),
              )
            ),
        ),
        ReciterInfo(
          id = 118,
          name = "محمود خليل الحصري",
          letter = "م",
          moshafs =
            listOf(
              MoshafInfo(
                id = 11801,
                name = "حفص عن عاصم - مرتل",
                server = "https://server13.mp3quran.net/husr/",
                surahTotal = 114,
                availableSurahs = (1..114).toSet(),
              ),
              MoshafInfo(
                id = 11802,
                name = "ورش عن نافع - مرتل",
                server = "https://server13.mp3quran.net/husr/Rewayat-Warsh-A-n-Nafi/",
                surahTotal = 114,
                availableSurahs = (1..114).toSet(),
              ),
            ),
        ),
        ReciterInfo(
          id = 51,
          name = "عبد الباسط عبد الصمد",
          letter = "ع",
          moshafs =
            listOf(
              MoshafInfo(
                id = 5101,
                name = "حفص عن عاصم - مرتل",
                server = "https://server7.mp3quran.net/basit/",
                surahTotal = 114,
                availableSurahs = (1..114).toSet(),
              )
            ),
        ),
        ReciterInfo(
          id = 91,
          name = "ماهر المعيقلي",
          letter = "م",
          moshafs =
            listOf(
              MoshafInfo(
                id = 9101,
                name = "حفص عن عاصم - مرتل",
                server = "https://server12.mp3quran.net/maher/",
                surahTotal = 114,
                availableSurahs = (1..114).toSet(),
              )
            ),
        ),
        ReciterInfo(
          id = 135,
          name = "ياسر الدوسري",
          letter = "ي",
          moshafs =
            listOf(
              MoshafInfo(
                id = 13501,
                name = "حفص عن عاصم - مرتل",
                server = "https://server11.mp3quran.net/yasser/",
                surahTotal = 114,
                availableSurahs = (1..114).toSet(),
              )
            ),
        ),
        ReciterInfo(
          id = 78,
          name = "عمر القزابري",
          letter = "ع",
          moshafs =
            listOf(
              MoshafInfo(
                id = 7801,
                name = "ورش عن نافع - مرتل",
                server = "https://server9.mp3quran.net/omar_warsh/",
                surahTotal = 114,
                availableSurahs = (1..114).toSet(),
              )
            ),
        ),
      )
  }
}
