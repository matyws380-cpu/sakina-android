package com.example.model

enum class QuranRiwayah(
  val id: String,
  val arabicName: String,
  val editionKey: String,
) {
  HAFS_UTHMANI("hafs", "حفص عن عاصم (العثماني)", "ara-quranuthmani"),
  WARSH("warsh", "ورش عن نافع", "ara-quranwarsh"),
  QALOON("qaloon", "قالون عن نافع", "ara-quranqaloon"),
  DOORI("doori", "الدوري عن أبي عمرو", "ara-qurandoori"),
  SOOSI("soosi", "السوسي عن أبي عمرو", "ara-quransoosi"),
  SIMPLE("simple", "الإملائي المبسط", "ara-quranacademy");

  companion object {
    fun fromId(id: String): QuranRiwayah = entries.firstOrNull { it.id == id } ?: HAFS_UTHMANI
  }
}

data class SurahMeta(
  val number: Int,
  val arabicName: String,
  val ayahCount: Int,
  val isMakki: Boolean,
)

data class QuranVerse(
  val chapter: Int,
  val verse: Int,
  val text: String,
)

data class QuranRadioStation(
  val id: Int,
  val name: String,
  val url: String,
)

data class MoshafInfo(
  val id: Int,
  val name: String,
  val server: String,
  val surahTotal: Int,
  val availableSurahs: Set<Int>,
) {
  fun buildSurahUrl(surahNumber: Int): String {
    val cleanServer = if (server.endsWith("/")) server else "$server/"
    val padded = surahNumber.toString().padStart(3, '0')
    return "$cleanServer$padded.mp3"
  }
}

data class ReciterInfo(
  val id: Int,
  val name: String,
  val letter: String,
  val moshafs: List<MoshafInfo>,
)

data class InstalledAppInfo(
  val packageName: String,
  val appName: String,
  val isSuggestedDistraction: Boolean,
)

object SurahCatalog {
  val all: List<SurahMeta> =
    listOf(
      SurahMeta(1, "الفاتحة", 7, true),
      SurahMeta(2, "البقرة", 286, false),
      SurahMeta(3, "آل عمران", 200, false),
      SurahMeta(4, "النساء", 176, false),
      SurahMeta(5, "المائدة", 120, false),
      SurahMeta(6, "الأنعام", 165, true),
      SurahMeta(7, "الأعراف", 206, true),
      SurahMeta(8, "الأنفال", 75, false),
      SurahMeta(9, "التوبة", 129, false),
      SurahMeta(10, "يونس", 109, true),
      SurahMeta(11, "هود", 123, true),
      SurahMeta(12, "يوسف", 111, true),
      SurahMeta(13, "الرعد", 43, false),
      SurahMeta(14, "إبراهيم", 52, true),
      SurahMeta(15, "الحجر", 99, true),
      SurahMeta(16, "النحل", 128, true),
      SurahMeta(17, "الإسراء", 111, true),
      SurahMeta(18, "الكهف", 110, true),
      SurahMeta(19, "مريم", 98, true),
      SurahMeta(20, "طه", 135, true),
      SurahMeta(21, "الأنبياء", 112, true),
      SurahMeta(22, "الحج", 78, false),
      SurahMeta(23, "المؤمنون", 118, true),
      SurahMeta(24, "النور", 64, false),
      SurahMeta(25, "الفرقان", 77, true),
      SurahMeta(26, "الشعراء", 227, true),
      SurahMeta(27, "النمل", 93, true),
      SurahMeta(28, "القصص", 88, true),
      SurahMeta(29, "العنكبوت", 69, true),
      SurahMeta(30, "الروم", 60, true),
      SurahMeta(31, "لقمان", 34, true),
      SurahMeta(32, "السجدة", 30, true),
      SurahMeta(33, "الأحزاب", 73, false),
      SurahMeta(34, "سبأ", 54, true),
      SurahMeta(35, "فاطر", 45, true),
      SurahMeta(36, "يس", 83, true),
      SurahMeta(37, "الصافات", 182, true),
      SurahMeta(38, "ص", 88, true),
      SurahMeta(39, "الزمر", 75, true),
      SurahMeta(40, "غافر", 85, true),
      SurahMeta(41, "فصلت", 54, true),
      SurahMeta(42, "الشورى", 53, true),
      SurahMeta(43, "الزخرف", 89, true),
      SurahMeta(44, "الدخان", 59, true),
      SurahMeta(45, "الجاثية", 37, true),
      SurahMeta(46, "الأحقاف", 35, true),
      SurahMeta(47, "محمد", 38, false),
      SurahMeta(48, "الفتح", 29, false),
      SurahMeta(49, "الحجرات", 18, false),
      SurahMeta(50, "ق", 45, true),
      SurahMeta(51, "الذاريات", 60, true),
      SurahMeta(52, "الطور", 49, true),
      SurahMeta(53, "النجم", 62, true),
      SurahMeta(54, "القمر", 55, true),
      SurahMeta(55, "الرحمن", 78, false),
      SurahMeta(56, "الواقعة", 96, true),
      SurahMeta(57, "الحديد", 29, false),
      SurahMeta(58, "المجادلة", 22, false),
      SurahMeta(59, "الحشر", 24, false),
      SurahMeta(60, "الممتحنة", 13, false),
      SurahMeta(61, "الصف", 14, false),
      SurahMeta(62, "الجمعة", 11, false),
      SurahMeta(63, "المنافقون", 11, false),
      SurahMeta(64, "التغابن", 18, false),
      SurahMeta(65, "الطلاق", 12, false),
      SurahMeta(66, "التحريم", 12, false),
      SurahMeta(67, "الملك", 30, true),
      SurahMeta(68, "القلم", 52, true),
      SurahMeta(69, "الحاقة", 52, true),
      SurahMeta(70, "المعارج", 44, true),
      SurahMeta(71, "نوح", 28, true),
      SurahMeta(72, "الجن", 28, true),
      SurahMeta(73, "المزمل", 20, true),
      SurahMeta(74, "المدثر", 56, true),
      SurahMeta(75, "القيامة", 40, true),
      SurahMeta(76, "الإنسان", 31, false),
      SurahMeta(77, "المرسلات", 50, true),
      SurahMeta(78, "النبأ", 40, true),
      SurahMeta(79, "النازعات", 46, true),
      SurahMeta(80, "عبس", 42, true),
      SurahMeta(81, "التكوير", 29, true),
      SurahMeta(82, "الانفطار", 19, true),
      SurahMeta(83, "المطففين", 36, true),
      SurahMeta(84, "الانشقاق", 25, true),
      SurahMeta(85, "البروج", 22, true),
      SurahMeta(86, "الطارق", 17, true),
      SurahMeta(87, "الأعلى", 19, true),
      SurahMeta(88, "الغاشية", 26, true),
      SurahMeta(89, "الفجر", 30, true),
      SurahMeta(90, "البلد", 20, true),
      SurahMeta(91, "الشمس", 15, true),
      SurahMeta(92, "الليل", 21, true),
      SurahMeta(93, "الضحى", 11, true),
      SurahMeta(94, "الشرح", 8, true),
      SurahMeta(95, "التين", 8, true),
      SurahMeta(96, "العلق", 19, true),
      SurahMeta(97, "القدر", 5, true),
      SurahMeta(98, "البينة", 8, false),
      SurahMeta(99, "الزلزلة", 8, false),
      SurahMeta(100, "العاديات", 11, true),
      SurahMeta(101, "القارعة", 11, true),
      SurahMeta(102, "التكاثر", 8, true),
      SurahMeta(103, "العصر", 3, true),
      SurahMeta(104, "الهمزة", 9, true),
      SurahMeta(105, "الفيل", 5, true),
      SurahMeta(106, "قريش", 4, true),
      SurahMeta(107, "الماعون", 7, true),
      SurahMeta(108, "الكوثر", 3, true),
      SurahMeta(109, "الكافرون", 6, true),
      SurahMeta(110, "النصر", 3, false),
      SurahMeta(111, "المسد", 5, true),
      SurahMeta(112, "الإخلاص", 4, true),
      SurahMeta(113, "الفلق", 5, true),
      SurahMeta(114, "الناس", 6, true),
    )

  fun find(number: Int): SurahMeta = all.firstOrNull { it.number == number } ?: all.first()
}
