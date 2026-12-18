package com.example.core

import com.example.data.SakinaPersistedState
import org.json.JSONArray
import org.json.JSONObject

data class SakinaBackupPayload(
  val themeModeId: String,
  val calculationMethodId: String,
  val selectedCityId: String,
  val hapticsEnabled: Boolean,
  val reduceMotion: Boolean,
  val azkarFontSizeSp: Int,
  val selectedRiwayahId: String,
  val lastReadSurah: Int,
  val lastReadPage: Int,
  val khatmaTargetDays: Int,
  val userDisplayName: String,
  val completedSurahs: Set<Int>,
  val bookmarkedAyahs: Set<String>,
  val ayahNotes: Map<String, String>,
  val favoriteHadiths: Set<String>,
  val favoriteStories: Set<String>,
  val favoriteDuas: Set<String>,
  val customTasbihDhikrs: List<String>,
  val tasbihTotalLifetime: Long,
  val dashboardCardOrder: List<String>,
  val hiddenDashboardCards: Set<String>,
  val prayerOffsetsMinutes: Map<String, Int>,
  val disabledPrayerAlerts: Set<String>,
  val floatingDhikrEnabled: Boolean = false,
  val floatingDhikrIntervalMinutes: Int = 30,
  val floatingDhikrMode: String = "all",
  val smartAzkarRemindersEnabled: Boolean = true,
  val seasonalRemindersEnabled: Boolean = true,
  val personalDuas: List<String> = emptyList(),
  val qadaPrayers: Map<String, Int> = emptyMap(),
  val qadaFastingDays: Int = 0,
  val iqamahAlertEnabled: Boolean = true,
  val iqamahDelayMinutes: Int = 15,
  val adhanBypassSilentEnabled: Boolean = true,
  val adhanVibrateEnabled: Boolean = true,
  val autoAdvanceSurahEnabled: Boolean = true,
  val startupSalawatSoundEnabled: Boolean = true,
  val dhikrSoundEnabled: Boolean = true,
  val fajrMuezzinId: String = "haram_soft",
  val readQuranPages: Set<Int> = emptySet(),
)

object SakinaBackupManager {

  fun exportToJson(state: SakinaPersistedState): String {
    val root = JSONObject()
    root.put("schema", "sakina_backup_v1")
    root.put("exportedAtMillis", System.currentTimeMillis())
    root.put("themeModeId", state.themeMode.id)
    root.put("calculationMethodId", state.calculationMethod.id)
    root.put("selectedCityId", state.selectedCity.id)
    root.put("hapticsEnabled", state.hapticsEnabled)
    root.put("reduceMotion", state.reduceMotion)
    root.put("azkarFontSizeSp", state.azkarFontSizeSp)
    root.put("selectedRiwayahId", state.selectedRiwayah.id)
    root.put("lastReadSurah", state.lastReadSurahNumber)
    root.put("lastReadPage", state.lastReadPageNumber)
    root.put("khatmaTargetDays", state.khatmaTargetDays)
    root.put("userDisplayName", state.userDisplayName)
    root.put("tasbihTotalLifetime", state.tasbihTotalLifetime)

    root.put("completedSurahs", JSONArray(state.completedSurahs.toList()))
    root.put("bookmarkedAyahs", JSONArray(state.bookmarkedAyahs.toList()))
    root.put("favoriteHadiths", JSONArray(state.favoriteHadiths.toList()))
    root.put("favoriteStories", JSONArray(state.favoriteStories.toList()))
    root.put("favoriteDuas", JSONArray(state.favoriteDuas.toList()))
    root.put("customTasbihDhikrs", JSONArray(state.customTasbihDhikrs))
    root.put("dashboardCardOrder", JSONArray(state.dashboardCardOrder))
    root.put("hiddenDashboardCards", JSONArray(state.hiddenDashboardCards.toList()))
    root.put("disabledPrayerAlerts", JSONArray(state.disabledPrayerAlerts.toList()))

    root.put("floatingDhikrEnabled", state.floatingDhikrEnabled)
    root.put("floatingDhikrIntervalMinutes", state.floatingDhikrIntervalMinutes)
    root.put("floatingDhikrMode", state.floatingDhikrMode)
    root.put("smartAzkarRemindersEnabled", state.smartAzkarRemindersEnabled)
    root.put("seasonalRemindersEnabled", state.seasonalRemindersEnabled)
    root.put("personalDuas", JSONArray(state.personalDuas))
    root.put("qadaFastingDays", state.qadaFastingDays)
    root.put("iqamahAlertEnabled", state.iqamahAlertEnabled)
    root.put("iqamahDelayMinutes", state.iqamahDelayMinutes)
    root.put("adhanBypassSilentEnabled", state.adhanBypassSilentEnabled)
    root.put("adhanVibrateEnabled", state.adhanVibrateEnabled)
    root.put("autoAdvanceSurahEnabled", state.autoAdvanceSurahEnabled)
    root.put("startupSalawatSoundEnabled", state.startupSalawatSoundEnabled)
    root.put("dhikrSoundEnabled", state.dhikrSoundEnabled)
    root.put("fajrMuezzinId", state.fajrMuezzinId)
    root.put("readQuranPages", JSONArray(state.readQuranPages.toList()))

    val notesObj = JSONObject()
    state.ayahNotes.forEach { (k, v) -> notesObj.put(k, v) }
    root.put("ayahNotes", notesObj)

    val offsetsObj = JSONObject()
    state.prayerOffsetsMinutes.forEach { (k, v) -> offsetsObj.put(k, v) }
    root.put("prayerOffsetsMinutes", offsetsObj)

    val qadaObj = JSONObject()
    state.qadaPrayers.forEach { (k, v) -> qadaObj.put(k, v) }
    root.put("qadaPrayers", qadaObj)

    return root.toString(2)
  }

  fun parseBackupJson(rawJson: String): Result<SakinaBackupPayload> =
    runCatching {
      val root = JSONObject(rawJson)
      if (root.optString("schema") != "sakina_backup_v1") {
        error("صيغة ملف النسخة الاحتياطية غير مدعومة")
      }
      val completedSet = mutableSetOf<Int>()
      root.optJSONArray("completedSurahs")?.let { arr ->
        for (i in 0 until arr.length()) completedSet.add(arr.getInt(i))
      }

      fun readStringSet(key: String): Set<String> {
        val out = mutableSetOf<String>()
        root.optJSONArray(key)?.let { arr ->
          for (i in 0 until arr.length()) {
            val v = arr.optString(i).trim()
            if (v.isNotEmpty()) out.add(v)
          }
        }
        return out
      }

      fun readStringList(key: String): List<String> {
        val out = mutableListOf<String>()
        root.optJSONArray(key)?.let { arr ->
          for (i in 0 until arr.length()) {
            val v = arr.optString(i).trim()
            if (v.isNotEmpty()) out.add(v)
          }
        }
        return out
      }

      val notesMap = mutableMapOf<String, String>()
      root.optJSONObject("ayahNotes")?.let { obj ->
        val keys = obj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          notesMap[k] = obj.optString(k)
        }
      }

      val offsetsMap = mutableMapOf<String, Int>()
      root.optJSONObject("prayerOffsetsMinutes")?.let { obj ->
        val keys = obj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          offsetsMap[k] = obj.optInt(k, 0).coerceIn(-20, 20)
        }
      }

      val qadaMap = mutableMapOf<String, Int>()
      root.optJSONObject("qadaPrayers")?.let { obj ->
        val keys = obj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          val v = obj.optInt(k, 0).coerceIn(0, 100_000)
          if (v > 0) qadaMap[k] = v
        }
      }

      SakinaBackupPayload(
        themeModeId = root.optString("themeModeId", "system"),
        calculationMethodId = root.optString("calculationMethodId", "egyptian"),
        selectedCityId = root.optString("selectedCityId", "cairo"),
        hapticsEnabled = root.optBoolean("hapticsEnabled", true),
        reduceMotion = root.optBoolean("reduceMotion", false),
        azkarFontSizeSp = root.optInt("azkarFontSizeSp", 22).coerceIn(17, 30),
        selectedRiwayahId = root.optString("selectedRiwayahId", "hafs"),
        lastReadSurah = root.optInt("lastReadSurah", 1).coerceIn(1, 114),
        lastReadPage = root.optInt("lastReadPage", 1).coerceIn(1, 604),
        khatmaTargetDays = root.optInt("khatmaTargetDays", 30).coerceIn(7, 180),
        userDisplayName = root.optString("userDisplayName", ""),
        completedSurahs = completedSet,
        bookmarkedAyahs = readStringSet("bookmarkedAyahs"),
        ayahNotes = notesMap,
        favoriteHadiths = readStringSet("favoriteHadiths"),
        favoriteStories = readStringSet("favoriteStories"),
        favoriteDuas = readStringSet("favoriteDuas"),
        customTasbihDhikrs = readStringList("customTasbihDhikrs"),
        tasbihTotalLifetime = root.optLong("tasbihTotalLifetime", 0L).coerceAtLeast(0L),
        dashboardCardOrder = readStringList("dashboardCardOrder"),
        hiddenDashboardCards = readStringSet("hiddenDashboardCards"),
        prayerOffsetsMinutes = offsetsMap,
        disabledPrayerAlerts = readStringSet("disabledPrayerAlerts"),
        floatingDhikrEnabled = root.optBoolean("floatingDhikrEnabled", false),
        floatingDhikrIntervalMinutes = root.optInt("floatingDhikrIntervalMinutes", 30).coerceIn(15, 240),
        floatingDhikrMode = root.optString("floatingDhikrMode", "all"),
        smartAzkarRemindersEnabled = root.optBoolean("smartAzkarRemindersEnabled", true),
        seasonalRemindersEnabled = root.optBoolean("seasonalRemindersEnabled", true),
        personalDuas = readStringList("personalDuas"),
        qadaPrayers = qadaMap,
        qadaFastingDays = root.optInt("qadaFastingDays", 0).coerceAtLeast(0),
        iqamahAlertEnabled = root.optBoolean("iqamahAlertEnabled", true),
        iqamahDelayMinutes = root.optInt("iqamahDelayMinutes", 15).coerceIn(5, 30),
        adhanBypassSilentEnabled = root.optBoolean("adhanBypassSilentEnabled", true),
        adhanVibrateEnabled = root.optBoolean("adhanVibrateEnabled", true),
        autoAdvanceSurahEnabled = root.optBoolean("autoAdvanceSurahEnabled", true),
        startupSalawatSoundEnabled = root.optBoolean("startupSalawatSoundEnabled", true),
        dhikrSoundEnabled = root.optBoolean("dhikrSoundEnabled", true),
        fajrMuezzinId = root.optString("fajrMuezzinId", "haram_soft"),
        readQuranPages =
          buildSet {
            root.optJSONArray("readQuranPages")?.let { arr ->
              for (i in 0 until arr.length()) add(arr.getInt(i))
            }
          },
      )
    }
}
