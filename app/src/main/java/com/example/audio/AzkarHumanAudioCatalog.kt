package com.example.audio

enum class HumanAudioKind {
  BUNDLED_SALAWAT,
  REMOTE_MP3,
}

data class HumanDhikrAudioSource(
  val kind: HumanAudioKind,
  val cacheKey: String,
  val url: String? = null,
)

/**
 * Pure Kotlin catalog mapping Sakina Azkar & floating dhikr IDs to verified
 * human Arabic recitations (Hisn Al-Muslim & Sheikh Mishary Al-Afasy short surahs),
 * plus the bundled offline Salawat MP3 for instant playback without network.
 */
object AzkarHumanAudioCatalog {

  private const val HISN_BASE = "https://www.hisnmuslim.com/audio/ar"
  private const val AFASY_BASE = "https://server8.mp3quran.net/afs"

  private val urlByDhikrId: Map<String, Pair<String, String>> =
    mapOf(
      // Morning Azkar
      "m_kursi" to ("hisn_75" to "$HISN_BASE/75.mp3"),
      "m_ikhlas" to ("afs_112" to "$AFASY_BASE/112.mp3"),
      "m_falaq" to ("afs_113" to "$AFASY_BASE/113.mp3"),
      "m_nas" to ("afs_114" to "$AFASY_BASE/114.mp3"),
      "m_asbahna" to ("hisn_77" to "$HISN_BASE/77.mp3"),
      "m_sayyid" to ("hisn_79" to "$HISN_BASE/79.mp3"),
      "m_radeet" to ("hisn_87" to "$HISN_BASE/87.mp3"),
      "m_bismillah" to ("hisn_86" to "$HISN_BASE/86.mp3"),
      "m_hasbi" to ("hisn_83" to "$HISN_BASE/83.mp3"),
      "m_subhan" to ("hisn_91" to "$HISN_BASE/91.mp3"),

      // Evening Azkar
      "e_kursi" to ("hisn_75" to "$HISN_BASE/75.mp3"),
      "e_amsayna" to ("hisn_77" to "$HISN_BASE/77.mp3"),
      "e_sayyid" to ("hisn_79" to "$HISN_BASE/79.mp3"),
      "e_kalimat" to ("hisn_97" to "$HISN_BASE/97.mp3"),
      "e_bismillah" to ("hisn_86" to "$HISN_BASE/86.mp3"),
      "e_ya_hayyu" to ("hisn_88" to "$HISN_BASE/88.mp3"),

      // After Prayer Azkar
      "p_istighfar" to ("hisn_66" to "$HISN_BASE/66.mp3"),
      "p_tawhid" to ("hisn_67" to "$HISN_BASE/67.mp3"),
      "p_tasbih" to ("hisn_69" to "$HISN_BASE/69.mp3"),
      "p_tahmid" to ("hisn_69" to "$HISN_BASE/69.mp3"),
      "p_takbir" to ("hisn_69" to "$HISN_BASE/69.mp3"),
      "p_ainni" to ("hisn_59" to "$HISN_BASE/59.mp3"),

      // Sleep Azkar
      "s_bismika" to ("hisn_102" to "$HISN_BASE/102.mp3"),
      "s_qini" to ("hisn_104" to "$HISN_BASE/104.mp3"),
      "s_baqarah_end" to ("hisn_101" to "$HISN_BASE/101.mp3"),
      "s_aslamtu" to ("hisn_111" to "$HISN_BASE/111.mp3"),

      // Comprehensive Duas
      "d_hasana" to ("hisn_235" to "$HISN_BASE/235.mp3"),
      "d_younus" to ("hisn_124" to "$HISN_BASE/124.mp3"),
      "d_aafiyah" to ("hisn_84" to "$HISN_BASE/84.mp3"),

      // Selected Short Surahs
      "q_fatihah" to ("afs_001" to "$AFASY_BASE/001.mp3"),
      "q_sharh" to ("afs_094" to "$AFASY_BASE/094.mp3"),
      "q_asr" to ("afs_103" to "$AFASY_BASE/103.mp3"),
      "q_kawthar" to ("afs_108" to "$AFASY_BASE/108.mp3"),

      // Waking Up, Mosque, Home, Food, Travel, Weather, Distress, Wudu, Sickness
      "w_alhamdu" to ("hisn_1" to "$HISN_BASE/1.mp3"),
      "w_afani" to ("hisn_3" to "$HISN_BASE/3.mp3"),
      "msq_enter" to ("hisn_20" to "$HISN_BASE/20.mp3"),
      "msq_exit" to ("hisn_21" to "$HISN_BASE/21.mp3"),
      "msq_adhan" to ("hisn_25" to "$HISN_BASE/25.mp3"),
      "hm_exit" to ("hisn_16" to "$HISN_BASE/16.mp3"),
      "hm_enter" to ("hisn_18" to "$HISN_BASE/18.mp3"),
      "fd_before" to ("hisn_178" to "$HISN_BASE/178.mp3"),
      "fd_after" to ("hisn_180" to "$HISN_BASE/180.mp3"),
      "tr_dua" to ("hisn_206" to "$HISN_BASE/206.mp3"),
      "tr_stop" to ("hisn_216" to "$HISN_BASE/216.mp3"),
      "wm_rain" to ("hisn_172" to "$HISN_BASE/172.mp3"),
      "wm_thunder" to ("hisn_168" to "$HISN_BASE/168.mp3"),
      "wm_crescent" to ("hisn_175" to "$HISN_BASE/175.mp3"),
      "ds_karb" to ("hisn_122" to "$HISN_BASE/122.mp3"),
      "ds_rahmatak" to ("hisn_123" to "$HISN_BASE/123.mp3"),
      "wc_wudu" to ("hisn_13" to "$HISN_BASE/13.mp3"),
      "wc_clothes" to ("hisn_5" to "$HISN_BASE/5.mp3"),
      "sv_patient" to ("hisn_147" to "$HISN_BASE/147.mp3"),
      "sv_condolence" to ("hisn_162" to "$HISN_BASE/162.mp3"),

      // Floating Dhikr IDs
      "tasbih_1" to ("hisn_91" to "$HISN_BASE/91.mp3"),
      "tasbih_3" to ("hisn_92" to "$HISN_BASE/92.mp3"),
      "istighfar_2" to ("hisn_235" to "$HISN_BASE/235.mp3"),
      "istighfar_3" to ("hisn_88" to "$HISN_BASE/88.mp3"),
    )

  fun resolve(dhikrId: String): HumanDhikrAudioSource? {
    val cleanId = dhikrId.trim()
    if (cleanId == "salawat_1" || cleanId == "e_salawat") {
      return HumanDhikrAudioSource(
        kind = HumanAudioKind.BUNDLED_SALAWAT,
        cacheKey = "salawat_human",
        url = null,
      )
    }
    val entry = urlByDhikrId[cleanId] ?: return null
    return HumanDhikrAudioSource(
      kind = HumanAudioKind.REMOTE_MP3,
      cacheKey = entry.first,
      url = entry.second,
    )
  }
}
