package com.example.data

enum class FloatingDhikrMode(val id: String, val arabicLabel: String) {
  ALL("all", "جميع الأذكار"),
  SALAWAT("salawat", "الصلاة على النبي ﷺ"),
  TASBIH("tasbih", "التسبيح والتحميد"),
  ISTIGHFAR("istighfar", "الاستغفار والدعاء");

  companion object {
    fun fromId(id: String): FloatingDhikrMode =
      entries.firstOrNull { it.id == id } ?: ALL
  }
}

data class FloatingDhikrEntry(
  val id: String,
  val mode: FloatingDhikrMode,
  val text: String,
  val virtue: String,
  val reference: String,
)

object FloatingDhikrCatalog {

  val entries: List<FloatingDhikrEntry> =
    listOf(
      FloatingDhikrEntry(
        id = "salawat_1",
        mode = FloatingDhikrMode.SALAWAT,
        text = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ",
        virtue = "مَن صلّى عليَّ صلاةً واحدةً صلّى الله عليه عشر صلوات",
        reference = "صحيح مسلم",
      ),
      FloatingDhikrEntry(
        id = "salawat_2",
        mode = FloatingDhikrMode.SALAWAT,
        text = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
        virtue = "الصلاة الإبراهيمية التامّة المباركة",
        reference = "متفق عليه",
      ),
      FloatingDhikrEntry(
        id = "tasbih_1",
        mode = FloatingDhikrMode.TASBIH,
        text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
        virtue = "كلمتان خفيفتان على اللسان ثقيلتان في الميزان حبيبتان إلى الرحمن",
        reference = "متفق عليه",
      ),
      FloatingDhikrEntry(
        id = "tasbih_2",
        mode = FloatingDhikrMode.TASBIH,
        text = "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ",
        virtue = "الباقيات الصالحات وأحب الكلام إلى الله",
        reference = "صحيح مسلم",
      ),
      FloatingDhikrEntry(
        id = "tasbih_3",
        mode = FloatingDhikrMode.TASBIH,
        text = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
        virtue = "تُكتب بها الحسنات وتُحط بها الخطايا وتكون حرزاً من الشيطان",
        reference = "متفق عليه",
      ),
      FloatingDhikrEntry(
        id = "tasbih_4",
        mode = FloatingDhikrMode.TASBIH,
        text = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
        virtue = "كنز من كنوز الجنة وتفويض الأمر كله إلى الله",
        reference = "متفق عليه",
      ),
      FloatingDhikrEntry(
        id = "istighfar_1",
        mode = FloatingDhikrMode.ISTIGHFAR,
        text = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ",
        virtue = "الاستغفار يفتح أبواب الرزق والسكينة وتُغفر به الذنوب",
        reference = "سنن أبي داود والترمذي",
      ),
      FloatingDhikrEntry(
        id = "istighfar_2",
        mode = FloatingDhikrMode.ISTIGHFAR,
        text = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
        virtue = "من أجمع الأدعية التي كان يكثر منها النبي ﷺ",
        reference = "سورة البقرة • ٢٠١",
      ),
      FloatingDhikrEntry(
        id = "istighfar_3",
        mode = FloatingDhikrMode.ISTIGHFAR,
        text = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ",
        virtue = "دعاء تفريج الكرب وطلب التوفيق من الله",
        reference = "سنن النسائي الكبرى والمستدرك",
      ),
      FloatingDhikrEntry(
        id = "istighfar_4",
        mode = FloatingDhikrMode.ISTIGHFAR,
        text = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
        virtue = "دعاء عظيم علمه النبي ﷺ لأم المؤمنين عائشة رضي الله عنها",
        reference = "سنن الترمذي وابن ماجه",
      ),
    )

  fun filterByMode(mode: FloatingDhikrMode): List<FloatingDhikrEntry> =
    if (mode == FloatingDhikrMode.ALL) entries else entries.filter { it.mode == mode }

  fun pickAtIndex(modeId: String, index: Int): Pair<FloatingDhikrEntry, Int> {
    val mode = FloatingDhikrMode.fromId(modeId)
    val pool = filterByMode(mode).ifEmpty { entries }
    val safeIndex = ((index % pool.size) + pool.size) % pool.size
    return pool[safeIndex] to ((safeIndex + 1) % pool.size)
  }
}
