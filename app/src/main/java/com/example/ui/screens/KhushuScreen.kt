package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.R
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaMetricTile
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.SakinaSectionTransition
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.domain.PrayerTimeCalculator
import com.example.khushu.KhushuFocusManager
import com.example.model.CalculationMethod
import com.example.model.ThemeMode
import com.example.ui.KhushuSubTab
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonInk
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.prayerCountdownStyle
import kotlin.math.roundToInt

@Composable
fun KhushuScreen(
  uiState: SakinaUiState,
  onSelectSubTab: (KhushuSubTab) -> Unit,
  onOpenWorshipCalendar: () -> Unit = {},
  onSelectCalculationMethod: (CalculationMethod) -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onToggleHaptics: (Boolean) -> Unit,
  onToggleReduceMotion: (Boolean) -> Unit = {},
  onToggleAdhanAlerts: (Boolean) -> Unit,
  onToggleAdhanFullSound: (Boolean) -> Unit,
  onSelectMuezzin: (String) -> Unit,
  onSelectFajrMuezzin: (String) -> Unit = {},
  onCacheAllMuezzins: () -> Unit = {},
  onPreviewMuezzin: (String) -> Unit,
  onPreviewIqamah: () -> Unit = {},
  onTogglePrePrayerReminder: (Boolean) -> Unit = {},
  onToggleIqamahAlert: (Boolean) -> Unit = {},
  onSelectIqamahDelay: (Int) -> Unit = {},
  onToggleAdhanBypassSilent: (Boolean) -> Unit = {},
  onToggleAdhanVibrate: (Boolean) -> Unit = {},
  onToggleAutoAdvanceSurah: (Boolean) -> Unit = {},
  onToggleStartupSalawatSound: (Boolean) -> Unit = {},
  onToggleDhikrSound: (Boolean) -> Unit = {},
  onTogglePrayerAlertEnabled: (String) -> Unit = {},
  onAdjustPrayerOffset: (String, Int) -> Unit = { _, _ -> },
  onToggleFloatingDhikr: (Boolean) -> Unit = {},
  onSelectFloatingDhikrInterval: (Int) -> Unit = {},
  onSelectFloatingDhikrMode: (String) -> Unit = {},
  onToggleFloatingDhikrOverlay: (Boolean) -> Unit = {},
  onTestFloatingDhikr: () -> Unit = {},
  onToggleSmartAzkarReminders: (Boolean) -> Unit = {},
  onToggleSeasonalReminders: (Boolean) -> Unit = {},
  onRefreshStorage: () -> Unit = {},
  onClearStorageCategory: (String) -> Int = { 0 },
  onExportBackupJson: () -> String = { "" },
  onImportBackupJson: (String, (Result<Unit>) -> Unit) -> Unit = { _, _ -> },
  onClearAllData: () -> Unit = {},
  onToggleDataSaver: (Boolean) -> Unit = {},
  onCheckForUpdates: () -> Unit = {},
  onDownloadAndVerifyUpdate: (com.example.update.UpdateManifest) -> Unit = {},
  onOpenUpdateReleasePage: (com.example.update.UpdateManifest?) -> Boolean = { false },
  onInstallVerifiedUpdate: (java.io.File) -> Boolean = { false },
  onCancelUpdateDownload: () -> Unit = {},
  onDismissUpdateNotice: () -> Unit = {},
  onFontSizeChange: (Int) -> Unit = {},
  onOpenQuran: () -> Unit = {},
  onOpenAzkar: () -> Unit = {},
  onShowMessage: (String) -> Unit = {},
) {
  BackHandler(enabled = uiState.khushuSubTab != KhushuSubTab.HUB) {
    onSelectSubTab(KhushuSubTab.HUB)
  }

  Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    SakinaSectionTransition(targetState = uiState.khushuSubTab) { activeSubTab ->
      when (activeSubTab) {
        KhushuSubTab.HUB ->
          MoreHubScreen(
            uiState = uiState,
            onSelectSubTab = onSelectSubTab,
            onOpenWorshipCalendar = onOpenWorshipCalendar,
          )

        KhushuSubTab.FOCUS_LOCK ->
          FocusLockTabContent(uiState = uiState)

        KhushuSubTab.QUIET_WORSHIP ->
          QuietWorshipScreen(
            fontSizeSp = uiState.persisted.azkarFontSizeSp,
            onOpenQuran = onOpenQuran,
            onOpenAzkar = onOpenAzkar,
          )

        KhushuSubTab.QIBLA_SETTINGS ->
          QiblaCompassSection(
            uiState = uiState,
            onShowMessage = onShowMessage,
          )

        KhushuSubTab.PROGRESS ->
          ProgressCenterScreen(
            uiState = uiState,
            onOpenCalendar = onOpenWorshipCalendar,
            onOpenFocus = { onSelectSubTab(KhushuSubTab.FOCUS_LOCK) },
          )

        KhushuSubTab.OFFLINE ->
          OfflineLibraryScreen(
            uiState = uiState,
            onRefreshStorage = onRefreshStorage,
            onClearStorageCategory = onClearStorageCategory,
            onShowMessage = onShowMessage,
          )

        KhushuSubTab.SETTINGS ->
          QiblaSettingsScreen(
            uiState = uiState,
            onSelectCalculationMethod = onSelectCalculationMethod,
            onSelectThemeMode = onSelectThemeMode,
            onToggleHaptics = onToggleHaptics,
            onToggleReduceMotion = onToggleReduceMotion,
            onToggleAdhanAlerts = onToggleAdhanAlerts,
            onToggleAdhanFullSound = onToggleAdhanFullSound,
            onSelectMuezzin = onSelectMuezzin,
            onSelectFajrMuezzin = onSelectFajrMuezzin,
            onCacheAllMuezzins = onCacheAllMuezzins,
            onPreviewMuezzin = onPreviewMuezzin,
            onPreviewIqamah = onPreviewIqamah,
            onTogglePrePrayerReminder = onTogglePrePrayerReminder,
            onToggleIqamahAlert = onToggleIqamahAlert,
            onSelectIqamahDelay = onSelectIqamahDelay,
            onToggleAdhanBypassSilent = onToggleAdhanBypassSilent,
            onToggleAdhanVibrate = onToggleAdhanVibrate,
            onToggleAutoAdvanceSurah = onToggleAutoAdvanceSurah,
            onToggleStartupSalawatSound = onToggleStartupSalawatSound,
            onToggleDhikrSound = onToggleDhikrSound,
            onTogglePrayerAlertEnabled = onTogglePrayerAlertEnabled,
            onAdjustPrayerOffset = onAdjustPrayerOffset,
            onToggleFloatingDhikr = onToggleFloatingDhikr,
            onSelectFloatingDhikrInterval = onSelectFloatingDhikrInterval,
            onSelectFloatingDhikrMode = onSelectFloatingDhikrMode,
            onToggleFloatingDhikrOverlay = onToggleFloatingDhikrOverlay,
            onTestFloatingDhikr = onTestFloatingDhikr,
            onToggleSmartAzkarReminders = onToggleSmartAzkarReminders,
            onToggleSeasonalReminders = onToggleSeasonalReminders,
            onRefreshStorage = onRefreshStorage,
            onClearStorageCategory = onClearStorageCategory,
            onExportBackupJson = onExportBackupJson,
            onImportBackupJson = onImportBackupJson,
            onClearAllData = onClearAllData,
            onToggleDataSaver = onToggleDataSaver,
            onCheckForUpdates = onCheckForUpdates,
            onDownloadAndVerifyUpdate = onDownloadAndVerifyUpdate,
            onOpenUpdateReleasePage = onOpenUpdateReleasePage,
            onInstallVerifiedUpdate = onInstallVerifiedUpdate,
            onCancelUpdateDownload = onCancelUpdateDownload,
            onDismissUpdateNotice = onDismissUpdateNotice,
            onFontSizeChange = onFontSizeChange,
            onOpenQuietWorship = { onSelectSubTab(KhushuSubTab.QUIET_WORSHIP) },
            onShowMessage = onShowMessage,
          )
      }
    }
  }
}

@Composable
private fun MoreHubScreen(
  uiState: SakinaUiState,
  onSelectSubTab: (KhushuSubTab) -> Unit,
  onOpenWorshipCalendar: () -> Unit,
) {
  val prayersDone = uiState.persisted.dailyPrayersCompleted.size
  val scorePct =
    (((prayersDone / 5f) * 0.6f) + ((uiState.persisted.completedSurahs.size / 114f).coerceAtMost(1f) * 0.4f))
      .let { (it * 100f).roundToInt().coerceIn(5, 100) }

  val tiles =
    listOf(
      MoreHubTileSpec(
        title = "وضع السكينة",
        subtitle = "خلوة هادئة للقراءة والذكر",
        icon = Icons.Filled.SelfImprovement,
        testTag = "hub_quiet_worship",
        onClick = { onSelectSubTab(KhushuSubTab.QUIET_WORSHIP) },
      ),
      MoreHubTileSpec(
        title = "قفل الخشوع",
        subtitle = if (uiState.isKhushuActive) "نشط الآن" else "درع الصلاة ومنع المشتتات",
        icon = Icons.Filled.Shield,
        testTag = "hub_focus_lock",
        onClick = { onSelectSubTab(KhushuSubTab.FOCUS_LOCK) },
      ),
      MoreHubTileSpec(
        title = "اتجاه القبلة",
        subtitle = "بوصلة الكعبة المشرفة",
        icon = Icons.Filled.Explore,
        testTag = "hub_qibla",
        onClick = { onSelectSubTab(KhushuSubTab.QIBLA_SETTINGS) },
      ),
      MoreHubTileSpec(
        title = "رحلتي مع سكينة",
        subtitle = "${toArabicDigits(scorePct)}% من أهدافك",
        icon = Icons.Filled.BarChart,
        testTag = "hub_progress",
        onClick = { onSelectSubTab(KhushuSubTab.PROGRESS) },
      ),
      MoreHubTileSpec(
        title = "المكتبة دون إنترنت",
        subtitle = "التلاوات والكتب المحفوظة",
        icon = Icons.Filled.CloudDownload,
        testTag = "hub_offline",
        onClick = { onSelectSubTab(KhushuSubTab.OFFLINE) },
      ),
      MoreHubTileSpec(
        title = "التقويم والختمة والزكاة",
        subtitle = "الختمة والسنن وحاسبة الزكاة",
        icon = Icons.Filled.CalendarMonth,
        testTag = "hub_calendar_zakat",
        onClick = onOpenWorshipCalendar,
      ),
      MoreHubTileSpec(
        title = "الإعدادات",
        subtitle = "المؤذن والمظهر والنسخ الاحتياطي",
        icon = Icons.Filled.Settings,
        testTag = "hub_settings",
        onClick = { onSelectSubTab(KhushuSubTab.SETTINGS) },
      ),
    )

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SakinaEmeraldHeroCard {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "سكينة • رفيقك الدائم في عبادتك",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = GoldBright,
            )
            Text(
              text = "أدوات الخشوع والقبلة، متابعة تقدمك الإيماني، إدارة التنزيلات دون نت، وإعدادات المؤذن.",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFDCEAE2),
            )
          }
        }
      }

      items(tiles.chunked(2), key = { row -> row.joinToString("_") { it.testTag } }) { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          pair.forEach { tile ->
            val isEmeraldAccent = tile.testTag == "hub_focus_lock" || tile.testTag == "hub_qibla"
            if (isEmeraldAccent) {
              Box(
                modifier =
                  Modifier.weight(1f)
                    .height(136.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(RoyalEmeraldSurface, RoyalEmeraldDeep)))
                    .border(1.1.dp, SakinaGoldBorderBrush, RoundedCornerShape(18.dp))
                    .clickable(onClick = tile.onClick)
                    .padding(14.dp)
                    .testTag(tile.testTag),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize(),
                  verticalArrangement = Arrangement.SpaceBetween,
                ) {
                  Box(
                    modifier =
                      Modifier.size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0x28C8A252))
                        .border(1.dp, GoldCore.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = tile.icon,
                      contentDescription = tile.title,
                      tint = GoldBright,
                      modifier = Modifier.size(21.dp),
                    )
                  }
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = tile.title,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFFFDF8EC),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = tile.subtitle,
                      style = MaterialTheme.typography.labelSmall,
                      color = GoldBright.copy(alpha = 0.85f),
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            } else {
              SakinaQuietCard(
                cornerRadius = 18.dp,
                onClick = tile.onClick,
                modifier = Modifier.weight(1f).height(136.dp).testTag(tile.testTag),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize().padding(14.dp),
                  verticalArrangement = Arrangement.SpaceBetween,
                ) {
                  Box(
                    modifier =
                      Modifier.size(42.dp)
                        .clip(CircleShape)
                        .background(GoldCore.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = tile.icon,
                      contentDescription = tile.title,
                      tint = sakinaCardAccentInk(),
                      modifier = Modifier.size(21.dp),
                    )
                  }
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = tile.title,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = sakinaCardInk(),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = tile.subtitle,
                      style = MaterialTheme.typography.labelSmall,
                      color = sakinaCardMutedInk(),
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

private data class MoreHubTileSpec(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val testTag: String,
  val onClick: () -> Unit,
)

@Composable
private fun ProgressCenterScreen(
  uiState: SakinaUiState,
  onOpenCalendar: () -> Unit,
  onOpenFocus: () -> Unit,
) {
  val prayersDone = uiState.persisted.dailyPrayersCompleted.size
  val surahsDone = uiState.persisted.completedSurahs.size
  val pagesRead = uiState.persisted.readQuranPages.size.coerceAtLeast(surahsDone * 4)
  val tasbihTotal = uiState.persisted.tasbihTotalLifetime
  val streakDays = uiState.persisted.worshipStreakDays.coerceAtLeast(1)
  var showDetailedBreakdown by rememberSaveable { mutableStateOf(false) }

  val scoreFloat =
    (((prayersDone / 5f) * 0.55f) +
      ((surahsDone / 114f).coerceAtMost(1f) * 0.25f) +
      ((tasbihTotal / 500f).coerceAtMost(1f) * 0.20f))
      .coerceIn(0.08f, 1f)
  val scorePct = (scoreFloat * 100f).roundToInt()

  val tierTitle =
    when {
      streakDays >= 21 || tasbihTotal >= 1500L -> "المثابر المتميز"
      streakDays >= 7 || scorePct >= 70 -> "المستكشف المميز"
      scorePct >= 40 -> "المواظب على الذكر"
      else -> "بداية مباركة"
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Hero Journey Card matching Design Board #1 ("رحلتي مع سكينة")
      SakinaEmeraldHeroCard {
        Column(
          modifier = Modifier.fillMaxWidth().padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Golden Crest Emblem
          Box(
            modifier =
              Modifier.size(94.dp)
                .clip(CircleShape)
                .background(
                  Brush.radialGradient(
                    listOf(Color(0x55F2D47E), Color(0x18CFA54C), Color.Transparent)
                  )
                ),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.size(72.dp)
                  .clip(CircleShape)
                  .background(Brush.verticalGradient(listOf(GoldBright, GoldCore)))
                  .border(2.dp, Color(0xFFFFF4CC), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.MilitaryTech,
                contentDescription = "وسام رحلتي مع سكينة",
                tint = RoyalEmeraldDeep,
                modifier = Modifier.size(40.dp),
              )
            }
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "مستواك الحالي",
              style = MaterialTheme.typography.labelLarge,
              color = Color(0xFFD5E4DC),
            )
            Text(
              text = tierTitle,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = GoldBright,
            )
          }

          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            LinearProgressIndicator(
              progress = { scoreFloat },
              modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape),
              color = GoldBright,
              trackColor = Color(0x30FFFFFF),
            )
            Text(
              text = "${toArabicDigits(scorePct)}%",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFFDF8EC),
            )
          }

          // 3 Editorial Metric Tiles matching Board #1: الأيام | القراءة | الأذكار
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SakinaMetricTile(
              icon = Icons.Filled.CalendarMonth,
              value = toArabicDigits(streakDays),
              label = "الأيام",
              modifier = Modifier.weight(1f),
            )
            SakinaMetricTile(
              icon = Icons.Filled.SelfImprovement,
              value = "${toArabicDigits(pagesRead)} صفحة",
              label = "القراءة",
              modifier = Modifier.weight(1f),
            )
            SakinaMetricTile(
              icon = Icons.Filled.CheckCircle,
              value = toArabicDigits(tasbihTotal.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()),
              label = "الأذكار",
              modifier = Modifier.weight(1f),
            )
          }

          SakinaGoldButton(
            onClick = { showDetailedBreakdown = !showDetailedBreakdown },
            modifier = Modifier.fillMaxWidth().testTag("journey_toggle_details_btn"),
          ) {
            Text(if (showDetailedBreakdown) "إخفاء التفاصيل" else "عرض التفاصيل")
          }
        }
      }

      if (showDetailedBreakdown) {
        SakinaParchmentCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "تفصيل اليوم: ${toArabicDigits(prayersDone)} من ٥ صلوات • ${toArabicDigits(uiState.persisted.totalKhushuMinutes)} د خشوع",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = sakinaCardInk(),
            )
            Text(
              text = "السور المكتملة: ${toArabicDigits(surahsDone)} من ١١٤ • هدف الختمة: ${toArabicDigits(uiState.persisted.khatmaTargetDays)} يوم",
              style = MaterialTheme.typography.bodySmall,
              color = sakinaCardMutedInk(),
            )
          }
        }
      }

      SakinaParchmentCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "متابعة العبادة والسنن",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SakinaGoldButton(
              onClick = onOpenCalendar,
              modifier = Modifier.weight(1f),
            ) {
              Text("الختمة والتقويم")
            }
            OutlinedButton(
              onClick = onOpenFocus,
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) {
              Text("درع الخشوع", color = sakinaCardInk())
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OfflineLibraryScreen(
  uiState: SakinaUiState,
  onRefreshStorage: () -> Unit,
  onClearStorageCategory: (String) -> Int,
  onShowMessage: (String) -> Unit,
) {
  LaunchedEffect(Unit) { onRefreshStorage() }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SakinaEmeraldHeroCard {
          Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(74.dp)
                  .clip(CircleShape)
                  .background(Color(0x2CC8A252))
                  .border(1.5.dp, SakinaGoldBorderBrush, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.CloudDownload,
                contentDescription = "المكتبة دون إنترنت",
                tint = GoldBright,
                modifier = Modifier.size(36.dp),
              )
            }
            Text(
              text = "تحميل وإدارة المحتوى دون إنترنت",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFFDF8EC),
            )
            Text(
              text = "المصحف والأذكار وكتب التفسير الأساسية مدمجة دائماً، ومن هنا تدير التلاوات والكتب المحملة.",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFD5E4DC),
            )
            SakinaGoldButton(
              onClick = {
                onRefreshStorage()
                onShowMessage("تم تحديث مساحة التخزين المحلية")
              },
              modifier = Modifier.fillMaxWidth().testTag("offline_refresh_btn"),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
              Text("تحديث التنزيلات")
            }
          }
        }
      }

      items(uiState.storageCategories, key = { it.id }) { cat ->
        SakinaParchmentCard(cornerRadius = 16.dp, showCornerArabesque = false, modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(cat.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = sakinaCardInk())
              Text(cat.subtitle, style = MaterialTheme.typography.bodySmall, color = sakinaCardMutedInk())
              Text(
                "${toArabicDigits(cat.fileCount)} ملف • ${cat.formattedSize}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9C7628),
              )
            }
            if (cat.fileCount > 0) {
              TextButton(
                onClick = {
                  val deleted = onClearStorageCategory(cat.id)
                  onShowMessage("تم مسح $deleted ملف من ${cat.title}")
                },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
              ) {
                Text("مسح")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FocusLockTabContent(uiState: SakinaUiState) {
  val context = LocalContext.current
  var hasUsageAccess by remember { mutableStateOf(KhushuFocusManager.hasUsageStatsPermission(context)) }
  var hasOverlayAccess by remember { mutableStateOf(KhushuFocusManager.hasOverlayPermission(context)) }
  var hasCameraPerm by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    )
  }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    hasUsageAccess = KhushuFocusManager.hasUsageStatsPermission(context)
    hasOverlayAccess = KhushuFocusManager.hasOverlayPermission(context)
    hasCameraPerm =
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        SakinaEmeraldHeroCard(
          onClick =
            if (uiState.isKhushuActive) {
              {
                context.startActivity(
                  android.content.Intent(
                    context,
                    com.example.khushu.KhushuLockActivity::class.java,
                  ).apply {
                    putExtra(
                      com.example.khushu.KhushuFocusService.EXTRA_END_TIME,
                      uiState.persisted.khushuEndTimeMillis,
                    )
                  }
                )
              }
            } else null,
          modifier = Modifier.testTag("khushu_passive_hero_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(54.dp)
                    .clip(CircleShape)
                    .background(Color(0x28C8A252))
                    .border(1.2.dp, SakinaGoldBorderBrush, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector =
                    if (uiState.isKhushuActive) Icons.Filled.Lock else Icons.Filled.Shield,
                  contentDescription = "درع الخشوع التلقائي",
                  tint = GoldBright,
                  modifier = Modifier.size(28.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "درع الخشوع وقت الصلاة",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                )
                Text(
                  text =
                    if (uiState.isKhushuActive)
                      "القفل الشامل مفعّل الآن • اضغط هنا لفتح الكاميرا والتحقق بالمصحف أو المصلّية"
                    else
                      "ركيزة أساسية مدمجة: يبدأ تلقائياً عند دخول وقت كل صلاة مفروضة دون الحاجة لأي أزرار.",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFDCEAE2),
                )
              }
            }

            if (uiState.isKhushuActive) {
              val remainingText =
                PrayerTimeCalculator.formatCountdown(uiState.khushuRemainingMillis)
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0x24FFFFFF),
                modifier =
                  Modifier.fillMaxWidth()
                    .border(1.dp, GoldCore.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "${stringResource(R.string.remaining_time_prefix)} $remainingText",
                    style = prayerCountdownStyle(26),
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "جميع التطبيقات مقفلة • لتجاوز القفل صوّر المصحف أو المصلّية",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFDF8EC),
                  )
                }
              }
            }
          }
        }
      }

      item {
        SakinaParchmentCard(cornerRadius = 18.dp, showCornerArabesque = false, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "آلية عمل درع الخشوع الذكي",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = sakinaCardInk(),
            )
            Text(
              text = "• عند دخول الأذان (الفجر، الظهر، العصر، المغرب، العشاء): تُقفل جميع تطبيقات الهاتف تلقائياً مع إبقاء المكالمات، الساعة، وتطبيق سكينة.",
              style = MaterialTheme.typography.bodySmall,
              color = sakinaCardMutedInk(),
            )
            Text(
              text = "• فتح القفل بالكاميرا: وجّه الكاميرا نحو المصحف الشريف أو المصلّية؛ يتحقق المحرك بالذكاء الاصطناعي عند توفر الإنترنت، وبمحلل الرؤية المحلي المطور عند انقطاع الإنترنت.",
              style = MaterialTheme.typography.bodySmall,
              color = sakinaCardMutedInk(),
            )
            Text(
              text = "• بعد انتهاء وقت الصلاة: تنفتح التطبيقات تلقائياً مع تذكير بأذكار ما بعد الصلاة.",
              style = MaterialTheme.typography.bodySmall,
              color = sakinaCardMutedInk(),
            )
          }
        }
      }

      item {
        SakinaParchmentCard(cornerRadius = 18.dp, showCornerArabesque = false, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "جاهزية النظام",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = sakinaCardInk(),
            )
            SystemReadinessRow(title = "مراقبة التطبيقات وقت الصلاة", ready = hasUsageAccess)
            HorizontalDivider(color = GoldCore.copy(alpha = 0.25f))
            SystemReadinessRow(title = "الظهور الفوري عند فتح التطبيقات", ready = hasOverlayAccess)
            HorizontalDivider(color = GoldCore.copy(alpha = 0.25f))
            SystemReadinessRow(title = "الكاميرا للتحقق بالمصحف والمصلّية", ready = hasCameraPerm)
          }
        }
      }
    }
  }
}

@Composable
private fun SystemReadinessRow(title: String, ready: Boolean) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f),
    ) {
      Icon(
        imageVector = if (ready) Icons.Filled.CheckCircle else Icons.Filled.NotificationsActive,
        contentDescription = title,
        tint = if (ready) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(19.dp),
      )
      Text(text = title, style = MaterialTheme.typography.bodyMedium, color = sakinaCardInk())
    }
    Surface(
      shape = RoundedCornerShape(50),
      color =
        if (ready) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.secondaryContainer,
    ) {
      Text(
        text = if (ready) "مُهيأ" else "بانتظار إذن النظام",
        style = MaterialTheme.typography.labelSmall,
        color =
          if (ready) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      )
    }
  }
}
