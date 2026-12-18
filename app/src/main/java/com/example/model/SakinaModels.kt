package com.example.model

enum class ThemeMode(val id: String) {
  SYSTEM("system"),
  LIGHT("light"),
  DARK("dark");

  companion object {
    fun fromId(id: String): ThemeMode = entries.firstOrNull { it.id == id } ?: SYSTEM
  }
}

enum class CalculationMethod(
  val id: String,
  val arabicName: String,
  val fajrAngle: Double,
  val ishaAngle: Double,
  val ishaIntervalMinutes: Int? = null,
) {
  EGYPTIAN("egyptian", "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
  UMM_AL_QURA("umm_al_qura", "أم القرى (مكة المكرمة)", 18.5, 0.0, ishaIntervalMinutes = 90),
  MWL("mwl", "رابطة العالم الإسلامي", 18.0, 17.0),
  ISNA("isna", "الجمعية الإسلامية لأمريكا الشمالية", 15.0, 15.0),
  KARACHI("karachi", "جامعة العلوم الإسلامية بكراتشي", 18.0, 18.0);

  companion object {
    fun fromId(id: String): CalculationMethod = entries.firstOrNull { it.id == id } ?: EGYPTIAN
  }
}

data class CityLocation(
  val id: String,
  val arabicName: String,
  val countryArabic: String,
  val latitude: Double,
  val longitude: Double,
  val timeZoneId: String,
)

object PresetCities {
  val list: List<CityLocation> =
    listOf(
      CityLocation("cairo", "القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo"),
      CityLocation("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo"),
      CityLocation("giza", "الجيزة", "مصر", 30.0131, 31.2089, "Africa/Cairo"),
      CityLocation("mansoura", "المنصورة", "مصر", 31.0409, 31.3785, "Africa/Cairo"),
      CityLocation("aswan", "أسوان", "مصر", 24.0889, 32.8998, "Africa/Cairo"),
      CityLocation("makkah", "مكة المكرمة", "السعودية", 21.3891, 39.8579, "Asia/Riyadh"),
      CityLocation("madinah", "المدينة المنورة", "السعودية", 24.5247, 39.5692, "Asia/Riyadh"),
      CityLocation("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh"),
      CityLocation("jeddah", "جدة", "السعودية", 21.4858, 39.1925, "Asia/Riyadh"),
      CityLocation("dubai", "دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai"),
      CityLocation("amman", "عمّان", "الأردن", 31.9454, 35.9284, "Asia/Amman"),
      CityLocation("jerusalem", "القدس الشريف", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem"),
      CityLocation("doha", "الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar"),
      CityLocation("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait"),
      CityLocation("muscat", "مسقط", "عُمان", 23.5880, 58.3829, "Asia/Muscat"),
      CityLocation("baghdad", "بغداد", "العراق", 33.3152, 44.3661, "Asia/Baghdad"),
      CityLocation("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, "Africa/Casablanca"),
      CityLocation("tunis", "تونس", "تونس", 36.8065, 10.1815, "Africa/Tunis"),
      CityLocation("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, "Africa/Algiers"),
      CityLocation("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, "Africa/Khartoum"),
      CityLocation("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul"),
      CityLocation("london", "لندن", "المملكة المتحدة", 51.5072, -0.1276, "Europe/London"),
    )

  fun findById(id: String): CityLocation = list.firstOrNull { it.id == id } ?: list.first()

  fun defaultForTimeZone(timeZoneId: String = java.util.TimeZone.getDefault().id): Pair<CityLocation, CalculationMethod> {
    return when {
      timeZoneId.contains("Cairo", ignoreCase = true) ->
        findById("cairo") to CalculationMethod.EGYPTIAN
      timeZoneId.contains("Riyadh", ignoreCase = true) ->
        findById("riyadh") to CalculationMethod.UMM_AL_QURA
      timeZoneId.contains("Dubai", ignoreCase = true) ->
        findById("dubai") to CalculationMethod.UMM_AL_QURA
      timeZoneId.contains("Amman", ignoreCase = true) ->
        findById("amman") to CalculationMethod.MWL
      timeZoneId.contains("Jerusalem", ignoreCase = true) ->
        findById("jerusalem") to CalculationMethod.MWL
      timeZoneId.contains("Qatar", ignoreCase = true) ->
        findById("doha") to CalculationMethod.UMM_AL_QURA
      timeZoneId.contains("Kuwait", ignoreCase = true) ->
        findById("kuwait") to CalculationMethod.UMM_AL_QURA
      timeZoneId.contains("Muscat", ignoreCase = true) ->
        findById("muscat") to CalculationMethod.UMM_AL_QURA
      timeZoneId.contains("Baghdad", ignoreCase = true) ->
        findById("baghdad") to CalculationMethod.MWL
      timeZoneId.contains("Casablanca", ignoreCase = true) ->
        findById("casablanca") to CalculationMethod.MWL
      timeZoneId.contains("Tunis", ignoreCase = true) ->
        findById("tunis") to CalculationMethod.MWL
      timeZoneId.contains("Algiers", ignoreCase = true) ->
        findById("algiers") to CalculationMethod.MWL
      timeZoneId.contains("Khartoum", ignoreCase = true) ->
        findById("khartoum") to CalculationMethod.EGYPTIAN
      timeZoneId.contains("Istanbul", ignoreCase = true) ->
        findById("istanbul") to CalculationMethod.MWL
      timeZoneId.contains("London", ignoreCase = true) || timeZoneId.startsWith("Europe/") ->
        findById("london") to CalculationMethod.MWL
      timeZoneId.startsWith("America/") ->
        findById("london") to CalculationMethod.ISNA
      else -> findById("makkah") to CalculationMethod.UMM_AL_QURA
    }
  }

  fun findNearestCity(latitude: Double, longitude: Double): CityLocation {
    return list.minByOrNull { city ->
      val dLat = city.latitude - latitude
      val dLng = city.longitude - longitude
      dLat * dLat + dLng * dLng
    } ?: list.first()
  }
}

enum class PrayerType(val arabicName: String) {
  FAJR("الفجر"),
  SUNRISE("الشروق"),
  DHUHR("الظهر"),
  ASR("العصر"),
  MAGHRIB("المغرب"),
  ISHA("العشاء"),
}

data class PrayerTimeEntry(
  val type: PrayerType,
  val formattedTime: String,
  val timeMillis: Long,
  val isNext: Boolean = false,
)

data class PrayerSchedule(
  val entries: List<PrayerTimeEntry>,
  val nextPrayer: PrayerTimeEntry,
  val remainingMillis: Long,
  val duhaFormattedTime: String = "",
  val lastThirdNightFormattedTime: String = "",
  val imsakFormattedTime: String = "",
  val midnightFormattedTime: String = "",
  val calculatedAtMillis: Long = System.currentTimeMillis(),
)

data class DhikrItem(
  val id: String,
  val text: String,
  val reference: String,
  val virtue: String,
  val targetCount: Int,
)

data class AzkarCategory(
  val id: String,
  val title: String,
  val subtitle: String,
  val items: List<DhikrItem>,
)

data class DailyAyah(
  val text: String,
  val surahRef: String,
  val reflection: String,
)

data class DailyHadith(
  val text: String,
  val source: String,
  val grade: String,
)

enum class DashboardCardId(val id: String, val arabicLabel: String) {
  HERO_PRAYER("hero_prayer", "بطاقة الصلاة القادمة والعد التنازلي"),
  QUICK_ACTIONS("quick_actions", "اختصارات الأقسام"),
  PRAYERS_LIST("prayers_list", "جدول الصلوات الخمس والسنن"),
  QIBLA_MINI("qibla_mini", "بطاقة اتجاه القبلة"),
  KHATMA_WORSHIP("khatma_worship", "متابعة الورد والعبادات"),
  DAILY_DHIKR("daily_dhikr", "الذكر اليومي"),
  DAILY_AYAH("daily_ayah", "آية وتدبّر اليوم"),
  DAILY_HADITH("daily_hadith", "حديث اليوم الموثق"),
  DAILY_STORY("daily_story", "قصة اليوم من السيرة والأنبياء");

  companion object {
    val defaultOrderIds: List<String> = entries.map { it.id }

    fun fromId(id: String): DashboardCardId? = entries.firstOrNull { it.id == id }
  }
}

enum class TafsirSource(
  val id: Int,
  val arabicName: String,
  val authorArabic: String,
  val isOfflineBundled: Boolean = false,
) {
  MUYASSAR(16, "التفسير الميسر", "مجمع الملك فهد • متاح بدون نت", isOfflineBundled = true),
  IBN_KATHIR(14, "تفسير ابن كثير", "الحافظ ابن كثير الدمشقي"),
  SAADI(91, "تفسير السعدي", "الشيخ عبد الرحمن السعدي"),
  QURTUBI(90, "تفسير القرطبي", "الإمام القرطبي"),
  TABARI(15, "تفسير الطبري", "الإمام ابن جرير الطبري"),
  BAGHAWI(94, "تفسير البغوي", "الإمام البغوي");

  companion object {
    fun fromId(id: Int): TafsirSource = entries.firstOrNull { it.id == id } ?: MUYASSAR
  }
}

enum class QuranTranslationOption(
  val id: Int,
  val arabicName: String,
  val translatorName: String,
) {
  ENGLISH_SAHEEH(20, "الإنجليزية (Saheeh)", "Saheeh International"),
  ENGLISH_HALEEM(85, "الإنجليزية (Abdel Haleem)", "M.A.S. Abdel Haleem"),
  FRENCH(136, "الفرنسية", "Montada Islamic Foundation"),
  TURKISH(210, "التركية", "Dar Al-Salam Center"),
  INDONESIAN(134, "الإندونيسية", "King Fahad Quran Complex"),
  URDU(234, "الأردية", "Fatah Muhammad Jalandhari"),
  SPANISH(83, "الإسبانية", "Sheikh Isa Garcia"),
  GERMAN(208, "الألمانية", "Abu Reda");

  companion object {
    fun fromId(id: Int): QuranTranslationOption =
      entries.firstOrNull { it.id == id } ?: ENGLISH_SAHEEH
  }
}

data class AyahAudioReciter(
  val editionId: String,
  val arabicName: String,
) {
  companion object {
    val list: List<AyahAudioReciter> =
      listOf(
        AyahAudioReciter("ar.alafasy", "مشاري راشد العفاسي"),
        AyahAudioReciter("ar.husary", "محمود خليل الحصري (مرتل)"),
        AyahAudioReciter("ar.minshawi", "محمد صديق المنشاوي"),
        AyahAudioReciter("ar.abdurrahmaansudais", "عبد الرحمن السديس"),
        AyahAudioReciter("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد"),
        AyahAudioReciter("ar.shaatree", "أبو بكر الشاطري"),
        AyahAudioReciter("ar.ahmedajamy", "أحمد بن علي العجمي"),
        AyahAudioReciter("ar.hudhaify", "علي الحذيفي"),
      )
  }
}

enum class RecentContentType(val id: String, val arabicLabel: String) {
  QURAN_SURAH("quran_surah", "قرآن"),
  MUSHAF_PAGE("mushaf_page", "مصحف"),
  HADITH_BOOK("hadith_book", "حديث"),
  LIBRARY_ARTICLE("library_article", "مكتبة"),
  RADIO_STREAM("radio_stream", "إذاعة"),
  AZKAR_CATEGORY("azkar_category", "أذكار");

  companion object {
    fun fromId(id: String): RecentContentType = entries.firstOrNull { it.id == id } ?: QURAN_SURAH
  }
}

data class RecentContentItem(
  val id: String,
  val type: RecentContentType,
  val title: String,
  val subtitle: String,
  val routeKey: String,
  val timestampMillis: Long = System.currentTimeMillis(),
)

