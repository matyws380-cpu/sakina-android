package com.example.data

enum class ContentVerificationStatus(val arabicLabel: String) {
  VERIFIED_TEXT("نص موثق"),
  VERIFIED_SOURCE("مصدر معتمد"),
  EDITORIAL_SUMMARY("صياغة تحريرية من مصادر التراث"),
  GUIDANCE_REFERENCE("ضوابط شرعية استرشادية"),
}

data class ContentSourceAttribution(
  val id: String,
  val domainTitle: String,
  val primarySources: String,
  val authorityOrReference: String,
  val verificationNote: String,
  val status: ContentVerificationStatus,
  val hostDomain: String? = null,
)

object ContentAttributionRegistry {
  val all: List<ContentSourceAttribution> =
    listOf(
      ContentSourceAttribution(
        id = "quran",
        domainTitle = "القرآن الكريم والروايات",
        primarySources = "مصحف المدينة المنورة بالرسم العثماني (٦٠٤ صفحة)",
        authorityOrReference = "مجمع الملك فهد لطباعة المصحف الشريف • Quran.com API",
        verificationNote = "النص القرآني محفوظ محلياً بالرسم العثماني ومفصول بصرياً عن الترجمات والتفاسير.",
        status = ContentVerificationStatus.VERIFIED_TEXT,
        hostDomain = "api.quran.com",
      ),
      ContentSourceAttribution(
        id = "tafsir",
        domainTitle = "التفاسير الستة المعتمدة",
        primarySources = "التفسير الميسر، ابن كثير، الطبري، السعدي، القرطبي، البغوي",
        authorityOrReference = "مجمع الملك فهد • Quran.com & Spa5k Tafsir Archive",
        verificationNote = "يُعرض اسم الكتاب والمفسر صراحة مع كل آية عند التبديل بين المصادر.",
        status = ContentVerificationStatus.VERIFIED_SOURCE,
        hostDomain = "cdn.jsdelivr.net",
      ),
      ContentSourceAttribution(
        id = "hadith",
        domainTitle = "الحديث النبوي الشريف",
        primarySources = "صحيح البخاري، صحيح مسلم، السنن الأربع، موطأ مالك، الأربعون النووية والقدسية",
        authorityOrReference = "موسوعة الحديث النبوي • Fawazahmed0 Hadith Archive",
        verificationNote = "فصل تام بين المتن النبوي والشرح والموضوع، مع بيان الكتاب والباب والدرجة عند توفرها.",
        status = ContentVerificationStatus.VERIFIED_SOURCE,
        hostDomain = "cdn.jsdelivr.net",
      ),
      ContentSourceAttribution(
        id = "azkar",
        domainTitle = "الأذكار والأدعية والرقية",
        primarySources = "كتاب حصن المسلم والأذكار الثابتة في الصحيحين والسنن",
        authorityOrReference = "د. سعيد بن وهف القحطاني • نصوص مخرّجة محلياً",
        verificationNote = "كل ذكر مصحوب بعداده المأثور وعزوه إلى مصدره في كتب السنة.",
        status = ContentVerificationStatus.VERIFIED_TEXT,
      ),
      ContentSourceAttribution(
        id = "seerah_stories",
        domainTitle = "السيرة النبوية والأنبياء والصحابة",
        primarySources = "البداية والنهاية لابن كثير، سيرة ابن هشام، الرحيق المختوم، سير أعلام النبلاء",
        authorityOrReference = "ملخصات تحريرية مراجَعة تاريخياً",
        verificationNote = "صياغة قصصية تحريرية منسوبة إلى مصادرها التاريخية دون نسبة روايات غير موثقة.",
        status = ContentVerificationStatus.EDITORIAL_SUMMARY,
      ),
      ContentSourceAttribution(
        id = "fiqh_aqeeda",
        domainTitle = "الفقه الميسر والعقيدة والمكتبة",
        primarySources = "عرض مقارن للمذاهب الأربعة مع أرشيف الفتاوى والكتب الموثقة",
        authorityOrReference = "موسوعة دار الإسلام • IslamHouse Public API",
        verificationNote = "يعرض الفقه المتفق عليه وآراء المذاهب باحترام ووضوح بعيداً عن الخلافات الحادة.",
        status = ContentVerificationStatus.VERIFIED_SOURCE,
        hostDomain = "api3.islamhouse.com",
      ),
      ContentSourceAttribution(
        id = "dreams",
        domainTitle = "تفسير الرؤى والأحلام",
        primarySources = "ضوابط تعبير الرؤيا في السنة وتراث ابن سيرين والنابلسي",
        authorityOrReference = "قواعد استرشادية ظنية • بحث رموز محلي",
        verificationNote = "التعبير اجتهاد استرشادي مبني على القرائن ولا يُبنى عليه حكم شرعي أو يقين.",
        status = ContentVerificationStatus.GUIDANCE_REFERENCE,
      ),
      ContentSourceAttribution(
        id = "radio_audio",
        domainTitle = "التلاوات والإذاعات المباشرة",
        primarySources = "إذاعات القرآن وتلاوات كبار القراء بجودة متكيفة مع وضع توفير الإنترنت",
        authorityOrReference = "بوابات MP3Quran & Quranicaudio العامة",
        verificationNote = "لا يتم جمع بيانات استماع؛ تُخزن السور المحمّلة محلياً على جهازك فقط.",
        status = ContentVerificationStatus.VERIFIED_SOURCE,
        hostDomain = "mp3quran.net",
      ),
    )

  fun findById(id: String): ContentSourceAttribution? = all.firstOrNull { it.id == id }
}
