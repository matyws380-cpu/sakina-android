package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.adhan.AdhanMuezzinCatalog
import com.example.adhan.AdhanPlaybackService
import com.example.adhan.PrayerAlarmScheduler
import com.example.ai.DreamAiInterpreter
import com.example.audio.AudioPlaybackState
import com.example.audio.SakinaAudioController
import com.example.audio.SakinaSpeechPlayer
import com.example.audio.SurahAudioDownloadManager
import com.example.audio.SurahDownloadProgress
import com.example.core.OfflineStorageManager
import com.example.core.SakinaBackupManager
import com.example.core.StorageCategorySummary
import com.example.data.AzkarRepository
import com.example.data.AyahTimingEntry
import com.example.data.BiographyStory
import com.example.data.DreamInterpretationRepository
import com.example.data.FloatingDhikrCatalog
import com.example.data.FloatingDhikrEntry
import com.example.data.HadithBookData
import com.example.data.HadithBookId
import com.example.data.IslamicContentEntry
import com.example.data.IslamicLibraryRepository
import com.example.data.LibraryMediaFilter
import com.example.data.ProphetsSahabaRepository
import com.example.data.QuranRepository
import com.example.data.ReligiousNewsItem
import com.example.data.SakinaPersistedState
import com.example.data.SakinaPreferencesRepository
import com.example.data.SurahAyahTimingResolver
import com.example.dhikr.FloatingDhikrScheduler
import com.example.domain.PrayerTimeCalculator
import com.example.khushu.KhushuFocusManager
import com.example.model.AzkarCategory
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DailyAyah
import com.example.model.DailyHadith
import com.example.model.DreamAiAnalysisResult
import com.example.model.InstalledAppInfo
import com.example.model.MoshafInfo
import com.example.model.PrayerSchedule
import com.example.model.PrayerType
import com.example.model.PresetCities
import com.example.model.QuranMushafIndex
import com.example.model.QuranRadioStation
import com.example.model.QuranRiwayah
import com.example.model.QuranTranslationOption
import com.example.model.QuranVerse
import com.example.model.RecentContentItem
import com.example.model.RecentContentType
import com.example.model.ReciterInfo
import com.example.model.SurahCatalog
import com.example.model.TafsirSource
import com.example.model.ThemeMode
import com.example.network.SakinaNetworkCache
import com.example.update.SakinaUpdateManager
import com.example.update.UpdateCheckState
import com.example.update.UpdateManifest
import com.example.widget.SakinaAllPrayersWidgetProvider
import com.example.widget.SakinaPrayerWidgetProvider
import com.example.widget.SakinaQuickTasbihWidgetProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SakinaTab {
  PRAYERS,
  QURAN,
  LIBRARY,
  AZKAR,
  KHUSHU,
}

enum class PrayersSubTab {
  TODAY,
  WORSHIP_CALENDAR,
}

enum class AzkarSubTab {
  AZKAR,
  TASBIH,
  NAMES_RUQYAH,
}

enum class KhushuSubTab {
  HUB,
  FOCUS_LOCK,
  QUIET_WORSHIP,
  QIBLA_SETTINGS,
  PROGRESS,
  OFFLINE,
  SETTINGS,
}

enum class LibrarySubTab {
  HADITH,
  FATWA_FIQH,
  PROPHETS_SAHABA,
  HAJJ_UMRAH,
  KIDS_CORNER,
  DREAMS,
  QUIZ,
  NEWS,
  RADIO_RECITERS,
}

sealed interface DreamAiUiState {
  data object Idle : DreamAiUiState
  data object Loading : DreamAiUiState
  data class Success(val result: DreamAiAnalysisResult) : DreamAiUiState
  data class Error(val message: String) : DreamAiUiState
}

data class SurahReaderState(
  val surahNumber: Int? = null,
  val pageNumber: Int? = null,
  val isPageViewActive: Boolean = false,
  val isLoading: Boolean = false,
  val verses: List<QuranVerse> = emptyList(),
  val errorMessage: String? = null,
  val highlightedVerseKey: String? = null,
)

data class RadioDirectoryState(
  val isLoading: Boolean = false,
  val radios: List<QuranRadioStation> = QuranRepository.fallbackRadios,
  val reciters: List<ReciterInfo> = QuranRepository.fallbackReciters,
)

data class ActiveTafsirState(
  val verse: QuranVerse,
  val tafsirText: String,
  val selectedTafsirSource: TafsirSource = TafsirSource.MUYASSAR,
  val isOfflineOrCache: Boolean = true,
  val isLoadingTafsir: Boolean = false,
  val selectedTranslation: QuranTranslationOption = QuranTranslationOption.ENGLISH_SAHEEH,
  val translationText: String = "",
  val isLoadingTranslation: Boolean = false,
  val pageNumber: Int = 1,
  val juzNumber: Int = 1,
)

data class MemorizationRangeState(
  val isActive: Boolean = false,
  val surahNumber: Int = 1,
  val fromVerse: Int = 1,
  val toVerse: Int = 5,
  val currentVerse: Int = 1,
  val repeatPerVerse: Int = 3,
  val currentRepeatIndex: Int = 1,
)

data class LibraryUiState(
  val subTab: LibrarySubTab = LibrarySubTab.HADITH,
  val selectedHadithBook: HadithBookId = HadithBookId.NAWAWI,
  val hadithBookData: HadithBookData? = null,
  val isLoadingHadith: Boolean = false,
  val hadithError: String? = null,
  val hadithQuery: String = "",
  val selectedHadithSection: String? = null,
  val selectedHadithTopicId: String = "all",
  val selectedMediaFilter: LibraryMediaFilter = LibraryMediaFilter.FATWAS,
  val mediaPage: Int = 1,
  val mediaEntries: List<IslamicContentEntry> = emptyList(),
  val isLoadingMedia: Boolean = false,
  val mediaError: String? = null,
  val activeMediaDetail: IslamicContentEntry? = null,
  val isLoadingMediaDetail: Boolean = false,
  val newsFilter: String = "azhar",
  val newsItems: List<ReligiousNewsItem> = emptyList(),
  val isLoadingNews: Boolean = false,
  val newsError: String? = null,
  val dreamAiState: DreamAiUiState = DreamAiUiState.Idle,
)

data class SakinaUiState(
  val persisted: SakinaPersistedState =
    SakinaPersistedState(
      selectedCity = PresetCities.defaultForTimeZone().first,
      isUsingGpsCity = false,
      calculationMethod = PresetCities.defaultForTimeZone().second,
      themeMode = ThemeMode.SYSTEM,
      hapticsEnabled = true,
      azkarFontSizeSp = 22,
      tasbihSelectedDhikr = "سبحان الله",
      tasbihCurrentCount = 0,
      tasbihTarget = 33,
      tasbihCycles = 0,
      tasbihTotalLifetime = 0L,
      customTasbihDhikrs = emptyList(),
      azkarRemainingCounts = emptyMap(),
      selectedRiwayah = QuranRiwayah.HAFS_UTHMANI,
      lastReadSurahNumber = 1,
      completedSurahs = emptySet(),
      bookmarkedAyahs = emptySet(),
      selectedReciterId = 102,
      selectedMoshafId = 10201,
      favoriteRadioIds = emptySet(),
      blockedPackages = emptySet(),
      khushuEndTimeMillis = 0L,
      khushuDurationMinutes = 15,
      adhanAlertsEnabled = true,
      adhanFullSoundEnabled = true,
      selectedMuezzinId = "makkah",
      autoKhushuOnPrayer = true,
      dailyPrayersCompleted = emptySet(),
      dailySunnahCompleted = emptySet(),
      mushafPageMode = true,
      mushafPaperTheme = "auto",
      khushuBlockAllMode = true,
      khatmaTargetDays = 30,
      worshipStreakDays = 1,
      totalKhushuMinutes = 0,
    ),
  val nowMillis: Long = System.currentTimeMillis(),
  val prayerSchedule: PrayerSchedule =
    PrayerTimeCalculator.calculateSchedule(
      PresetCities.defaultForTimeZone().first,
      PresetCities.defaultForTimeZone().second,
    ),
  val hijriDate: String = "",
  val gregorianDate: String = "",
  val qiblaBearingDegrees: Double = 136.0,
  val dailyAyah: DailyAyah = AzkarRepository.getDailyAyah(),
  val dailyHadith: DailyHadith = AzkarRepository.getDailyHadith(),
  val dailyStory: BiographyStory = ProphetsSahabaRepository.getDailyStory(),
  val categories: List<AzkarCategory> = AzkarRepository.categories,
  val activeTab: SakinaTab = SakinaTab.PRAYERS,
  val prayersSubTab: PrayersSubTab = PrayersSubTab.TODAY,
  val azkarSubTab: AzkarSubTab = AzkarSubTab.AZKAR,
  val khushuSubTab: KhushuSubTab = KhushuSubTab.HUB,
  val activeAzkarCategoryId: String? = null,
  val searchQuery: String = "",
  val surahSearchQuery: String = "",
  val quranAyahSearchResults: List<QuranVerse> = emptyList(),
  val radioSearchQuery: String = "",
  val surahReader: SurahReaderState = SurahReaderState(),
  val activeTafsir: ActiveTafsirState? = null,
  val radioDirectory: RadioDirectoryState = RadioDirectoryState(),
  val audioState: AudioPlaybackState = AudioPlaybackState(),
  val surahDownloads: SurahDownloadProgress = SurahDownloadProgress(),
  val launchableApps: List<InstalledAppInfo> = emptyList(),
  val isLoadingApps: Boolean = false,
  val cachingMuezzinId: String? = null,
  val previewingMuezzinId: String? = null,
  val libraryState: LibraryUiState = LibraryUiState(),
  val isUnifiedSearchVisible: Boolean = false,
  val storageCategories: List<StorageCategorySummary> = emptyList(),
  val memorizationRange: MemorizationRangeState = MemorizationRangeState(),
  val inAppFloatingDhikr: FloatingDhikrEntry? = null,
  val updateCheckState: UpdateCheckState = UpdateCheckState.Idle,
  val activeRecitedVerseKey: String? = null,
) {
  val isKhushuActive: Boolean
    get() = persisted.khushuEndTimeMillis > nowMillis

  val khushuRemainingMillis: Long
    get() = (persisted.khushuEndTimeMillis - nowMillis).coerceAtLeast(0L)
}

class SakinaViewModel(application: Application) : AndroidViewModel(application) {

  private val appContext = application.applicationContext
  private val prefsRepo = SakinaPreferencesRepository(appContext)
  private val quranRepo = QuranRepository(appContext)
  private val libraryRepo = IslamicLibraryRepository(appContext)
  private val audioController = SakinaAudioController(appContext)
  private val surahDownloadManager = SurahAudioDownloadManager(appContext)
  private val updateManager = SakinaUpdateManager(appContext)

  private val activeTabFlow = MutableStateFlow(SakinaTab.PRAYERS)
  private val prayersSubTabFlow = MutableStateFlow(PrayersSubTab.TODAY)
  private val azkarSubTabFlow = MutableStateFlow(AzkarSubTab.AZKAR)
  private val khushuSubTabFlow = MutableStateFlow(KhushuSubTab.HUB)
  private val activeCategoryFlow = MutableStateFlow<String?>(null)
  private val searchQueryFlow = MutableStateFlow("")
  private val surahSearchQueryFlow = MutableStateFlow("")
  private val quranAyahHitsFlow = MutableStateFlow<List<QuranVerse>>(emptyList())
  private val radioSearchQueryFlow = MutableStateFlow("")
  private val surahReaderFlow = MutableStateFlow(SurahReaderState())
  private val activeTafsirFlow = MutableStateFlow<ActiveTafsirState?>(null)
  private val radioDirectoryFlow = MutableStateFlow(RadioDirectoryState())
  private val appsFlow = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
  private val isLoadingAppsFlow = MutableStateFlow(false)
  private val cachingMuezzinIdFlow = MutableStateFlow<String?>(null)
  private val previewingMuezzinIdFlow = MutableStateFlow<String?>(null)
  private val libraryStateFlow = MutableStateFlow(LibraryUiState())
  private val isUnifiedSearchVisibleFlow = MutableStateFlow(false)
  private val storageCategoriesFlow = MutableStateFlow<List<StorageCategorySummary>>(emptyList())
  private val memorizationRangeFlow = MutableStateFlow(MemorizationRangeState())
  private val inAppFloatingDhikrFlow = MutableStateFlow<FloatingDhikrEntry?>(null)
  private val activePlayingSurahNumberFlow = MutableStateFlow<Int?>(null)
  private val activeSurahTimingsFlow = MutableStateFlow<Pair<Int, List<AyahTimingEntry>>?>(null)
  private var timingFetchJob: Job? = null
  private var hasRunLaunchUpdateCheck = false

  private data class CachedScheduleMeta(
    val minuteBucket: Long,
    val cityKey: String,
    val methodId: String,
    val offsets: Map<String, Int>,
    val schedule: PrayerSchedule,
    val hijriDate: String,
    val gregorianDate: String,
    val qiblaBearing: Double,
    val dailyAyah: DailyAyah,
    val dailyHadith: DailyHadith,
    val dailyStory: BiographyStory,
  )

  private var cachedScheduleMeta: CachedScheduleMeta? = null

  private val tickerFlow = flow {
    while (true) {
      emit(System.currentTimeMillis())
      delay(1000L)
    }
  }

  private val navAndSearchFlow =
    combine(
      combine(activeTabFlow, prayersSubTabFlow, azkarSubTabFlow) { tab, prayersSub, azkarSub ->
        Triple(tab, prayersSub, azkarSub)
      },
      combine(khushuSubTabFlow, activeCategoryFlow, searchQueryFlow) { khushuSub, categoryId, query ->
        Triple(khushuSub, categoryId, query)
      },
    ) { first, second ->
      NavBundle(
        tab = first.first,
        prayersSub = first.second,
        azkarSub = first.third,
        khushuSub = second.first,
        categoryId = second.second,
        query = second.third,
      )
    }

  private val quranAndAudioFlow =
    combine(
      combine(surahSearchQueryFlow, quranAyahHitsFlow, radioSearchQueryFlow) { surahQ, hits, radioQ ->
        Triple(surahQ, hits, radioQ)
      },
      combine(surahReaderFlow, radioDirectoryFlow, audioController.state) {
        reader,
        radioDir,
        audio ->
        Triple(reader, radioDir, audio)
      },
      combine(surahDownloadManager.state, activePlayingSurahNumberFlow, activeSurahTimingsFlow) {
        downloads,
        playingSurah,
        timingsPair ->
        Triple(downloads, playingSurah, timingsPair)
      },
    ) { searchPair, mediaTriple, tailTriple ->
      QuranAudioBundle(
        surahQuery = searchPair.first,
        ayahHits = searchPair.second,
        radioQuery = searchPair.third,
        reader = mediaTriple.first,
        radioDir = mediaTriple.second,
        audio = mediaTriple.third,
        downloads = tailTriple.first,
        playingSurahNumber = tailTriple.second,
        surahTimings = tailTriple.third,
      )
    }

  private val extrasFlow =
    combine(
      combine(appsFlow, isLoadingAppsFlow, activeTafsirFlow) { apps, loading, tafsir ->
        Triple(apps, loading, tafsir)
      },
      combine(cachingMuezzinIdFlow, previewingMuezzinIdFlow, libraryStateFlow) {
        cachingMuezzin,
        previewingMuezzin,
        lib ->
        Triple(cachingMuezzin, previewingMuezzin, lib)
      },
      combine(
        isUnifiedSearchVisibleFlow,
        storageCategoriesFlow,
        memorizationRangeFlow,
        inAppFloatingDhikrFlow,
        updateManager.state,
      ) { searchVis, storageCats, memRange, floatingDhikr, updateState ->
        ExtrasTail(searchVis, storageCats, memRange, floatingDhikr, updateState)
      },
    ) { first, second, tail ->
      ExtrasBundle(
        apps = first.first,
        loadingApps = first.second,
        tafsir = first.third,
        cachingMuezzinId = second.first,
        previewingMuezzinId = second.second,
        library = second.third,
        unifiedSearchVisible = tail.unifiedSearchVisible,
        storageCategories = tail.storageCategories,
        memorizationRange = tail.memorizationRange,
        inAppFloatingDhikr = tail.inAppFloatingDhikr,
        updateCheckState = tail.updateCheckState,
      )
    }

  val uiState: StateFlow<SakinaUiState> =
    combine(
      prefsRepo.stateFlow,
      tickerFlow,
      navAndSearchFlow,
      quranAndAudioFlow,
      extrasFlow,
    ) { persisted, nowMillis, nav, qa, extras ->
      val minuteBucket = nowMillis / 60_000L
      val cityKey = "${persisted.selectedCity.id}_${persisted.selectedCity.latitude}_${persisted.selectedCity.longitude}"
      val existing = cachedScheduleMeta
      val meta =
        if (
          existing != null &&
            existing.minuteBucket == minuteBucket &&
            existing.cityKey == cityKey &&
            existing.methodId == persisted.calculationMethod.id &&
            existing.offsets == persisted.prayerOffsetsMinutes &&
            nowMillis < existing.schedule.nextPrayer.timeMillis
        ) {
          existing
        } else {
          CachedScheduleMeta(
            minuteBucket = minuteBucket,
            cityKey = cityKey,
            methodId = persisted.calculationMethod.id,
            offsets = persisted.prayerOffsetsMinutes,
            schedule =
              PrayerTimeCalculator.calculateSchedule(
                city = persisted.selectedCity,
                method = persisted.calculationMethod,
                nowMillis = nowMillis,
                offsetsMinutes = persisted.prayerOffsetsMinutes,
              ),
            hijriDate = PrayerTimeCalculator.formatHijriDateArabic(nowMillis),
            gregorianDate = PrayerTimeCalculator.formatGregorianDateArabic(nowMillis),
            qiblaBearing =
              PrayerTimeCalculator.calculateQiblaBearing(
                persisted.selectedCity.latitude,
                persisted.selectedCity.longitude,
              ),
            dailyAyah = AzkarRepository.getDailyAyah(),
            dailyHadith = AzkarRepository.getDailyHadith(),
            dailyStory = ProphetsSahabaRepository.getDailyStory(),
          ).also { cachedScheduleMeta = it }
        }
      val liveRemaining = (meta.schedule.nextPrayer.timeMillis - nowMillis).coerceAtLeast(0L)
      val schedule = meta.schedule.copy(remainingMillis = liveRemaining)
      val activeRecitedVerseKey =
        qa.playingSurahNumber
          ?.takeIf { !qa.audio.isLiveStream && qa.audio.isVisible }
          ?.let { playingSurah ->
            val exactTimings =
              qa.surahTimings?.takeIf { it.first == playingSurah }?.second.orEmpty()
            val effectiveTimings =
              if (exactTimings.isNotEmpty()) {
                exactTimings
              } else {
                val verses =
                  if (
                    !qa.reader.isPageViewActive &&
                      qa.reader.surahNumber == playingSurah &&
                      qa.reader.verses.isNotEmpty()
                  ) {
                    qa.reader.verses
                  } else {
                    quranRepo.getBundledSurahVersesSync(playingSurah)
                  }
                SurahAyahTimingResolver.buildProportionalTimings(verses, qa.audio.durationMs)
              }
            SurahAyahTimingResolver.findActiveAyah(effectiveTimings, qa.audio.positionMs)
              ?.let { ayahNum -> "$playingSurah:$ayahNum" }
          }
      SakinaUiState(
        persisted = persisted,
        nowMillis = nowMillis,
        prayerSchedule = schedule,
        hijriDate = meta.hijriDate,
        gregorianDate = meta.gregorianDate,
        qiblaBearingDegrees = meta.qiblaBearing,
        dailyAyah = meta.dailyAyah,
        dailyHadith = meta.dailyHadith,
        dailyStory = meta.dailyStory,
        categories = AzkarRepository.categories,
        activeTab = nav.tab,
        prayersSubTab = nav.prayersSub,
        azkarSubTab = nav.azkarSub,
        khushuSubTab = nav.khushuSub,
        activeAzkarCategoryId = nav.categoryId,
        searchQuery = nav.query,
        surahSearchQuery = qa.surahQuery,
        quranAyahSearchResults = qa.ayahHits,
        radioSearchQuery = qa.radioQuery,
        surahReader = qa.reader,
        activeTafsir = extras.tafsir,
        radioDirectory = qa.radioDir,
        audioState = qa.audio,
        surahDownloads = qa.downloads,
        launchableApps = extras.apps,
        isLoadingApps = extras.loadingApps,
        cachingMuezzinId = extras.cachingMuezzinId,
        previewingMuezzinId = extras.previewingMuezzinId,
        libraryState = extras.library,
        isUnifiedSearchVisible = extras.unifiedSearchVisible,
        storageCategories = extras.storageCategories,
        memorizationRange = extras.memorizationRange,
        inAppFloatingDhikr = extras.inAppFloatingDhikr,
        updateCheckState = extras.updateCheckState,
        activeRecitedVerseKey = activeRecitedVerseKey,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = SakinaUiState(),
    )

  init {
    viewModelScope.launch {
      prefsRepo.stateFlow
        .map { it.dataSaverEnabled }
        .distinctUntilChanged()
        .collect { enabled -> SakinaNetworkCache.isDataSaverEnabled = enabled }
    }
    viewModelScope.launch { quranRepo.preloadBundledQuran() }
    refreshRadioAndReciters(forceRefresh = false)
    refreshInstalledApps()
    syncAlarmAndWidget()
    selectHadithBook(HadithBookId.NAWAWI, recordHistory = false)
    refreshStorageInspection()
    autoDetectLocationIfPermitted()
    observeAudioPlaybackCompletion()
    startInAppFloatingDhikrTicker()
  }

  private fun observeAudioPlaybackCompletion() {
    viewModelScope.launch {
      audioController.state
        .map { it.playbackCompletedCount }
        .distinctUntilChanged()
        .drop(1)
        .collect { count ->
          if (count <= 0) return@collect
          if (memorizationRangeFlow.value.isActive) {
            advanceMemorizationRangePlayback()
            return@collect
          }
          val finishedSurah = activePlayingSurahNumberFlow.value ?: return@collect
          val audio = audioController.state.value
          val persisted = prefsRepo.stateFlow.first()
          if (
            finishedSurah in 1..113 &&
              persisted.autoAdvanceSurahEnabled &&
              !audio.isLiveStream &&
              !audio.repeatOne
          ) {
            val nextSurah = finishedSurah + 1
            playSurahUsingSelectedReciter(nextSurah)
            if (surahReaderFlow.value.surahNumber == finishedSurah) {
              openSurah(nextSurah)
            }
          }
        }
    }
  }

  private fun startInAppFloatingDhikrTicker() {
    viewModelScope.launch {
      while (true) {
        val initial = prefsRepo.stateFlow.first()
        val intervalMins = initial.floatingDhikrIntervalMinutes.coerceIn(15, 240)
        delay(intervalMins * 60_000L)
        val latest = prefsRepo.stateFlow.first()
        if (latest.floatingDhikrEnabled) {
          val (entry, nextIdx) =
            FloatingDhikrCatalog.pickAtIndex(
              latest.floatingDhikrMode,
              latest.floatingDhikrNextIndex,
            )
          prefsRepo.setFloatingDhikrNextIndex(nextIdx)
          inAppFloatingDhikrFlow.value = entry
          if (latest.dhikrSoundEnabled) {
            SakinaSpeechPlayer.speakDhikrHuman(appContext, entry.id, entry.text)
          }
        }
      }
    }
  }

  fun autoDetectLocationIfPermitted() {
    val hasFine =
      androidx.core.content.ContextCompat.checkSelfPermission(
        appContext,
        android.Manifest.permission.ACCESS_FINE_LOCATION,
      ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    val hasCoarse =
      androidx.core.content.ContextCompat.checkSelfPermission(
        appContext,
        android.Manifest.permission.ACCESS_COARSE_LOCATION,
      ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) return

    viewModelScope.launch {
      val coords = com.example.hardware.fetchLastKnownCoordinates(appContext) ?: return@launch
      prefsRepo.setGpsLocation(coords.latitude, coords.longitude, coords.label)
      syncAlarmAndWidget()
    }
  }

  fun refreshAlarmsAndWidgets() {
    syncAlarmAndWidget()
  }

  private fun syncAlarmAndWidget() {
    viewModelScope.launch {
      val s = prefsRepo.stateFlow.first()
      PrayerAlarmScheduler.scheduleNextPrayer(
        context = appContext,
        city = s.selectedCity,
        method = s.calculationMethod,
        enabled = s.adhanAlertsEnabled,
        disabledPrayerAlerts = s.disabledPrayerAlerts,
        offsetsMinutes = s.prayerOffsetsMinutes,
        prePrayerReminderEnabled = s.prePrayerReminderEnabled,
        smartAzkarRemindersEnabled = s.smartAzkarRemindersEnabled,
        seasonalRemindersEnabled = s.seasonalRemindersEnabled,
        iqamahAlertEnabled = s.iqamahAlertEnabled,
        iqamahDelayMinutes = s.iqamahDelayMinutes,
      )
      FloatingDhikrScheduler.scheduleNext(
        context = appContext,
        enabled = s.floatingDhikrEnabled,
        intervalMinutes = s.floatingDhikrIntervalMinutes,
      )
      SakinaPrayerWidgetProvider.requestUpdateAll(appContext)
      SakinaAllPrayersWidgetProvider.requestUpdateAll(appContext)
      SakinaQuickTasbihWidgetProvider.requestUpdateAll(appContext)
      com.example.widget.SakinaDailyCardWidgetProvider.requestUpdateAll(appContext)
    }
  }

  fun selectTab(tab: SakinaTab) {
    activeTabFlow.value = tab
    if (tab == SakinaTab.PRAYERS) {
      prayersSubTabFlow.value = PrayersSubTab.TODAY
    }
    if (tab == SakinaTab.KHUSHU) {
      khushuSubTabFlow.value = KhushuSubTab.HUB
    }
    if (tab != SakinaTab.AZKAR) {
      activeCategoryFlow.value = null
    }
    if (tab != SakinaTab.QURAN) {
      surahReaderFlow.value = SurahReaderState()
      activeTafsirFlow.value = null
    }
    if (tab == SakinaTab.LIBRARY) {
      val lib = libraryStateFlow.value
      if (lib.hadithBookData == null && !lib.isLoadingHadith) {
        selectHadithBook(lib.selectedHadithBook, recordHistory = false)
      }
    }
  }

  fun selectPrayersSubTab(sub: PrayersSubTab) {
    prayersSubTabFlow.value = sub
  }

  fun selectAzkarSubTab(sub: AzkarSubTab) {
    azkarSubTabFlow.value = sub
    if (sub != AzkarSubTab.AZKAR) {
      activeCategoryFlow.value = null
    }
  }

  fun selectKhushuSubTab(sub: KhushuSubTab) {
    khushuSubTabFlow.value = sub
    if (sub == KhushuSubTab.OFFLINE) {
      refreshStorageInspection()
    }
  }

  fun selectLibrarySubTab(sub: LibrarySubTab) {
    libraryStateFlow.value = libraryStateFlow.value.copy(subTab = sub)
    when (sub) {
      LibrarySubTab.HADITH -> {
        if (libraryStateFlow.value.hadithBookData == null && !libraryStateFlow.value.isLoadingHadith) {
          selectHadithBook(libraryStateFlow.value.selectedHadithBook, recordHistory = false)
        }
      }
      LibrarySubTab.FATWA_FIQH -> {
        if (libraryStateFlow.value.mediaEntries.isEmpty() && !libraryStateFlow.value.isLoadingMedia) {
          selectMediaFilter(libraryStateFlow.value.selectedMediaFilter)
        }
      }
      LibrarySubTab.NEWS -> {
        if (libraryStateFlow.value.newsItems.isEmpty() && !libraryStateFlow.value.isLoadingNews) {
          loadNewsFeed(libraryStateFlow.value.newsFilter)
        }
      }
      else -> Unit
    }
  }

  fun openRadioDirectly() {
    activeTabFlow.value = SakinaTab.LIBRARY
    selectLibrarySubTab(LibrarySubTab.RADIO_RECITERS)
  }

  fun openDreamsDirectly() {
    activeTabFlow.value = SakinaTab.LIBRARY
    selectLibrarySubTab(LibrarySubTab.DREAMS)
  }

  fun openTasbihDirectly() {
    activeTabFlow.value = SakinaTab.AZKAR
    azkarSubTabFlow.value = AzkarSubTab.TASBIH
  }

  fun openNamesAndRuqyahDirectly() {
    activeTabFlow.value = SakinaTab.AZKAR
    azkarSubTabFlow.value = AzkarSubTab.NAMES_RUQYAH
  }

  fun openQiblaDirectly() {
    activeTabFlow.value = SakinaTab.KHUSHU
    khushuSubTabFlow.value = KhushuSubTab.QIBLA_SETTINGS
  }

  fun openSettingsDirectly() {
    activeTabFlow.value = SakinaTab.KHUSHU
    khushuSubTabFlow.value = KhushuSubTab.SETTINGS
  }

  fun openFocusLockDirectly() {
    activeTabFlow.value = SakinaTab.KHUSHU
    khushuSubTabFlow.value = KhushuSubTab.FOCUS_LOCK
  }

  fun openProgressDirectly() {
    activeTabFlow.value = SakinaTab.KHUSHU
    khushuSubTabFlow.value = KhushuSubTab.PROGRESS
  }

  fun openQuietWorshipDirectly() {
    activeTabFlow.value = SakinaTab.KHUSHU
    khushuSubTabFlow.value = KhushuSubTab.QUIET_WORSHIP
  }

  fun openRecentContent(item: RecentContentItem) {
    when (item.type) {
      RecentContentType.QURAN_SURAH -> {
        val surahNum = item.routeKey.toIntOrNull()?.coerceIn(1, 114) ?: 1
        openSurah(surahNum)
      }
      RecentContentType.MUSHAF_PAGE -> {
        val pageNum = item.routeKey.toIntOrNull()?.coerceIn(1, 604) ?: 1
        openMushafPage(pageNum)
      }
      RecentContentType.HADITH_BOOK -> {
        val book = HadithBookId.entries.firstOrNull { it.id == item.routeKey } ?: HadithBookId.NAWAWI
        activeTabFlow.value = SakinaTab.LIBRARY
        selectLibrarySubTab(LibrarySubTab.HADITH)
        selectHadithBook(book)
      }
      RecentContentType.LIBRARY_ARTICLE -> {
        activeTabFlow.value = SakinaTab.LIBRARY
        selectLibrarySubTab(LibrarySubTab.FATWA_FIQH)
      }
      RecentContentType.RADIO_STREAM -> {
        openRadioDirectly()
      }
      RecentContentType.AZKAR_CATEGORY -> {
        openAzkarCategory(item.routeKey.ifBlank { "morning" })
      }
    }
  }

  fun openOfflineDirectly() {
    activeTabFlow.value = SakinaTab.KHUSHU
    khushuSubTabFlow.value = KhushuSubTab.OFFLINE
    refreshStorageInspection()
  }

  fun openWorshipCalendarDirectly() {
    activeTabFlow.value = SakinaTab.PRAYERS
    prayersSubTabFlow.value = PrayersSubTab.WORSHIP_CALENDAR
  }

  fun openAzkarCategory(categoryId: String) {
    activeTabFlow.value = SakinaTab.AZKAR
    azkarSubTabFlow.value = AzkarSubTab.AZKAR
    activeCategoryFlow.value = categoryId
    val category = AzkarRepository.categories.firstOrNull { it.id == categoryId }
    if (category != null) {
      viewModelScope.launch {
        prefsRepo.recordRecentContent(
          RecentContentItem(
            id = "azkar_${category.id}",
            type = RecentContentType.AZKAR_CATEGORY,
            title = category.title,
            subtitle = category.subtitle,
            routeKey = category.id,
          )
        )
      }
    }
  }

  fun closeAzkarCategory() {
    activeCategoryFlow.value = null
  }

  fun updateSearchQuery(query: String) {
    searchQueryFlow.value = query
  }

  fun updateSurahSearchQuery(query: String) {
    surahSearchQueryFlow.value = query
    viewModelScope.launch {
      if (query.trim().length >= 2) {
        quranAyahHitsFlow.value = quranRepo.searchQuran(query, limit = 40)
      } else {
        quranAyahHitsFlow.value = emptyList()
      }
    }
  }

  fun updateRadioSearchQuery(query: String) {
    radioSearchQueryFlow.value = query
  }

  // Islamic Library Actions
  fun selectHadithBook(book: HadithBookId, recordHistory: Boolean = true) {
    libraryStateFlow.value =
      libraryStateFlow.value.copy(
        selectedHadithBook = book,
        isLoadingHadith = true,
        hadithError = null,
        selectedHadithSection = null,
      )
    if (recordHistory) {
      viewModelScope.launch {
        prefsRepo.recordRecentContent(
          RecentContentItem(
            id = "hadith_${book.id}",
            type = RecentContentType.HADITH_BOOK,
            title = book.arabicTitle,
            subtitle = "الحديث الشريف",
            routeKey = book.id,
          )
        )
      }
    }
    viewModelScope.launch {
      val res = libraryRepo.loadHadithBook(book)
      res.fold(
        onSuccess = { data ->
          libraryStateFlow.value =
            libraryStateFlow.value.copy(
              hadithBookData = data,
              isLoadingHadith = false,
              hadithError = null,
            )
        },
        onFailure = {
          libraryStateFlow.value =
            libraryStateFlow.value.copy(
              hadithBookData = null,
              isLoadingHadith = false,
              hadithError = "تعذر تحميل ${book.arabicTitle}، تحقق من الاتصال بالإنترنت",
            )
        },
      )
    }
  }

  fun updateHadithQuery(query: String) {
    libraryStateFlow.value = libraryStateFlow.value.copy(hadithQuery = query)
  }

  fun selectHadithSection(sectionNumber: String?) {
    libraryStateFlow.value = libraryStateFlow.value.copy(selectedHadithSection = sectionNumber)
  }

  fun selectMediaFilter(filter: LibraryMediaFilter) {
    libraryStateFlow.value =
      libraryStateFlow.value.copy(
        selectedMediaFilter = filter,
        mediaPage = 1,
        mediaEntries = emptyList(),
        isLoadingMedia = true,
        mediaError = null,
      )
    viewModelScope.launch {
      val res = libraryRepo.loadLibraryEntries(filter, page = 1)
      res.fold(
        onSuccess = { entries ->
          libraryStateFlow.value =
            libraryStateFlow.value.copy(
              mediaEntries = entries,
              isLoadingMedia = false,
              mediaError = null,
            )
        },
        onFailure = {
          libraryStateFlow.value =
            libraryStateFlow.value.copy(
              isLoadingMedia = false,
              mediaError = "تعذر الاتصال بالمكتبة الإسلامية، تحقق من الإنترنت وأعد المحاولة",
            )
        },
      )
    }
  }

  fun loadMoreMediaEntries() {
    val current = libraryStateFlow.value
    if (current.isLoadingMedia) return
    val nextPage = current.mediaPage + 1
    libraryStateFlow.value = current.copy(isLoadingMedia = true)
    viewModelScope.launch {
      val res = libraryRepo.loadLibraryEntries(current.selectedMediaFilter, page = nextPage)
      res.fold(
        onSuccess = { more ->
          val merged = (libraryStateFlow.value.mediaEntries + more).distinctBy { it.id }
          libraryStateFlow.value =
            libraryStateFlow.value.copy(
              mediaEntries = merged,
              mediaPage = nextPage,
              isLoadingMedia = false,
            )
        },
        onFailure = {
          libraryStateFlow.value = libraryStateFlow.value.copy(isLoadingMedia = false)
        },
      )
    }
  }

  fun openMediaDetail(entry: IslamicContentEntry) {
    libraryStateFlow.value =
      libraryStateFlow.value.copy(activeMediaDetail = entry, isLoadingMediaDetail = true)
    viewModelScope.launch {
      prefsRepo.recordRecentContent(
        RecentContentItem(
          id = "lib_${entry.id}",
          type = RecentContentType.LIBRARY_ARTICLE,
          title = entry.title,
          subtitle = "المكتبة الإسلامية",
          routeKey = entry.id.toString(),
        )
      )
      val res = libraryRepo.loadEntryDetails(entry.id)
      libraryStateFlow.value =
        libraryStateFlow.value.copy(
          activeMediaDetail = res.getOrDefault(entry),
          isLoadingMediaDetail = false,
        )
    }
  }

  fun closeMediaDetail() {
    libraryStateFlow.value = libraryStateFlow.value.copy(activeMediaDetail = null)
  }

  fun loadNewsFeed(filter: String, forceRefresh: Boolean = false) {
    libraryStateFlow.value =
      libraryStateFlow.value.copy(
        newsFilter = filter,
        isLoadingNews = true,
        newsError = null,
      )
    viewModelScope.launch {
      val res = libraryRepo.loadLiveReligiousNews(filter, forceRefresh = forceRefresh)
      res.fold(
        onSuccess = { items ->
          libraryStateFlow.value =
            libraryStateFlow.value.copy(
              newsItems = items,
              isLoadingNews = false,
              newsError = if (items.isEmpty()) "لا توجد أخبار متاحة حالياً" else null,
            )
        },
        onFailure = {
          libraryStateFlow.value =
            libraryStateFlow.value.copy(
              isLoadingNews = false,
              newsError = "تعذر تحديث الأخبار المباشرة، تحقق من الاتصال بالإنترنت",
            )
        },
      )
    }
  }

  fun selectHadithTopic(topicId: String) {
    libraryStateFlow.value = libraryStateFlow.value.copy(selectedHadithTopicId = topicId)
  }

  fun openSurah(surahNumber: Int, riwayah: QuranRiwayah = uiState.value.persisted.selectedRiwayah) {
    activeTabFlow.value = SakinaTab.QURAN
    activeTafsirFlow.value = null
    surahReaderFlow.value =
      SurahReaderState(surahNumber = surahNumber, isPageViewActive = false, isLoading = true)
    viewModelScope.launch {
      prefsRepo.setLastReadSurah(surahNumber)
      val result = quranRepo.loadSurah(surahNumber, riwayah)
      val firstPage = quranRepo.getPageForVerse(surahNumber, 1)
      val surahMeta = SurahCatalog.find(surahNumber)
      prefsRepo.setLastReadPageNumber(firstPage)
      prefsRepo.markQuranPageRead(firstPage)
      prefsRepo.addReadingMinutes(1)
      prefsRepo.recordRecentContent(
        RecentContentItem(
          id = "surah_$surahNumber",
          type = RecentContentType.QURAN_SURAH,
          title = "سورة ${surahMeta.arabicName}",
          subtitle = "${surahMeta.ayahCount} آية • صفحة $firstPage",
          routeKey = surahNumber.toString(),
        )
      )
      surahReaderFlow.value =
        result.fold(
          onSuccess = { verses ->
            SurahReaderState(
              surahNumber = surahNumber,
              pageNumber = firstPage,
              isPageViewActive = false,
              isLoading = false,
              verses = verses,
            )
          },
          onFailure = {
            SurahReaderState(
              surahNumber = surahNumber,
              pageNumber = firstPage,
              isPageViewActive = false,
              isLoading = false,
              errorMessage = "تعذر تحميل هذه الرواية، يمكنك القراءة برواية حفص بدون إنترنت",
            )
          },
        )
    }
  }

  fun openMushafPage(pageNumber: Int, highlightVerseKey: String? = null) {
    val targetPage = pageNumber.coerceIn(1, 604)
    activeTabFlow.value = SakinaTab.QURAN
    activeTafsirFlow.value = null
    surahReaderFlow.value =
      SurahReaderState(
        pageNumber = targetPage,
        isPageViewActive = true,
        isLoading = true,
        highlightedVerseKey = highlightVerseKey,
      )
    viewModelScope.launch {
      prefsRepo.setLastReadPageNumber(targetPage)
      prefsRepo.markQuranPageRead(targetPage)
      val verses = quranRepo.loadPageVerses(targetPage)
      val firstSurah = verses.firstOrNull()?.chapter ?: 1
      val firstSurahMeta = SurahCatalog.find(firstSurah)
      prefsRepo.setLastReadSurah(firstSurah)
      prefsRepo.addReadingMinutes(1)
      prefsRepo.recordRecentContent(
        RecentContentItem(
          id = "page_$targetPage",
          type = RecentContentType.MUSHAF_PAGE,
          title = "سورة ${firstSurahMeta.arabicName} • ص $targetPage",
          subtitle = "المصحف الشريف",
          routeKey = targetPage.toString(),
        )
      )
      surahReaderFlow.value =
        SurahReaderState(
          surahNumber = firstSurah,
          pageNumber = targetPage,
          isPageViewActive = true,
          isLoading = false,
          verses = verses,
          highlightedVerseKey = highlightVerseKey,
        )
    }
  }

  fun openMushafAyah(surahNumber: Int, verseNumber: Int) {
    val page = quranRepo.getPageForVerse(surahNumber, verseNumber)
    openMushafPage(pageNumber = page, highlightVerseKey = "$surahNumber:$verseNumber")
  }

  suspend fun getMushafPageVerses(page: Int): List<QuranVerse> = quranRepo.loadPageVerses(page)

  suspend fun getSurahVersesForReader(surahNumber: Int): List<QuranVerse> =
    quranRepo.loadSurah(surahNumber, uiState.value.persisted.selectedRiwayah).getOrDefault(emptyList())

  fun syncSwipedMushafPage(pageNumber: Int) {
    val targetPage = pageNumber.coerceIn(1, 604)
    if (surahReaderFlow.value.pageNumber == targetPage && surahReaderFlow.value.isPageViewActive) return
    val entry = QuranMushafIndex.getPageEntry(targetPage)
    viewModelScope.launch {
      val verses = quranRepo.loadPageVerses(targetPage)
      val firstSurah = verses.firstOrNull()?.chapter ?: entry.surah
      prefsRepo.setLastReadPageNumber(targetPage)
      prefsRepo.markQuranPageRead(targetPage)
      prefsRepo.setLastReadSurah(firstSurah)
      surahReaderFlow.value =
        surahReaderFlow.value.copy(
          surahNumber = firstSurah,
          pageNumber = targetPage,
          isPageViewActive = true,
          isLoading = false,
          verses = verses,
          errorMessage = null,
          highlightedVerseKey = null,
        )
    }
  }

  fun closeSurah() {
    activeTafsirFlow.value = null
    surahReaderFlow.value = SurahReaderState()
  }

  fun openVerseTafsir(verse: QuranVerse) {
    val persisted = uiState.value.persisted
    val source = TafsirSource.fromId(persisted.selectedTafsirId)
    val transOption = QuranTranslationOption.fromId(persisted.selectedTranslationId)
    val page = quranRepo.getPageForVerse(verse.chapter, verse.verse)
    val juz = quranRepo.getJuzForVerse(verse.chapter, verse.verse)
    activeTafsirFlow.value =
      ActiveTafsirState(
        verse = verse,
        tafsirText = "",
        selectedTafsirSource = source,
        isLoadingTafsir = true,
        selectedTranslation = transOption,
        isLoadingTranslation = true,
        pageNumber = page,
        juzNumber = juz,
      )
    viewModelScope.launch {
      val res = quranRepo.getTafsirComparison(verse.chapter, verse.verse, source)
      val cur = activeTafsirFlow.value
      if (cur != null && cur.verse == verse) {
        activeTafsirFlow.value =
          cur.copy(
            tafsirText = res.text,
            isOfflineOrCache = res.isOfflineOrCached,
            isLoadingTafsir = false,
          )
      }
    }
    viewModelScope.launch {
      val tr = quranRepo.getAyahTranslation(verse.chapter, verse.verse, transOption)
      val cur = activeTafsirFlow.value
      if (cur != null && cur.verse == verse) {
        activeTafsirFlow.value = cur.copy(translationText = tr.text, isLoadingTranslation = false)
      }
    }
  }

  fun switchTafsirSource(source: TafsirSource) {
    val cur = activeTafsirFlow.value ?: return
    viewModelScope.launch { prefsRepo.setSelectedTafsirId(source.id) }
    activeTafsirFlow.value = cur.copy(selectedTafsirSource = source, isLoadingTafsir = true)
    viewModelScope.launch {
      val res = quranRepo.getTafsirComparison(cur.verse.chapter, cur.verse.verse, source)
      val latest = activeTafsirFlow.value
      if (latest != null && latest.verse == cur.verse && latest.selectedTafsirSource == source) {
        activeTafsirFlow.value =
          latest.copy(
            tafsirText = res.text,
            isOfflineOrCache = res.isOfflineOrCached,
            isLoadingTafsir = false,
          )
      }
    }
  }

  fun switchTranslationOption(option: QuranTranslationOption) {
    val cur = activeTafsirFlow.value ?: return
    viewModelScope.launch { prefsRepo.setSelectedTranslationId(option.id) }
    activeTafsirFlow.value = cur.copy(selectedTranslation = option, isLoadingTranslation = true)
    viewModelScope.launch {
      val tr = quranRepo.getAyahTranslation(cur.verse.chapter, cur.verse.verse, option)
      val latest = activeTafsirFlow.value
      if (latest != null && latest.verse == cur.verse && latest.selectedTranslation == option) {
        activeTafsirFlow.value = latest.copy(translationText = tr.text, isLoadingTranslation = false)
      }
    }
  }

  fun closeVerseTafsir() {
    activeTafsirFlow.value = null
  }

  fun saveAyahNote(surahNumber: Int, verseNumber: Int, note: String) {
    viewModelScope.launch { prefsRepo.setAyahNote(surahNumber, verseNumber, note) }
  }

  fun selectAyahReciter(editionId: String) {
    viewModelScope.launch { prefsRepo.setSelectedAyahReciterId(editionId) }
  }

  fun playSingleAyah(surahNumber: Int, verseNumber: Int, repeatLoop: Boolean) {
    timingFetchJob?.cancel()
    activePlayingSurahNumberFlow.value = null
    activeSurahTimingsFlow.value = null
    memorizationRangeFlow.value = MemorizationRangeState()
    val editionId = uiState.value.persisted.selectedAyahReciterId
    val url = quranRepo.singleAyahAudioUrl(editionId, surahNumber, verseNumber)
    val surahName = SurahCatalog.find(surahNumber).arabicName
    val reciterName =
      com.example.model.AyahAudioReciter.list.firstOrNull { it.editionId == editionId }?.arabicName
        ?: "مشاري العفاسي"
    audioController.playStream(
      url = url,
      title = "سورة $surahName • آية $verseNumber",
      subtitle = reciterName,
      isLiveStream = false,
    )
    if (repeatLoop != audioController.state.value.repeatOne) {
      audioController.toggleRepeat()
    }
  }

  fun startMemorizationRange(
    surahNumber: Int,
    fromVerse: Int,
    toVerse: Int,
    repeatPerVerse: Int,
  ) {
    val maxAyah = SurahCatalog.find(surahNumber).ayahCount.coerceAtLeast(1)
    val safeFrom = fromVerse.coerceIn(1, maxAyah)
    val safeTo = toVerse.coerceIn(safeFrom, maxAyah)
    val safeRepeat = repeatPerVerse.coerceIn(1, 10)
    memorizationRangeFlow.value =
      MemorizationRangeState(
        isActive = true,
        surahNumber = surahNumber,
        fromVerse = safeFrom,
        toVerse = safeTo,
        currentVerse = safeFrom,
        repeatPerVerse = safeRepeat,
        currentRepeatIndex = 1,
      )
    playMemorizationVerse(surahNumber, safeFrom, 1, safeRepeat)
  }

  fun stopMemorizationRange() {
    memorizationRangeFlow.value = MemorizationRangeState()
    audioController.stop()
  }

  private fun advanceMemorizationRangePlayback() {
    val cur = memorizationRangeFlow.value
    if (!cur.isActive) return
    val nextState =
      if (cur.currentRepeatIndex < cur.repeatPerVerse) {
        cur.copy(currentRepeatIndex = cur.currentRepeatIndex + 1)
      } else if (cur.currentVerse < cur.toVerse) {
        cur.copy(currentVerse = cur.currentVerse + 1, currentRepeatIndex = 1)
      } else {
        cur.copy(currentVerse = cur.fromVerse, currentRepeatIndex = 1)
      }
    memorizationRangeFlow.value = nextState
    playMemorizationVerse(
      nextState.surahNumber,
      nextState.currentVerse,
      nextState.currentRepeatIndex,
      nextState.repeatPerVerse,
    )
  }

  private fun playMemorizationVerse(
    surahNumber: Int,
    verseNumber: Int,
    repeatIndex: Int,
    repeatTotal: Int,
  ) {
    timingFetchJob?.cancel()
    activePlayingSurahNumberFlow.value = null
    activeSurahTimingsFlow.value = null
    val editionId = uiState.value.persisted.selectedAyahReciterId
    val url = quranRepo.singleAyahAudioUrl(editionId, surahNumber, verseNumber)
    val surahName = SurahCatalog.find(surahNumber).arabicName
    if (audioController.state.value.repeatOne) {
      audioController.toggleRepeat()
    }
    audioController.playStream(
      url = url,
      title = "تلقين $surahName • آية $verseNumber ($repeatIndex/$repeatTotal)",
      subtitle = "مقطع الحفظ المكرر",
      isLiveStream = false,
    )
  }

  fun toggleAyahBookmark(surahNumber: Int, verseNumber: Int) {
    viewModelScope.launch { prefsRepo.toggleAyahBookmark(surahNumber, verseNumber) }
  }

  fun setMushafPageMode(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setMushafPageMode(enabled) }
  }

  fun setMushafPaperTheme(themeId: String) {
    viewModelScope.launch { prefsRepo.setMushafPaperTheme(themeId) }
  }

  fun setTajweedColorsEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setTajweedColorsEnabled(enabled) }
  }

  fun selectRiwayah(riwayah: QuranRiwayah) {
    viewModelScope.launch { prefsRepo.setSelectedRiwayah(riwayah) }
    val currentSurah = surahReaderFlow.value.surahNumber
    if (currentSurah != null) {
      openSurah(currentSurah, riwayah)
    }
  }

  fun toggleSurahCompleted(surahNumber: Int) {
    viewModelScope.launch { prefsRepo.toggleSurahCompleted(surahNumber) }
  }

  fun setKhatmaTargetDays(days: Int) {
    viewModelScope.launch { prefsRepo.setKhatmaTargetDays(days) }
  }

  fun refreshRadioAndReciters(forceRefresh: Boolean = false) {
    viewModelScope.launch {
      radioDirectoryFlow.value = radioDirectoryFlow.value.copy(isLoading = true)
      val radios = quranRepo.loadLiveRadios(forceRefresh = forceRefresh)
      val reciters = quranRepo.loadReciters(forceRefresh = forceRefresh)
      radioDirectoryFlow.value =
        RadioDirectoryState(isLoading = false, radios = radios, reciters = reciters)
    }
  }

  fun playRadio(station: QuranRadioStation) {
    timingFetchJob?.cancel()
    activePlayingSurahNumberFlow.value = null
    activeSurahTimingsFlow.value = null
    audioController.playStream(
      url = station.url,
      title = station.name,
      subtitle = "بث إذاعي مباشر",
      isLiveStream = true,
    )
    viewModelScope.launch {
      prefsRepo.recordRecentContent(
        RecentContentItem(
          id = "radio_${station.id}",
          type = RecentContentType.RADIO_STREAM,
          title = station.name,
          subtitle = "إذاعة مباشرة",
          routeKey = station.id.toString(),
        )
      )
    }
  }

  private fun resolveActiveReciterAndMoshaf(): Pair<ReciterInfo, MoshafInfo>? {
    val reciters = uiState.value.radioDirectory.reciters
    val reciter =
      reciters.firstOrNull { it.id == uiState.value.persisted.selectedReciterId }
        ?: reciters.firstOrNull()
        ?: return null
    val moshaf =
      reciter.moshafs.firstOrNull { it.id == uiState.value.persisted.selectedMoshafId }
        ?: reciter.moshafs.firstOrNull()
        ?: return null
    return reciter to moshaf
  }

  fun playSurahWithReciter(
    surahNumber: Int,
    reciter: ReciterInfo,
    moshaf: MoshafInfo,
  ) {
    activePlayingSurahNumberFlow.value = surahNumber
    timingFetchJob?.cancel()
    activeSurahTimingsFlow.value = null
    timingFetchJob =
      viewModelScope.launch {
        val timings = quranRepo.loadSurahAyahTimings(surahNumber, moshaf.id, reciter.name)
        if (activePlayingSurahNumberFlow.value == surahNumber && timings.isNotEmpty()) {
          activeSurahTimingsFlow.value = surahNumber to timings
        }
      }
    val surahName = SurahCatalog.find(surahNumber).arabicName
    viewModelScope.launch {
      prefsRepo.setSelectedReciterAndMoshaf(reciter.id, moshaf.id)
      prefsRepo.recordRecentContent(
        RecentContentItem(
          id = "surah_$surahNumber",
          type = RecentContentType.QURAN_SURAH,
          title = "سورة $surahName",
          subtitle = "تلاوة ${reciter.name}",
          routeKey = surahNumber.toString(),
        )
      )
    }
    val (sourceUri, isOffline) = surahDownloadManager.resolvePlaybackSource(surahNumber, moshaf)
    val offlinePrefix = if (isOffline) "بدون نت • " else ""
    audioController.playStream(
      url = sourceUri,
      title = "سورة $surahName",
      subtitle = "$offlinePrefix${reciter.name} • ${moshaf.name}",
      isLiveStream = false,
    )
  }

  fun playSurahUsingSelectedReciter(surahNumber: Int) {
    val (reciter, moshaf) = resolveActiveReciterAndMoshaf() ?: return
    playSurahWithReciter(surahNumber, reciter, moshaf)
  }

  fun downloadSurahUsingSelectedReciter(surahNumber: Int, onResult: (Boolean) -> Unit = {}) {
    val (_, moshaf) = resolveActiveReciterAndMoshaf() ?: return
    viewModelScope.launch {
      val result = surahDownloadManager.downloadSurah(surahNumber, moshaf)
      onResult(result.isSuccess)
    }
  }

  fun deleteDownloadedSurah(surahNumber: Int) {
    val (_, moshaf) = resolveActiveReciterAndMoshaf() ?: return
    surahDownloadManager.deleteDownloadedSurah(surahNumber, moshaf.id)
  }

  fun toggleAudioPlayPause() = audioController.togglePlayPause()

  fun seekAudio(positionMs: Long) = audioController.seekTo(positionMs)

  fun skipAudio(deltaMs: Long) = audioController.skipBy(deltaMs)

  fun setAudioSpeed(speed: Float) = audioController.setSpeed(speed)

  fun toggleAudioRepeat() = audioController.toggleRepeat()

  fun setAudioSleepTimer(minutes: Int) = audioController.setSleepTimer(minutes)

  fun stopAudio() {
    timingFetchJob?.cancel()
    activePlayingSurahNumberFlow.value = null
    activeSurahTimingsFlow.value = null
    audioController.stop()
  }

  fun toggleFavoriteRadio(radioId: Int) {
    viewModelScope.launch { prefsRepo.toggleFavoriteRadio(radioId) }
  }

  fun refreshInstalledApps() {
    viewModelScope.launch {
      isLoadingAppsFlow.value = true
      appsFlow.value = KhushuFocusManager.loadLaunchableApps(appContext)
      isLoadingAppsFlow.value = false
    }
  }

  fun toggleBlockedPackage(packageName: String) {
    viewModelScope.launch { prefsRepo.toggleBlockedPackage(packageName) }
  }

  fun setKhushuBlockAllMode(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setKhushuBlockAllMode(enabled) }
  }

  fun setKhushuDurationMinutes(minutes: Int) {
    viewModelScope.launch { prefsRepo.setKhushuDurationMinutes(minutes) }
  }

  fun startKhushuSession(minutes: Int = uiState.value.persisted.khushuDurationMinutes) {
    val endMillis = System.currentTimeMillis() + minutes * 60_000L
    viewModelScope.launch {
      prefsRepo.setKhushuSession(endMillis, minutes)
      prefsRepo.addKhushuMinutes(minutes)
      KhushuFocusManager.startFocusService(appContext)
    }
  }

  fun stopKhushuSession() {
    viewModelScope.launch {
      prefsRepo.setKhushuSession(0L, uiState.value.persisted.khushuDurationMinutes)
      KhushuFocusManager.stopFocusService(appContext)
    }
  }

  fun selectPresetCity(city: CityLocation) {
    viewModelScope.launch {
      prefsRepo.selectPresetCity(city.id)
      syncAlarmAndWidget()
    }
  }

  fun setGpsLocation(lat: Double, lng: Double, label: String) {
    viewModelScope.launch {
      prefsRepo.setGpsLocation(lat, lng, label)
      syncAlarmAndWidget()
    }
  }

  fun setCalculationMethod(method: CalculationMethod) {
    viewModelScope.launch {
      prefsRepo.setCalculationMethod(method)
      syncAlarmAndWidget()
    }
  }

  fun setAdhanAlertsEnabled(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepo.setAdhanAlertsEnabled(enabled)
      syncAlarmAndWidget()
    }
  }

  fun setAdhanFullSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAdhanFullSoundEnabled(enabled) }
  }

  fun setPrePrayerReminderEnabled(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepo.setPrePrayerReminderEnabled(enabled)
      syncAlarmAndWidget()
    }
  }

  fun recordQuizScore(score: Int) {
    viewModelScope.launch { prefsRepo.updateQuizBestScoreIfHigher(score) }
  }

  fun setFloatingDhikrEnabled(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepo.setFloatingDhikrEnabled(enabled)
      syncAlarmAndWidget()
    }
  }

  fun setFloatingDhikrIntervalMinutes(minutes: Int) {
    viewModelScope.launch {
      prefsRepo.setFloatingDhikrIntervalMinutes(minutes)
      syncAlarmAndWidget()
    }
  }

  fun setFloatingDhikrMode(mode: String) {
    viewModelScope.launch { prefsRepo.setFloatingDhikrMode(mode) }
  }

  fun setFloatingDhikrOverlayEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setFloatingDhikrOverlayEnabled(enabled) }
  }

  fun triggerManualFloatingDhikrTest() {
    FloatingDhikrScheduler.triggerNow(appContext)
    viewModelScope.launch {
      val s = prefsRepo.stateFlow.first()
      val (entry, nextIdx) =
        FloatingDhikrCatalog.pickAtIndex(s.floatingDhikrMode, s.floatingDhikrNextIndex)
      prefsRepo.setFloatingDhikrNextIndex(nextIdx)
      inAppFloatingDhikrFlow.value = entry
      if (s.dhikrSoundEnabled) {
        SakinaSpeechPlayer.speakDhikrHuman(appContext, entry.id, entry.text)
      }
    }
  }

  fun dismissInAppFloatingDhikr() {
    inAppFloatingDhikrFlow.value = null
  }

  fun completeInAppFloatingDhikr() {
    inAppFloatingDhikrFlow.value = null
    incrementTasbih()
  }

  fun nextInAppFloatingDhikr() {
    viewModelScope.launch {
      val s = prefsRepo.stateFlow.first()
      val (entry, nextIdx) =
        FloatingDhikrCatalog.pickAtIndex(s.floatingDhikrMode, s.floatingDhikrNextIndex)
      prefsRepo.setFloatingDhikrNextIndex(nextIdx)
      inAppFloatingDhikrFlow.value = entry
      if (s.dhikrSoundEnabled) {
        SakinaSpeechPlayer.speakDhikrHuman(appContext, entry.id, entry.text)
      }
    }
  }

  fun setSmartAzkarRemindersEnabled(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepo.setSmartAzkarRemindersEnabled(enabled)
      syncAlarmAndWidget()
    }
  }

  fun setSeasonalRemindersEnabled(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepo.setSeasonalRemindersEnabled(enabled)
      syncAlarmAndWidget()
    }
  }

  fun addPersonalDua(text: String) {
    viewModelScope.launch { prefsRepo.addPersonalDua(text) }
  }

  fun removePersonalDua(text: String) {
    viewModelScope.launch { prefsRepo.removePersonalDua(text) }
  }

  fun adjustQadaPrayer(prayerKey: String, delta: Int) {
    viewModelScope.launch { prefsRepo.adjustQadaPrayer(prayerKey, delta) }
  }

  fun adjustQadaFasting(delta: Int) {
    viewModelScope.launch { prefsRepo.adjustQadaFasting(delta) }
  }

  fun selectMuezzinVoice(muezzinId: String, onMessage: (String) -> Unit = {}) {
    val muezzin = AdhanMuezzinCatalog.findById(muezzinId)
    viewModelScope.launch {
      prefsRepo.setSelectedMuezzinId(muezzin.id)
      if (!AdhanMuezzinCatalog.isAvailableOffline(appContext, muezzin)) {
        cachingMuezzinIdFlow.value = muezzin.id
        val cached = AdhanMuezzinCatalog.ensureCached(appContext, muezzin)
        cachingMuezzinIdFlow.value = null
        if (cached.isSuccess) {
          onMessage("تم اختيار وحفظ صوت ${muezzin.arabicName} للعمل بدون نت")
        } else {
          onMessage("تم اختيار ${muezzin.arabicName} (سيُستخدم الأذان المدمج إذا انقطع الإنترنت)")
        }
      } else {
        onMessage("تم اختيار ${muezzin.arabicName}")
      }
    }
  }

  fun selectFajrMuezzinVoice(muezzinId: String, onMessage: (String) -> Unit = {}) {
    val muezzin = AdhanMuezzinCatalog.findById(muezzinId)
    viewModelScope.launch {
      prefsRepo.setFajrMuezzinId(muezzin.id)
      if (!AdhanMuezzinCatalog.isAvailableOffline(appContext, muezzin)) {
        cachingMuezzinIdFlow.value = muezzin.id
        val cached = AdhanMuezzinCatalog.ensureCached(appContext, muezzin)
        cachingMuezzinIdFlow.value = null
        if (cached.isSuccess) {
          onMessage("تم تخصيص ${muezzin.arabicName} لأذان الفجر وحفظه بدون نت")
        } else {
          onMessage("تم تخصيص ${muezzin.arabicName} لأذان الفجر")
        }
      } else {
        onMessage("تم تخصيص ${muezzin.arabicName} لأذان الفجر")
      }
    }
  }

  fun cacheAllMuezzinVoices(onResult: (String) -> Unit) {
    viewModelScope.launch {
      var readyCount = 0
      AdhanMuezzinCatalog.list.forEach { m ->
        cachingMuezzinIdFlow.value = m.id
        if (AdhanMuezzinCatalog.isAvailableOffline(appContext, m) ||
          AdhanMuezzinCatalog.ensureCached(appContext, m).isSuccess
        ) {
          readyCount++
        }
      }
      cachingMuezzinIdFlow.value = null
      onResult("تم تجهيز $readyCount من ${AdhanMuezzinCatalog.list.size} أصوات أذان للعمل بدون إنترنت")
    }
  }

  fun downloadSurahTafsirOffline(
    surahNumber: Int,
    source: TafsirSource,
    onResult: (String) -> Unit,
  ) {
    val meta = SurahCatalog.find(surahNumber)
    viewModelScope.launch {
      val cachedVerses = quranRepo.precacheSurahTafsir(surahNumber, meta.ayahCount, source)
      if (cachedVerses > 0) {
        onResult("تم حفظ ${source.arabicName} لسورة ${meta.arabicName} ($cachedVerses/${meta.ayahCount} آية) بدون نت")
      } else {
        onResult("تعذر تنزيل ${source.arabicName} حالياً — تحقق من الاتصال بالإنترنت")
      }
    }
  }

  fun toggleKidsLessonCompleted(lessonId: String) {
    viewModelScope.launch { prefsRepo.toggleKidsLessonCompleted(lessonId) }
  }

  fun togglePreviewMuezzin(muezzinId: String) {
    if (previewingMuezzinIdFlow.value == muezzinId) {
      previewingMuezzinIdFlow.value = null
      AdhanPlaybackService.stopAdhan(appContext)
    } else {
      previewingMuezzinIdFlow.value = muezzinId
      val s = uiState.value.persisted
      AdhanPlaybackService.startAdhan(
        context = appContext,
        prayerName = "تجربة",
        muezzinId = muezzinId,
        isPreview = true,
        bypassSilent = s.adhanBypassSilentEnabled,
        vibrate = s.adhanVibrateEnabled,
      )
    }
  }

  fun previewIqamahAnnouncement() {
    previewingMuezzinIdFlow.value = null
    val s = uiState.value.persisted
    val nextPrayerName = uiState.value.prayerSchedule.nextPrayer.type.arabicName
    AdhanPlaybackService.startIqamah(
      context = appContext,
      prayerName = nextPrayerName,
      bypassSilent = s.adhanBypassSilentEnabled,
      vibrate = s.adhanVibrateEnabled,
    )
  }

  fun setIqamahAlertEnabled(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepo.setIqamahAlertEnabled(enabled)
      syncAlarmAndWidget()
    }
  }

  fun setIqamahDelayMinutes(minutes: Int) {
    viewModelScope.launch {
      prefsRepo.setIqamahDelayMinutes(minutes)
      syncAlarmAndWidget()
    }
  }

  fun setAdhanBypassSilentEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAdhanBypassSilentEnabled(enabled) }
  }

  fun setAdhanVibrateEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAdhanVibrateEnabled(enabled) }
  }

  fun setAutoAdvanceSurahEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAutoAdvanceSurahEnabled(enabled) }
  }

  fun setStartupSalawatSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setStartupSalawatSoundEnabled(enabled) }
  }

  fun setDhikrSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setDhikrSoundEnabled(enabled) }
  }

  fun stopAdhanPlayback() {
    previewingMuezzinIdFlow.value = null
    AdhanPlaybackService.stopAdhan(appContext)
  }

  fun setAutoKhushuOnPrayer(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAutoKhushuOnPrayer(enabled) }
  }

  fun toggleDailyPrayerCompleted(type: PrayerType) {
    if (type == PrayerType.SUNRISE) return
    viewModelScope.launch { prefsRepo.toggleDailyPrayerCompleted(type.name) }
  }

  fun toggleDailySunnahCompleted(habitId: String) {
    viewModelScope.launch { prefsRepo.toggleDailySunnahCompleted(habitId) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepo.setThemeMode(mode) }
  }

  fun setHapticsEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
  }

  fun setAzkarFontSize(sizeSp: Int) {
    viewModelScope.launch { prefsRepo.setAzkarFontSize(sizeSp) }
  }

  fun incrementTasbih() {
    viewModelScope.launch {
      prefsRepo.incrementTasbih()
      SakinaQuickTasbihWidgetProvider.requestUpdateAll(appContext)
    }
  }

  fun decrementTasbih() {
    viewModelScope.launch {
      prefsRepo.decrementTasbih()
      SakinaQuickTasbihWidgetProvider.requestUpdateAll(appContext)
    }
  }

  fun resetTasbihCurrent() {
    viewModelScope.launch {
      prefsRepo.resetTasbihCurrent()
      SakinaQuickTasbihWidgetProvider.requestUpdateAll(appContext)
    }
  }

  fun setTasbihTarget(target: Int) {
    viewModelScope.launch {
      prefsRepo.setTasbihTarget(target)
      SakinaQuickTasbihWidgetProvider.requestUpdateAll(appContext)
    }
  }

  fun selectTasbihDhikr(dhikr: String) {
    viewModelScope.launch {
      prefsRepo.selectTasbihDhikr(dhikr)
      SakinaQuickTasbihWidgetProvider.requestUpdateAll(appContext)
    }
  }

  fun addCustomTasbihDhikr(dhikr: String) {
    viewModelScope.launch { prefsRepo.addCustomTasbihDhikr(dhikr) }
  }

  fun decrementDhikr(dhikrId: String, targetCount: Int) {
    val current = uiState.value.persisted.azkarRemainingCounts[dhikrId] ?: targetCount
    if (current > 0) {
      viewModelScope.launch { prefsRepo.updateDhikrRemaining(dhikrId, current - 1) }
    }
  }

  fun resetCategoryProgress(category: AzkarCategory) {
    viewModelScope.launch {
      prefsRepo.resetAzkarCategory(category.items.map { it.id })
    }
  }

  fun completeOnboarding(displayName: String) {
    viewModelScope.launch {
      if (displayName.isNotBlank()) prefsRepo.setUserDisplayName(displayName)
      prefsRepo.setOnboardingCompleted(true)
    }
  }

  fun markEntrySystemPromptsCompleted() {
    viewModelScope.launch {
      prefsRepo.setEntrySystemPromptsCompleted(true)
    }
  }

  fun setReduceMotion(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setReduceMotion(enabled) }
  }

  fun setTasbihSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setTasbihSoundEnabled(enabled) }
  }

  fun setTasbihAutoSequenceEnabled(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepo.setTasbihAutoSequenceEnabled(enabled)
      SakinaQuickTasbihWidgetProvider.requestUpdateAll(appContext)
    }
  }

  fun setDataSaverEnabled(enabled: Boolean) {
    SakinaNetworkCache.isDataSaverEnabled = enabled
    viewModelScope.launch { prefsRepo.setDataSaverEnabled(enabled) }
  }

  fun interpretDreamWithAi(dreamText: String) {
    val clean = dreamText.trim()
    if (clean.length < 6) {
      libraryStateFlow.value =
        libraryStateFlow.value.copy(
          dreamAiState = DreamAiUiState.Error("اكتب وصفاً أوضح للرؤيا (٦ أحرف على الأقل)")
        )
      return
    }
    val cached = DreamInterpretationRepository.readCachedAiResult(appContext, clean)
    if (cached != null) {
      libraryStateFlow.value =
        libraryStateFlow.value.copy(dreamAiState = DreamAiUiState.Success(cached))
      return
    }

    libraryStateFlow.value = libraryStateFlow.value.copy(dreamAiState = DreamAiUiState.Loading)
    viewModelScope.launch {
      try {
        val result = DreamAiInterpreter.interpretDream(clean)
        DreamInterpretationRepository.writeCachedAiResult(appContext, clean, result)
        libraryStateFlow.value =
          libraryStateFlow.value.copy(dreamAiState = DreamAiUiState.Success(result))
      } catch (e: CancellationException) {
        throw e
      } catch (e: TimeoutCancellationException) {
        Log.e("SakinaDreamAI", "AI dream interpretation timed out", e)
        libraryStateFlow.value =
          libraryStateFlow.value.copy(
            dreamAiState =
              DreamAiUiState.Error(
                "انتهت مهلة الاتصال بالمعبر الذكي، يمكنك الضغط على «استخلاص الرموز بدون نت» أدناه."
              )
          )
      } catch (e: Exception) {
        Log.e("SakinaDreamAI", "AI dream interpretation failed", e)
        libraryStateFlow.value =
          libraryStateFlow.value.copy(
            dreamAiState =
              DreamAiUiState.Error(
                "تعذر الاتصال بالمعبر الذكي حالياً (${e.localizedMessage ?: "تحقق من الإنترنت"}). يمكنك تجربة الاستخلاص المحلي للرموز."
              )
          )
      }
    }
  }

  fun analyzeDreamOffline(dreamText: String) {
    val clean = dreamText.trim()
    if (clean.isEmpty()) return
    val result = DreamInterpretationRepository.analyzeOffline(clean)
    libraryStateFlow.value =
      libraryStateFlow.value.copy(dreamAiState = DreamAiUiState.Success(result))
  }

  fun clearDreamAiResult() {
    libraryStateFlow.value = libraryStateFlow.value.copy(dreamAiState = DreamAiUiState.Idle)
  }

  fun saveDreamToJournal(
    title: String,
    dreamText: String,
    summary: String,
    classification: String,
    isAiAssisted: Boolean,
  ) {
    val cleanBody = dreamText.trim()
    if (cleanBody.isEmpty()) return
    val cleanTitle =
      title.trim().ifBlank { cleanBody.split(Regex("\\s+")).take(5).joinToString(" ") }
    val now = System.currentTimeMillis()
    val entry =
      com.example.model.DreamJournalEntry(
        id = "dream_$now",
        title = cleanTitle,
        dreamText = cleanBody,
        interpretationSummary = summary.trim(),
        classification = classification.trim().ifBlank { "رؤيا" },
        hijriDate = PrayerTimeCalculator.formatHijriDateArabic(now),
        createdAtMillis = now,
        isAiAssisted = isAiAssisted,
      )
    viewModelScope.launch { prefsRepo.addDreamJournalEntry(entry) }
  }

  fun deleteDreamFromJournal(entryId: String) {
    viewModelScope.launch { prefsRepo.removeDreamJournalEntry(entryId) }
  }

  fun moveDashboardCard(fromIndex: Int, toIndex: Int) {
    val list = uiState.value.persisted.dashboardCardOrder.toMutableList()
    if (fromIndex in list.indices && toIndex in list.indices) {
      val item = list.removeAt(fromIndex)
      list.add(toIndex, item)
      viewModelScope.launch { prefsRepo.setDashboardCardOrder(list) }
    }
  }

  fun toggleDashboardCardVisibility(cardId: String) {
    viewModelScope.launch { prefsRepo.toggleDashboardCardVisibility(cardId) }
  }

  fun resetDashboardLayout() {
    viewModelScope.launch { prefsRepo.resetDashboardLayout() }
  }

  fun openUnifiedSearch() {
    isUnifiedSearchVisibleFlow.value = true
  }

  fun closeUnifiedSearch() {
    isUnifiedSearchVisibleFlow.value = false
  }

  fun addRecentSearch(query: String) {
    viewModelScope.launch { prefsRepo.addRecentSearch(query) }
  }

  fun clearRecentSearches() {
    viewModelScope.launch { prefsRepo.clearRecentSearches() }
  }

  fun toggleFavoriteHadith(key: String) {
    viewModelScope.launch { prefsRepo.toggleFavoriteHadith(key) }
  }

  fun toggleFavoriteStory(id: String) {
    viewModelScope.launch { prefsRepo.toggleFavoriteStory(id) }
  }

  fun toggleFavoriteDua(id: String) {
    viewModelScope.launch { prefsRepo.toggleFavoriteDua(id) }
  }

  fun togglePrayerAlertEnabled(prayerName: String) {
    viewModelScope.launch {
      prefsRepo.togglePrayerAlertEnabled(prayerName)
      syncAlarmAndWidget()
    }
  }

  fun adjustPrayerOffset(prayerName: String, deltaMinutes: Int) {
    val current = uiState.value.persisted.prayerOffsetsMinutes[prayerName] ?: 0
    viewModelScope.launch {
      prefsRepo.setPrayerOffsetMinutes(prayerName, current + deltaMinutes)
      syncAlarmAndWidget()
    }
  }

  fun playAudioStream(url: String, title: String, subtitle: String, isLiveStream: Boolean = false) {
    timingFetchJob?.cancel()
    activePlayingSurahNumberFlow.value = null
    activeSurahTimingsFlow.value = null
    audioController.playStream(url, title, subtitle, isLiveStream)
    viewModelScope.launch { prefsRepo.addListeningMinutes(1) }
  }

  fun refreshStorageInspection() {
    OfflineStorageManager.cleanupOrphanedPartFiles(appContext)
    storageCategoriesFlow.value = OfflineStorageManager.inspectStorage(appContext)
  }

  fun autoCheckForUpdatesOnLaunch() {
    if (hasRunLaunchUpdateCheck) return
    hasRunLaunchUpdateCheck = true
    viewModelScope.launch {
      delay(1800L)
      updateManager.checkForUpdates(silent = true)
    }
  }

  fun checkForAppUpdates() {
    viewModelScope.launch { updateManager.checkForUpdates(silent = false) }
  }

  fun startRecommendedUpdate(manifest: UpdateManifest) {
    if (com.example.BuildConfig.ENABLE_SELF_APK_UPDATER) {
      downloadAndVerifyUpdate(manifest)
    } else {
      updateManager.openDirectUpdateDownload(manifest)
    }
  }

  fun downloadAndVerifyUpdate(manifest: UpdateManifest) {
    viewModelScope.launch { updateManager.downloadAndVerifyUpdate(manifest) }
  }

  fun openUpdateReleasePage(manifest: UpdateManifest? = null): Boolean =
    updateManager.openReleasePage(manifest)

  fun installVerifiedUpdate(apkFile: java.io.File): Boolean =
    updateManager.installVerifiedUpdate(apkFile)

  fun cancelUpdateDownload() = updateManager.cancelDownload()

  fun dismissUpdateNotice(versionCode: Int? = null) {
    updateManager.dismissNotice(versionCode)
  }

  fun clearStorageCategory(categoryId: String): Int {
    val count = OfflineStorageManager.clearCategory(appContext, categoryId)
    refreshStorageInspection()
    return count
  }

  fun exportBackupJson(): String = SakinaBackupManager.exportToJson(uiState.value.persisted)

  fun importBackupJson(rawJson: String, onResult: (Result<Unit>) -> Unit) {
    val parsed = SakinaBackupManager.parseBackupJson(rawJson)
    parsed.fold(
      onSuccess = { payload ->
        viewModelScope.launch {
          prefsRepo.importBackup(payload)
          syncAlarmAndWidget()
          onResult(Result.success(Unit))
        }
      },
      onFailure = { err -> onResult(Result.failure(err)) },
    )
  }

  fun getLoadedHadithsForSearch(): List<Pair<HadithBookId, com.example.data.HadithItem>> =
    libraryRepo.getAllLoadedHadiths()

  fun openHadithFromSearch(book: HadithBookId, query: String) {
    activeTabFlow.value = SakinaTab.LIBRARY
    selectLibrarySubTab(LibrarySubTab.HADITH)
    selectHadithBook(book)
    updateHadithQuery(query)
  }

  fun clearAllUserData(onDone: () -> Unit = {}) {
    viewModelScope.launch {
      prefsRepo.clearAllUserData()
      syncAlarmAndWidget()
      onDone()
    }
  }

  override fun onCleared() {
    audioController.release()
    super.onCleared()
  }

  private data class NavBundle(
    val tab: SakinaTab,
    val prayersSub: PrayersSubTab,
    val azkarSub: AzkarSubTab,
    val khushuSub: KhushuSubTab,
    val categoryId: String?,
    val query: String,
  )

  private data class QuranAudioBundle(
    val surahQuery: String,
    val ayahHits: List<QuranVerse>,
    val radioQuery: String,
    val reader: SurahReaderState,
    val radioDir: RadioDirectoryState,
    val audio: AudioPlaybackState,
    val downloads: SurahDownloadProgress,
    val playingSurahNumber: Int?,
    val surahTimings: Pair<Int, List<AyahTimingEntry>>?,
  )

  private data class ExtrasTail(
    val unifiedSearchVisible: Boolean,
    val storageCategories: List<StorageCategorySummary>,
    val memorizationRange: MemorizationRangeState,
    val inAppFloatingDhikr: FloatingDhikrEntry?,
    val updateCheckState: UpdateCheckState,
  )

  private data class ExtrasBundle(
    val apps: List<InstalledAppInfo>,
    val loadingApps: Boolean,
    val tafsir: ActiveTafsirState?,
    val cachingMuezzinId: String?,
    val previewingMuezzinId: String?,
    val library: LibraryUiState,
    val unifiedSearchVisible: Boolean,
    val storageCategories: List<StorageCategorySummary>,
    val memorizationRange: MemorizationRangeState,
    val inAppFloatingDhikr: FloatingDhikrEntry?,
    val updateCheckState: UpdateCheckState,
  )
}
