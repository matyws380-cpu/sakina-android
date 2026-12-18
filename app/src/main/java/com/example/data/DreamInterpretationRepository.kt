package com.example.data

import android.content.Context
import com.example.core.ArabicTextNormalizer
import com.example.model.DreamAiAnalysisResult
import com.example.model.DreamCategory
import com.example.model.DreamSymbolEntry
import java.io.File
import java.security.MessageDigest
import org.json.JSONArray
import org.json.JSONObject

data class DreamEtiquetteRule(
  val id: String,
  val title: String,
  val guidance: String,
  val reference: String,
  val isForGoodDream: Boolean,
)

object DreamInterpretationRepository {

  val etiquetteRules: List<DreamEtiquetteRule> =
    listOf(
      DreamEtiquetteRule(
        id = "three_types",
        title = "أقسام ما يراه النائم ثلاثة",
        guidance =
          "ليست كل منامات الإنسان رؤى؛ فالرؤيا الصالحة من الله تبشير أو تنبيه لطيف، والحلم المزعج من الشيطان ليحزن المؤمن، وحديث النفس مما يشغل بال المرء في يقظته من هموم وأعمال.",
        reference = "صحيح مسلم — باب الرؤيا",
        isForGoodDream = true,
      ),
      DreamEtiquetteRule(
        id = "good_dream_adab",
        title = "آداب الرؤيا الصالحة المبشرة",
        guidance =
          "إذا رأى المسلم ما يحب: يحمد الله على نعمته، ويستبشر خيراً، ولا يُحدّث بها إلا من يحبّ أو ناصحاً عالماً أميناً يرجو له الخير.",
        reference = "صحيح البخاري — كتاب التعبير",
        isForGoodDream = true,
      ),
      DreamEtiquetteRule(
        id = "bad_dream_adab",
        title = "آداب الرؤيا المكروهة والكابوس",
        guidance =
          "إذا رأى ما يكره: يستعيذ بالله من شرها ومن شر الشيطان ثلاثاً، ويتفل عن يساره ثلاثاً، ويتحول عن جنبه الذي كان عليه، ولا يُحدّث بها أحداً البتة؛ فإنها لن تضره بإذن الله.",
        reference = "متفق عليه",
        isForGoodDream = false,
      ),
      DreamEtiquetteRule(
        id = "morning_sadiqah",
        title = "أصدق الرؤيا وقت السحر والصلاح",
        guidance =
          "أصدق الناس رؤيا أصدقهم حديثاً في اليقظة، وتكثر الرؤيا الصالحة بالأسحار بعد الوضوء والذكر والنوم على طهارة.",
        reference = "صحيح مسلم",
        isForGoodDream = true,
      ),
      DreamEtiquetteRule(
        id = "no_ruling",
        title = "التعبير اجتهاد وظن لا يُبنى عليه حكم",
        guidance =
          "تعبير الرؤى علم ظني اجتهادي يختلف باختلاف حال الرائي وصلاحه وظرفه، ولا تُبنى عليه أحكام شرعية ولا اتهامات للناس ولا قطع أرحام.",
        reference = "أصول التعبير عند ابن سيرين والنابلسي",
        isForGoodDream = true,
      ),
    )

  val symbols: List<DreamSymbolEntry> =
    listOf(
      // WORSHIP
      DreamSymbolEntry(
        id = "kaaba",
        keyword = "الكعبة المشرفة والطواف",
        category = DreamCategory.WORSHIP,
        classicalMeaning = "رمز للهدى والأمان واجتماع القلوب على الحق، أو بشارة بأداء حج أو عمرة.",
        positiveIndicators = "طمانينة في الدين، تيسير أمر معلق، ورفعة في المنزلة والسمعة الطيبة.",
        advisoryNote = "يُستحب الإكثار من الدعاء والصلوات في المسجد والحرص على بر الوالدين.",
        sourceRef = "ابن سيرين • كتاب تعبير الرؤيا",
      ),
      DreamSymbolEntry(
        id = "quran_reading",
        keyword = "قراءة القرآن أو حمل المصحف",
        category = DreamCategory.WORSHIP,
        classicalMeaning = "يدل على نور البصيرة والحكمة وشفاء الصدر والرفعة بالعلم والعمل.",
        positiveIndicators = "بركة في الوقت والرزق وسكينة عائلية وهداية في قرار مهم.",
        advisoryNote = "تأمل في معنى الآيات التي سمعتها أو قرأتها إن تذكرتها، فهي رسالة لطف.",
        sourceRef = "النابلسي • تعطير الأنام",
      ),
      DreamSymbolEntry(
        id = "salah",
        keyword = "الصلاة في المنام",
        category = DreamCategory.WORSHIP,
        classicalMeaning = "أداء الأمانة وقضاء الحاجات واتصال العبد بربه، وخشوعها دليل على الثبات.",
        positiveIndicators = "فرج قريب وقضاء دين وتوفيق في مشروع أو سفر.",
        advisoryNote = "إن رأيت صلاة إلى غير القبلة فراجِع نيتك وحافظ على أوقات الفرائض.",
        sourceRef = "ابن سيرين • باب الصلاة",
      ),
      DreamSymbolEntry(
        id = "adhan",
        keyword = "الأذان أو سماع التكبير",
        category = DreamCategory.WORSHIP,
        classicalMeaning = "بشارة بحج أو دعوة إلى خير وعلوّ ذكر بالحق والصدق.",
        positiveIndicators = "إعلان فرح أو زواج أو نجاح أو أمان بعد خوف.",
        advisoryNote = "استجب لنداء الحق وحافظ على أذكار الأذان في يقظتك.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "wudu",
        keyword = "الوضوء والغسل",
        category = DreamCategory.WORSHIP,
        classicalMeaning = "طهارة من الهم والغم، وتوبة نصوح، وتيسير لأمر كان متعسراً.",
        positiveIndicators = "زوال كرب وبداية مرحلة نقية ومستقرة بإذن الله.",
        advisoryNote = "إتمام الوضوء تمام البركة، فنقصانه يذكّر بإتقان العمل.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "mosque",
        keyword = "المسجد والروضة",
        category = DreamCategory.WORSHIP,
        classicalMeaning = "الأمن والسكينة ومجالسة الصالحين والنجاة من الفتن.",
        positiveIndicators = "حماية من القلق وصحبة طيبة وتوفيق لطاعة.",
        advisoryNote = "اجعل لك نصيباً من المكث في المسجد أو الصلاة فيه جماعة.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "tasbih",
        keyword = "التسبيح والذكر والدعاء",
        category = DreamCategory.WORSHIP,
        classicalMeaning = "فرج من الضيق وإجابة دعوة وطمأنينة للقلب المنكسر.",
        positiveIndicators = "خروج من أزمة كما نجّى الله يونس عليه السلام بالتسبيح.",
        advisoryNote = "داوم على الدعاء الذي رددته في منامك.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "fasting",
        keyword = "الصيام والإفطار",
        category = DreamCategory.WORSHIP,
        classicalMeaning = "ستر وعفاف وقضاء نذر وارتفاع عن الشهوات، والإفطار فرج بعد صبر.",
        positiveIndicators = "قرب الفرح وتحقق مقصد صبرت لأجله طويلاً.",
        advisoryNote = "أخرج صدقة يسيرة شكراً لله.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "charity",
        keyword = "الصدقة وإطعام المحتاج",
        category = DreamCategory.WORSHIP,
        classicalMeaning = "دفع بلاء وزيادة بركة في المال والولد وشفاء للمريض.",
        positiveIndicators = "حفظ من الشرور واستجلاب للخير والقبول.",
        advisoryNote = "بادر بصدقة في الخفاء ولو بشق تمرة.",
        sourceRef = "ابن سيرين",
      ),

      // NATURE
      DreamSymbolEntry(
        id = "clear_water",
        keyword = "الماء الصافي والنهر والبحر الهادئ",
        category = DreamCategory.NATURE,
        classicalMeaning = "حياة طيبة وعلم نافع ورزق حلال واسع وصفاء قلب.",
        positiveIndicators = "انتعاش بعد تعب وصفاء علاقات وسعة في العيش.",
        advisoryNote = "إن كان الماء عكراً أو هائجاً فلتتأنَّ في قراراتك وتستخر الله.",
        sourceRef = "ابن سيرين • باب المياه",
      ),
      DreamSymbolEntry(
        id = "rain",
        keyword = "المطر والغيث",
        category = DreamCategory.NATURE,
        classicalMeaning = "رحمة من الله وغيث للقلوب وتفريج للهموم وخصب بعد جدب.",
        positiveIndicators = "رزق مفاجئ واستجابة دعاء وهدوء نفسي.",
        advisoryNote = "أكثِر من الدعاء عند نزول المطر حقيقةً.",
        sourceRef = "النابلسي • باب المطر",
      ),
      DreamSymbolEntry(
        id = "green_garden",
        keyword = "الأرض الخضراء والبستان والأشجار",
        category = DreamCategory.NATURE,
        classicalMeaning = "رمز للنعيم والدين القويم والأمل المتجدد والعمل المثمر.",
        positiveIndicators = "نجاح زرعه جهدك، وشفاء، وذرية صالحة أو استقرار عائلي.",
        advisoryNote = "احمد الله على نعمته واستمر في العمل الصالح.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "light_sun",
        keyword = "الشمس والنور الساطع",
        category = DreamCategory.NATURE,
        classicalMeaning = "وضوح الحق بعد حيرة، وهداية ورفعة شأن وظهور براءة.",
        positiveIndicators = "انكشاف الغم وبداية يوم جديد مليء بالثقة.",
        advisoryNote = "استقبل مستقبلك بروح متفائلة متوكلة على الله.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "full_moon",
        keyword = "القمر والهلال والنجوم",
        category = DreamCategory.NATURE,
        classicalMeaning = "أهل العلم والصلاح أو الوالدان، والهلال بشارة بمولود أو بداية شهر خير.",
        positiveIndicators = "رشد وعلوّ قدر واجتماع شمل.",
        advisoryNote = "تفقّد أحوال والديك وصل رحمك.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "fire",
        keyword = "النار والدخان",
        category = DreamCategory.NATURE,
        classicalMeaning = "إن كانت للإضاءة والدفء فهي علم وهداية وأنس، وإن كانت محرقة فهي تنبيه من فتنة أو غضب.",
        positiveIndicators = "الدفء والنور يشيران إلى حاجة للأنس والوضوح.",
        advisoryNote = "اضبط انفعالك وتجنب الجدال والخصومات.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "mountain",
        keyword = "الجبل والصعود إلى القمة",
        category = DreamCategory.NATURE,
        classicalMeaning = "ثبات وعزيمة وعلوّ همة، وصعوده بلوغ غاية بعد جهد.",
        positiveIndicators = "تحقيق هدف كبير وتجاوز عقبة بالصبر.",
        advisoryNote = "التواضع عند القمة يحفظ النعمة.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "birds",
        keyword = "الطيور والحمام الأبيض",
        category = DreamCategory.NATURE,
        classicalMeaning = "أخبار طيبة وأرواح مطمئنة ورسائل سلام وسفر ميسر.",
        positiveIndicators = "بشارة تسمعها قريباً وزوال وحشة.",
        advisoryNote = "أحسن الظن بالله وتفاءل بالخير.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "snake_scorp",
        keyword = "الأفعى أو العقرب",
        category = DreamCategory.NATURE,
        classicalMeaning = "عداوة خفية أو حسد أو قلق نفسي، وقتلها أو النجاة منها نصر وأمان.",
        positiveIndicators = "الهروب أو الانتصار عليها بشارة بانكشاف الأذى.",
        advisoryNote = "حصّن نفسك بأذكار الصباح والمساء والمعوذات ولا تفشِ أسرارك.",
        sourceRef = "ابن سيرين",
      ),

      // TRAVEL
      DreamSymbolEntry(
        id = "travel_road",
        keyword = "السفر والطريق المفتوح",
        category = DreamCategory.TRAVEL,
        classicalMeaning = "انتقال من حال إلى حال أفضل، وتغيّر في العمل أو السكن أو التجارب.",
        positiveIndicators = "فرص جديدة وانفراج في المساعي إذا كان الطريق ممهداً.",
        advisoryNote = "استخر الله في خطواتك القادمة.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "flying",
        keyword = "الطيران في السماء",
        category = DreamCategory.TRAVEL,
        classicalMeaning = "علوّ همة وسفر أو تحقيق أمنية غالية بسرعة ويسر.",
        positiveIndicators = "تحرر من قيود أو ترقية أو بلوغ منزلة طيبة.",
        advisoryNote = "اجعل طموحك مقروناً بالتوكل والعمل المتزن.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "key_door",
        keyword = "المفتاح والباب المفتوح",
        category = DreamCategory.TRAVEL,
        classicalMeaning = "مفاتح الفرج والرزق والعلم واستجابة الدعاء وتيسير المغلق.",
        positiveIndicators = "فتح أبواب خير كانت موصدة وبداية موفقة.",
        advisoryNote = "لا تتردد في اغتنام الفرص المشروعة.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "car_ride",
        keyword = "ركوب السيارة أو المركبة",
        category = DreamCategory.TRAVEL,
        classicalMeaning = "تيسير شؤون الحياة وقيادة المسار الشخصي أو العائلي.",
        positiveIndicators = "انضباط القيادة وسيرها بسلاسة يبشران بالتوفيق.",
        advisoryNote = "تمهّل في قراراتك ولا تتعجل النتائج.",
        sourceRef = "المعبرون المعاصرون وفق قواعد السير",
      ),
      DreamSymbolEntry(
        id = "ship_sea",
        keyword = "السفينة في البحر",
        category = DreamCategory.TRAVEL,
        classicalMeaning = "نجاة من شدة وضيق كما نجّى الله نوحاً ومن معه في الفلك.",
        positiveIndicators = "أمان بعد خوف وتجاوز محنة برعاية الله.",
        advisoryNote = "الزم الدعاء والاستغفار في الأزمات.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "house_new",
        keyword = "البيت الجديد الواسع",
        category = DreamCategory.TRAVEL,
        classicalMeaning = "سعة في الدنيا والدين واستقرار وأمان أو زواج مبارك.",
        positiveIndicators = "تبدّل الحال إلى راحة وسعة رزق.",
        advisoryNote = "عمّر بيتك بالقرآن والذكر.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "shoes",
        keyword = "الحذاء أو النعل",
        category = DreamCategory.TRAVEL,
        classicalMeaning = "سعي في الأرض أو زواج أو عون في السفر والعمل.",
        positiveIndicators = "الحذاء النظيف المريح راحة في المسعى وشراكة موفقة.",
        advisoryNote = "تحرَّ الحلال في مكاسبك.",
        sourceRef = "ابن سيرين",
      ),

      // PROVISION
      DreamSymbolEntry(
        id = "bread",
        keyword = "الخبز الطازج والأبيض",
        category = DreamCategory.PROVISION,
        classicalMeaning = "أصل العيش والرزق الحلال والبركة والعلم الصافي.",
        positiveIndicators = "رزق هنيء وقناعة وصلاح حال.",
        advisoryNote = "أكرم النعمة ولا تسرف.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "honey_milk",
        keyword = "العسل واللبن الصافي",
        category = DreamCategory.PROVISION,
        classicalMeaning = "اللبن فطرة الإسلام والعلم، والعسل شفاء ورزق طيب بلا مشقة.",
        positiveIndicators = "نقاء سريرة وشفاء وعلم نافع ومال مبارك.",
        advisoryNote = "ثبتك الله على الفطرة والعمل الصالح.",
        sourceRef = "متفق عليه في تعبير اللبن للعلم والفطرة",
      ),
      DreamSymbolEntry(
        id = "dates",
        keyword = "التمر والرطب والنخل",
        category = DreamCategory.PROVISION,
        classicalMeaning = "حلاوة الإيمان ورزق حلال مجموع ومبارك فيه، وقرآن يُتلى.",
        positiveIndicators = "أخبار سارة وشفاء وبركة في الصحة والمال.",
        advisoryNote = "أكثر من تلاوة القرآن وتدبره.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "fruits",
        keyword = "الفواكه والثمار",
        category = DreamCategory.PROVISION,
        classicalMeaning = "نعيم وثمار جهد طيب وعمل صالح يظهر أثره.",
        positiveIndicators = "الفواكه الحلوة في وقتها رزق ومودة وأفراح.",
        advisoryNote = "شارك خيرك مع أهلك وجيرانك.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "gold_silver",
        keyword = "الذهب والفضة والمجوهرات",
        category = DreamCategory.PROVISION,
        classicalMeaning = "الفضة مال حلال مبارك وزينة حسنة، والذهب للمرأة زينة وفرح، وللرجل قد يدل على أمانة أو مسؤولية.",
        positiveIndicators = "الخاتم أو العقد الجميل زواج أو أمانة أو ذكر حسن.",
        advisoryNote = "أدِّ الأمانات إلى أهلها وتجنب التباهي.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "money",
        keyword = "المال والنقود",
        category = DreamCategory.PROVISION,
        classicalMeaning = "سعي للرزق أو همّ في يقظة المرء، وقبضه تيسير قضاء حاجة.",
        positiveIndicators = "المال الجديد الصالح فرج وسداد دين.",
        advisoryNote = "توكل على الرزاق وأدِّ حق الزكاة.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "white_clothes",
        keyword = "الثوب الأبيض واللباس الجديد",
        category = DreamCategory.PROVISION,
        classicalMeaning = "ستر وعفاف وصلاح دين وجمال خلق وفرح قريب.",
        positiveIndicators = "نقاء وسمعة طيبة وبداية صفحة جديدة مشرقة.",
        advisoryNote = "حافظ على نقاء قلبك وحسن خلقك.",
        sourceRef = "النابلسي",
      ),

      // EMOTIONS
      DreamSymbolEntry(
        id = "crying_joy",
        keyword = "البكاء في المنام",
        category = DreamCategory.EMOTIONS,
        classicalMeaning = "البكاء بلا صراخ ولا عويل يدل غالباً على فرج قريب وفرح وخشية لله.",
        positiveIndicators = "تنفيس عن همّ وتبدّل الحزن سروراً بإذن الله.",
        advisoryNote = "ناجِ ربك في السجود وبثّ إليه شكواك.",
        sourceRef = "ابن سيرين • باب البكاء",
      ),
      DreamSymbolEntry(
        id = "smiling",
        keyword = "الضحك الهادئ والابتسام",
        category = DreamCategory.EMOTIONS,
        classicalMeaning = "تبسم المؤمن في منامه بشارة وسرور ورضا نفس.",
        positiveIndicators = "بشارة بولد أو خبر سار أو مودة في الأسرة.",
        advisoryNote = "تلقَّ يومك ببشر وامتنان.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "fear_escape",
        keyword = "الخوف والهروب ثم الأمان",
        category = DreamCategory.EMOTIONS,
        classicalMeaning = "غالباً يعكس قلقاً في اليقظة، والنجاة والاختباء في مكان آمن بشارة بالأمن والتوبة.",
        positiveIndicators = "الأمان بعد الخوف علامة حماية إلهية وطمأنينة قادمة.",
        advisoryNote = "أكثر من قول: حسبي الله ونعم الوكيل، وأذكار النوم.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "falling",
        keyword = "السقوط أو تعثر القدم",
        category = DreamCategory.EMOTIONS,
        classicalMeaning = "قد يكون حديث نفس بسبب الإرهاق والقلق، أو تنبيهاً لإعادة التوازن في أمر ما.",
        positiveIndicators = "الوقوف بعد السقوط عزيمة وقدرة على النهوض.",
        advisoryNote = "احرص على الراحة البدنية ولا تحمل نفسك فوق طاقتها.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "teeth",
        keyword = "الأسنان وسقوطها",
        category = DreamCategory.EMOTIONS,
        classicalMeaning = "تُعبر الأسنان بأهل البيت وصلة الرحم، وأحياناً بطول العمر أو القلق على قريب.",
        positiveIndicators = "تنظيفها وبياضها إصلاح ذات البين وصفاء مع الأهل.",
        advisoryNote = "صل رحمك وتواصل مع أسرتك بالود والبر.",
        sourceRef = "ابن سيرين • باب الأسنان",
      ),
      DreamSymbolEntry(
        id = "exam_study",
        keyword = "الامتحان أو التأخر عن موعد",
        category = DreamCategory.EMOTIONS,
        classicalMeaning = "في الأغلب حديث نفس ناتج عن ضغوط المسؤوليات والرغبة في الإتقان والنجاح.",
        positiveIndicators = "النجاح أو إنهاء الاختبار تجاوز لمرحلة صعبة.",
        advisoryNote = "رتّب أولوياتك واستعن بالله ولا تعجز.",
        sourceRef = "قواعد حديث النفس",
      ),

      // PEOPLE
      DreamSymbolEntry(
        id = "deceased_smile",
        keyword = "رؤية الميت مبتسماً أو يعطي شيئاً",
        category = DreamCategory.PEOPLE,
        classicalMeaning = "رؤيا حق غالباً؛ فابتسامه وبهجته تدل على حسن حاله وبشارة للرائي بالخير.",
        positiveIndicators = "عطاء الميت رزق أو علم أو بركة قادمة بإذن الله.",
        advisoryNote = "ادعُ له بالرحمة وتصدق عنه.",
        sourceRef = "ابن سيرين • باب الأموات",
      ),
      DreamSymbolEntry(
        id = "baby_child",
        keyword = "الطفل الرضيع أو البنت الصغيرة",
        category = DreamCategory.PEOPLE,
        classicalMeaning = "البنت الصغيرة دنيا مقبلة وبشارة، والرضيع السعيد بداية جديدة أو أمانة لطيفة.",
        positiveIndicators = "فرح قريب وباب رزق وطمأنينة.",
        advisoryNote = "اشكر الله على ما وهبك وتفاءل.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "parents",
        keyword = "الأم والأب",
        category = DreamCategory.PEOPLE,
        classicalMeaning = "رمز للرحمة والبر والبركة والحماية؛ ورضاهما في المنام توفيق في الحياة.",
        positiveIndicators = "تيسير الأمور بسبب البر والدعاء.",
        advisoryNote = "بادر بالاتصال بهما أو الدعاء لهما اليوم.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "marriage",
        keyword = "الزواج والعرس الهادئ",
        category = DreamCategory.PEOPLE,
        classicalMeaning = "عقد نافع وشراكة مباركة وعناية من الله وتبدل حال إلى استقرار.",
        positiveIndicators = "ألفة ومودة وتوفيق في معيشة أو عمل جديد.",
        advisoryNote = "إن كان صخباً وموسيقى صاخبة فيُستحب الاستعاذة والهدوء.",
        sourceRef = "النابلسي",
      ),
      DreamSymbolEntry(
        id = "scholar_imam",
        keyword = "رؤية عالم أو إمام صالح",
        category = DreamCategory.PEOPLE,
        classicalMeaning = "هداية ورشد ونصيحة حكيمة وسلوك طريق العلم والتقوى.",
        positiveIndicators = "استقامة وأنس بأهل الخير.",
        advisoryNote = "اعمل بما سمعته من نصيحة حسنة موافقة للشرع.",
        sourceRef = "ابن سيرين",
      ),
      DreamSymbolEntry(
        id = "hair_groom",
        keyword = "تمشيط الشعر وطوله وحلاقته",
        category = DreamCategory.PEOPLE,
        classicalMeaning = "زوال همّ وقضاء دين وجمال وعز؛ وحلق الشعر في حج أو مناسبة طهر وتجدد.",
        positiveIndicators = "ترتيب أمور الحياة والتخلص من التشتت.",
        advisoryNote = "جدد نيتك ورتب شؤونك.",
        sourceRef = "النابلسي",
      ),
    )

  fun searchSymbols(query: String, category: DreamCategory? = null): List<DreamSymbolEntry> {
    val byCategory =
      if (category == null) symbols else symbols.filter { it.category == category }
    val cleanQuery = ArabicTextNormalizer.normalizeForSearch(query)
    if (cleanQuery.isEmpty()) return byCategory
    val tokens = cleanQuery.split(" ").filter { it.length >= 2 }
    return byCategory.filter { entry ->
      val hay =
        ArabicTextNormalizer.normalizeForSearch(
          "${entry.keyword} ${entry.classicalMeaning} ${entry.positiveIndicators}"
        )
      hay.contains(cleanQuery) || tokens.any { tok -> hay.contains(tok) }
    }
  }

  fun analyzeOffline(dreamText: String): DreamAiAnalysisResult {
    val normInput = ArabicTextNormalizer.normalizeForSearch(dreamText)
    val tokens =
      normInput
        .split(" ", "،", ".", "\n")
        .map { it.trim() }
        .filter { it.length >= 3 }

    val scored =
      symbols
        .map { entry ->
          val keywordNorm = ArabicTextNormalizer.normalizeForSearch(entry.keyword)
          val keywordWords = keywordNorm.split(" ").filter { it.length >= 3 }
          val score =
            keywordWords.count { kw ->
              normInput.contains(kw) ||
                tokens.any { t -> kw.contains(t) || t.contains(kw) }
            }
          entry to score
        }
        .filter { it.second > 0 }
        .sortedByDescending { it.second }
        .map { it.first }
        .take(4)

    val negativeHints = listOf("كابوس", "سقوط", "مخيف", "ظلام", "ثعبان", "افعى", "عقرب", "حريق", "بكي", "صراخ")
    val worshipHints = listOf("قران", "مصحف", "صلاه", "كعبه", "مسجد", "اذان", "مطر", "نور", "وضوء", "مبتسم")

    val hasNegative = negativeHints.any { normInput.contains(it) }
    val hasWorship = worshipHints.any { normInput.contains(it) }

    val classification =
      when {
        hasWorship -> "رؤيا صالحة"
        hasNegative && !hasWorship -> "تنبيه وإرشاد"
        scored.isNotEmpty() -> "رؤيا صالحة"
        else -> "حديث نفس"
      }

    val matchedPairs =
      scored.map { it.keyword to "${it.classicalMeaning} ${it.positiveIndicators}" }

    val summary =
      if (scored.isNotEmpty()) {
        "بناءً على المطابقة المحلية دون إنترنت لأقرب الرموز المذكورة (${scored.joinToString("، ") { it.keyword }}): تشير الإشارات العامة إلى ${scored.first().classicalMeaning}"
      } else {
        "لم تُطابق كلمات الحلم رمزاً مباشراً في الموسوعة المحلية، وغالباً ما يكون حديث نفس أو يعكس مشاغل اليوم. يُنصح بذكر السياق أو استخدام المعبر الذكي عبر الإنترنت."
      }

    val advice =
      if (scored.isNotEmpty()) {
        scored.joinToString("\n• ", prefix = "• ") { it.advisoryNote }
      } else {
        "حافظ على الوضوء وأذكار النوم قبل المنام، وتفاءل بالخير دائماً."
      }

    val etiquette =
      if (classification == "تنبيه وإرشاد") {
        "إن كان في المنام ما يُقلقك: استعذ بالله من شر الشيطان ثلاثاً، واتفل عن يسارك ثلاثاً، ولا تحدّث به أحداً؛ فلن يضرك بإذن الله."
      } else {
        "الرؤيا الصالحة من الله؛ احمد الله عليها ولا تحدّث بها إلا من تحب، وتذكر أن التعبير ظن واجتهاد."
      }

    return DreamAiAnalysisResult(
      summary = summary,
      classification = classification,
      matchedSymbols = matchedPairs,
      practicalAdvice = advice,
      etiquetteReminder = etiquette,
      isFromAi = false,
      isFromCache = true,
    )
  }

  private fun cacheDir(context: Context): File =
    File(context.filesDir, "dream_ai_cache").apply { if (!exists()) mkdirs() }

  private fun cacheKey(dreamText: String): String {
    val norm = ArabicTextNormalizer.normalizeForSearch(dreamText).ifBlank { dreamText.trim() }
    val digest = MessageDigest.getInstance("SHA-256").digest(norm.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }.take(32)
  }

  fun readCachedAiResult(context: Context, dreamText: String): DreamAiAnalysisResult? {
    val file = File(cacheDir(context), "${cacheKey(dreamText)}.json")
    if (!file.exists()) return null
    return runCatching {
      val json = JSONObject(file.readText(Charsets.UTF_8))
      val symArr = json.optJSONArray("matchedSymbols") ?: JSONArray()
      val matched =
        buildList {
          for (i in 0 until symArr.length()) {
            val obj = symArr.optJSONObject(i) ?: continue
            val s = obj.optString("symbol")
            val m = obj.optString("meaning")
            if (s.isNotBlank() && m.isNotBlank()) add(s to m)
          }
        }
      DreamAiAnalysisResult(
        summary = json.getString("summary"),
        classification = json.optString("classification", "رؤيا صالحة"),
        matchedSymbols = matched,
        practicalAdvice = json.optString("practicalAdvice"),
        etiquetteReminder = json.optString("etiquetteReminder"),
        isFromAi = true,
        isFromCache = true,
      )
    }.getOrNull()
  }

  fun writeCachedAiResult(context: Context, dreamText: String, result: DreamAiAnalysisResult) {
    if (!result.isFromAi) return
    runCatching {
      val file = File(cacheDir(context), "${cacheKey(dreamText)}.json")
      val symArr = JSONArray()
      result.matchedSymbols.forEach { (s, m) ->
        symArr.put(JSONObject().put("symbol", s).put("meaning", m))
      }
      val root =
        JSONObject()
          .put("summary", result.summary)
          .put("classification", result.classification)
          .put("matchedSymbols", symArr)
          .put("practicalAdvice", result.practicalAdvice)
          .put("etiquetteReminder", result.etiquetteReminder)
      file.writeText(root.toString(), Charsets.UTF_8)
    }
  }
}
