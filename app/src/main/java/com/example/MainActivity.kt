package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt
import com.example.core.LocalReduceMotion
import com.example.core.ProvideReduceMotion
import com.example.designsystem.CrescentAndStarsIllustration
import com.example.designsystem.IslamicGeometricLattice
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaSectionTransition
import com.example.model.ThemeMode
import com.example.ui.AzkarSubTab
import com.example.ui.KhushuSubTab
import com.example.ui.LibrarySubTab
import com.example.ui.PrayersSubTab
import com.example.ui.SakinaTab
import com.example.ui.SakinaViewModel
import com.example.ui.components.AnimatedNavTabItem
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.OnboardingOverlay
import com.example.ui.components.SakinaAnimatedBottomBar
import com.example.ui.components.SakinaGlobalTopBar
import com.example.ui.screens.AzkarScreen
import com.example.ui.screens.IslamicLibraryScreen
import com.example.ui.screens.KhushuScreen
import com.example.ui.screens.PrayersHomeScreen
import com.example.ui.screens.QuranMushafScreen
import com.example.ui.screens.UnifiedSearchSheet
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.SakinaTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private var volumeDownHandler: (() -> Boolean)? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    com.example.ai.configureAppCheck(this, intent)
    enableEdgeToEdge()
    val initialAzkarCat =
      intent?.getStringExtra(com.example.khushu.KhushuFocusService.EXTRA_OPEN_AZKAR_CATEGORY)
    setContent {
      SakinaApp(
        initialAzkarCategoryId = initialAzkarCat,
        onRegisterVolumeDownHandler = { handler -> volumeDownHandler = handler },
      )
    }
  }

  override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
    if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN && volumeDownHandler?.invoke() == true) {
      return true
    }
    return super.onKeyDown(keyCode, event)
  }
}

private data class NavItemSpec(
  val tab: SakinaTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun SakinaApp(
  initialAzkarCategoryId: String? = null,
  onRegisterVolumeDownHandler: ((() -> Boolean)?) -> Unit = {},
  viewModel: SakinaViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val latestUiState by rememberUpdatedState(uiState)
  val hostView = LocalView.current

  DisposableEffect(Unit) {
    onRegisterVolumeDownHandler {
      val s = latestUiState
      val onTasbihScreen =
        s.activeTab == SakinaTab.AZKAR &&
          s.azkarSubTab == AzkarSubTab.TASBIH &&
          s.activeAzkarCategoryId == null
      if (onTasbihScreen) {
        viewModel.incrementTasbih()
        if (s.persisted.hapticsEnabled) {
          hostView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
        true
      } else {
        false
      }
    }
    onDispose { onRegisterVolumeDownHandler(null) }
  }
  val isDark =
    when (uiState.persisted.themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  var showSplash by remember { mutableStateOf(true) }
  var entryPermissionsRequested by rememberSaveable { mutableStateOf(false) }
  var spokenStartupSalawat by rememberSaveable { mutableStateOf(false) }
  val entryContext = LocalContext.current

  val exactAlarmPromptLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      viewModel.markEntrySystemPromptsCompleted()
      viewModel.refreshAlarmsAndWidgets()
    }

  val batteryPromptLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      val afterSnap = com.example.adhan.AdhanOemReliabilityHelper.inspect(entryContext)
      val exactIntent =
        if (!afterSnap.exactAlarmsPermitted) {
          com.example.adhan.AdhanOemReliabilityHelper.buildExactAlarmsRequestIntent(entryContext)
        } else null
      if (exactIntent != null && runCatching { exactAlarmPromptLauncher.launch(exactIntent) }.isSuccess) {
        return@rememberLauncherForActivityResult
      }
      viewModel.markEntrySystemPromptsCompleted()
      viewModel.refreshAlarmsAndWidgets()
    }

  val launchNextNativeSystemPrompt: () -> Unit = {
    if (!latestUiState.persisted.entrySystemPromptsCompleted) {
      val snap = com.example.adhan.AdhanOemReliabilityHelper.inspect(entryContext)
      if (!snap.ignoringBatteryOptimizations) {
        val batIntent =
          com.example.adhan.AdhanOemReliabilityHelper.buildBatteryExemptionPromptIntent(entryContext)
        if (runCatching { batteryPromptLauncher.launch(batIntent) }.isFailure) {
          viewModel.markEntrySystemPromptsCompleted()
        }
      } else if (!snap.exactAlarmsPermitted) {
        val exactIntent =
          com.example.adhan.AdhanOemReliabilityHelper.buildExactAlarmsRequestIntent(entryContext)
        if (exactIntent == null || runCatching { exactAlarmPromptLauncher.launch(exactIntent) }.isFailure) {
          viewModel.markEntrySystemPromptsCompleted()
        }
      } else {
        viewModel.markEntrySystemPromptsCompleted()
      }
    }
  }

  val entryPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
      val locGranted =
        grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (locGranted) {
        viewModel.autoDetectLocationIfPermitted()
      }
      viewModel.refreshAlarmsAndWidgets()
      launchNextNativeSystemPrompt()
    }

  LaunchedEffect(Unit) {
    delay(1150L)
    showSplash = false
  }
  LaunchedEffect(initialAzkarCategoryId) {
    if (!initialAzkarCategoryId.isNullOrBlank()) {
      viewModel.openAzkarCategory(initialAzkarCategoryId)
      showSplash = false
    }
  }
  LaunchedEffect(showSplash) {
    if (!showSplash) {
      if (!spokenStartupSalawat && latestUiState.persisted.startupSalawatSoundEnabled) {
        spokenStartupSalawat = true
        com.example.audio.SakinaSpeechPlayer.speakStartupSalawat(entryContext)
      }
      if (!entryPermissionsRequested) {
        entryPermissionsRequested = true
        val needed = buildList {
          val hasFine =
            ContextCompat.checkSelfPermission(entryContext, Manifest.permission.ACCESS_FINE_LOCATION) ==
              PackageManager.PERMISSION_GRANTED
          val hasCoarse =
            ContextCompat.checkSelfPermission(entryContext, Manifest.permission.ACCESS_COARSE_LOCATION) ==
              PackageManager.PERMISSION_GRANTED
          if (!hasFine && !hasCoarse) {
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            add(Manifest.permission.ACCESS_FINE_LOCATION)
          }
          if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
              ContextCompat.checkSelfPermission(
                entryContext,
                Manifest.permission.POST_NOTIFICATIONS,
              ) != PackageManager.PERMISSION_GRANTED
          ) {
            add(Manifest.permission.POST_NOTIFICATIONS)
          }
          if (
            ContextCompat.checkSelfPermission(entryContext, Manifest.permission.CAMERA) !=
              PackageManager.PERMISSION_GRANTED
          ) {
            add(Manifest.permission.CAMERA)
          }
        }
        if (needed.isNotEmpty()) {
          entryPermissionLauncher.launch(needed.toTypedArray())
        } else {
          launchNextNativeSystemPrompt()
        }
      }
    }
  }
  LaunchedEffect(showSplash, uiState.persisted.onboardingCompleted) {
    if (!showSplash && uiState.persisted.onboardingCompleted) {
      viewModel.autoCheckForUpdatesOnLaunch()
    }
  }

  var autoLaunchedUpdateApkPath by rememberSaveable { mutableStateOf<String?>(null) }
  var awaitingUnknownSourcesGrant by rememberSaveable { mutableStateOf(false) }
  var pendingApkPathForUnknownSources by rememberSaveable { mutableStateOf<String?>(null) }

  LaunchedEffect(uiState.updateCheckState) {
    val ready = uiState.updateCheckState as? com.example.update.UpdateCheckState.ReadyToInstall
    if (ready == null) {
      autoLaunchedUpdateApkPath = null
    } else {
      val path = ready.apkFile.absolutePath
      if (autoLaunchedUpdateApkPath != path) {
        autoLaunchedUpdateApkPath = path
        val launched = viewModel.installVerifiedUpdate(ready.apkFile)
        if (!launched) {
          awaitingUnknownSourcesGrant = true
          pendingApkPathForUnknownSources = path
        } else {
          awaitingUnknownSourcesGrant = false
          pendingApkPathForUnknownSources = null
        }
      }
    }
  }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    if (awaitingUnknownSourcesGrant) {
      val ready = latestUiState.updateCheckState as? com.example.update.UpdateCheckState.ReadyToInstall
      val targetFile = ready?.apkFile ?: pendingApkPathForUnknownSources?.let { java.io.File(it) }
      val canInstall =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
          runCatching { entryContext.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
      if (canInstall && targetFile != null && targetFile.exists()) {
        awaitingUnknownSourcesGrant = false
        pendingApkPathForUnknownSources = null
        viewModel.installVerifiedUpdate(targetFile)
      }
    }
  }

  var citySheetTrigger by remember { mutableIntStateOf(0) }
  var customizerSheetTrigger by remember { mutableIntStateOf(0) }

  val isReadingSurah =
    uiState.activeTab == SakinaTab.QURAN &&
      (uiState.surahReader.surahNumber != null || uiState.surahReader.pageNumber != null)
  val isAzkarDetail =
    uiState.activeTab == SakinaTab.AZKAR && uiState.activeAzkarCategoryId != null

  val navItems = remember {
    listOf(
      NavItemSpec(
        tab = SakinaTab.PRAYERS,
        labelRes = R.string.nav_prayers,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_prayers",
      ),
      NavItemSpec(
        tab = SakinaTab.QURAN,
        labelRes = R.string.nav_quran,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_quran",
      ),
      NavItemSpec(
        tab = SakinaTab.LIBRARY,
        labelRes = R.string.nav_library,
        selectedIcon = Icons.AutoMirrored.Filled.LibraryBooks,
        unselectedIcon = Icons.AutoMirrored.Outlined.LibraryBooks,
        testTag = "nav_library",
      ),
      NavItemSpec(
        tab = SakinaTab.AZKAR,
        labelRes = R.string.nav_azkar,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_azkar",
      ),
      NavItemSpec(
        tab = SakinaTab.KHUSHU,
        labelRes = R.string.nav_khushu,
        selectedIcon = Icons.Filled.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        testTag = "nav_khushu",
      ),
    )
  }

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  ProvideReduceMotion(userReduceMotion = uiState.persisted.reduceMotion) {
    val reduceMotion = LocalReduceMotion.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      SakinaTheme(darkTheme = isDark) {
        Box(modifier = Modifier.fillMaxSize()) {
          BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
              containerColor = MaterialTheme.colorScheme.background,
              contentWindowInsets = WindowInsets.safeDrawing,
              snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
              topBar = {
                if (!isReadingSurah && !isAzkarDetail) {
                  val greetingName =
                    if (uiState.persisted.userDisplayName.isNotBlank()) {
                      "السلام عليكم ${uiState.persisted.userDisplayName}"
                    } else {
                      "السلام عليكم ورحمة الله"
                    }

                  val (barTitle, barSubtitle, showBack, onBackAction) =
                    when (uiState.activeTab) {
                      SakinaTab.PRAYERS ->
                        if (uiState.prayersSubTab == PrayersSubTab.WORSHIP_CALENDAR) {
                          Quadruple(
                            "التقويم والختمة والزكاة",
                            "متابعة الأوراد والسنن اليومية",
                            true,
                          ) { viewModel.selectPrayersSubTab(PrayersSubTab.TODAY) }
                        } else {
                          Quadruple(
                            greetingName,
                            "${uiState.hijriDate} • ${uiState.gregorianDate}",
                            false,
                          ) {}
                        }
                      SakinaTab.QURAN ->
                        Quadruple(
                          "المصحف الشريف",
                          "قراءة بالصفحات • تلاوة • تفاسير معتمدة",
                          false,
                        ) {}
                      SakinaTab.LIBRARY ->
                        Quadruple(
                          "المكتبة الإسلامية",
                          "الحديث • الفقه • السيرة • المسابقة • الأخبار",
                          false,
                        ) {}
                      SakinaTab.AZKAR ->
                        Quadruple(
                          "الأذكار والسبحة",
                          "حصن المسلم • السبحة الإلكترونية • الرقية",
                          false,
                        ) {}
                      SakinaTab.KHUSHU ->
                        when (uiState.khushuSubTab) {
                          KhushuSubTab.HUB ->
                            Quadruple(
                              "المزيد والأدوات",
                              "القبلة • الخشوع • التقدم • الإعدادات",
                              false,
                            ) {}
                          KhushuSubTab.FOCUS_LOCK ->
                            Quadruple(
                              "قفل الخشوع",
                              "حجب الملهيات أثناء الصلاة والقرآن",
                              true,
                            ) { viewModel.selectKhushuSubTab(KhushuSubTab.HUB) }
                          KhushuSubTab.QUIET_WORSHIP ->
                            Quadruple(
                              "وضع السكينة",
                              "واجهة هادئة للقراءة والذكر والتأمل",
                              true,
                            ) { viewModel.selectKhushuSubTab(KhushuSubTab.HUB) }
                          KhushuSubTab.QIBLA_SETTINGS ->
                            Quadruple(
                              "اتجاه القبلة",
                              "بوصلة دقيقة نحو الكعبة المشرفة",
                              true,
                            ) { viewModel.selectKhushuSubTab(KhushuSubTab.HUB) }
                          KhushuSubTab.PROGRESS ->
                            Quadruple(
                              "رحلتي مع سكينة",
                              "ملخص إنجازاتك الشهرية واليومية",
                              true,
                            ) { viewModel.selectKhushuSubTab(KhushuSubTab.HUB) }
                          KhushuSubTab.OFFLINE ->
                            Quadruple(
                              "المكتبة دون إنترنت",
                              "إدارة السور المحملة والمحتوى المحلي",
                              true,
                            ) { viewModel.selectKhushuSubTab(KhushuSubTab.HUB) }
                          KhushuSubTab.SETTINGS ->
                            Quadruple(
                              "الإعدادات",
                              "المظهر • الأذان والمؤذن • النسخ الاحتياطي",
                              true,
                            ) { viewModel.selectKhushuSubTab(KhushuSubTab.HUB) }
                        }
                    }

                  val isHomeToday =
                    uiState.activeTab == SakinaTab.PRAYERS &&
                      uiState.prayersSubTab == PrayersSubTab.TODAY

                  SakinaGlobalTopBar(
                    title = barTitle,
                    subtitle = barSubtitle,
                    showBackButton = showBack,
                    onBackClick = onBackAction,
                    locationChipText =
                      if (isHomeToday) uiState.persisted.selectedCity.arabicName else null,
                    onLocationClick =
                      if (isHomeToday) ({ citySheetTrigger++ }) else null,
                    onSearchClick = viewModel::openUnifiedSearch,
                    onSettingsClick = viewModel::openSettingsDirectly,
                    onCustomizeClick =
                      if (isHomeToday) ({ customizerSheetTrigger++ }) else null,
                    isDarkTheme = isDark,
                    onToggleDarkMode = {
                      viewModel.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                    },
                  )
                }
              },
              bottomBar = {
                Column {
                  if (!useNavigationRail) {
                    MiniAudioPlayerBar(
                      audioState = uiState.audioState,
                      onTogglePlayPause = viewModel::toggleAudioPlayPause,
                      onSeek = viewModel::seekAudio,
                      onSkipBy = viewModel::skipAudio,
                      onSelectSpeed = viewModel::setAudioSpeed,
                      onToggleRepeat = viewModel::toggleAudioRepeat,
                      onSelectSleepTimer = viewModel::setAudioSleepTimer,
                      onStop = viewModel::stopAudio,
                    )
                    if (!isReadingSurah) {
                      val animatedItems =
                        navItems.map { item ->
                          AnimatedNavTabItem(
                            key = item.tab,
                            label = stringResource(item.labelRes),
                            selectedIcon = item.selectedIcon,
                            unselectedIcon = item.unselectedIcon,
                            testTag = item.testTag,
                          )
                        }
                      SakinaAnimatedBottomBar(
                        items = animatedItems,
                        selectedKey = uiState.activeTab,
                        isDarkTheme = isDark,
                        hapticsEnabled = uiState.persisted.hapticsEnabled,
                        onSelect = viewModel::selectTab,
                      )
                    }
                  }
                }
              },
            ) { innerPadding ->
              Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useNavigationRail && !isReadingSurah) {
                  NavigationRail(containerColor = if (isDark) Color(0xFF0A0D0C) else RoyalEmeraldDeep) {
                    navItems.forEach { item ->
                      val selected = uiState.activeTab == item.tab
                      val label = stringResource(item.labelRes)
                      val railIconScale by
                        animateFloatAsState(
                          targetValue = if (selected && !reduceMotion) 1.12f else 1f,
                          animationSpec =
                            if (reduceMotion) tween(0)
                            else spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                          label = "navRailScale_${item.tab.name}",
                        )
                      NavigationRailItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(item.tab) },
                        icon = {
                          Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = label,
                            modifier = Modifier.scale(railIconScale),
                          )
                        },
                        label = { Text(text = label, maxLines = 1) },
                        colors =
                          NavigationRailItemDefaults.colors(
                            selectedIconColor = GoldBright,
                            selectedTextColor = GoldBright,
                            indicatorColor = RoyalEmeraldSurface,
                            unselectedIconColor = Color(0xFFB2C7BE),
                            unselectedTextColor = Color(0xFFB2C7BE),
                          ),
                        modifier = Modifier.testTag(item.testTag),
                      )
                    }
                  }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                  Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    SakinaSectionTransition(targetState = uiState.activeTab) { currentTab ->
                      when (currentTab) {
                        SakinaTab.PRAYERS ->
                          PrayersHomeScreen(
                            uiState = uiState,
                            externalCityPickerTrigger = citySheetTrigger,
                            externalCustomizerTrigger = customizerSheetTrigger,
                            onSelectSubTab = viewModel::selectPrayersSubTab,
                            onSelectPresetCity = viewModel::selectPresetCity,
                            onSetGpsLocation = viewModel::setGpsLocation,
                            onQuickOpenAzkar = viewModel::openAzkarCategory,
                            onQuickOpenTab = viewModel::selectTab,
                            onQuickOpenTasbih = viewModel::openTasbihDirectly,
                            onQuickOpenNamesRuqyah = viewModel::openNamesAndRuqyahDirectly,
                            onQuickOpenQibla = viewModel::openQiblaDirectly,
                            onQuickOpenRadio = viewModel::openRadioDirectly,
                            onQuickOpenDreams = viewModel::openDreamsDirectly,
                            onQuickOpenProgress = viewModel::openProgressDirectly,
                            onQuickOpenFocus = viewModel::openFocusLockDirectly,
                            onQuickOpenStories = {
                              viewModel.selectTab(SakinaTab.LIBRARY)
                              viewModel.selectLibrarySubTab(LibrarySubTab.PROPHETS_SAHABA)
                            },
                            onQuickOpenLibraryHadith = {
                              viewModel.selectTab(SakinaTab.LIBRARY)
                              viewModel.selectLibrarySubTab(LibrarySubTab.HADITH)
                            },
                            onQuickOpenZakat = {
                              viewModel.selectTab(SakinaTab.PRAYERS)
                              viewModel.selectPrayersSubTab(PrayersSubTab.WORSHIP_CALENDAR)
                            },
                            onQuickOpenQuietWorship = viewModel::openQuietWorshipDirectly,
                            onOpenRecentContent = viewModel::openRecentContent,
                            onOpenBookmarkAyah = viewModel::openMushafAyah,
                            onOpenUnifiedSearch = viewModel::openUnifiedSearch,
                            onMoveDashboardCard = viewModel::moveDashboardCard,
                            onToggleDashboardCardVisibility = viewModel::toggleDashboardCardVisibility,
                            onResetDashboardLayout = viewModel::resetDashboardLayout,
                            onTogglePrayerDone = viewModel::toggleDailyPrayerCompleted,
                            onSelectKhatmaDays = viewModel::setKhatmaTargetDays,
                            onContinueKhatma = viewModel::openSurah,
                            onToggleSunnahHabit = viewModel::toggleDailySunnahCompleted,
                            onAdjustQadaPrayer = viewModel::adjustQadaPrayer,
                            onAdjustQadaFasting = viewModel::adjustQadaFasting,
                            onShowMessage = { msg ->
                              scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                          )

                        SakinaTab.QURAN ->
                          QuranMushafScreen(
                            uiState = uiState,
                            quranAyahSearchResults = uiState.quranAyahSearchResults,
                            onSearchQueryChange = viewModel::updateSurahSearchQuery,
                            onSelectRiwayah = viewModel::selectRiwayah,
                            onSelectPaperTheme = viewModel::setMushafPaperTheme,
                            onToggleAppDarkMode = { goDark ->
                              viewModel.setThemeMode(if (goDark) ThemeMode.DARK else ThemeMode.LIGHT)
                            },
                            onOpenSurah = viewModel::openSurah,
                            onOpenPage = viewModel::openMushafPage,
                            onSyncSwipedPage = viewModel::syncSwipedMushafPage,
                            onLoadPageVerses = viewModel::getMushafPageVerses,
                            onLoadSurahVerses = viewModel::getSurahVersesForReader,
                            onOpenSearch = viewModel::openUnifiedSearch,
                            onOpenAyah = viewModel::openMushafAyah,
                            onOpenRadio = viewModel::openRadioDirectly,
                            onCloseSurah = viewModel::closeSurah,
                            onToggleSurahCompleted = viewModel::toggleSurahCompleted,
                            onToggleMushafMode = viewModel::setMushafPageMode,
                            onToggleTajweedColors = viewModel::setTajweedColorsEnabled,
                            onFontSizeChange = viewModel::setAzkarFontSize,
                            onPlaySurah = viewModel::playSurahUsingSelectedReciter,
                            onPlaySurahWithReciter = viewModel::playSurahWithReciter,
                            onDownloadSurah = { surahNum ->
                              viewModel.downloadSurahUsingSelectedReciter(surahNum) { success ->
                                scope.launch {
                                  snackbarHostState.showSnackbar(
                                    if (success) "تم تحميل السورة للاستماع بدون إنترنت"
                                    else "تعذر تحميل السورة، تحقق من الاتصال"
                                  )
                                }
                              }
                            },
                            onDeleteDownloadedSurah = { surahNum ->
                              viewModel.deleteDownloadedSurah(surahNum)
                              scope.launch { snackbarHostState.showSnackbar("تم حذف الملف الصوتي") }
                            },
                            onOpenTafsir = viewModel::openVerseTafsir,
                            onCloseTafsir = viewModel::closeVerseTafsir,
                            onSwitchTafsirSource = viewModel::switchTafsirSource,
                            onSwitchTranslation = viewModel::switchTranslationOption,
                            onSelectAyahReciter = viewModel::selectAyahReciter,
                            onPlaySingleAyah = viewModel::playSingleAyah,
                            onSaveAyahNote = viewModel::saveAyahNote,
                            onToggleBookmark = viewModel::toggleAyahBookmark,
                            onStartMemorizationRange = viewModel::startMemorizationRange,
                            onStopMemorizationRange = viewModel::stopMemorizationRange,
                            onDownloadSurahTafsir = { surahNum, source ->
                              viewModel.downloadSurahTafsirOffline(surahNum, source) { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                              }
                            },
                            onShowMessage = { msg ->
                              scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                          )

                        SakinaTab.LIBRARY ->
                          IslamicLibraryScreen(
                            uiState = uiState,
                            onSelectSubTab = viewModel::selectLibrarySubTab,
                            onSelectHadithBook = viewModel::selectHadithBook,
                            onUpdateHadithQuery = viewModel::updateHadithQuery,
                            onSelectHadithSection = viewModel::selectHadithSection,
                            onSelectHadithTopic = viewModel::selectHadithTopic,
                            onToggleFavoriteHadith = viewModel::toggleFavoriteHadith,
                            onToggleFavoriteStory = viewModel::toggleFavoriteStory,
                            onSelectMediaFilter = viewModel::selectMediaFilter,
                            onLoadMoreMedia = viewModel::loadMoreMediaEntries,
                            onOpenMediaDetail = viewModel::openMediaDetail,
                            onCloseMediaDetail = viewModel::closeMediaDetail,
                            onLoadNewsFeed = { feed, force -> viewModel.loadNewsFeed(feed, forceRefresh = force) },
                            onRadioSearchChange = viewModel::updateRadioSearchQuery,
                            onPlayRadio = viewModel::playRadio,
                            onToggleAudioPlayPause = viewModel::toggleAudioPlayPause,
                            onToggleFavoriteRadio = viewModel::toggleFavoriteRadio,
                            onPlaySurahWithReciter = viewModel::playSurahWithReciter,
                            onRefreshRadios = { viewModel.refreshRadioAndReciters(forceRefresh = true) },
                            onRecordQuizScore = viewModel::recordQuizScore,
                            onInterpretDreamAi = viewModel::interpretDreamWithAi,
                            onAnalyzeDreamOffline = viewModel::analyzeDreamOffline,
                            onClearDreamAiResult = viewModel::clearDreamAiResult,
                            onSaveDreamJournal = viewModel::saveDreamToJournal,
                            onDeleteDreamJournal = viewModel::deleteDreamFromJournal,
                            onOpenSleepAzkar = { viewModel.openAzkarCategory("sleep") },
                            onToggleKidsLesson = viewModel::toggleKidsLessonCompleted,
                            onOpenQuran = { viewModel.selectTab(SakinaTab.QURAN) },
                            onShowMessage = { msg ->
                              scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                          )

                        SakinaTab.AZKAR ->
                          AzkarScreen(
                            uiState = uiState,
                            onSelectSubTab = viewModel::selectAzkarSubTab,
                            onOpenCategory = viewModel::openAzkarCategory,
                            onCloseCategory = viewModel::closeAzkarCategory,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onDecrementDhikr = viewModel::decrementDhikr,
                            onResetCategory = viewModel::resetCategoryProgress,
                            onFontSizeChange = viewModel::setAzkarFontSize,
                            onIncrementTasbih = viewModel::incrementTasbih,
                            onDecrementTasbih = viewModel::decrementTasbih,
                            onResetTasbih = viewModel::resetTasbihCurrent,
                            onSelectTasbihTarget = viewModel::setTasbihTarget,
                            onSelectTasbihDhikr = viewModel::selectTasbihDhikr,
                            onAddCustomTasbihDhikr = viewModel::addCustomTasbihDhikr,
                            onToggleTasbihSound = viewModel::setTasbihSoundEnabled,
                            onToggleTasbihAutoSequence = viewModel::setTasbihAutoSequenceEnabled,
                            onToggleFavoriteDua = viewModel::toggleFavoriteDua,
                            onAddPersonalDua = viewModel::addPersonalDua,
                            onRemovePersonalDua = viewModel::removePersonalDua,
                            onPlayAudioStream = viewModel::playAudioStream,
                            onShowMessage = { msg ->
                              scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                          )

                        SakinaTab.KHUSHU ->
                          KhushuScreen(
                            uiState = uiState,
                            onSelectSubTab = viewModel::selectKhushuSubTab,
                            onOpenWorshipCalendar = viewModel::openWorshipCalendarDirectly,
                            onSelectCalculationMethod = viewModel::setCalculationMethod,
                            onSelectThemeMode = viewModel::setThemeMode,
                            onToggleHaptics = viewModel::setHapticsEnabled,
                            onToggleReduceMotion = viewModel::setReduceMotion,
                            onToggleAdhanAlerts = viewModel::setAdhanAlertsEnabled,
                            onToggleAdhanFullSound = viewModel::setAdhanFullSoundEnabled,
                            onSelectMuezzin = { muezzinId ->
                              viewModel.selectMuezzinVoice(muezzinId) { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                              }
                            },
                            onSelectFajrMuezzin = { muezzinId ->
                              viewModel.selectFajrMuezzinVoice(muezzinId) { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                              }
                            },
                            onCacheAllMuezzins = {
                              viewModel.cacheAllMuezzinVoices { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                              }
                            },
                            onPreviewMuezzin = viewModel::togglePreviewMuezzin,
                            onPreviewIqamah = viewModel::previewIqamahAnnouncement,
                            onTogglePrePrayerReminder = viewModel::setPrePrayerReminderEnabled,
                            onToggleIqamahAlert = viewModel::setIqamahAlertEnabled,
                            onSelectIqamahDelay = viewModel::setIqamahDelayMinutes,
                            onToggleAdhanBypassSilent = viewModel::setAdhanBypassSilentEnabled,
                            onToggleAdhanVibrate = viewModel::setAdhanVibrateEnabled,
                            onToggleAutoAdvanceSurah = viewModel::setAutoAdvanceSurahEnabled,
                            onToggleStartupSalawatSound = viewModel::setStartupSalawatSoundEnabled,
                            onToggleDhikrSound = viewModel::setDhikrSoundEnabled,
                            onTogglePrayerAlertEnabled = viewModel::togglePrayerAlertEnabled,
                            onAdjustPrayerOffset = viewModel::adjustPrayerOffset,
                            onToggleFloatingDhikr = viewModel::setFloatingDhikrEnabled,
                            onSelectFloatingDhikrInterval = viewModel::setFloatingDhikrIntervalMinutes,
                            onSelectFloatingDhikrMode = viewModel::setFloatingDhikrMode,
                            onToggleFloatingDhikrOverlay = viewModel::setFloatingDhikrOverlayEnabled,
                            onTestFloatingDhikr = viewModel::triggerManualFloatingDhikrTest,
                            onToggleSmartAzkarReminders = viewModel::setSmartAzkarRemindersEnabled,
                            onToggleSeasonalReminders = viewModel::setSeasonalRemindersEnabled,
                            onRefreshStorage = viewModel::refreshStorageInspection,
                            onClearStorageCategory = viewModel::clearStorageCategory,
                            onExportBackupJson = viewModel::exportBackupJson,
                            onImportBackupJson = viewModel::importBackupJson,
                            onClearAllData = viewModel::clearAllUserData,
                            onToggleDataSaver = viewModel::setDataSaverEnabled,
                            onCheckForUpdates = viewModel::checkForAppUpdates,
                            onDownloadAndVerifyUpdate = viewModel::startRecommendedUpdate,
                            onOpenUpdateReleasePage = viewModel::openUpdateReleasePage,
                            onInstallVerifiedUpdate = viewModel::installVerifiedUpdate,
                            onCancelUpdateDownload = viewModel::cancelUpdateDownload,
                            onDismissUpdateNotice = {
                              val av = uiState.updateCheckState as? com.example.update.UpdateCheckState.Available
                              viewModel.dismissUpdateNotice(av?.manifest?.versionCode)
                            },
                            onFontSizeChange = viewModel::setAzkarFontSize,
                            onOpenQuran = { viewModel.selectTab(SakinaTab.QURAN) },
                            onOpenAzkar = { viewModel.selectTab(SakinaTab.AZKAR) },
                            onShowMessage = { msg ->
                              scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                          )
                      }
                    }
                  }

                  if (useNavigationRail) {
                    MiniAudioPlayerBar(
                      audioState = uiState.audioState,
                      onTogglePlayPause = viewModel::toggleAudioPlayPause,
                      onSeek = viewModel::seekAudio,
                      onSkipBy = viewModel::skipAudio,
                      onSelectSpeed = viewModel::setAudioSpeed,
                      onToggleRepeat = viewModel::toggleAudioRepeat,
                      onSelectSleepTimer = viewModel::setAudioSleepTimer,
                      onStop = viewModel::stopAudio,
                    )
                  }
                }
              }
            }

            if (uiState.isUnifiedSearchVisible) {
              UnifiedSearchSheet(
                uiState = uiState,
                loadedHadiths = viewModel.getLoadedHadithsForSearch(),
                onDismiss = viewModel::closeUnifiedSearch,
                onSearchQuranQuery = viewModel::updateSurahSearchQuery,
                onAddRecentSearch = viewModel::addRecentSearch,
                onClearRecentSearches = viewModel::clearRecentSearches,
                onOpenSurah = viewModel::openSurah,
                onOpenAyah = viewModel::openMushafAyah,
                onOpenHadith = viewModel::openHadithFromSearch,
                onOpenAzkarCategory = viewModel::openAzkarCategory,
                onOpenNamesRuqyah = viewModel::openNamesAndRuqyahDirectly,
                onOpenLibrarySubTab = { subTab ->
                  viewModel.selectTab(SakinaTab.LIBRARY)
                  viewModel.selectLibrarySubTab(subTab)
                },
              )
            }

            AnimatedVisibility(
              visible =
                !showSplash &&
                  uiState.persisted.onboardingCompleted &&
                  uiState.inAppFloatingDhikr != null,
              enter =
                if (reduceMotion) fadeIn(tween(0))
                else slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn(tween(240)),
              exit =
                if (reduceMotion) fadeOut(tween(0))
                else slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut(tween(200)),
              modifier =
                Modifier.align(Alignment.TopCenter)
                  .windowInsetsPadding(WindowInsets.safeDrawing)
                  .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
              val floatingEntry = uiState.inAppFloatingDhikr
              if (floatingEntry != null) {
                SakinaEmeraldHeroCard(
                  cornerRadius = 22.dp,
                  modifier = Modifier.widthIn(max = 520.dp),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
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
                          contentDescription = null,
                          tint = GoldBright,
                          modifier = Modifier.size(16.dp),
                        )
                        Text(
                          text = "الذِّكْر العائم • ${floatingEntry.mode.arabicLabel}",
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = FontWeight.Bold,
                          color = GoldBright,
                        )
                      }
                      IconButton(
                        onClick = viewModel::dismissInAppFloatingDhikr,
                        modifier =
                          Modifier.minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .testTag("in_app_dhikr_dismiss_btn"),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Close,
                          contentDescription = "إغلاق الذكر العائم",
                          tint = Color(0xFFDCEAE2),
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }

                    Text(
                      text = floatingEntry.text,
                      fontFamily = AmiriFontFamily,
                      fontSize = 19.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFFFDF8EC),
                      textAlign = TextAlign.Center,
                      modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                      text = "${floatingEntry.virtue} • ${floatingEntry.reference}",
                      style = MaterialTheme.typography.labelSmall,
                      color = GoldBright.copy(alpha = 0.88f),
                      textAlign = TextAlign.Center,
                      modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      SakinaGoldButton(
                        onClick = {
                          viewModel.completeInAppFloatingDhikr()
                          scope.launch {
                            snackbarHostState.showSnackbar("تقبل الله • أُضيفت +١ إلى السبحة")
                          }
                        },
                        modifier = Modifier.weight(1f).testTag("in_app_dhikr_complete_btn"),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Check,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                        Text("ذَكرتُ (+١)")
                      }
                      TextButton(
                        onClick = viewModel::nextInAppFloatingDhikr,
                        modifier =
                          Modifier.minimumInteractiveComponentSize()
                            .testTag("in_app_dhikr_next_btn"),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Refresh,
                          contentDescription = null,
                          tint = GoldBright,
                          modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("ذكر آخر", color = GoldBright, fontWeight = FontWeight.Bold)
                      }
                    }
                  }
                }
              }
            }

            AnimatedVisibility(
              visible = !showSplash && !uiState.persisted.onboardingCompleted,
              enter = fadeIn(tween(300)),
              exit = fadeOut(tween(300)),
            ) {
              OnboardingOverlay(
                selectedCity = uiState.persisted.selectedCity,
                isUsingGpsCity = uiState.persisted.isUsingGpsCity,
                initialName = uiState.persisted.userDisplayName,
                onSelectCity = viewModel::selectPresetCity,
                onFinish = viewModel::completeOnboarding,
              )
            }

            AnimatedVisibility(
              visible = showSplash,
              exit = fadeOut(animationSpec = tween(durationMillis = if (reduceMotion) 0 else 450)),
            ) {
              SakinaSplashOverlay(onSkip = { showSplash = false })
            }

            val isInSettingsTab =
              uiState.activeTab == SakinaTab.KHUSHU &&
                uiState.khushuSubTab == KhushuSubTab.SETTINGS
            if (!showSplash && uiState.persisted.onboardingCompleted && !isInSettingsTab) {
              SakinaAutoUpdateDialog(
                updateState = uiState.updateCheckState,
                onDownloadOrOpen = viewModel::startRecommendedUpdate,
                onOpenReleasePage = viewModel::openUpdateReleasePage,
                onInstallVerified = viewModel::installVerifiedUpdate,
                onCancelDownload = viewModel::cancelUpdateDownload,
                onDismiss = { versionCode -> viewModel.dismissUpdateNotice(versionCode) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SakinaAutoUpdateDialog(
  updateState: com.example.update.UpdateCheckState,
  onDownloadOrOpen: (com.example.update.UpdateManifest) -> Unit,
  onOpenReleasePage: (com.example.update.UpdateManifest) -> Boolean,
  onInstallVerified: (java.io.File) -> Boolean,
  onCancelDownload: () -> Unit,
  onDismiss: (Int?) -> Unit,
) {
  when (updateState) {
    is com.example.update.UpdateCheckState.Available -> {
      val manifest = updateState.manifest
      AlertDialog(
        onDismissRequest = {
          if (!updateState.isMandatory) onDismiss(manifest.versionCode)
        },
        icon = {
          Icon(
            imageVector = Icons.Filled.SystemUpdate,
            contentDescription = null,
            tint = GoldCore,
          )
        },
        title = {
          Text(
            text =
              if (updateState.isMandatory) "تحديث مهم مطلوب (${manifest.versionName})"
              else "تحديث جديد متوفر (${manifest.versionName})",
            fontWeight = FontWeight.Bold,
          )
        },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (manifest.releaseNotesAr.isNotBlank()) {
              Text(
                text = manifest.releaseNotesAr,
                style = MaterialTheme.typography.bodyMedium,
              )
            }
            val sizeLabel = com.example.update.ApkIntegrityVerifier.formatFileSize(manifest.fileSizeBytes)
            Text(
              text =
                buildString {
                  append("مجاني بالكامل • يبدأ التنزيل ويثبّت فوق التطبيق مباشرة مع الحفاظ على بياناتك وأذكارك")
                  if (sizeLabel.isNotEmpty()) append(" • الحجم: $sizeLabel")
                  append(".")
                },
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        confirmButton = {
          SakinaGoldButton(
            onClick = { onDownloadOrOpen(manifest) },
            modifier = Modifier.testTag("auto_update_now_btn"),
          ) {
            Text("تنزيل وتثبيت الآن")
          }
        },
        dismissButton = {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TextButton(
              onClick = { onOpenReleasePage(manifest) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("auto_update_release_page_btn"),
            ) {
              Text("صفحة الإصدار")
            }
            if (!updateState.isMandatory) {
              TextButton(
                onClick = { onDismiss(manifest.versionCode) },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("auto_update_later_btn"),
              ) {
                Text("لاحقاً")
              }
            }
          }
        },
      )
    }

    is com.example.update.UpdateCheckState.Downloading -> {
      val percent = (updateState.progress * 100f).roundToInt().coerceIn(0, 100)
      val dlLabel = com.example.update.ApkIntegrityVerifier.formatFileSize(updateState.downloadedBytes)
      val totalLabel = com.example.update.ApkIntegrityVerifier.formatFileSize(
        updateState.totalBytes.takeIf { it > 0L } ?: updateState.manifest.fileSizeBytes
      )
      AlertDialog(
        onDismissRequest = {},
        icon = {
          Icon(
            imageVector = Icons.Filled.SystemUpdate,
            contentDescription = null,
            tint = GoldCore,
          )
        },
        title = { Text("جاري تنزيل التحديث ${updateState.manifest.versionName} ($percent%)") },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LinearProgressIndicator(
              progress = { updateState.progress },
              modifier = Modifier.fillMaxWidth(),
            )
            if (dlLabel.isNotEmpty() || totalLabel.isNotEmpty()) {
              Text(
                text =
                  if (dlLabel.isNotEmpty() && totalLabel.isNotEmpty()) "$dlLabel / $totalLabel"
                  else totalLabel.ifEmpty { dlLabel },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = "سيفتح مثبّت النظام تلقائياً للتثبيت فوق النسخة الحالية فور اكتمال التنزيل والتحقق الأمني.",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        },
        confirmButton = {},
        dismissButton = {
          TextButton(
            onClick = onCancelDownload,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("auto_update_cancel_download_btn"),
          ) {
            Text("إلغاء التنزيل")
          }
        },
      )
    }

    is com.example.update.UpdateCheckState.ReadyToInstall -> {
      AlertDialog(
        onDismissRequest = { onDismiss(null) },
        icon = {
          Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = GoldCore,
          )
        },
        title = { Text("التحديث جاهز للتثبيت (${updateState.manifest.versionName})") },
        text = { Text("تم تنزيل حزمة التحديث. إن لم يفتح المثبّت تلقائياً أو بعد السماح بالتثبيت من الإعدادات، اضغط تثبيت الآن.") },
        confirmButton = {
          SakinaGoldButton(
            onClick = { onInstallVerified(updateState.apkFile) },
            modifier = Modifier.testTag("auto_update_install_verified_btn"),
          ) {
            Text("تثبيت الآن")
          }
        },
        dismissButton = {
          TextButton(
            onClick = { onDismiss(null) },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text("لاحقاً")
          }
        },
      )
    }

    is com.example.update.UpdateCheckState.Error -> {
      AlertDialog(
        onDismissRequest = { onDismiss(null) },
        icon = {
          Icon(
            imageVector = Icons.Filled.SystemUpdate,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
          )
        },
        title = { Text("تعذر إكمال التحديث") },
        text = {
          Text(
            text = updateState.message,
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        confirmButton = {
          SakinaGoldButton(
            onClick = {
              onOpenReleasePage(
                com.example.update.UpdateManifest(
                  versionCode = 0,
                  versionName = "",
                  minSupportedVersionCode = 1,
                  apkUrl = "",
                  sha256Hex = "",
                  releaseNotesAr = "",
                  mandatory = false,
                  publishedAt = "",
                  releasePageUrl = com.example.BuildConfig.UPDATE_RELEASES_PAGE_URL,
                )
              )
            },
            modifier = Modifier.testTag("auto_update_error_release_page_btn"),
          ) {
            Text("صفحة الإصدار")
          }
        },
        dismissButton = {
          TextButton(
            onClick = { onDismiss(null) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("auto_update_error_close_btn"),
          ) {
            Text("إغلاق")
          }
        },
      )
    }

    else -> Unit
  }
}

private data class Quadruple<A, B, C, D>(
  val first: A,
  val second: B,
  val third: C,
  val fourth: D,
)

@Composable
private fun SakinaSplashOverlay(onSkip: () -> Unit) {
  val reduceMotion = LocalReduceMotion.current
  val titleAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
  val titleScale = remember { Animatable(if (reduceMotion) 1f else 0.9f) }

  LaunchedEffect(reduceMotion) {
    if (!reduceMotion) {
      launch {
        titleAlpha.animateTo(1f, animationSpec = tween(680, easing = FastOutSlowInEasing))
      }
      launch {
        titleScale.animateTo(1f, animationSpec = tween(680, easing = FastOutSlowInEasing))
      }
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(RoyalEmeraldDeep)
        .clickable(onClick = onSkip),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_splash_arch),
      contentDescription = stringResource(R.string.app_name),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(
                Color(0x44075B46),
                Color(0x88062B20),
                Color(0xEE041D16),
              )
            )
          )
    )

    IslamicGeometricLattice(
      modifier = Modifier.fillMaxSize(),
      lineColor = Color(0x28C8A252),
      animateRotation = !reduceMotion,
    )

    Box(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(14.dp)
          .border(1.2.dp, SakinaGoldBorderBrush, RoundedCornerShape(24.dp))
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(bottom = 52.dp)
          .alpha(titleAlpha.value)
          .scale(titleScale.value),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Bottom,
    ) {
      CrescentAndStarsIllustration(
        modifier = Modifier.size(84.dp),
        goldColor = GoldBright,
        emeraldTint = Color(0xFF074636),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "سَكِينة",
        fontFamily = AmiriFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 58.sp,
        color = GoldBright,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "رفيقك في رحلتك الإيمانية",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFFF6F1E3),
      )
      Spacer(modifier = Modifier.height(18.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CircularProgressIndicator(
          modifier = Modifier.size(16.dp),
          strokeWidth = 2.dp,
          color = GoldBright,
        )
        Text(
          text = "جاري التحميل...",
          style = MaterialTheme.typography.labelMedium,
          color = GoldBright.copy(alpha = 0.85f),
        )
      }
    }
  }
}
