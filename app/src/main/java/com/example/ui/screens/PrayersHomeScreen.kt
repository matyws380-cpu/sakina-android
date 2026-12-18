package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.adhan.AdhanMuezzinCatalog
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.StaggeredEntrance
import com.example.domain.PrayerTimeCalculator
import com.example.hardware.fetchLastKnownCoordinates
import com.example.model.CityLocation
import com.example.model.DashboardCardId
import com.example.model.PrayerTimeEntry
import com.example.model.PrayerType
import com.example.model.PresetCities
import com.example.share.IslamicCardGenerator
import com.example.ui.PrayersSubTab
import com.example.ui.SakinaTab
import com.example.ui.SakinaUiState
import com.example.designsystem.SakinaQuietCard
import com.example.ui.components.DailyDhikrSummaryCard
import com.example.ui.components.DailyHadithCard
import com.example.ui.components.DailyStoryCard
import com.example.ui.components.DashboardCustomizerSheet
import com.example.ui.components.FavoritesOverviewSheet
import com.example.ui.components.HomeCuratedShortcutsSection
import com.example.ui.components.HomeFavoritesSummaryStrip
import com.example.ui.components.HomeGreetingHeaderBanner
import com.example.ui.components.HomeQiblaAndWirdBentoRow
import com.example.ui.components.HomeRecentHistoryRow
import com.example.ui.components.HomeWorshipProgressSection
import com.example.ui.components.KhatmaWorshipSummaryCard
import com.example.ui.components.PrayerAtmosphereWindow
import com.example.ui.components.QiblaMiniDashboardCard
import com.example.ui.components.StoryArtworkMapper
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericAsrBottom
import com.example.ui.theme.AtmosphericAsrTop
import com.example.ui.theme.AtmosphericDhuhrBottom
import com.example.ui.theme.AtmosphericDhuhrTop
import com.example.ui.theme.AtmosphericFajrBottom
import com.example.ui.theme.AtmosphericFajrTop
import com.example.ui.theme.AtmosphericIshaBottom
import com.example.ui.theme.AtmosphericIshaTop
import com.example.ui.theme.AtmosphericMaghribBottom
import com.example.ui.theme.AtmosphericMaghribTop
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonInk
import com.example.ui.theme.GoldCore
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.theme.LocalSakinaDarkMode
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.prayerCountdownStyle
import com.example.ui.theme.quranTextStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayersHomeScreen(
  uiState: SakinaUiState,
  externalCityPickerTrigger: Int = 0,
  externalCustomizerTrigger: Int = 0,
  onSelectSubTab: (PrayersSubTab) -> Unit,
  onSelectPresetCity: (CityLocation) -> Unit,
  onSetGpsLocation: (Double, Double, String) -> Unit,
  onQuickOpenAzkar: (String) -> Unit,
  onQuickOpenTab: (SakinaTab) -> Unit,
  onQuickOpenTasbih: () -> Unit,
  onQuickOpenNamesRuqyah: () -> Unit,
  onQuickOpenQibla: () -> Unit,
  onQuickOpenRadio: () -> Unit,
  onQuickOpenDreams: () -> Unit = {},
  onQuickOpenProgress: () -> Unit = {},
  onQuickOpenFocus: () -> Unit = {},
  onQuickOpenStories: () -> Unit = {},
  onQuickOpenLibraryHadith: () -> Unit = {},
  onQuickOpenZakat: () -> Unit = { onQuickOpenTab(SakinaTab.KHUSHU) },
  onQuickOpenQuietWorship: () -> Unit = {},
  onOpenRecentContent: (com.example.model.RecentContentItem) -> Unit = {},
  onOpenBookmarkAyah: (Int, Int) -> Unit = { _, _ -> },
  onOpenUnifiedSearch: () -> Unit = {},
  onMoveDashboardCard: (Int, Int) -> Unit = { _, _ -> },
  onToggleDashboardCardVisibility: (String) -> Unit = {},
  onResetDashboardLayout: () -> Unit = {},
  onTogglePrayerDone: (PrayerType) -> Unit,
  onSelectKhatmaDays: (Int) -> Unit,
  onContinueKhatma: (Int) -> Unit,
  onToggleSunnahHabit: (String) -> Unit,
  onAdjustQadaPrayer: (String, Int) -> Unit = { _, _ -> },
  onAdjustQadaFasting: (Int) -> Unit = {},
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var showCitySheet by remember { mutableStateOf(false) }
  var showCustomizerSheet by remember { mutableStateOf(false) }
  var showPrayerDetailsSheet by remember { mutableStateOf(false) }
  var showFavoritesSheet by remember { mutableStateOf(false) }
  var dismissedAutoGpsBanner by remember { mutableStateOf(false) }

  LaunchedEffect(externalCityPickerTrigger) {
    if (externalCityPickerTrigger > 0) showCitySheet = true
  }
  LaunchedEffect(externalCustomizerTrigger) {
    if (externalCustomizerTrigger > 0) showCustomizerSheet = true
  }

  val deniedMsg = stringResource(R.string.location_permission_denied)
  val updatedMsg = stringResource(R.string.location_updated)
  val unavailableMsg = stringResource(R.string.location_unavailable)

  val requestLocationAccess: (Boolean) -> Unit = { showToast ->
    scope.launch {
      val coords = fetchLastKnownCoordinates(context)
      if (coords != null) {
        onSetGpsLocation(coords.latitude, coords.longitude, coords.label)
        showCitySheet = false
        if (showToast) onShowMessage(updatedMsg)
      } else if (showToast) {
        onShowMessage(unavailableMsg)
      }
    }
  }

  val locationPermissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
      val granted =
        grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (granted) {
        requestLocationAccess(true)
      } else {
        onShowMessage(deniedMsg)
      }
    }

  val triggerSmartGpsFlow: () -> Unit = {
    val hasFine =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val hasCoarse =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    if (hasFine || hasCoarse) {
      requestLocationAccess(true)
    } else {
      locationPermissionLauncher.launch(
        arrayOf(
          Manifest.permission.ACCESS_COARSE_LOCATION,
          Manifest.permission.ACCESS_FINE_LOCATION,
        )
      )
    }
  }

  LaunchedEffect(Unit) {
    val hasFine =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val hasCoarse =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    if ((hasFine || hasCoarse) && !uiState.persisted.isUsingGpsCity) {
      requestLocationAccess(false)
    }
  }

  if (uiState.prayersSubTab == PrayersSubTab.WORSHIP_CALENDAR) {
    BackHandler { onSelectSubTab(PrayersSubTab.TODAY) }
    WorshipCalendarScreen(
      uiState = uiState,
      onSelectKhatmaDays = onSelectKhatmaDays,
      onContinueKhatma = onContinueKhatma,
      onToggleSunnahHabit = onToggleSunnahHabit,
      onAdjustQadaPrayer = onAdjustQadaPrayer,
      onAdjustQadaFasting = onAdjustQadaFasting,
    )
    return
  }

  val visibleOrderedCards =
    remember(uiState.persisted.dashboardCardOrder, uiState.persisted.hiddenDashboardCards) {
      uiState.persisted.dashboardCardOrder.filter {
        !uiState.persisted.hiddenDashboardCards.contains(it)
      }
    }
  val hasCombinedQiblaAndWird =
    visibleOrderedCards.contains(DashboardCardId.QIBLA_MINI.id) &&
      visibleOrderedCards.contains(DashboardCardId.KHATMA_WORSHIP.id)

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(
        items = visibleOrderedCards,
        key = { cardId -> cardId },
      ) { cardId ->
        val cardEnum = DashboardCardId.fromId(cardId)
        val cardIndex = visibleOrderedCards.indexOf(cardId).coerceAtLeast(0)
        StaggeredEntrance(index = cardIndex) {
          when (cardEnum) {
            DashboardCardId.HERO_PRAYER ->
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeGreetingHeaderBanner(
                  userName = uiState.persisted.userDisplayName,
                  hijriDate = uiState.hijriDate,
                  gregorianDate = uiState.gregorianDate,
                )
                HeroPrayerCard(
                  uiState = uiState,
                  onOpenCityPicker = { showCitySheet = true },
                  onOpenPrayerDetails = { showPrayerDetailsSheet = true },
                )
                NoMissPrayerModeCard(
                  uiState = uiState,
                  onOpenLockVerification = {
                    if (uiState.isKhushuActive) {
                      val intent =
                        Intent(context, com.example.khushu.KhushuLockActivity::class.java).apply {
                          putExtra(
                            com.example.khushu.KhushuFocusService.EXTRA_END_TIME,
                            uiState.persisted.khushuEndTimeMillis,
                          )
                        }
                      context.startActivity(intent)
                    } else {
                      onQuickOpenFocus()
                    }
                  },
                )
                if (!uiState.persisted.isUsingGpsCity && !dismissedAutoGpsBanner) {
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalEmeraldMid,
                    modifier =
                      Modifier.fillMaxWidth()
                        .border(1.dp, GoldBright.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.MyLocation,
                          contentDescription = null,
                          tint = GoldBright,
                          modifier = Modifier.size(16.dp),
                        )
                        Text(
                          text = "الموقع: ${uiState.persisted.selectedCity.arabicName} • تحديد GPS أدق",
                          style = MaterialTheme.typography.labelMedium,
                          color = Color(0xFFF6F1E3),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                          onClick = triggerSmartGpsFlow,
                          modifier = Modifier.testTag("hero_auto_gps_btn"),
                        ) {
                          Text("تحديد تلقائي", color = GoldBright, fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                          onClick = { dismissedAutoGpsBanner = true },
                          modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                          Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "إخفاء",
                            tint = Color(0xFFD5E3DD),
                            modifier = Modifier.size(16.dp),
                          )
                        }
                      }
                    }
                  }
                }
              }

            DashboardCardId.PRAYERS_LIST ->
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactFivePrayersStrip(
                  uiState = uiState,
                  onTogglePrayerDone = onTogglePrayerDone,
                  onOpenDetailsSheet = { showPrayerDetailsSheet = true },
                )
                val isFridayOrEve =
                  remember {
                    val cal = Calendar.getInstance()
                    val dow = cal.get(Calendar.DAY_OF_WEEK)
                    val hour = cal.get(Calendar.HOUR_OF_DAY)
                    dow == Calendar.FRIDAY || (dow == Calendar.THURSDAY && hour >= 17)
                  }
                if (isFridayOrEve) {
                  FridayAlKahfCard(onOpenKahf = { onContinueKhatma(18) })
                }
              }

            DashboardCardId.QIBLA_MINI ->
              if (hasCombinedQiblaAndWird) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  HomeWorshipProgressSection(
                    uiState = uiState,
                    onOpenProgress = onQuickOpenProgress,
                  )
                  HomeQiblaAndWirdBentoRow(
                    cityName = uiState.persisted.selectedCity.arabicName,
                    bearingDegrees = uiState.qiblaBearingDegrees,
                    lastReadSurah = uiState.persisted.lastReadSurahNumber,
                    lastReadPage = uiState.persisted.lastReadPageNumber,
                    completedSurahsCount = uiState.persisted.completedSurahs.size,
                    onOpenQibla = onQuickOpenQibla,
                    onContinueReading = onContinueKhatma,
                  )
                }
              } else {
                QiblaMiniDashboardCard(
                  cityName = uiState.persisted.selectedCity.arabicName,
                  bearingDegrees = uiState.qiblaBearingDegrees,
                  onOpenFullCompass = onQuickOpenQibla,
                )
              }

            DashboardCardId.KHATMA_WORSHIP ->
              if (!hasCombinedQiblaAndWird) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  HomeWorshipProgressSection(
                    uiState = uiState,
                    onOpenProgress = onQuickOpenProgress,
                  )
                  KhatmaWorshipSummaryCard(
                    lastReadSurah = uiState.persisted.lastReadSurahNumber,
                    lastReadPage = uiState.persisted.lastReadPageNumber,
                    completedSurahsCount = uiState.persisted.completedSurahs.size,
                    prayersDoneToday = uiState.persisted.dailyPrayersCompleted.size,
                    streakDays = uiState.persisted.worshipStreakDays,
                    onContinueReading = onContinueKhatma,
                    onOpenCalendar = { onSelectSubTab(PrayersSubTab.WORSHIP_CALENDAR) },
                  )
                }
              }

            DashboardCardId.DAILY_AYAH ->
              DailyAyahCard(
                ayahText = uiState.dailyAyah.text,
                surahRef = uiState.dailyAyah.surahRef,
                reflection = uiState.dailyAyah.reflection,
                onShareText = {
                  val shareText =
                    "${uiState.dailyAyah.text}\n(${uiState.dailyAyah.surahRef})\n\n${uiState.dailyAyah.reflection}"
                  val intent =
                    Intent(Intent.ACTION_SEND).apply {
                      type = "text/plain"
                      putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                  context.startActivity(
                    Intent.createChooser(intent, context.getString(R.string.share_dhikr))
                  )
                },
                onSharePosterCard = {
                  IslamicCardGenerator.shareCard(
                    context = context,
                    title = "آية اليوم",
                    mainText = "﴿ ${uiState.dailyAyah.text} ﴾",
                    sourceText = uiState.dailyAyah.surahRef,
                  )
                },
              )

            DashboardCardId.QUICK_ACTIONS ->
              HomeCuratedShortcutsSection(
                onQuran = { onQuickOpenTab(SakinaTab.QURAN) },
                onMorningAzkar = { onQuickOpenAzkar("morning") },
                onTasbih = onQuickOpenTasbih,
                onQuietWorship = onQuickOpenQuietWorship,
                onNamesRuqyah = onQuickOpenNamesRuqyah,
                onDreams = onQuickOpenDreams,
                onLibrary = { onQuickOpenTab(SakinaTab.LIBRARY) },
                onRadio = onQuickOpenRadio,
                onCalendar = { onSelectSubTab(PrayersSubTab.WORSHIP_CALENDAR) },
                onProgress = onQuickOpenProgress,
                onQibla = onQuickOpenQibla,
              )

            DashboardCardId.DAILY_HADITH ->
              DailyHadithCard(
                hadith = uiState.dailyHadith,
                onOpenLibrary = onQuickOpenLibraryHadith,
              )

            DashboardCardId.DAILY_STORY ->
              DailyStoryCard(
                story = uiState.dailyStory,
                onOpenStories = onQuickOpenStories,
              )

            DashboardCardId.DAILY_DHIKR -> {
              val dhikr = uiState.categories.firstOrNull()?.items?.firstOrNull()
              if (dhikr != null) {
                DailyDhikrSummaryCard(
                  dhikrText = dhikr.text,
                  reference = dhikr.reference,
                  onOpenAzkar = { onQuickOpenAzkar("morning") },
                )
              }
            }

            null -> Unit
          }
        }
      }

      if (uiState.persisted.recentContentHistory.isNotEmpty()) {
        item(key = "home_recent_history") {
          HomeRecentHistoryRow(
            recentItems = uiState.persisted.recentContentHistory,
            onOpenRecent = onOpenRecentContent,
          )
        }
      }

      item(key = "home_favorites_summary") {
        HomeFavoritesSummaryStrip(
          uiState = uiState,
          onOpenFavoritesSheet = { showFavoritesSheet = true },
        )
      }

      item(key = "home_bottom_spacer") { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }

  if (showFavoritesSheet) {
    FavoritesOverviewSheet(
      uiState = uiState,
      onOpenBookmark = onOpenBookmarkAyah,
      onOpenHadith = onQuickOpenLibraryHadith,
      onOpenStories = onQuickOpenStories,
      onOpenAzkar = { onQuickOpenTab(SakinaTab.AZKAR) },
      onOpenRadio = onQuickOpenRadio,
      onDismiss = { showFavoritesSheet = false },
    )
  }

  if (showPrayerDetailsSheet) {
    val activeMuezzin = AdhanMuezzinCatalog.findById(uiState.persisted.selectedMuezzinId)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showPrayerDetailsSheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "جدول الصلوات والسنن اليوم",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = "صلواتي: ${uiState.persisted.dailyPrayersCompleted.size} / 5",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        SakinaParchmentCard(showCornerArabesque = false) {
          Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            uiState.prayerSchedule.entries.forEachIndexed { index, entry ->
              val isDone = uiState.persisted.dailyPrayersCompleted.contains(entry.type.name)
              PrayerTimeRow(
                entry = entry,
                isCompleted = isDone,
                onToggleCompleted = { onTogglePrayerDone(entry.type) },
              )
              if (index < uiState.prayerSchedule.entries.lastIndex) {
                HorizontalDivider(
                  modifier = Modifier.padding(horizontal = 16.dp),
                  color = GoldCore.copy(alpha = 0.28f),
                )
              }
            }
          }
        }

        if (uiState.prayerSchedule.imsakFormattedTime.isNotEmpty() ||
          uiState.prayerSchedule.midnightFormattedTime.isNotEmpty()
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
              modifier = Modifier.weight(1f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.WbTwilight, contentDescription = null, tint = GoldCore, modifier = Modifier.size(20.dp))
                Column {
                  Text("وقت الإمساك", style = MaterialTheme.typography.labelMedium)
                  Text(
                    text = uiState.prayerSchedule.imsakFormattedTime,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
              modifier = Modifier.weight(1f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Column {
                  Text("منتصف الليل الشرعي", style = MaterialTheme.typography.labelMedium)
                  Text(
                    text = uiState.prayerSchedule.midnightFormattedTime,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }

        if (uiState.prayerSchedule.duhaFormattedTime.isNotEmpty() ||
          uiState.prayerSchedule.lastThirdNightFormattedTime.isNotEmpty()
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
              modifier = Modifier.weight(1f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.WbSunny, contentDescription = null, tint = GoldCore, modifier = Modifier.size(20.dp))
                Column {
                  Text("صلاة الضحى", style = MaterialTheme.typography.labelMedium)
                  Text(
                    text = uiState.prayerSchedule.duhaFormattedTime,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
              modifier = Modifier.weight(1f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.NightsStay, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Column {
                  Text("الثلث الأخير", style = MaterialTheme.typography.labelMedium)
                  Text(
                    text = uiState.prayerSchedule.lastThirdNightFormattedTime,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }

        OutlinedButton(
          onClick = {
            val city = uiState.persisted.selectedCity
            val geoUri =
              android.net.Uri.parse(
                "geo:${city.latitude},${city.longitude}?q=${android.net.Uri.encode("مسجد")}"
              )
            val opened = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geoUri)) }.isSuccess
            if (!opened) {
              val webUri =
                android.net.Uri.parse(
                  "https://www.google.com/maps/search/?api=1&query=${android.net.Uri.encode("مسجد")}&center=${city.latitude},${city.longitude}"
                )
              if (runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }.isFailure) {
                onShowMessage("تعذر فتح تطبيق الخرائط للبحث عن أقرب مسجد")
              }
            }
          },
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("nearest_mosques_btn"),
        ) {
          Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("البحث عن أقرب المساجد من موقعي")
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = RoyalEmeraldDeep,
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, GoldCore.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
              .clickable {
                showPrayerDetailsSheet = false
                onQuickOpenQibla()
              },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
              Text("المؤذن: ${activeMuezzin.arabicName}", color = Color(0xFFF6F1E3), style = MaterialTheme.typography.bodyMedium)
            }
            Text("القبلة والمنبهات", color = GoldBright, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
      }
    }
  }

  if (showCustomizerSheet) {
    DashboardCustomizerSheet(
      cardOrderIds = uiState.persisted.dashboardCardOrder,
      hiddenCardIds = uiState.persisted.hiddenDashboardCards,
      onMoveCard = onMoveDashboardCard,
      onToggleCardVisibility = onToggleDashboardCardVisibility,
      onResetDefault = onResetDashboardLayout,
      onDismiss = { showCustomizerSheet = false },
    )
  }

  if (showCitySheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showCitySheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.select_city_title),
          style = MaterialTheme.typography.titleLarge,
        )

        SakinaGoldButton(
          onClick = triggerSmartGpsFlow,
          modifier = Modifier.fillMaxWidth().testTag("gps_detect_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.MyLocation,
            contentDescription = stringResource(R.string.detect_gps_location),
          )
          Text(text = stringResource(R.string.detect_gps_location))
        }

        LazyColumn(
          modifier = Modifier.fillMaxWidth().height(340.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          items(PresetCities.list, key = { it.id }) { city ->
            val isSelected =
              !uiState.persisted.isUsingGpsCity && uiState.persisted.selectedCity.id == city.id
            Surface(
              shape = MaterialTheme.shapes.small,
              color =
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else Color.Transparent,
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(MaterialTheme.shapes.small)
                  .clickable {
                    onSelectPresetCity(city)
                    showCitySheet = false
                  }
                  .testTag("city_item_${city.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = city.arabicName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = city.countryArabic,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (isSelected) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = city.arabicName,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun HeroPrayerCard(
  uiState: SakinaUiState,
  onOpenCityPicker: () -> Unit,
  onOpenPrayerDetails: () -> Unit,
) {
  val nextPrayer = uiState.prayerSchedule.nextPrayer
  val countdown = PrayerTimeCalculator.formatCountdown(uiState.prayerSchedule.remainingMillis)

  val entries = uiState.prayerSchedule.entries
  val nextIdx = entries.indexOfFirst { it.type == nextPrayer.type }.coerceAtLeast(0)
  val prevTime =
    if (nextIdx > 0) entries[nextIdx - 1].timeMillis
    else nextPrayer.timeMillis - 6L * 3_600_000L
  val totalWindow = (nextPrayer.timeMillis - prevTime).coerceAtLeast(60_000L)
  val elapsedFraction =
    (1f - (uiState.prayerSchedule.remainingMillis.toFloat() / totalWindow.toFloat())).coerceIn(0.05f, 1f)

  val atmosphereWindow =
    when (nextPrayer.type) {
      PrayerType.FAJR, PrayerType.SUNRISE -> PrayerAtmosphereWindow.FAJR
      PrayerType.DHUHR -> PrayerAtmosphereWindow.DHUHR
      PrayerType.ASR -> PrayerAtmosphereWindow.ASR
      PrayerType.MAGHRIB -> PrayerAtmosphereWindow.MAGHRIB
      PrayerType.ISHA -> PrayerAtmosphereWindow.ISHA
    }
  val heroDrawable = StoryArtworkMapper.drawableForPrayerWindow(atmosphereWindow)
  val (atmosStart, atmosEnd) =
    when (atmosphereWindow) {
      PrayerAtmosphereWindow.FAJR -> AtmosphericFajrTop to AtmosphericFajrBottom
      PrayerAtmosphereWindow.DHUHR -> AtmosphericDhuhrTop to AtmosphericDhuhrBottom
      PrayerAtmosphereWindow.ASR -> AtmosphericAsrTop to AtmosphericAsrBottom
      PrayerAtmosphereWindow.MAGHRIB -> AtmosphericMaghribTop to AtmosphericMaghribBottom
      PrayerAtmosphereWindow.ISHA -> AtmosphericIshaTop to AtmosphericIshaBottom
    }

  val activeMuezzin = AdhanMuezzinCatalog.findById(uiState.persisted.selectedMuezzinId)
  val liveClockText =
    remember(uiState.nowMillis) {
      SimpleDateFormat("hh:mm:ss a", Locale("ar")).format(Date(uiState.nowMillis))
    }
  val dateSummaryText =
    remember(uiState.hijriDate, uiState.gregorianDate) {
      listOf(uiState.hijriDate, uiState.gregorianDate)
        .filter { it.isNotBlank() }
        .joinToString(" • ")
    }

  SakinaEmeraldHeroCard(cornerRadius = 26.dp) {
    Box(modifier = Modifier.fillMaxWidth().heightIn(min = 224.dp)) {
      Image(
        painter = painterResource(id = heroDrawable),
        contentDescription = stringResource(R.string.hero_banner_desc),
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize().alpha(0.46f),
      )
      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.horizontalGradient(
                listOf(
                  atmosEnd.copy(alpha = 0.56f),
                  atmosStart.copy(alpha = 0.78f),
                  atmosStart.copy(alpha = 0.94f),
                )
              )
            )
      )

      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = Color(0x44000000),
            modifier = Modifier.border(0.8.dp, GoldBright.copy(alpha = 0.55f), RoundedCornerShape(50)),
          ) {
            Text(
              text = "${stringResource(R.string.next_prayer_label)} • ${nextPrayer.formattedTime}",
              style = MaterialTheme.typography.labelLarge,
              color = GoldBright,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
          }

          Surface(
            shape = RoundedCornerShape(50),
            color = Color(0x33FFFFFF),
            modifier =
              Modifier.clip(RoundedCornerShape(50))
                .border(0.8.dp, GoldBright.copy(alpha = 0.5f), RoundedCornerShape(50))
                .clickable(onClick = onOpenCityPicker)
                .testTag("city_picker_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector =
                  if (uiState.persisted.isUsingGpsCity) Icons.Filled.MyLocation
                  else Icons.Filled.LocationOn,
                contentDescription = stringResource(R.string.change_city),
                tint = GoldBright,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text =
                  if (uiState.persisted.isUsingGpsCity) "${uiState.persisted.selectedCity.arabicName} • GPS"
                  else uiState.persisted.selectedCity.arabicName,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = prayerArabicName(nextPrayer.type),
              fontFamily = AmiriFontFamily,
              fontSize = 32.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color(0xAA031711),
              modifier = Modifier.border(1.dp, SakinaGoldBorderBrush, RoundedCornerShape(14.dp)),
            ) {
              Text(
                text = countdown,
                style = prayerCountdownStyle(20),
                color = GoldBright,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
              )
            }
          }

          Box(
            modifier = Modifier.size(78.dp),
            contentAlignment = Alignment.Center,
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val strokePx = 5.5.dp.toPx()
              val r = (size.minDimension - strokePx) / 2f
              val c = Offset(size.width / 2f, size.height / 2f)
              drawCircle(
                color = Color(0x33FFFFFF),
                radius = r,
                center = c,
                style = Stroke(width = strokePx),
              )
              drawArc(
                brush = Brush.sweepGradient(listOf(GoldCore, GoldBright, Color(0xFF4ADE80))),
                startAngle = -90f,
                sweepAngle = 360f * elapsedFraction,
                useCenter = false,
                topLeft = Offset(c.x - r, c.y - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
              )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "${(elapsedFraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = GoldBright,
              )
              Text(
                text = "اقتراب",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0x4D040908),
          modifier =
            Modifier.fillMaxWidth()
              .border(0.7.dp, GoldCore.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Filled.AccessTime,
                  contentDescription = null,
                  tint = GoldBright,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = liveClockText,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFDF8EC),
                  maxLines = 1,
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector =
                    if (uiState.persisted.adhanAlertsEnabled) Icons.Filled.NotificationsActive
                    else Icons.Filled.NotificationsOff,
                  contentDescription = null,
                  tint = if (uiState.persisted.adhanAlertsEnabled) GoldBright else Color(0xFFD5E3DD),
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text =
                    if (uiState.persisted.adhanAlertsEnabled)
                      "المنبّه نشط • ${activeMuezzin.arabicName}"
                    else "المنبّه متوقف",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = if (uiState.persisted.adhanAlertsEnabled) GoldBright else Color(0xFFD5E3DD),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            if (dateSummaryText.isNotBlank()) {
              Text(
                text = dateSummaryText,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE6DFCF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // Crisp Prayer Times pill CTA matching Design Board #1
        Surface(
          shape = RoundedCornerShape(50),
          color = Color(0xFFF9F3E6),
          tonalElevation = 2.dp,
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(50))
              .border(1.dp, GoldBright, RoundedCornerShape(50))
              .clickable(onClick = onOpenPrayerDetails)
              .testTag("hero_prayer_times_cta"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.AccessTime,
              contentDescription = "مواقيت الصلاة",
              tint = RoyalEmeraldDeep,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "مواقيت الصلاة",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = RoyalEmeraldDeep,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun NoMissPrayerModeCard(
  uiState: SakinaUiState,
  onOpenLockVerification: () -> Unit,
) {
  val isActive = uiState.isKhushuActive
  val countdownText =
    if (isActive) PrayerTimeCalculator.formatCountdown(uiState.khushuRemainingMillis)
    else "${uiState.persisted.khushuDurationMinutes} دقيقة"

  SakinaParchmentCard(
    cornerRadius = 18.dp,
    showCornerArabesque = false,
    onClick = onOpenLockVerification,
    modifier = Modifier.testTag("home_no_miss_prayer_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(if (isActive) RoyalEmeraldDeep else GoldCore.copy(alpha = 0.16f))
            .border(1.dp, GoldCore.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (isActive) Icons.Filled.Lock else Icons.Filled.Shield,
          contentDescription = "وضع الخشوع التلقائي",
          tint = if (isActive) GoldBright else sakinaCardAccentInk(),
          modifier = Modifier.size(20.dp),
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "وضع الخشوع التلقائي",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = sakinaCardInk(),
        )
        Text(
          text =
            if (isActive)
              "التطبيقات مقفلة الآن ($countdownText) • اضغط لتصوير المصحف أو المصلّية"
            else
              "مفعّل أساسياً عند كل صلاة • يُفتح بتصوير المصحف أو المصلّية (مع إنترنت أو بدونه)",
          style = MaterialTheme.typography.labelSmall,
          color = sakinaCardMutedInk(),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun CompactFivePrayersStrip(
  uiState: SakinaUiState,
  onTogglePrayerDone: (PrayerType) -> Unit,
  onOpenDetailsSheet: () -> Unit,
) {
  val fivePrayers =
    remember(uiState.prayerSchedule.entries) {
      uiState.prayerSchedule.entries.filter { it.type != PrayerType.SUNRISE }
    }

  SakinaParchmentCard(
    cornerRadius = 18.dp,
    showCornerArabesque = false,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        fivePrayers.forEach { entry ->
          val isNext = entry.isNext
          val isDone = uiState.persisted.dailyPrayersCompleted.contains(entry.type.name)
          Column(
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  if (isNext) RoyalEmeraldDeep
                  else if (isDone) Color(0x1E075B46)
                  else Color.Transparent
                )
                .then(
                  if (isNext) Modifier.border(1.dp, GoldCore, RoundedCornerShape(12.dp))
                  else Modifier
                )
                .clickable { onTogglePrayerDone(entry.type) }
                .padding(vertical = 8.dp, horizontal = 2.dp)
                .testTag("prayer_check_${entry.type.name}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(
              imageVector = if (isDone) Icons.Filled.CheckCircle else prayerIcon(entry.type),
              contentDescription = prayerArabicName(entry.type),
              tint =
                when {
                  isNext -> GoldBright
                  isDone -> MaterialTheme.colorScheme.primary
                  else -> sakinaCardMutedInk()
                },
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = prayerArabicName(entry.type),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
              color = if (isNext) GoldBright else sakinaCardInk(),
              maxLines = 1,
            )
            Text(
              text = entry.formattedTime.replace(" ص", "").replace(" م", ""),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (isNext) Color.White else sakinaCardMutedInk(),
              maxLines = 1,
            )
          }
        }
      }

      HorizontalDivider(
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp, start = 8.dp, end = 8.dp),
        color = GoldCore.copy(alpha = 0.25f),
      )

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onOpenDetailsSheet)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "صلواتي اليوم: ${uiState.persisted.dailyPrayersCompleted.size}/5 • الضحى ${uiState.prayerSchedule.duhaFormattedTime}",
          style = MaterialTheme.typography.labelSmall,
          color = sakinaCardMutedInk(),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = "التفاصيل والمؤذن ←",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
private fun PrayerTimeRow(
  entry: PrayerTimeEntry,
  isCompleted: Boolean,
  onToggleCompleted: () -> Unit,
) {
  val isNext = entry.isNext
  val bgColor = if (isNext) Color(0x26075B46) else Color.Transparent

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 3.dp)
        .clip(MaterialTheme.shapes.small)
        .background(bgColor)
        .clickable(enabled = entry.type != PrayerType.SUNRISE, onClick = onToggleCompleted)
        .padding(horizontal = 12.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = prayerIcon(entry.type),
        contentDescription = prayerArabicName(entry.type),
        tint = if (isNext) MaterialTheme.colorScheme.primary else sakinaCardMutedInk(),
      )
      Text(
        text = prayerArabicName(entry.type),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
        color = sakinaCardInk(),
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (isNext) {
        Surface(
          shape = RoundedCornerShape(50),
          color = RoyalEmeraldDeep,
        ) {
          Text(
            text = "التالية",
            style = MaterialTheme.typography.labelSmall,
            color = GoldBright,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      }
      Text(
        text = entry.formattedTime,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
        color = if (isNext) MaterialTheme.colorScheme.primary else sakinaCardInk(),
      )
      if (entry.type != PrayerType.SUNRISE) {
        IconButton(
          onClick = onToggleCompleted,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector =
              if (isCompleted) Icons.Filled.CheckCircle
              else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = prayerArabicName(entry.type),
            tint = if (isCompleted) MaterialTheme.colorScheme.primary else sakinaCardMutedInk(),
          )
        }
      }
    }
  }
}

@Composable
private fun DailyAyahCard(
  ayahText: String,
  surahRef: String,
  reflection: String,
  onShareText: () -> Unit,
  onSharePosterCard: () -> Unit,
) {
  SakinaParchmentCard(cornerRadius = 22.dp, showCornerArabesque = false) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = stringResource(R.string.daily_ayah_title),
            tint = GoldCore,
          )
          Text(
            text = "آية اليوم",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onShareText,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("share_daily_ayah_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Share,
              contentDescription = stringResource(R.string.share_dhikr),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onSharePosterCard,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("share_daily_ayah_poster_btn"),
          ) {
            Icon(
              imageVector = Icons.Filled.Image,
              contentDescription = "مشاركة كبطاقة ستوري",
              tint = GoldCore,
            )
          }
        }
      }

      Text(
        text = "﴿ $ayahText ﴾",
        style = quranTextStyle(22),
        color = sakinaCardInk(),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
      Text(
        text = surahRef,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
      Text(
        text = reflection,
        style = MaterialTheme.typography.bodySmall,
        color = sakinaCardMutedInk(),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun prayerArabicName(type: PrayerType): String =
  when (type) {
    PrayerType.FAJR -> stringResource(R.string.prayer_fajr)
    PrayerType.SUNRISE -> stringResource(R.string.prayer_sunrise)
    PrayerType.DHUHR -> stringResource(R.string.prayer_dhuhr)
    PrayerType.ASR -> stringResource(R.string.prayer_asr)
    PrayerType.MAGHRIB -> stringResource(R.string.prayer_maghrib)
    PrayerType.ISHA -> stringResource(R.string.prayer_isha)
  }

private fun prayerIcon(type: PrayerType): ImageVector =
  when (type) {
    PrayerType.FAJR -> Icons.Filled.WbTwilight
    PrayerType.SUNRISE -> Icons.Filled.WbSunny
    PrayerType.DHUHR -> Icons.Filled.WbSunny
    PrayerType.ASR -> Icons.Filled.AccessTime
    PrayerType.MAGHRIB -> Icons.Filled.WbTwilight
    PrayerType.ISHA -> Icons.Filled.Bedtime
  }

@Composable
private fun FridayAlKahfCard(onOpenKahf: () -> Unit) {
  SakinaEmeraldHeroCard(
    cornerRadius = 18.dp,
    onClick = onOpenKahf,
    modifier = Modifier.fillMaxWidth().testTag("friday_kahf_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f).padding(end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(CircleShape)
              .background(Color(0x28C8A252))
              .border(1.dp, GoldBright.copy(alpha = 0.7f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.MenuBook,
            contentDescription = "سورة الكهف يوم الجمعة",
            tint = GoldBright,
            modifier = Modifier.size(19.dp),
          )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "سنّة يوم الجمعة • سورة الكهف",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = GoldBright,
          )
          Text(
            text = "من قرأ سورة الكهف أضاء له من النور ما بين الجمعتين",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFDCEAE2),
            maxLines = 2,
          )
        }
      }
      SakinaGoldButton(
        onClick = onOpenKahf,
        modifier = Modifier.testTag("friday_open_kahf_btn"),
      ) {
        Text("اقرأ الكهف")
      }
    }
  }
}

