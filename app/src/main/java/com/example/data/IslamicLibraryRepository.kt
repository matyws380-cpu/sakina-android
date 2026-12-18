package com.example.data

import android.content.Context
import android.text.Html
import android.util.Xml
import com.example.network.IslamicLibraryNetworkClient
import com.example.network.SakinaNetworkCache
import com.squareup.moshi.Types
import java.io.File
import java.io.StringReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser

enum class HadithBookId(
  val id: String,
  val editionKey: String,
  val arabicTitle: String,
  val authorArabic: String,
  val bundledAsset: String? = null,
  val isCuratedSelection: Boolean = false,
) {
  NAWAWI("nawawi", "ara-nawawi", "الأربعون النووية", "الإمام النووي • متاح بدون نت", "hadith_nawawi.json"),
  QUDSI("qudsi", "ara-qudsi", "الأحاديث القدسية", "الأربعون القدسية • متاح بدون نت", "hadith_qudsi.json"),
  BUKHARI("bukhari", "ara-bukhari", "صحيح البخاري", "الإمام البخاري • كامل"),
  MUSLIM("muslim", "ara-muslim", "صحيح مسلم", "الإمام مسلم • كامل"),
  ABUDAWUD("abudawud", "ara-abudawud", "سنن أبي داود", "الإمام أبو داود • كامل"),
  TIRMIDHI("tirmidhi", "ara-tirmidhi", "جامع الترمذي", "الإمام الترمذي • كامل"),
  NASAI("nasai", "ara-nasai", "سنن النسائي", "الإمام النسائي • كامل"),
  IBNMAJAH("ibnmajah", "ara-ibnmajah", "سنن ابن ماجه", "الإمام ابن ماجه • كامل"),
  MALIK("malik", "ara-malik", "موطأ الإمام مالك", "الإمام مالك • كامل"),
  DEHLAWI("dehlawi", "ara-dehlawi", "الأربعون للدهلوي", "الشاه ولي الله الدهلوي • كامل"),
  AHMAD_SELECTIONS("ahmad_sel", "curated-ahmad", "مختارات مسند أحمد", "مختارات موثقة من مسند أحمد مع الشرح • بدون نت", isCuratedSelection = true),
  RIYAD_SELECTIONS("riyad_sel", "curated-riyad", "مختارات رياض الصالحين", "مختارات موثقة من رياض الصالحين مع الشرح • بدون نت", isCuratedSelection = true),
  BULUGH_SELECTIONS("bulugh_sel", "curated-bulugh", "مختارات بلوغ المرام", "مختارات فقهية موثقة من بلوغ المرام مع الشرح • بدون نت", isCuratedSelection = true),
  ADAB_SELECTIONS("adab_sel", "curated-adab", "مختارات الأدب المفرد", "مختارات موثقة من الأدب المفرد للبخاري مع الشرح • بدون نت", isCuratedSelection = true),
}

data class HadithSectionMeta(
  val sectionNumber: String,
  val title: String,
  val firstHadith: Int,
  val lastHadith: Int,
)

data class HadithItem(
  val number: Int,
  val text: String,
  val grade: String = "",
  val explanation: String = "",
  val referenceLabel: String = "",
)

data class HadithBookData(
  val book: HadithBookId,
  val sections: List<HadithSectionMeta>,
  val hadiths: List<HadithItem>,
)

enum class LibraryMediaFilter(val label: String, val categoryId: Int?, val apiType: String) {
  FATWAS("الفتاوى الشرعية", null, "fatwa"),
  FIQH_BOOKS("كتب الفقه", 199946, "books"),
  SUNNAH_BOOKS("كتب السنة", 132381, "books"),
  PROPHETS_STORIES("سير وقصص الأنبياء والصحابة", 398195, "showall"),
}

data class IslamicContentEntry(
  val id: Long,
  val title: String,
  val summary: String,
  val fullBody: String,
  val author: String,
  val type: String,
  val attachmentUrl: String? = null,
  val attachmentType: String? = null,
  val attachmentSize: String? = null,
)

data class ReligiousNewsItem(
  val title: String,
  val source: String,
  val link: String,
  val publishedAt: String,
)

class IslamicLibraryRepository(private val context: Context) {

  private val cacheDir = File(context.filesDir, "hadith_cache").apply { mkdirs() }
  private val libraryCacheDir = File(context.filesDir, "library_cache").apply { mkdirs() }
  private val memoryHadiths = HashMap<HadithBookId, HadithBookData>()
  private val entryListType =
    Types.newParameterizedType(List::class.java, IslamicContentEntry::class.java)
  private val entryListAdapter = SakinaNetworkCache.moshi.adapter<List<IslamicContentEntry>>(entryListType)
  private val entryAdapter = SakinaNetworkCache.moshi.adapter(IslamicContentEntry::class.java)
  private val newsListType =
    Types.newParameterizedType(List::class.java, ReligiousNewsItem::class.java)
  private val newsListAdapter = SakinaNetworkCache.moshi.adapter<List<ReligiousNewsItem>>(newsListType)

  fun getAllLoadedHadiths(): List<Pair<HadithBookId, HadithItem>> {
    val result = mutableListOf<Pair<HadithBookId, HadithItem>>()
    // Include offline Nawawi/Qudsi/Curated immediately even if not yet opened in library
    memoryHadiths.forEach { (book, data) ->
      data.hadiths.forEach { item -> result.add(book to item) }
    }
    if (!memoryHadiths.containsKey(HadithBookId.AHMAD_SELECTIONS)) {
      ExpandedHadithCatalog.curatedAhmadSelections.forEach { result.add(HadithBookId.AHMAD_SELECTIONS to it) }
    }
    if (!memoryHadiths.containsKey(HadithBookId.RIYAD_SELECTIONS)) {
      ExpandedHadithCatalog.curatedRiyadSelections.forEach { result.add(HadithBookId.RIYAD_SELECTIONS to it) }
    }
    if (!memoryHadiths.containsKey(HadithBookId.BULUGH_SELECTIONS)) {
      ExpandedHadithCatalog.curatedBulughSelections.forEach { result.add(HadithBookId.BULUGH_SELECTIONS to it) }
    }
    if (!memoryHadiths.containsKey(HadithBookId.ADAB_SELECTIONS)) {
      ExpandedHadithCatalog.curatedAdabSelections.forEach { result.add(HadithBookId.ADAB_SELECTIONS to it) }
    }
    return result
  }

  suspend fun loadHadithBook(book: HadithBookId): Result<HadithBookData> =
    withContext(Dispatchers.IO) {
      memoryHadiths[book]?.let { return@withContext Result.success(it) }

      if (book.isCuratedSelection) {
        val list =
          when (book) {
            HadithBookId.AHMAD_SELECTIONS -> ExpandedHadithCatalog.curatedAhmadSelections
            HadithBookId.RIYAD_SELECTIONS -> ExpandedHadithCatalog.curatedRiyadSelections
            HadithBookId.BULUGH_SELECTIONS -> ExpandedHadithCatalog.curatedBulughSelections
            HadithBookId.ADAB_SELECTIONS -> ExpandedHadithCatalog.curatedAdabSelections
            else -> emptyList()
          }
        val parsed = HadithBookData(book = book, sections = emptyList(), hadiths = list)
        memoryHadiths[book] = parsed
        return@withContext Result.success(parsed)
      }

      // 1. Check bundled offline asset
      if (book.bundledAsset != null) {
        runCatching {
          val raw = context.assets.open(book.bundledAsset).bufferedReader().use { it.readText() }
          val parsed = parseHadithJson(book, raw)
          memoryHadiths[book] = parsed
          return@withContext Result.success(parsed)
        }
      }

      // 2. Check cached JSON file on disk
      val cacheFile = File(cacheDir, "${book.editionKey}.json")
      if (cacheFile.exists() && cacheFile.length() > 1000L) {
        runCatching {
          val raw = cacheFile.readText()
          val parsed = parseHadithJson(book, raw)
          memoryHadiths[book] = parsed
          return@withContext Result.success(parsed)
        }
      }

      // 3. Download full book from CDN and save locally for offline use
      runCatching {
        val raw = IslamicLibraryNetworkClient.hadithCdnApi.getHadithEditionRaw(book.editionKey).string()
        if (raw.length < 500) error("Invalid hadith payload")
        val parsed = parseHadithJson(book, raw)
        runCatching { cacheFile.writeText(raw) }
        memoryHadiths[book] = parsed
        parsed
      }
    }

  private fun parseHadithJson(book: HadithBookId, rawJson: String): HadithBookData {
    val root = JSONObject(rawJson)
    val metadata = root.optJSONObject("metadata")
    val sectionsObj = metadata?.optJSONObject("sections")
    val detailsObj = metadata?.optJSONObject("section_details")

    val sections = mutableListOf<HadithSectionMeta>()
    if (sectionsObj != null) {
      val keys = sectionsObj.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val title = sectionsObj.optString(key).trim()
        if (key != "0" && title.isNotEmpty()) {
          val det = detailsObj?.optJSONObject(key)
          sections.add(
            HadithSectionMeta(
              sectionNumber = key,
              title = title,
              firstHadith = det?.optInt("hadithnumber_first", 0) ?: 0,
              lastHadith = det?.optInt("hadithnumber_last", 0) ?: 0,
            )
          )
        }
      }
    }
    sections.sortBy { it.sectionNumber.toIntOrNull() ?: Int.MAX_VALUE }

    val arr = root.getJSONArray("hadiths")
    val hadiths = ArrayList<HadithItem>(arr.length())
    for (i in 0 until arr.length()) {
      val obj = arr.getJSONObject(i)
      val num = obj.optDouble("arabicnumber", obj.optDouble("hadithnumber", (i + 1).toDouble())).toInt()
      val text = obj.optString("text").trim()
      if (text.isNotEmpty()) {
        val gradesArr = obj.optJSONArray("grades")
        val grade =
          if (gradesArr != null && gradesArr.length() > 0) {
            gradesArr.optJSONObject(0)?.optString("grade")?.trim() ?: ""
          } else ""
        hadiths.add(HadithItem(number = num, text = text, grade = grade))
      }
    }

    return HadithBookData(book = book, sections = sections, hadiths = hadiths)
  }

  suspend fun loadLibraryEntries(
    filter: LibraryMediaFilter,
    page: Int = 1,
    forceRefresh: Boolean = false,
  ): Result<List<IslamicContentEntry>> =
    withContext(Dispatchers.IO) {
      val cacheFile = File(libraryCacheDir, "list_${filter.name}_p$page.json")
      val ttlMs = if (SakinaNetworkCache.isDataSaverEnabled) 14L * 86_400_000L else 2L * 86_400_000L
      if (!forceRefresh && cacheFile.exists()) {
        val fresh = (System.currentTimeMillis() - cacheFile.lastModified()) < ttlMs
        if (fresh || !SakinaNetworkCache.isNetworkConnected(context)) {
          val cached = runCatching { entryListAdapter.fromJson(cacheFile.readText()) }.getOrNull()
          if (!cached.isNullOrEmpty()) return@withContext Result.success(cached)
        }
      }

      val netResult = runCatching {
        val response =
          if (filter.categoryId == null) {
            IslamicLibraryNetworkClient.islamHouseApi.getItemsByType(filter.apiType, page)
          } else {
            IslamicLibraryNetworkClient.islamHouseApi.getCategoryItems(
              categoryId = filter.categoryId,
              type = filter.apiType,
              page = page,
            )
          }
        val mapped = response.data.map { dto ->
          val cleanBody = stripHtml(dto.fullDescription ?: dto.description ?: "")
          val author = dto.preparedBy.firstOrNull()?.title?.trim().orEmpty()
          val attachment = dto.attachments.firstOrNull()
          IslamicContentEntry(
            id = dto.id,
            title = dto.title.trim(),
            summary = stripHtml(dto.description ?: cleanBody).take(220),
            fullBody = cleanBody.ifBlank { dto.title.trim() },
            author = author.ifBlank { "المكتبة الإسلامية الموثوقة" },
            type = dto.type,
            attachmentUrl = attachment?.url,
            attachmentType = attachment?.extensionType,
            attachmentSize = attachment?.size,
          )
        }
        if (mapped.isNotEmpty()) {
          runCatching { cacheFile.writeText(entryListAdapter.toJson(mapped)) }
        }
        mapped
      }
      if (netResult.isSuccess) return@withContext netResult
      val stale = runCatching {
        if (cacheFile.exists()) entryListAdapter.fromJson(cacheFile.readText()) else null
      }.getOrNull()
      if (!stale.isNullOrEmpty()) Result.success(stale) else netResult
    }

  suspend fun loadEntryDetails(itemId: Long): Result<IslamicContentEntry> =
    withContext(Dispatchers.IO) {
      val cacheFile = File(libraryCacheDir, "item_$itemId.json")
      if (cacheFile.exists()) {
        val cached = runCatching { entryAdapter.fromJson(cacheFile.readText()) }.getOrNull()
        if (cached != null) return@withContext Result.success(cached)
      }
      runCatching {
        val dto = IslamicLibraryNetworkClient.islamHouseApi.getItemDetails(itemId)
        val cleanBody = stripHtml(dto.fullDescription ?: dto.description ?: "")
        val author = dto.preparedBy.firstOrNull()?.title?.trim().orEmpty()
        val attachment = dto.attachments.firstOrNull()
        val mapped = IslamicContentEntry(
          id = dto.id,
          title = dto.title.trim(),
          summary = stripHtml(dto.description ?: "").take(220),
          fullBody = cleanBody.ifBlank { dto.title.trim() },
          author = author.ifBlank { "المكتبة الإسلامية الموثوقة" },
          type = dto.type,
          attachmentUrl = attachment?.url,
          attachmentType = attachment?.extensionType,
          attachmentSize = attachment?.size,
        )
        runCatching { cacheFile.writeText(entryAdapter.toJson(mapped)) }
        mapped
      }
    }

  suspend fun loadLiveReligiousNews(
    sourceFilter: String = "azhar",
    forceRefresh: Boolean = false,
  ): Result<List<ReligiousNewsItem>> =
    withContext(Dispatchers.IO) {
      val cacheFile = File(libraryCacheDir, "news_${sourceFilter}.json")
      val ttlMs = if (SakinaNetworkCache.isDataSaverEnabled) 12L * 3_600_000L else 3L * 3_600_000L
      if (!forceRefresh && cacheFile.exists()) {
        val fresh = (System.currentTimeMillis() - cacheFile.lastModified()) < ttlMs
        if (fresh || !SakinaNetworkCache.isNetworkConnected(context)) {
          val cached = runCatching { newsListAdapter.fromJson(cacheFile.readText()) }.getOrNull()
          if (!cached.isNullOrEmpty()) return@withContext Result.success(cached)
        }
      }

      val netResult = runCatching {
        val url =
          when (sourceFilter) {
            "islamic_world" ->
              "https://news.google.com/rss/search?q=%D8%A7%D9%84%D8%B4%D8%A4%D9%88%D9%86+%D8%A7%D9%84%D8%A5%D8%B3%D9%84%D8%A7%D9%85%D9%8A%D8%A9+%D8%A3%D9%88+%D8%A7%D9%84%D9%85%D8%B3%D8%AC%D8%AF+%D8%A7%D9%84%D8%AD%D8%B1%D8%A7%D9%85+%D8%A3%D9%88+%D8%A7%D9%84%D8%A3%D9%82%D8%B5%D9%89&hl=ar&gl=EG&ceid=EG:ar"
            "fatwa_news" ->
              "https://news.google.com/rss/search?q=%D8%AF%D8%A7%D8%B1+%D8%A7%D9%84%D8%A5%D9%81%D8%AA%D8%A7%D8%A1+%D8%A3%D9%88+%D9%85%D8%AC%D9%85%D8%B9+%D8%A7%D9%84%D8%A8%D8%AD%D9%88%D8%AB+%D8%A7%D9%84%D8%A5%D8%B3%D9%84%D8%A7%D9%85%D9%8A%D8%A9&hl=ar&gl=EG&ceid=EG:ar"
            else ->
              "https://news.google.com/rss/search?q=%D8%A7%D9%84%D8%A3%D8%B2%D9%87%D8%B1+%D8%A7%D9%84%D8%B4%D8%B1%D9%8A%D9%81+%D8%A3%D9%88+%D8%A7%D9%84%D8%A3%D9%88%D9%82%D8%A7%D9%81+%D8%A3%D9%88+%D8%AF%D8%A7%D8%B1+%D8%A7%D9%84%D8%A5%D9%81%D8%AA%D8%A7%D8%A1&hl=ar&gl=EG&ceid=EG:ar"
          }
        val req = Request.Builder().url(url).build()
        val xmlString =
          IslamicLibraryNetworkClient.sharedHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            resp.body?.string() ?: error("Empty RSS")
          }
        val parsed = parseRssXml(xmlString)
        if (parsed.isNotEmpty()) {
          runCatching { cacheFile.writeText(newsListAdapter.toJson(parsed)) }
        }
        parsed
      }
      if (netResult.isSuccess) return@withContext netResult
      val stale = runCatching {
        if (cacheFile.exists()) newsListAdapter.fromJson(cacheFile.readText()) else null
      }.getOrNull()
      if (!stale.isNullOrEmpty()) Result.success(stale) else netResult
    }

  private fun parseRssXml(xml: String): List<ReligiousNewsItem> {
    val items = mutableListOf<ReligiousNewsItem>()
    val parser = Xml.newPullParser()
    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
    parser.setInput(StringReader(xml))

    var eventType = parser.eventType
    var insideItem = false
    var currentTag = ""
    var title = ""
    var link = ""
    var pubDate = ""
    var source = ""

    while (eventType != XmlPullParser.END_DOCUMENT && items.size < 30) {
      when (eventType) {
        XmlPullParser.START_TAG -> {
          currentTag = parser.name
          if (currentTag.equals("item", ignoreCase = true)) {
            insideItem = true
            title = ""
            link = ""
            pubDate = ""
            source = ""
          }
        }
        XmlPullParser.TEXT -> {
          if (insideItem) {
            val txt = parser.text ?: ""
            when (currentTag.lowercase()) {
              "title" -> title += txt
              "link" -> link += txt
              "pubdate" -> pubDate += txt
              "source" -> source += txt
            }
          }
        }
        XmlPullParser.END_TAG -> {
          if (parser.name.equals("item", ignoreCase = true) && insideItem) {
            insideItem = false
            val cleanTitle = title.trim()
            val cleanLink = link.trim()
            if (cleanTitle.isNotEmpty() && cleanLink.startsWith("http")) {
              val displaySource =
                source.trim().ifBlank {
                  cleanTitle.substringAfterLast(" - ", "").trim().ifBlank { "أخبار إسلامية" }
                }
              val headline =
                if (cleanTitle.contains(" - ")) cleanTitle.substringBeforeLast(" - ").trim()
                else cleanTitle
              items.add(
                ReligiousNewsItem(
                  title = headline,
                  source = displaySource,
                  link = cleanLink,
                  publishedAt = pubDate.take(16).trim(),
                )
              )
            }
          }
          currentTag = ""
        }
      }
      eventType = parser.next()
    }
    return items
  }

  private fun stripHtml(raw: String): String {
    if (raw.isBlank()) return ""
    val decoded = Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString()
    return decoded.replace(Regex("\\n{3,}"), "\n\n").trim()
  }
}
