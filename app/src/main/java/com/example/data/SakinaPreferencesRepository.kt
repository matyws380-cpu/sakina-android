package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.SakinaBackupPayload
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DashboardCardId
import com.example.model.DreamJournalEntry
import com.example.model.PresetCities
import com.example.model.QuranRiwayah
import com.example.model.RecentContentItem
import com.example.model.RecentContentType
import com.example.model.ThemeMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.sakinaDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "sakina_prefs")

data class SakinaPersistedState(
  val selectedCity: CityLocation,
  val isUsingGpsCity: Boolean,
  val calculationMethod: CalculationMethod,
  val themeMode: ThemeMode,
  val hapticsEnabled: Boolean,
  val azkarFontSizeSp: Int,
  val tasbihSelectedDhikr: String,
  val tasbihCurrentCount: Int,
  val tasbihTarget: Int,
  val tasbihCycles: Int,
  val tasbihTotalLifetime: Long,
  val customTasbihDhikrs: List<String>,
  val azkarRemainingCounts: Map<String, Int>,
  val selectedRiwayah: QuranRiwayah,
  val lastReadSurahNumber: Int,
  val completedSurahs: Set<Int>,
  val bookmarkedAyahs: Set<String>,
  val selectedReciterId: Int,
  val selectedMoshafId: Int,
  val favoriteRadioIds: Set<Int>,
  val blockedPackages: Set<String>,
  val khushuEndTimeMillis: Long,
  val khushuDurationMinutes: Int,
  val adhanAlertsEnabled: Boolean,
  val adhanFullSoundEnabled: Boolean,
  val selectedMuezzinId: String,
  val autoKhushuOnPrayer: Boolean,
  val dailyPrayersCompleted: Set<String>,
  val dailySunnahCompleted: Set<String>,
  val mushafPageMode: Boolean,
  val mushafPaperTheme: String,
  val khushuBlockAllMode: Boolean,
  val khatmaTargetDays: Int,
  val worshipStreakDays: Int,
  val totalKhushuMinutes: Int,
  val onboardingCompleted: Boolean = false,
  val userDisplayName: String = "",
  val reduceMotion: Boolean = false,
  val tasbihSoundEnabled: Boolean = false,
  val lastReadPageNumber: Int = 1,
  val selectedTafsirId: Int = 16,
  val selectedTranslationId: Int = 20,
  val selectedAyahReciterId: String = "ar.alafasy",
  val ayahNotes: Map<String, String> = emptyMap(),
  val favoriteHadiths: Set<String> = emptySet(),
  val favoriteStories: Set<String> = emptySet(),
  val favoriteDuas: Set<String> = emptySet(),
  val recentSearches: List<String> = emptyList(),
  val dashboardCardOrder: List<String> = DashboardCardId.defaultOrderIds,
  val hiddenDashboardCards: Set<String> = emptySet(),
  val disabledPrayerAlerts: Set<String> = emptySet(),
  val prayerOffsetsMinutes: Map<String, Int> = emptyMap(),
  val readingMinutesTotal: Int = 0,
  val listeningMinutesTotal: Int = 0,
  val prePrayerReminderEnabled: Boolean = true,
  val quizBestScore: Int = 0,
  val floatingDhikrEnabled: Boolean = true,
  val floatingDhikrIntervalMinutes: Int = 30,
  val floatingDhikrMode: String = "all",
  val floatingDhikrOverlayEnabled: Boolean = false,
  val floatingDhikrNextIndex: Int = 0,
  val smartAzkarRemindersEnabled: Boolean = true,
  val seasonalRemindersEnabled: Boolean = true,
  val personalDuas: List<String> = emptyList(),
  val qadaPrayers: Map<String, Int> = emptyMap(),
  val qadaFastingDays: Int = 0,
  val tajweedColorsEnabled: Boolean = false,
  val dataSaverEnabled: Boolean = true,
  val dreamJournalEntries: List<DreamJournalEntry> = emptyList(),
  val iqamahAlertEnabled: Boolean = true,
  val iqamahDelayMinutes: Int = 15,
  val adhanBypassSilentEnabled: Boolean = true,
  val adhanVibrateEnabled: Boolean = true,
  val tasbihAutoSequenceEnabled: Boolean = false,
  val tasbihPerDhikrCounts: Map<String, Int> = emptyMap(),
  val autoAdvanceSurahEnabled: Boolean = true,
  val startupSalawatSoundEnabled: Boolean = true,
  val dhikrSoundEnabled: Boolean = true,
  val fajrMuezzinId: String = "haram_soft",
  val readQuranPages: Set<Int> = emptySet(),
  val kidsCompletedLessonIds: Set<String> = emptySet(),
  val entrySystemPromptsCompleted: Boolean = false,
  val recentContentHistory: List<RecentContentItem> = emptyList(),
)

class SakinaPreferencesRepository(private val context: Context) {

  private object Keys {
    val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
    val GPS_ENABLED = booleanPreferencesKey("gps_enabled")
    val GPS_LAT = doublePreferencesKey("gps_lat")
    val GPS_LNG = doublePreferencesKey("gps_lng")
    val GPS_CITY_NAME = stringPreferencesKey("gps_city_name")
    val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val AZKAR_FONT_SIZE = intPreferencesKey("azkar_font_size")
    val TASBIH_DHIKR = stringPreferencesKey("tasbih_dhikr")
    val TASBIH_COUNT = intPreferencesKey("tasbih_count")
    val TASBIH_TARGET = intPreferencesKey("tasbih_target")
    val TASBIH_CYCLES = intPreferencesKey("tasbih_cycles")
    val TASBIH_TOTAL_LIFETIME = longPreferencesKey("tasbih_total_lifetime")
    val CUSTOM_TASBIH_DHIKRS = stringPreferencesKey("custom_tasbih_dhikrs")
    val AZKAR_DATE = stringPreferencesKey("azkar_date")
    val AZKAR_PROGRESS = stringPreferencesKey("azkar_progress")
    val QURAN_RIWAYAH = stringPreferencesKey("quran_riwayah")
    val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
    val COMPLETED_SURAHS = stringSetPreferencesKey("completed_surahs")
    val BOOKMARKED_AYAHS = stringSetPreferencesKey("bookmarked_ayahs")
    val SELECTED_RECITER_ID = intPreferencesKey("selected_reciter_id")
    val SELECTED_MOSHAF_ID = intPreferencesKey("selected_moshaf_id")
    val FAVORITE_RADIOS = stringSetPreferencesKey("favorite_radios")
    val BLOCKED_PACKAGES = stringSetPreferencesKey("blocked_packages")
    val KHUSHU_END_TIME = longPreferencesKey("khushu_end_time")
    val KHUSHU_DURATION_MINS = intPreferencesKey("khushu_duration_mins")
    val ADHAN_ALERTS_ENABLED = booleanPreferencesKey("adhan_alerts_enabled")
    val ADHAN_FULL_SOUND = booleanPreferencesKey("adhan_full_sound")
    val SELECTED_MUEZZIN_ID = stringPreferencesKey("selected_muezzin_id")
    val AUTO_KHUSHU_ON_PRAYER = booleanPreferencesKey("auto_khushu_on_prayer")
    val DAILY_PRAYERS_DATE = stringPreferencesKey("daily_prayers_date")
    val DAILY_PRAYERS_DONE = stringSetPreferencesKey("daily_prayers_done")
    val DAILY_SUNNAH_DATE = stringPreferencesKey("daily_sunnah_date")
    val DAILY_SUNNAH_DONE = stringSetPreferencesKey("daily_sunnah_done")
    val MUSHAF_PAGE_MODE = booleanPreferencesKey("mushaf_page_mode")
    val MUSHAF_PAPER_THEME = stringPreferencesKey("mushaf_paper_theme")
    val KHUSHU_BLOCK_ALL_MODE = booleanPreferencesKey("khushu_block_all_mode")
    val KHATMA_TARGET_DAYS = intPreferencesKey("khatma_target_days")
    val WORSHIP_STREAK_DAYS = intPreferencesKey("worship_streak_days")
    val WORSHIP_LAST_DATE = stringPreferencesKey("worship_last_date")
    val TOTAL_KHUSHU_MINUTES = intPreferencesKey("total_khushu_minutes")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val USER_DISPLAY_NAME = stringPreferencesKey("user_display_name")
    val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
    val TASBIH_SOUND_ENABLED = booleanPreferencesKey("tasbih_sound_enabled")
    val LAST_READ_PAGE = intPreferencesKey("last_read_page")
    val SELECTED_TAFSIR_ID = intPreferencesKey("selected_tafsir_id")
    val SELECTED_TRANSLATION_ID = intPreferencesKey("selected_translation_id")
    val SELECTED_AYAH_RECITER_ID = stringPreferencesKey("selected_ayah_reciter_id")
    val AYAH_NOTES_JSON = stringPreferencesKey("ayah_notes_json")
    val FAVORITE_HADITHS = stringSetPreferencesKey("favorite_hadiths")
    val FAVORITE_STORIES = stringSetPreferencesKey("favorite_stories")
    val FAVORITE_DUAS = stringSetPreferencesKey("favorite_duas")
    val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
    val DASHBOARD_CARD_ORDER = stringPreferencesKey("dashboard_card_order")
    val HIDDEN_DASHBOARD_CARDS = stringSetPreferencesKey("hidden_dashboard_cards")
    val DISABLED_PRAYER_ALERTS = stringSetPreferencesKey("disabled_prayer_alerts")
    val PRAYER_OFFSETS_JSON = stringPreferencesKey("prayer_offsets_json")
    val READING_MINUTES_TOTAL = intPreferencesKey("reading_minutes_total")
    val LISTENING_MINUTES_TOTAL = intPreferencesKey("listening_minutes_total")
    val PRE_PRAYER_REMINDER_ENABLED = booleanPreferencesKey("pre_prayer_reminder_enabled")
    val QUIZ_BEST_SCORE = intPreferencesKey("quiz_best_score")
    val FLOATING_DHIKR_ENABLED = booleanPreferencesKey("floating_dhikr_enabled")
    val FLOATING_DHIKR_INTERVAL_MINS = intPreferencesKey("floating_dhikr_interval_mins")
    val FLOATING_DHIKR_MODE = stringPreferencesKey("floating_dhikr_mode")
    val FLOATING_DHIKR_OVERLAY_ENABLED = booleanPreferencesKey("floating_dhikr_overlay_enabled")
    val FLOATING_DHIKR_NEXT_INDEX = intPreferencesKey("floating_dhikr_next_index")
    val SMART_AZKAR_REMINDERS_ENABLED = booleanPreferencesKey("smart_azkar_reminders_enabled")
    val SEASONAL_REMINDERS_ENABLED = booleanPreferencesKey("seasonal_reminders_enabled")
    val PERSONAL_DUAS = stringPreferencesKey("personal_duas")
    val QADA_PRAYERS_JSON = stringPreferencesKey("qada_prayers_json")
    val QADA_FASTING_DAYS = intPreferencesKey("qada_fasting_days")
    val TAJWEED_COLORS_ENABLED = booleanPreferencesKey("tajweed_colors_enabled")
    val DATA_SAVER_ENABLED = booleanPreferencesKey("data_saver_enabled")
    val DREAM_JOURNAL_JSON = stringPreferencesKey("dream_journal_json")
    val IQAMAH_ALERT_ENABLED = booleanPreferencesKey("iqamah_alert_enabled")
    val IQAMAH_DELAY_MINUTES = intPreferencesKey("iqamah_delay_minutes")
    val ADHAN_BYPASS_SILENT_ENABLED = booleanPreferencesKey("adhan_bypass_silent_enabled")
    val ADHAN_VIBRATE_ENABLED = booleanPreferencesKey("adhan_vibrate_enabled")
    val TASBIH_AUTO_SEQUENCE_ENABLED = booleanPreferencesKey("tasbih_auto_sequence_enabled")
    val TASBIH_PER_DHIKR_JSON = stringPreferencesKey("tasbih_per_dhikr_json")
    val AUTO_ADVANCE_SURAH_ENABLED = booleanPreferencesKey("auto_advance_surah_enabled")
    val STARTUP_SALAWAT_SOUND_ENABLED = booleanPreferencesKey("startup_salawat_sound_enabled")
    val DHIKR_SOUND_ENABLED = booleanPreferencesKey("dhikr_sound_enabled")
    val FAJR_MUEZZIN_ID = stringPreferencesKey("fajr_muezzin_id")
    val READ_QURAN_PAGES = stringSetPreferencesKey("read_quran_pages")
    val KIDS_COMPLETED_LESSONS = stringSetPreferencesKey("kids_completed_lessons")
    val ENTRY_SYSTEM_PROMPTS_COMPLETED = booleanPreferencesKey("entry_system_prompts_completed")
    val RECENT_HISTORY_JSON = stringPreferencesKey("recent_history_json")
  }

  private fun todayStamp(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  val stateFlow: Flow<SakinaPersistedState> =
    context.sakinaDataStore.data.map { prefs ->
      val (tzDefaultCity, tzDefaultMethod) = PresetCities.defaultForTimeZone()
      val useGps = prefs[Keys.GPS_ENABLED] ?: false
      val city =
        if (useGps && prefs[Keys.GPS_LAT] != null && prefs[Keys.GPS_LNG] != null) {
          CityLocation(
            id = "gps",
            arabicName = prefs[Keys.GPS_CITY_NAME] ?: "موقعي الحالي",
            countryArabic = "GPS",
            latitude = prefs[Keys.GPS_LAT] ?: tzDefaultCity.latitude,
            longitude = prefs[Keys.GPS_LNG] ?: tzDefaultCity.longitude,
            timeZoneId = TimeZone.getDefault().id,
          )
        } else {
          val savedCityId = prefs[Keys.SELECTED_CITY_ID]
          if (savedCityId != null) PresetCities.findById(savedCityId) else tzDefaultCity
        }

      val customList =
        (prefs[Keys.CUSTOM_TASBIH_DHIKRS] ?: "")
          .split("||")
          .map { it.trim() }
          .filter { it.isNotEmpty() }

      val today = todayStamp()
      val savedDate = prefs[Keys.AZKAR_DATE] ?: ""
      val azkarMap =
        if (savedDate == today) {
          decodeProgress(prefs[Keys.AZKAR_PROGRESS] ?: "")
        } else {
          emptyMap()
        }

      val savedPrayersDate = prefs[Keys.DAILY_PRAYERS_DATE] ?: ""
      val dailyPrayers =
        if (savedPrayersDate == today) {
          prefs[Keys.DAILY_PRAYERS_DONE] ?: emptySet()
        } else {
          emptySet()
        }

      val savedSunnahDate = prefs[Keys.DAILY_SUNNAH_DATE] ?: ""
      val dailySunnah =
        if (savedSunnahDate == today) {
          prefs[Keys.DAILY_SUNNAH_DONE] ?: emptySet()
        } else {
          emptySet()
        }

      SakinaPersistedState(
        selectedCity = city,
        isUsingGpsCity = useGps,
        calculationMethod =
          CalculationMethod.fromId(prefs[Keys.CALCULATION_METHOD] ?: tzDefaultMethod.id),
        themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.id),
        hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        azkarFontSizeSp = (prefs[Keys.AZKAR_FONT_SIZE] ?: 22).coerceIn(17, 30),
        tasbihSelectedDhikr = prefs[Keys.TASBIH_DHIKR] ?: "سبحان الله",
        tasbihCurrentCount = prefs[Keys.TASBIH_COUNT] ?: 0,
        tasbihTarget = prefs[Keys.TASBIH_TARGET] ?: 33,
        tasbihCycles = prefs[Keys.TASBIH_CYCLES] ?: 0,
        tasbihTotalLifetime = prefs[Keys.TASBIH_TOTAL_LIFETIME] ?: 0L,
        customTasbihDhikrs = customList,
        azkarRemainingCounts = azkarMap,
        selectedRiwayah =
          QuranRiwayah.fromId(prefs[Keys.QURAN_RIWAYAH] ?: QuranRiwayah.HAFS_UTHMANI.id),
        lastReadSurahNumber = (prefs[Keys.LAST_READ_SURAH] ?: 1).coerceIn(1, 114),
        completedSurahs =
          (prefs[Keys.COMPLETED_SURAHS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet(),
        bookmarkedAyahs = prefs[Keys.BOOKMARKED_AYAHS] ?: emptySet(),
        selectedReciterId = prefs[Keys.SELECTED_RECITER_ID] ?: 102,
        selectedMoshafId = prefs[Keys.SELECTED_MOSHAF_ID] ?: 10201,
        favoriteRadioIds =
          (prefs[Keys.FAVORITE_RADIOS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet(),
        blockedPackages = prefs[Keys.BLOCKED_PACKAGES] ?: emptySet(),
        khushuEndTimeMillis = prefs[Keys.KHUSHU_END_TIME] ?: 0L,
        khushuDurationMinutes = (prefs[Keys.KHUSHU_DURATION_MINS] ?: 25).coerceAtLeast(20),
        adhanAlertsEnabled = prefs[Keys.ADHAN_ALERTS_ENABLED] ?: true,
        adhanFullSoundEnabled = prefs[Keys.ADHAN_FULL_SOUND] ?: true,
        selectedMuezzinId = prefs[Keys.SELECTED_MUEZZIN_ID] ?: "makkah",
        autoKhushuOnPrayer = true,
        dailyPrayersCompleted = dailyPrayers,
        dailySunnahCompleted = dailySunnah,
        mushafPageMode = prefs[Keys.MUSHAF_PAGE_MODE] ?: true,
        mushafPaperTheme = prefs[Keys.MUSHAF_PAPER_THEME] ?: "auto",
        khushuBlockAllMode = true,
        khatmaTargetDays = (prefs[Keys.KHATMA_TARGET_DAYS] ?: 30).coerceIn(7, 180),
        worshipStreakDays = (prefs[Keys.WORSHIP_STREAK_DAYS] ?: 1).coerceAtLeast(1),
        totalKhushuMinutes = (prefs[Keys.TOTAL_KHUSHU_MINUTES] ?: 0).coerceAtLeast(0),
        onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
        userDisplayName = prefs[Keys.USER_DISPLAY_NAME] ?: "",
        reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
        tasbihSoundEnabled = prefs[Keys.TASBIH_SOUND_ENABLED] ?: false,
        lastReadPageNumber = (prefs[Keys.LAST_READ_PAGE] ?: 1).coerceIn(1, 604),
        selectedTafsirId = prefs[Keys.SELECTED_TAFSIR_ID] ?: 16,
        selectedTranslationId = prefs[Keys.SELECTED_TRANSLATION_ID] ?: 20,
        selectedAyahReciterId = prefs[Keys.SELECTED_AYAH_RECITER_ID] ?: "ar.alafasy",
        ayahNotes = decodeJsonStringMap(prefs[Keys.AYAH_NOTES_JSON] ?: ""),
        favoriteHadiths = prefs[Keys.FAVORITE_HADITHS] ?: emptySet(),
        favoriteStories = prefs[Keys.FAVORITE_STORIES] ?: emptySet(),
        favoriteDuas = prefs[Keys.FAVORITE_DUAS] ?: emptySet(),
        recentSearches =
          (prefs[Keys.RECENT_SEARCHES] ?: "")
            .split("||")
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        dashboardCardOrder =
          decodeCardOrder(prefs[Keys.DASHBOARD_CARD_ORDER] ?: ""),
        hiddenDashboardCards = prefs[Keys.HIDDEN_DASHBOARD_CARDS] ?: emptySet(),
        disabledPrayerAlerts = prefs[Keys.DISABLED_PRAYER_ALERTS] ?: emptySet(),
        prayerOffsetsMinutes = decodeJsonIntMap(prefs[Keys.PRAYER_OFFSETS_JSON] ?: ""),
        readingMinutesTotal = (prefs[Keys.READING_MINUTES_TOTAL] ?: 0).coerceAtLeast(0),
        listeningMinutesTotal = (prefs[Keys.LISTENING_MINUTES_TOTAL] ?: 0).coerceAtLeast(0),
        prePrayerReminderEnabled = prefs[Keys.PRE_PRAYER_REMINDER_ENABLED] ?: true,
        quizBestScore = (prefs[Keys.QUIZ_BEST_SCORE] ?: 0).coerceAtLeast(0),
        floatingDhikrEnabled = prefs[Keys.FLOATING_DHIKR_ENABLED] ?: true,
        floatingDhikrIntervalMinutes =
          (prefs[Keys.FLOATING_DHIKR_INTERVAL_MINS] ?: 30).coerceIn(15, 240),
        floatingDhikrMode = prefs[Keys.FLOATING_DHIKR_MODE] ?: "all",
        floatingDhikrOverlayEnabled = prefs[Keys.FLOATING_DHIKR_OVERLAY_ENABLED] ?: false,
        floatingDhikrNextIndex = (prefs[Keys.FLOATING_DHIKR_NEXT_INDEX] ?: 0).coerceAtLeast(0),
        smartAzkarRemindersEnabled = prefs[Keys.SMART_AZKAR_REMINDERS_ENABLED] ?: true,
        seasonalRemindersEnabled = prefs[Keys.SEASONAL_REMINDERS_ENABLED] ?: true,
        personalDuas =
          (prefs[Keys.PERSONAL_DUAS] ?: "")
            .split("||")
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        qadaPrayers = decodeQadaMap(prefs[Keys.QADA_PRAYERS_JSON] ?: ""),
        qadaFastingDays = (prefs[Keys.QADA_FASTING_DAYS] ?: 0).coerceAtLeast(0),
        tajweedColorsEnabled = prefs[Keys.TAJWEED_COLORS_ENABLED] ?: false,
        dataSaverEnabled = prefs[Keys.DATA_SAVER_ENABLED] ?: true,
        dreamJournalEntries = decodeDreamJournal(prefs[Keys.DREAM_JOURNAL_JSON] ?: ""),
        iqamahAlertEnabled = prefs[Keys.IQAMAH_ALERT_ENABLED] ?: true,
        iqamahDelayMinutes = (prefs[Keys.IQAMAH_DELAY_MINUTES] ?: 15).coerceIn(5, 30),
        adhanBypassSilentEnabled = prefs[Keys.ADHAN_BYPASS_SILENT_ENABLED] ?: true,
        adhanVibrateEnabled = prefs[Keys.ADHAN_VIBRATE_ENABLED] ?: true,
        tasbihAutoSequenceEnabled = prefs[Keys.TASBIH_AUTO_SEQUENCE_ENABLED] ?: false,
        tasbihPerDhikrCounts = decodeUnboundedIntMap(prefs[Keys.TASBIH_PER_DHIKR_JSON] ?: ""),
        autoAdvanceSurahEnabled = prefs[Keys.AUTO_ADVANCE_SURAH_ENABLED] ?: true,
        startupSalawatSoundEnabled = prefs[Keys.STARTUP_SALAWAT_SOUND_ENABLED] ?: true,
        dhikrSoundEnabled = prefs[Keys.DHIKR_SOUND_ENABLED] ?: true,
        fajrMuezzinId = prefs[Keys.FAJR_MUEZZIN_ID] ?: "haram_soft",
        readQuranPages =
          (prefs[Keys.READ_QURAN_PAGES] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet(),
        kidsCompletedLessonIds = prefs[Keys.KIDS_COMPLETED_LESSONS] ?: emptySet(),
        entrySystemPromptsCompleted = prefs[Keys.ENTRY_SYSTEM_PROMPTS_COMPLETED] ?: false,
        recentContentHistory = decodeRecentHistory(prefs[Keys.RECENT_HISTORY_JSON] ?: ""),
      )
    }

  suspend fun selectPresetCity(cityId: String) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.SELECTED_CITY_ID] = cityId
      prefs[Keys.GPS_ENABLED] = false
    }
  }

  suspend fun setGpsLocation(lat: Double, lng: Double, cityLabel: String) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.GPS_ENABLED] = true
      prefs[Keys.GPS_LAT] = lat
      prefs[Keys.GPS_LNG] = lng
      prefs[Keys.GPS_CITY_NAME] = cityLabel
    }
  }

  suspend fun setCalculationMethod(method: CalculationMethod) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.CALCULATION_METHOD] = method.id }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.id }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun setAzkarFontSize(sizeSp: Int) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.AZKAR_FONT_SIZE] = sizeSp.coerceIn(17, 30) }
  }

  suspend fun setSelectedRiwayah(riwayah: QuranRiwayah) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.QURAN_RIWAYAH] = riwayah.id }
  }

  suspend fun setLastReadSurah(surahNumber: Int) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.LAST_READ_SURAH] = surahNumber.coerceIn(1, 114)
    }
  }

  suspend fun toggleSurahCompleted(surahNumber: Int) {
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.COMPLETED_SURAHS] ?: emptySet()).toMutableSet()
      val key = surahNumber.toString()
      if (current.contains(key)) current.remove(key) else current.add(key)
      prefs[Keys.COMPLETED_SURAHS] = current
    }
  }

  suspend fun toggleAyahBookmark(surahNumber: Int, verseNumber: Int) {
    val key = "$surahNumber:$verseNumber"
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.BOOKMARKED_AYAHS] ?: emptySet()).toMutableSet()
      if (current.contains(key)) current.remove(key) else current.add(key)
      prefs[Keys.BOOKMARKED_AYAHS] = current
    }
  }

  suspend fun setSelectedReciterAndMoshaf(reciterId: Int, moshafId: Int) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.SELECTED_RECITER_ID] = reciterId
      prefs[Keys.SELECTED_MOSHAF_ID] = moshafId
    }
  }

  suspend fun toggleFavoriteRadio(radioId: Int) {
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.FAVORITE_RADIOS] ?: emptySet()).toMutableSet()
      val key = radioId.toString()
      if (current.contains(key)) current.remove(key) else current.add(key)
      prefs[Keys.FAVORITE_RADIOS] = current
    }
  }

  suspend fun toggleBlockedPackage(packageName: String) {
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.BLOCKED_PACKAGES] ?: emptySet()).toMutableSet()
      if (current.contains(packageName)) current.remove(packageName) else current.add(packageName)
      prefs[Keys.BLOCKED_PACKAGES] = current
    }
  }

  suspend fun setKhushuSession(endTimeMillis: Long, durationMinutes: Int) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.KHUSHU_END_TIME] = endTimeMillis
      prefs[Keys.KHUSHU_DURATION_MINS] = durationMinutes
    }
  }

  suspend fun setKhushuDurationMinutes(durationMinutes: Int) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.KHUSHU_DURATION_MINS] = durationMinutes }
  }

  suspend fun setAdhanAlertsEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.ADHAN_ALERTS_ENABLED] = enabled }
  }

  suspend fun setAdhanFullSoundEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.ADHAN_FULL_SOUND] = enabled }
  }

  suspend fun setSelectedMuezzinId(muezzinId: String) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.SELECTED_MUEZZIN_ID] = muezzinId }
  }

  suspend fun setFajrMuezzinId(muezzinId: String) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.FAJR_MUEZZIN_ID] = muezzinId }
  }

  suspend fun markQuranPageRead(pageNumber: Int) {
    val cleanPage = pageNumber.coerceIn(1, 604)
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.READ_QURAN_PAGES] ?: emptySet()).toMutableSet()
      val key = cleanPage.toString()
      if (!current.contains(key)) {
        current.add(key)
        prefs[Keys.READ_QURAN_PAGES] = current
      }
    }
  }

  suspend fun toggleKidsLessonCompleted(lessonId: String) {
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.KIDS_COMPLETED_LESSONS] ?: emptySet()).toMutableSet()
      if (current.contains(lessonId)) current.remove(lessonId) else current.add(lessonId)
      prefs[Keys.KIDS_COMPLETED_LESSONS] = current
    }
  }

  suspend fun setMushafPageMode(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.MUSHAF_PAGE_MODE] = enabled }
  }

  suspend fun setMushafPaperTheme(themeId: String) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.MUSHAF_PAPER_THEME] = themeId }
  }

  suspend fun setTajweedColorsEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.TAJWEED_COLORS_ENABLED] = enabled }
  }

  suspend fun setKhushuBlockAllMode(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.KHUSHU_BLOCK_ALL_MODE] = enabled }
  }

  suspend fun setKhatmaTargetDays(days: Int) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.KHATMA_TARGET_DAYS] = days.coerceIn(7, 180) }
  }

  suspend fun addKhushuMinutes(minutes: Int) {
    if (minutes <= 0) return
    context.sakinaDataStore.edit { prefs ->
      val prev = prefs[Keys.TOTAL_KHUSHU_MINUTES] ?: 0
      prefs[Keys.TOTAL_KHUSHU_MINUTES] = prev + minutes
      touchWorshipStreak(prefs)
    }
  }

  suspend fun setAutoKhushuOnPrayer(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.AUTO_KHUSHU_ON_PRAYER] = enabled }
  }

  suspend fun toggleDailyPrayerCompleted(prayerTypeName: String) {
    context.sakinaDataStore.edit { prefs ->
      val today = todayStamp()
      val current =
        if (prefs[Keys.DAILY_PRAYERS_DATE] == today) {
          (prefs[Keys.DAILY_PRAYERS_DONE] ?: emptySet()).toMutableSet()
        } else {
          mutableSetOf()
        }
      if (current.contains(prayerTypeName)) current.remove(prayerTypeName)
      else current.add(prayerTypeName)
      prefs[Keys.DAILY_PRAYERS_DATE] = today
      prefs[Keys.DAILY_PRAYERS_DONE] = current
      touchWorshipStreak(prefs)
    }
  }

  suspend fun toggleDailySunnahCompleted(habitId: String) {
    context.sakinaDataStore.edit { prefs ->
      val today = todayStamp()
      val current =
        if (prefs[Keys.DAILY_SUNNAH_DATE] == today) {
          (prefs[Keys.DAILY_SUNNAH_DONE] ?: emptySet()).toMutableSet()
        } else {
          mutableSetOf()
        }
      if (current.contains(habitId)) current.remove(habitId) else current.add(habitId)
      prefs[Keys.DAILY_SUNNAH_DATE] = today
      prefs[Keys.DAILY_SUNNAH_DONE] = current
      touchWorshipStreak(prefs)
    }
  }

  private fun touchWorshipStreak(prefs: androidx.datastore.preferences.core.MutablePreferences) {
    val today = todayStamp()
    val last = prefs[Keys.WORSHIP_LAST_DATE]
    if (last == today) return
    val yesterday =
      SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86_400_000L))
    val currentStreak = prefs[Keys.WORSHIP_STREAK_DAYS] ?: 0
    prefs[Keys.WORSHIP_STREAK_DAYS] = if (last == yesterday) currentStreak + 1 else 1.coerceAtLeast(currentStreak)
    prefs[Keys.WORSHIP_LAST_DATE] = today
  }

  suspend fun incrementTasbih() {
    context.sakinaDataStore.edit { prefs ->
      val currentDhikr = prefs[Keys.TASBIH_DHIKR] ?: "سبحان الله"
      val current = prefs[Keys.TASBIH_COUNT] ?: 0
      val autoSeq = prefs[Keys.TASBIH_AUTO_SEQUENCE_ENABLED] ?: false
      val target =
        if (autoSeq) {
          FatimiTasbihSequence.targetFor(currentDhikr)
        } else {
          prefs[Keys.TASBIH_TARGET] ?: 33
        }
      val cycles = prefs[Keys.TASBIH_CYCLES] ?: 0
      val total = prefs[Keys.TASBIH_TOTAL_LIFETIME] ?: 0L

      val perDhikr = decodeUnboundedIntMap(prefs[Keys.TASBIH_PER_DHIKR_JSON] ?: "").toMutableMap()
      perDhikr[currentDhikr] = (perDhikr[currentDhikr] ?: 0) + 1
      prefs[Keys.TASBIH_PER_DHIKR_JSON] = encodeUnboundedIntMap(perDhikr)

      val nextCount = current + 1
      if (target > 0 && nextCount >= target) {
        prefs[Keys.TASBIH_COUNT] = 0
        prefs[Keys.TASBIH_CYCLES] = cycles + 1
        if (autoSeq) {
          val nextStep = FatimiTasbihSequence.nextStep(currentDhikr)
          prefs[Keys.TASBIH_DHIKR] = nextStep.dhikr
          prefs[Keys.TASBIH_TARGET] = nextStep.target
        }
      } else {
        prefs[Keys.TASBIH_COUNT] = nextCount
      }
      prefs[Keys.TASBIH_TOTAL_LIFETIME] = total + 1L
    }
  }

  suspend fun decrementTasbih() {
    context.sakinaDataStore.edit { prefs ->
      val currentDhikr = prefs[Keys.TASBIH_DHIKR] ?: "سبحان الله"
      val current = prefs[Keys.TASBIH_COUNT] ?: 0
      val total = prefs[Keys.TASBIH_TOTAL_LIFETIME] ?: 0L
      if (current > 0) {
        prefs[Keys.TASBIH_COUNT] = current - 1
        if (total > 0L) {
          prefs[Keys.TASBIH_TOTAL_LIFETIME] = total - 1L
        }
        val perDhikr = decodeUnboundedIntMap(prefs[Keys.TASBIH_PER_DHIKR_JSON] ?: "").toMutableMap()
        val prevDhikrCount = perDhikr[currentDhikr] ?: 0
        if (prevDhikrCount > 0) {
          perDhikr[currentDhikr] = prevDhikrCount - 1
          prefs[Keys.TASBIH_PER_DHIKR_JSON] = encodeUnboundedIntMap(perDhikr)
        }
      }
    }
  }

  suspend fun resetTasbihCurrent() {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.TASBIH_COUNT] = 0
      prefs[Keys.TASBIH_CYCLES] = 0
      if (prefs[Keys.TASBIH_AUTO_SEQUENCE_ENABLED] == true) {
        prefs[Keys.TASBIH_DHIKR] = FatimiTasbihSequence.steps.first().dhikr
        prefs[Keys.TASBIH_TARGET] = FatimiTasbihSequence.steps.first().target
      }
    }
  }

  suspend fun setTasbihAutoSequenceEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.TASBIH_AUTO_SEQUENCE_ENABLED] = enabled
      if (enabled) {
        val first = FatimiTasbihSequence.steps.first()
        prefs[Keys.TASBIH_DHIKR] = first.dhikr
        prefs[Keys.TASBIH_TARGET] = first.target
        prefs[Keys.TASBIH_COUNT] = 0
      }
    }
  }

  suspend fun setIqamahAlertEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.IQAMAH_ALERT_ENABLED] = enabled }
  }

  suspend fun setIqamahDelayMinutes(minutes: Int) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.IQAMAH_DELAY_MINUTES] = minutes.coerceIn(5, 30)
    }
  }

  suspend fun setAdhanBypassSilentEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.ADHAN_BYPASS_SILENT_ENABLED] = enabled }
  }

  suspend fun setAdhanVibrateEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.ADHAN_VIBRATE_ENABLED] = enabled }
  }

  suspend fun setAutoAdvanceSurahEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.AUTO_ADVANCE_SURAH_ENABLED] = enabled }
  }

  suspend fun setStartupSalawatSoundEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.STARTUP_SALAWAT_SOUND_ENABLED] = enabled }
  }

  suspend fun setDhikrSoundEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.DHIKR_SOUND_ENABLED] = enabled }
  }

  suspend fun setTasbihTarget(target: Int) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.TASBIH_TARGET] = target
      prefs[Keys.TASBIH_COUNT] = 0
    }
  }

  suspend fun selectTasbihDhikr(dhikr: String) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.TASBIH_DHIKR] = dhikr
      prefs[Keys.TASBIH_COUNT] = 0
    }
  }

  suspend fun addCustomTasbihDhikr(dhikr: String) {
    val clean = dhikr.trim().replace("||", " ")
    if (clean.isEmpty()) return
    context.sakinaDataStore.edit { prefs ->
      val existing =
        (prefs[Keys.CUSTOM_TASBIH_DHIKRS] ?: "")
          .split("||")
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .toMutableList()
      if (!existing.contains(clean)) {
        existing.add(0, clean)
      }
      prefs[Keys.CUSTOM_TASBIH_DHIKRS] = existing.joinToString("||")
      prefs[Keys.TASBIH_DHIKR] = clean
      prefs[Keys.TASBIH_COUNT] = 0
    }
  }

  suspend fun updateDhikrRemaining(dhikrId: String, newRemaining: Int) {
    context.sakinaDataStore.edit { prefs ->
      val today = todayStamp()
      val currentMap =
        if (prefs[Keys.AZKAR_DATE] == today) {
          decodeProgress(prefs[Keys.AZKAR_PROGRESS] ?: "").toMutableMap()
        } else {
          mutableMapOf()
        }
      currentMap[dhikrId] = newRemaining.coerceAtLeast(0)
      prefs[Keys.AZKAR_DATE] = today
      prefs[Keys.AZKAR_PROGRESS] = encodeProgress(currentMap)
    }
  }

  suspend fun resetAzkarCategory(dhikrIds: List<String>) {
    context.sakinaDataStore.edit { prefs ->
      val today = todayStamp()
      val currentMap =
        if (prefs[Keys.AZKAR_DATE] == today) {
          decodeProgress(prefs[Keys.AZKAR_PROGRESS] ?: "").toMutableMap()
        } else {
          mutableMapOf()
        }
      dhikrIds.forEach { currentMap.remove(it) }
      prefs[Keys.AZKAR_DATE] = today
      prefs[Keys.AZKAR_PROGRESS] = encodeProgress(currentMap)
    }
  }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.ONBOARDING_COMPLETED] = completed }
  }

  suspend fun setEntrySystemPromptsCompleted(completed: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.ENTRY_SYSTEM_PROMPTS_COMPLETED] = completed }
  }

  suspend fun setUserDisplayName(name: String) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.USER_DISPLAY_NAME] = name.trim().take(40) }
  }

  suspend fun setReduceMotion(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.REDUCE_MOTION] = enabled }
  }

  suspend fun setTasbihSoundEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.TASBIH_SOUND_ENABLED] = enabled }
  }

  suspend fun setLastReadPageNumber(page: Int) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.LAST_READ_PAGE] = page.coerceIn(1, 604) }
  }

  suspend fun setSelectedTafsirId(id: Int) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.SELECTED_TAFSIR_ID] = id }
  }

  suspend fun setSelectedTranslationId(id: Int) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.SELECTED_TRANSLATION_ID] = id }
  }

  suspend fun setSelectedAyahReciterId(editionId: String) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.SELECTED_AYAH_RECITER_ID] = editionId }
  }

  suspend fun setAyahNote(surahNumber: Int, verseNumber: Int, note: String) {
    val key = "$surahNumber:$verseNumber"
    val clean = note.trim()
    context.sakinaDataStore.edit { prefs ->
      val current = decodeJsonStringMap(prefs[Keys.AYAH_NOTES_JSON] ?: "").toMutableMap()
      if (clean.isEmpty()) current.remove(key) else current[key] = clean
      prefs[Keys.AYAH_NOTES_JSON] = encodeJsonStringMap(current)
    }
  }

  suspend fun toggleFavoriteHadith(key: String) {
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.FAVORITE_HADITHS] ?: emptySet()).toMutableSet()
      if (current.contains(key)) current.remove(key) else current.add(key)
      prefs[Keys.FAVORITE_HADITHS] = current
    }
  }

  suspend fun toggleFavoriteStory(id: String) {
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.FAVORITE_STORIES] ?: emptySet()).toMutableSet()
      if (current.contains(id)) current.remove(id) else current.add(id)
      prefs[Keys.FAVORITE_STORIES] = current
    }
  }

  suspend fun toggleFavoriteDua(id: String) {
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.FAVORITE_DUAS] ?: emptySet()).toMutableSet()
      if (current.contains(id)) current.remove(id) else current.add(id)
      prefs[Keys.FAVORITE_DUAS] = current
    }
  }

  suspend fun addRecentSearch(query: String) {
    val clean = query.trim().replace("||", " ")
    if (clean.length < 2) return
    context.sakinaDataStore.edit { prefs ->
      val existing =
        (prefs[Keys.RECENT_SEARCHES] ?: "")
          .split("||")
          .map { it.trim() }
          .filter { it.isNotEmpty() && it != clean }
          .toMutableList()
      existing.add(0, clean)
      prefs[Keys.RECENT_SEARCHES] = existing.take(10).joinToString("||")
    }
  }

  suspend fun clearRecentSearches() {
    context.sakinaDataStore.edit { prefs -> prefs.remove(Keys.RECENT_SEARCHES) }
  }

  suspend fun setDashboardCardOrder(order: List<String>) {
    val clean = order.filter { DashboardCardId.fromId(it) != null }.distinct()
    val missing = DashboardCardId.defaultOrderIds.filter { it !in clean }
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.DASHBOARD_CARD_ORDER] = (clean + missing).joinToString(",")
    }
  }

  suspend fun toggleDashboardCardVisibility(cardId: String) {
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.HIDDEN_DASHBOARD_CARDS] ?: emptySet()).toMutableSet()
      if (current.contains(cardId)) current.remove(cardId) else current.add(cardId)
      prefs[Keys.HIDDEN_DASHBOARD_CARDS] = current
    }
  }

  suspend fun resetDashboardLayout() {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.DASHBOARD_CARD_ORDER] = DashboardCardId.defaultOrderIds.joinToString(",")
      prefs[Keys.HIDDEN_DASHBOARD_CARDS] = emptySet()
    }
  }

  suspend fun togglePrayerAlertEnabled(prayerName: String) {
    context.sakinaDataStore.edit { prefs ->
      val current = (prefs[Keys.DISABLED_PRAYER_ALERTS] ?: emptySet()).toMutableSet()
      if (current.contains(prayerName)) current.remove(prayerName) else current.add(prayerName)
      prefs[Keys.DISABLED_PRAYER_ALERTS] = current
    }
  }

  suspend fun setPrayerOffsetMinutes(prayerName: String, offsetMinutes: Int) {
    context.sakinaDataStore.edit { prefs ->
      val current = decodeJsonIntMap(prefs[Keys.PRAYER_OFFSETS_JSON] ?: "").toMutableMap()
      val clamped = offsetMinutes.coerceIn(-20, 20)
      if (clamped == 0) current.remove(prayerName) else current[prayerName] = clamped
      prefs[Keys.PRAYER_OFFSETS_JSON] = encodeJsonIntMap(current)
    }
  }

  suspend fun addReadingMinutes(minutes: Int) {
    if (minutes <= 0) return
    context.sakinaDataStore.edit { prefs ->
      val prev = prefs[Keys.READING_MINUTES_TOTAL] ?: 0
      prefs[Keys.READING_MINUTES_TOTAL] = prev + minutes
      touchWorshipStreak(prefs)
    }
  }

  suspend fun addListeningMinutes(minutes: Int) {
    if (minutes <= 0) return
    context.sakinaDataStore.edit { prefs ->
      val prev = prefs[Keys.LISTENING_MINUTES_TOTAL] ?: 0
      prefs[Keys.LISTENING_MINUTES_TOTAL] = prev + minutes
      touchWorshipStreak(prefs)
    }
  }

  suspend fun setPrePrayerReminderEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.PRE_PRAYER_REMINDER_ENABLED] = enabled
    }
  }

  suspend fun updateQuizBestScoreIfHigher(score: Int) {
    if (score <= 0) return
    context.sakinaDataStore.edit { prefs ->
      val prev = prefs[Keys.QUIZ_BEST_SCORE] ?: 0
      if (score > prev) {
        prefs[Keys.QUIZ_BEST_SCORE] = score
      }
      touchWorshipStreak(prefs)
    }
  }

  suspend fun setFloatingDhikrEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.FLOATING_DHIKR_ENABLED] = enabled }
  }

  suspend fun setFloatingDhikrIntervalMinutes(minutes: Int) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.FLOATING_DHIKR_INTERVAL_MINS] = minutes.coerceIn(15, 240)
    }
  }

  suspend fun setFloatingDhikrMode(mode: String) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.FLOATING_DHIKR_MODE] = mode }
  }

  suspend fun setFloatingDhikrOverlayEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.FLOATING_DHIKR_OVERLAY_ENABLED] = enabled }
  }

  suspend fun setFloatingDhikrNextIndex(nextIndex: Int) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.FLOATING_DHIKR_NEXT_INDEX] = nextIndex.coerceAtLeast(0)
    }
  }

  suspend fun setSmartAzkarRemindersEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.SMART_AZKAR_REMINDERS_ENABLED] = enabled }
  }

  suspend fun setSeasonalRemindersEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.SEASONAL_REMINDERS_ENABLED] = enabled }
  }

  suspend fun setDataSaverEnabled(enabled: Boolean) {
    context.sakinaDataStore.edit { prefs -> prefs[Keys.DATA_SAVER_ENABLED] = enabled }
  }

  suspend fun addDreamJournalEntry(entry: DreamJournalEntry) {
    context.sakinaDataStore.edit { prefs ->
      val current = decodeDreamJournal(prefs[Keys.DREAM_JOURNAL_JSON] ?: "").toMutableList()
      current.removeAll { it.id == entry.id }
      current.add(0, entry)
      prefs[Keys.DREAM_JOURNAL_JSON] = encodeDreamJournal(current.take(60))
    }
  }

  suspend fun removeDreamJournalEntry(entryId: String) {
    context.sakinaDataStore.edit { prefs ->
      val current =
        decodeDreamJournal(prefs[Keys.DREAM_JOURNAL_JSON] ?: "").filterNot { it.id == entryId }
      prefs[Keys.DREAM_JOURNAL_JSON] = encodeDreamJournal(current)
    }
  }

  suspend fun addPersonalDua(text: String) {
    val clean = text.trim().replace("||", " ")
    if (clean.isEmpty()) return
    context.sakinaDataStore.edit { prefs ->
      val current =
        (prefs[Keys.PERSONAL_DUAS] ?: "")
          .split("||")
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .toMutableList()
      if (!current.contains(clean)) {
        current.add(0, clean)
      }
      prefs[Keys.PERSONAL_DUAS] = current.take(100).joinToString("||")
    }
  }

  suspend fun removePersonalDua(text: String) {
    context.sakinaDataStore.edit { prefs ->
      val updated =
        (prefs[Keys.PERSONAL_DUAS] ?: "")
          .split("||")
          .map { it.trim() }
          .filter { it.isNotEmpty() && it != text.trim() }
      prefs[Keys.PERSONAL_DUAS] = updated.joinToString("||")
    }
  }

  suspend fun adjustQadaPrayer(prayerKey: String, delta: Int) {
    context.sakinaDataStore.edit { prefs ->
      val current = decodeQadaMap(prefs[Keys.QADA_PRAYERS_JSON] ?: "").toMutableMap()
      val nextVal = ((current[prayerKey] ?: 0) + delta).coerceIn(0, 100_000)
      if (nextVal == 0) current.remove(prayerKey) else current[prayerKey] = nextVal
      prefs[Keys.QADA_PRAYERS_JSON] = encodeQadaMap(current)
      if (delta < 0) touchWorshipStreak(prefs)
    }
  }

  suspend fun adjustQadaFasting(delta: Int) {
    context.sakinaDataStore.edit { prefs ->
      val cur = prefs[Keys.QADA_FASTING_DAYS] ?: 0
      prefs[Keys.QADA_FASTING_DAYS] = (cur + delta).coerceIn(0, 10_000)
      if (delta < 0) touchWorshipStreak(prefs)
    }
  }

  suspend fun importBackup(payload: SakinaBackupPayload) {
    context.sakinaDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = payload.themeModeId
      prefs[Keys.CALCULATION_METHOD] = payload.calculationMethodId
      prefs[Keys.SELECTED_CITY_ID] = payload.selectedCityId
      prefs[Keys.GPS_ENABLED] = false
      prefs[Keys.HAPTICS_ENABLED] = payload.hapticsEnabled
      prefs[Keys.REDUCE_MOTION] = payload.reduceMotion
      prefs[Keys.AZKAR_FONT_SIZE] = payload.azkarFontSizeSp.coerceIn(17, 30)
      prefs[Keys.QURAN_RIWAYAH] = payload.selectedRiwayahId
      prefs[Keys.LAST_READ_SURAH] = payload.lastReadSurah.coerceIn(1, 114)
      prefs[Keys.LAST_READ_PAGE] = payload.lastReadPage.coerceIn(1, 604)
      prefs[Keys.KHATMA_TARGET_DAYS] = payload.khatmaTargetDays.coerceIn(7, 180)
      prefs[Keys.USER_DISPLAY_NAME] = payload.userDisplayName.take(40)
      prefs[Keys.COMPLETED_SURAHS] = payload.completedSurahs.map { it.toString() }.toSet()
      prefs[Keys.BOOKMARKED_AYAHS] = payload.bookmarkedAyahs
      prefs[Keys.AYAH_NOTES_JSON] = encodeJsonStringMap(payload.ayahNotes)
      prefs[Keys.FAVORITE_HADITHS] = payload.favoriteHadiths
      prefs[Keys.FAVORITE_STORIES] = payload.favoriteStories
      prefs[Keys.FAVORITE_DUAS] = payload.favoriteDuas
      prefs[Keys.CUSTOM_TASBIH_DHIKRS] = payload.customTasbihDhikrs.joinToString("||")
      prefs[Keys.TASBIH_TOTAL_LIFETIME] = payload.tasbihTotalLifetime.coerceAtLeast(0L)
      if (payload.dashboardCardOrder.isNotEmpty()) {
        val clean = payload.dashboardCardOrder.filter { DashboardCardId.fromId(it) != null }.distinct()
        val missing = DashboardCardId.defaultOrderIds.filter { it !in clean }
        prefs[Keys.DASHBOARD_CARD_ORDER] = (clean + missing).joinToString(",")
      }
      prefs[Keys.HIDDEN_DASHBOARD_CARDS] = payload.hiddenDashboardCards
      prefs[Keys.PRAYER_OFFSETS_JSON] = encodeJsonIntMap(payload.prayerOffsetsMinutes)
      prefs[Keys.DISABLED_PRAYER_ALERTS] = payload.disabledPrayerAlerts
      prefs[Keys.FLOATING_DHIKR_ENABLED] = payload.floatingDhikrEnabled
      prefs[Keys.FLOATING_DHIKR_INTERVAL_MINS] = payload.floatingDhikrIntervalMinutes.coerceIn(15, 240)
      prefs[Keys.FLOATING_DHIKR_MODE] = payload.floatingDhikrMode
      prefs[Keys.SMART_AZKAR_REMINDERS_ENABLED] = payload.smartAzkarRemindersEnabled
      prefs[Keys.SEASONAL_REMINDERS_ENABLED] = payload.seasonalRemindersEnabled
      prefs[Keys.PERSONAL_DUAS] = payload.personalDuas.take(100).joinToString("||")
      prefs[Keys.QADA_PRAYERS_JSON] = encodeQadaMap(payload.qadaPrayers)
      prefs[Keys.QADA_FASTING_DAYS] = payload.qadaFastingDays.coerceAtLeast(0)
      prefs[Keys.IQAMAH_ALERT_ENABLED] = payload.iqamahAlertEnabled
      prefs[Keys.IQAMAH_DELAY_MINUTES] = payload.iqamahDelayMinutes.coerceIn(5, 30)
      prefs[Keys.ADHAN_BYPASS_SILENT_ENABLED] = payload.adhanBypassSilentEnabled
      prefs[Keys.ADHAN_VIBRATE_ENABLED] = payload.adhanVibrateEnabled
      prefs[Keys.AUTO_ADVANCE_SURAH_ENABLED] = payload.autoAdvanceSurahEnabled
      prefs[Keys.STARTUP_SALAWAT_SOUND_ENABLED] = payload.startupSalawatSoundEnabled
      prefs[Keys.DHIKR_SOUND_ENABLED] = payload.dhikrSoundEnabled
      prefs[Keys.FAJR_MUEZZIN_ID] = payload.fajrMuezzinId
      prefs[Keys.READ_QURAN_PAGES] = payload.readQuranPages.map { it.toString() }.toSet()
    }
  }

  suspend fun clearAllUserData() {
    context.sakinaDataStore.edit { it.clear() }
  }

  private fun decodeCardOrder(raw: String): List<String> {
    if (raw.isBlank()) return DashboardCardId.defaultOrderIds
    val parsed = raw.split(",").filter { DashboardCardId.fromId(it) != null }.distinct()
    val missing = DashboardCardId.defaultOrderIds.filter { it !in parsed }
    return parsed + missing
  }

  private fun decodeJsonStringMap(raw: String): Map<String, String> {
    if (raw.isBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(raw)
      val map = mutableMapOf<String, String>()
      val keys = obj.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        map[k] = obj.optString(k)
      }
      map
    }.getOrDefault(emptyMap())
  }

  private fun encodeJsonStringMap(map: Map<String, String>): String {
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k, v) }
    return obj.toString()
  }

  private fun decodeJsonIntMap(raw: String): Map<String, Int> {
    if (raw.isBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(raw)
      val map = mutableMapOf<String, Int>()
      val keys = obj.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        map[k] = obj.optInt(k, 0).coerceIn(-20, 20)
      }
      map
    }.getOrDefault(emptyMap())
  }

  private fun encodeJsonIntMap(map: Map<String, Int>): String {
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k, v.coerceIn(-20, 20)) }
    return obj.toString()
  }

  private fun decodeQadaMap(raw: String): Map<String, Int> {
    if (raw.isBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(raw)
      val map = mutableMapOf<String, Int>()
      val keys = obj.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        map[k] = obj.optInt(k, 0).coerceIn(0, 100_000)
      }
      map
    }.getOrDefault(emptyMap())
  }

  private fun encodeQadaMap(map: Map<String, Int>): String {
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k, v.coerceIn(0, 100_000)) }
    return obj.toString()
  }

  private fun decodeUnboundedIntMap(raw: String): Map<String, Int> {
    if (raw.isBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(raw)
      val map = mutableMapOf<String, Int>()
      val keys = obj.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        val v = obj.optInt(k, 0).coerceAtLeast(0)
        if (v > 0) map[k] = v
      }
      map
    }.getOrDefault(emptyMap())
  }

  private fun encodeUnboundedIntMap(map: Map<String, Int>): String {
    val obj = JSONObject()
    map.forEach { (k, v) -> if (v > 0) obj.put(k, v) }
    return obj.toString()
  }

  private fun decodeProgress(raw: String): Map<String, Int> {
    if (raw.isBlank()) return emptyMap()
    return raw
      .split(";")
      .mapNotNull { token ->
        val parts = token.split(":")
        if (parts.size == 2) {
          val count = parts[1].toIntOrNull()
          if (count != null) parts[0] to count else null
        } else null
      }
      .toMap()
  }

  private fun encodeProgress(map: Map<String, Int>): String =
    map.entries.joinToString(";") { "${it.key}:${it.value}" }

  private fun decodeDreamJournal(raw: String): List<DreamJournalEntry> {
    if (raw.isBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          add(
            DreamJournalEntry(
              id = obj.optString("id"),
              title = obj.optString("title"),
              dreamText = obj.optString("dreamText"),
              interpretationSummary = obj.optString("interpretationSummary"),
              classification = obj.optString("classification", "رؤيا صالحة"),
              hijriDate = obj.optString("hijriDate"),
              createdAtMillis = obj.optLong("createdAtMillis", 0L),
              isAiAssisted = obj.optBoolean("isAiAssisted", false),
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeDreamJournal(entries: List<DreamJournalEntry>): String {
    val arr = JSONArray()
    entries.forEach { e ->
      arr.put(
        JSONObject().apply {
          put("id", e.id)
          put("title", e.title)
          put("dreamText", e.dreamText)
          put("interpretationSummary", e.interpretationSummary)
          put("classification", e.classification)
          put("hijriDate", e.hijriDate)
          put("createdAtMillis", e.createdAtMillis)
          put("isAiAssisted", e.isAiAssisted)
        }
      )
    }
    return arr.toString()
  }

  suspend fun recordRecentContent(item: RecentContentItem) {
    context.sakinaDataStore.edit { prefs ->
      val current = decodeRecentHistory(prefs[Keys.RECENT_HISTORY_JSON] ?: "").toMutableList()
      current.removeAll { it.id == item.id }
      current.add(0, item)
      prefs[Keys.RECENT_HISTORY_JSON] = encodeRecentHistory(current.take(12))
    }
  }

  private fun decodeRecentHistory(raw: String): List<RecentContentItem> {
    if (raw.isBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val title = obj.optString("title").trim()
          if (title.isEmpty()) continue
          add(
            RecentContentItem(
              id = obj.optString("id"),
              type = RecentContentType.fromId(obj.optString("type")),
              title = title,
              subtitle = obj.optString("subtitle"),
              routeKey = obj.optString("routeKey"),
              timestampMillis = obj.optLong("timestampMillis", 0L),
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeRecentHistory(items: List<RecentContentItem>): String {
    val arr = JSONArray()
    items.forEach { item ->
      arr.put(
        JSONObject().apply {
          put("id", item.id)
          put("type", item.type.id)
          put("title", item.title)
          put("subtitle", item.subtitle)
          put("routeKey", item.routeKey)
          put("timestampMillis", item.timestampMillis)
        }
      )
    }
    return arr.toString()
  }
}
