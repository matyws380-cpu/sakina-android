package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.ArabicTextNormalizer
import com.example.model.MoshafInfo
import com.example.model.QuranMushafIndex
import com.example.model.QuranRiwayah
import com.example.model.QuranTranslationOption
import com.example.model.QuranVerse
import com.example.model.ReciterInfo
import com.example.model.SurahCatalog
import com.example.model.SurahMeta
import com.example.model.TafsirSource
import com.example.model.ThemeMode
import com.example.share.IslamicCardGenerator
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonInk
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.quranTextStyle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

enum class MushafPaperTheme(
  val id: String,
  val arabicTitle: String,
  val pageBg: Color,
  val outerBg: Color,
  val barBg: Color,
  val ink: Color,
  val mutedInk: Color,
  val goldAccent: Color,
  val medallionBg: Color,
  val medallionInk: Color,
  val outerFrame: Color,
  val innerFrame: Color,
  val isDark: Boolean,
) {
  PARCHMENT(
    id = "parchment",
    arabicTitle = "ورقي دافئ",
    pageBg = Color(0xFFF9F3E6),
    outerBg = Color(0xFFF3ECDC),
    barBg = Color(0xFFFDF8EE),
    ink = Color(0xFF1F1A14),
    mutedInk = Color(0xFF6B5B45),
    goldAccent = Color(0xFF9C7828),
    medallionBg = Color(0xFFD6B975),
    medallionInk = Color(0xFF3A2809),
    outerFrame = Color(0xFFB7974F),
    innerFrame = Color(0x4D9C7828),
    isDark = false,
  ),
  MIDNIGHT(
    id = "midnight",
    arabicTitle = "ليلي كحلي",
    pageBg = Color(0xFF101926),
    outerBg = Color(0xFF0A1019),
    barBg = Color(0xFF172233),
    ink = Color(0xFFF5EFE4),
    mutedInk = Color(0xFFA8B5C7),
    goldAccent = Color(0xFFE5C470),
    medallionBg = Color(0xFFDDBA68),
    medallionInk = Color(0xFF131B28),
    outerFrame = Color(0x66D9B762),
    innerFrame = Color(0x33D9B762),
    isDark = true,
  ),
  IVORY(
    id = "ivory",
    arabicTitle = "عاجي صافي",
    pageBg = Color(0xFFFFFFFF),
    outerBg = Color(0xFFF3F6F4),
    barBg = Color(0xFFFFFFFF),
    ink = Color(0xFF151E19),
    mutedInk = Color(0xFF566B60),
    goldAccent = Color(0xFF0E6B47),
    medallionBg = Color(0xFFCDE5D8),
    medallionInk = Color(0xFF063D27),
    outerFrame = Color(0xFF8FBFA9),
    innerFrame = Color(0x440E6B47),
    isDark = false,
  ),
  EMERALD(
    id = "emerald",
    arabicTitle = "زمردي ليلي",
    pageBg = Color(0xFF0A2419),
    outerBg = Color(0xFF06160F),
    barBg = Color(0xFF103224),
    ink = Color(0xFFF3EFE2),
    mutedInk = Color(0xFFA5C2B6),
    goldAccent = Color(0xFFF3D478),
    medallionBg = Color(0xFFD7B662),
    medallionInk = Color(0xFF082419),
    outerFrame = Color(0x88D4AF37),
    innerFrame = Color(0x44D4AF37),
    isDark = true,
  ),
  OLED(
    id = "oled",
    arabicTitle = "أسود ليلي",
    pageBg = Color(0xFF0B0D0C),
    outerBg = Color(0xFF000000),
    barBg = Color(0xFF151817),
    ink = Color(0xFFEDEBE4),
    mutedInk = Color(0xFF9EA6A2),
    goldAccent = Color(0xFFE7C768),
    medallionBg = Color(0xFFC9A64C),
    medallionInk = Color(0xFF0B0D0C),
    outerFrame = Color(0x66C7A343),
    innerFrame = Color(0x3365B88E),
    isDark = true,
  );

  companion object {
    fun resolve(id: String, isSystemDark: Boolean): MushafPaperTheme {
      if (id == "auto") {
        return if (isSystemDark) MIDNIGHT else PARCHMENT
      }
      return entries.firstOrNull { it.id == id }
        ?: if (isSystemDark) MIDNIGHT else PARCHMENT
    }
  }
}

private data class MushafVerseGroup(
  val surahMeta: SurahMeta,
  val verses: List<QuranVerse>,
  val startsAtVerseOne: Boolean,
)

private data class RealMushafPageChunk(
  val pageNumber: Int,
  val groups: List<MushafVerseGroup>,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderView(
  uiState: SakinaUiState,
  surahMeta: SurahMeta,
  onBack: () -> Unit,
  onRetry: () -> Unit,
  onSelectRiwayah: (QuranRiwayah) -> Unit,
  onSelectPaperTheme: (String) -> Unit,
  onToggleAppDarkMode: (Boolean) -> Unit = {},
  onToggleCompleted: () -> Unit,
  onToggleMushafMode: (Boolean) -> Unit,
  onToggleTajweedColors: (Boolean) -> Unit = {},
  onFontSizeChange: (Int) -> Unit,
  onPlaySurah: () -> Unit,
  onPlaySurahWithReciter: (Int, ReciterInfo, MoshafInfo) -> Unit,
  onDownloadSurah: () -> Unit,
  onDeleteDownloadedSurah: () -> Unit,
  onNavigateSurah: (Int) -> Unit,
  onNavigatePage: (Int) -> Unit = {},
  onSyncSwipedPage: (Int) -> Unit = onNavigatePage,
  onLoadPageVerses: suspend (Int) -> List<QuranVerse> = { emptyList() },
  onLoadSurahVerses: suspend (Int) -> List<QuranVerse> = { emptyList() },
  onOpenSearch: () -> Unit = {},
  onOpenAyah: (Int, Int) -> Unit = { s, v ->
    onNavigatePage(QuranMushafIndex.findPageForVerse(s, v))
  },
  onOpenTafsir: (QuranVerse) -> Unit,
  onCloseTafsir: () -> Unit,
  onSwitchTafsirSource: (TafsirSource) -> Unit = {},
  onSwitchTranslation: (QuranTranslationOption) -> Unit = {},
  onSelectAyahReciter: (String) -> Unit = {},
  onPlaySingleAyah: (Int, Int, Boolean) -> Unit = { _, _, _ -> },
  onSaveNote: (Int, Int, String) -> Unit = { _, _, _ -> },
  onToggleBookmark: (Int, Int) -> Unit,
  onStartMemorizationRange: (surah: Int, fromVerse: Int, toVerse: Int, repeats: Int) -> Unit =
    { _, _, _, _ -> },
  onStopMemorizationRange: () -> Unit = {},
  onDownloadSurahTafsir: (surahNumber: Int, source: TafsirSource) -> Unit = { _, _ -> },
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val view = LocalView.current
  DisposableEffect(view) {
    view.keepScreenOn = true
    onDispose { view.keepScreenOn = false }
  }

  val reader = uiState.surahReader
  val isDone = uiState.persisted.completedSurahs.contains(surahMeta.number)
  val mushafPageMode = uiState.persisted.mushafPageMode
  val tajweedEnabled = uiState.persisted.tajweedColorsEnabled
  val currentPageNumber =
    (reader.pageNumber ?: QuranMushafIndex.findPageForVerse(surahMeta.number, 1)).coerceIn(1, 604)
  val pageEntry = remember(currentPageNumber) { QuranMushafIndex.getPageEntry(currentPageNumber) }
  val listState = rememberLazyListState()

  val coroutineScope = rememberCoroutineScope()
  var showSettingsSheet by remember { mutableStateOf(false) }
  var showReciterSheet by remember { mutableStateOf(false) }
  var showJumpSheet by remember { mutableStateOf(false) }
  var showRangeSheet by remember { mutableStateOf(false) }
  var showInSurahSearchSheet by remember { mutableStateOf(false) }
  var focusBarsHidden by remember { mutableStateOf(false) }
  var memorizationMode by remember(surahMeta.number, currentPageNumber) { mutableStateOf(false) }
  var autoScrollEnabled by remember(surahMeta.number, currentPageNumber) { mutableStateOf(false) }
  var autoScrollSpeed by remember { mutableIntStateOf(1) }
  var revealedVerses by remember(surahMeta.number, currentPageNumber) { mutableStateOf(emptySet<String>()) }
  var selectedVerseForDock by remember(surahMeta.number, currentPageNumber) { mutableStateOf<QuranVerse?>(null) }

  // Cached pages map for flicker-free RTL HorizontalPager swiping across 1..604
  val pageCache = remember { mutableStateMapOf<Int, List<QuranVerse>>() }
  LaunchedEffect(reader.pageNumber, reader.verses, reader.isPageViewActive) {
    val p = reader.pageNumber
    if (reader.isPageViewActive && p != null && reader.verses.isNotEmpty()) {
      pageCache[p] = reader.verses
    }
  }

  LaunchedEffect(autoScrollEnabled, autoScrollSpeed) {
    if (!autoScrollEnabled) return@LaunchedEffect
    while (autoScrollEnabled) {
      if (!listState.canScrollForward) {
        autoScrollEnabled = false
        break
      }
      val stepPx =
        when (autoScrollSpeed) {
          3 -> 4.2f
          2 -> 2.4f
          else -> 1.25f
        }
      listState.animateScrollBy(stepPx)
      kotlinx.coroutines.delay(40L)
    }
  }

  val isAudioPlayingThisSurah =
    uiState.audioState.isPlaying && uiState.audioState.title.contains(surahMeta.arabicName)

  val activeRecitedVerseInView =
    remember(
      uiState.activeRecitedVerseKey,
      uiState.audioState.isVisible,
      uiState.audioState.isLiveStream,
      surahMeta.number,
      reader.verses,
    ) {
      val key = uiState.activeRecitedVerseKey ?: return@remember null
      if (uiState.audioState.isLiveStream || !uiState.audioState.isVisible) return@remember null
      val chapterNum = key.substringBefore(':').toIntOrNull()
      if (chapterNum == surahMeta.number || reader.verses.any { it.chapter == chapterNum }) {
        key
      } else {
        null
      }
    }

  val activeVerseKey =
    remember(
      activeRecitedVerseInView,
      uiState.audioState.title,
      uiState.audioState.isPlaying,
      selectedVerseForDock,
      reader.highlightedVerseKey,
      reader.verses,
    ) {
      if (
        activeRecitedVerseInView != null &&
          (uiState.audioState.isPlaying || reader.highlightedVerseKey == null)
      ) {
        activeRecitedVerseInView
      } else {
        val playingMatch =
          if (uiState.audioState.isPlaying) {
            reader.verses.firstOrNull { v ->
              val vSurah = SurahCatalog.find(v.chapter).arabicName
              uiState.audioState.title.contains(vSurah) &&
                uiState.audioState.title.contains("آية ${v.verse}")
            }
          } else null
        playingMatch?.let { "${it.chapter}:${it.verse}" }
          ?: selectedVerseForDock?.let { "${it.chapter}:${it.verse}" }
          ?: reader.highlightedVerseKey
      }
    }

  val isDarkTheme =
    when (uiState.persisted.themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val paper =
    remember(uiState.persisted.mushafPaperTheme, isDarkTheme) {
      MushafPaperTheme.resolve(uiState.persisted.mushafPaperTheme, isDarkTheme)
    }

  val activeMoshafId = uiState.persisted.selectedMoshafId
  val downloadKey = "${activeMoshafId}_${surahMeta.number}"
  val isDownloaded = uiState.surahDownloads.downloadedKeys.contains(downloadKey)
  val isDownloading = uiState.surahDownloads.downloadingKey == downloadKey

  val activeReciter =
    uiState.radioDirectory.reciters.firstOrNull { it.id == uiState.persisted.selectedReciterId }
      ?: uiState.radioDirectory.reciters.firstOrNull()

  val primaryDockVerse = selectedVerseForDock ?: reader.verses.firstOrNull()
  val isPrimaryBookmarked =
    primaryDockVerse?.let { uiState.persisted.bookmarkedAyahs.contains("${it.chapter}:${it.verse}") } == true

  // Full-Surah real Madinah Mushaf page chunks when browsing by Surah
  val realSurahPages =
    remember(reader.verses, reader.isPageViewActive) {
      if (!reader.isPageViewActive && reader.verses.isNotEmpty()) {
        val byPage = LinkedHashMap<Int, MutableList<QuranVerse>>()
        for (v in reader.verses) {
          val realPage = QuranMushafIndex.findPageForVerse(v.chapter, v.verse)
          byPage.getOrPut(realPage) { ArrayList() }.add(v)
        }
        byPage.entries.map { (p, list) ->
          RealMushafPageChunk(pageNumber = p, groups = groupVersesBySurah(list))
        }
      } else {
        emptyList()
      }
    }

  Box(
    modifier = Modifier.fillMaxSize().background(paper.pageBg),
    contentAlignment = Alignment.TopCenter,
  ) {
    // Authentic Corner & Side Arabesque Filigree (matches Reference Images #1 & #2)
    MushafCornerArabesqueBackground(
      accentColor = paper.outerFrame.copy(alpha = if (paper.isDark) 0.24f else 0.30f),
      modifier = Modifier.fillMaxSize(),
    )

    Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
      // Top Floating Pill Bar (Reference Images #1 & #2)
      AnimatedVisibility(
        visible = !focusBarsHidden,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
      ) {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = paper.barBg,
          tonalElevation = 2.dp,
          shadowElevation = 4.dp,
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp)
              .border(1.dp, paper.outerFrame.copy(alpha = 0.42f), RoundedCornerShape(22.dp)),
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
              ) {
                IconButton(
                  onClick = onBack,
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("surah_back_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back_button_desc),
                    tint = paper.goldAccent,
                  )
                }
                Column(
                  modifier =
                    Modifier.clip(RoundedCornerShape(10.dp))
                      .clickable { showJumpSheet = true }
                      .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                  Text(
                    text = "سورة ${surahMeta.arabicName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = paper.ink,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                  )
                  Text(
                    text =
                      "الجزء ${toArabicDigits(pageEntry.juz)} • ${toArabicDigits(surahMeta.ayahCount)} آيات • ${if (surahMeta.isMakki) "مكية" else "مدنية"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = paper.mutedInk,
                    maxLines = 1,
                  )
                }
              }

              // Exact 3 icons on the left (RTL end): Bookmark, Search, Settings
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = {
                    val v = primaryDockVerse
                    if (v != null) {
                      onToggleBookmark(v.chapter, v.verse)
                      onShowMessage(
                        if (isPrimaryBookmarked) "تمت إزالة العلامة من الآية ${toArabicDigits(v.verse)}"
                        else "تم حفظ الآية ${toArabicDigits(v.verse)} من سورة ${SurahCatalog.find(v.chapter).arabicName}"
                      )
                    }
                  },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("top_bookmark_btn"),
                ) {
                  Icon(
                    imageVector =
                      if (isPrimaryBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "حفظ علامة",
                    tint = if (isPrimaryBookmarked) paper.goldAccent else paper.ink.copy(alpha = 0.78f),
                  )
                }

                IconButton(
                  onClick = { showInSurahSearchSheet = true },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("top_mushaf_search_btn"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "البحث في السورة والمصحف",
                    tint = paper.ink.copy(alpha = 0.78f),
                  )
                }

                IconButton(
                  onClick = { focusBarsHidden = true },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("immersive_mode_toggle"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Fullscreen,
                    contentDescription = "وضع القراءة الصافي",
                    tint = paper.ink.copy(alpha = 0.78f),
                  )
                }

                IconButton(
                  onClick = { showSettingsSheet = true },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("reader_settings_btn"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "إعدادات القراءة",
                    tint = paper.ink.copy(alpha = 0.78f),
                  )
                }
              }
            }

            if (isDownloading) {
              LinearProgressIndicator(
                progress = { uiState.surahDownloads.progress },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = paper.goldAccent,
              )
            }
          }
        }
      }

      // Main Reader Content Area
      Box(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
            ) {
              focusBarsHidden = !focusBarsHidden
            }
      ) {
        when {
          reader.isLoading && (!reader.isPageViewActive || pageCache[currentPageNumber].isNullOrEmpty()) -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                CircularProgressIndicator(color = paper.goldAccent)
                Text(
                  text = stringResource(R.string.loading_surah),
                  style = MaterialTheme.typography.bodyLarge,
                  color = paper.ink,
                )
              }
            }
          }

          reader.errorMessage != null -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = reader.errorMessage,
                  style = MaterialTheme.typography.bodyLarge,
                  color = paper.ink,
                  textAlign = TextAlign.Center,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Button(
                    onClick = onRetry,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.retry_load))
                  }
                  OutlinedButton(
                    onClick = { onSelectRiwayah(QuranRiwayah.HAFS_UTHMANI) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Text("قراءة حفص أوفلاين")
                  }
                }
              }
            }
          }

          reader.isPageViewActive && mushafPageMode -> {
            // RTL HorizontalPager (Swipe right/left between all 604 Madinah Mushaf pages!)
            val pagerState =
              rememberPagerState(
                initialPage = (currentPageNumber - 1).coerceIn(0, 603),
                pageCount = { 604 },
              )

            LaunchedEffect(currentPageNumber) {
              val targetIdx = (currentPageNumber - 1).coerceIn(0, 603)
              if (pagerState.currentPage != targetIdx) {
                pagerState.scrollToPage(targetIdx)
              }
            }

            LaunchedEffect(activeRecitedVerseInView, uiState.audioState.isPlaying) {
              if (!uiState.audioState.isPlaying) return@LaunchedEffect
              val key = activeRecitedVerseInView ?: return@LaunchedEffect
              val sNum = key.substringBefore(':').toIntOrNull() ?: return@LaunchedEffect
              val vNum = key.substringAfter(':').toIntOrNull() ?: return@LaunchedEffect
              val targetIdx = (QuranMushafIndex.findPageForVerse(sNum, vNum) - 1).coerceIn(0, 603)
              if (pagerState.currentPage != targetIdx) {
                pagerState.animateScrollToPage(targetIdx)
              }
            }

            LaunchedEffect(pagerState) {
              snapshotFlow { pagerState.settledPage }
                .distinctUntilChanged()
                .collect { pageIdx ->
                  val newPage = pageIdx + 1
                  if (newPage != currentPageNumber) {
                    onSyncSwipedPage(newPage)
                  }
                  // Preload adjacent pages seamlessly for instant swipe transitions
                  listOf(newPage - 1, newPage, newPage + 1).forEach { adj ->
                    if (adj in 1..604 && pageCache[adj].isNullOrEmpty()) {
                      val loaded = onLoadPageVerses(adj)
                      if (loaded.isNotEmpty()) {
                        pageCache[adj] = loaded
                      }
                    }
                  }
                }
            }

            HorizontalPager(
              state = pagerState,
              modifier = Modifier.fillMaxSize(),
              beyondViewportPageCount = 1,
            ) { pageIdx ->
              val pNum = pageIdx + 1
              val versesForPage =
                pageCache[pNum]
                  ?: if (pNum == reader.pageNumber) reader.verses else emptyList()

              LaunchedEffect(pNum) {
                if (pageCache[pNum].isNullOrEmpty()) {
                  val loaded = onLoadPageVerses(pNum)
                  if (loaded.isNotEmpty()) {
                    pageCache[pNum] = loaded
                  }
                }
              }

              val groups = remember(versesForPage) { groupVersesBySurah(versesForPage) }
              Column(
                modifier =
                  Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .testTag("mushaf_page_$pNum"),
                verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                if (memorizationMode) {
                  MemorizationControlBanner(
                    allRevealed = revealedVerses.size == versesForPage.size && versesForPage.isNotEmpty(),
                    paper = paper,
                    onToggleRevealAll = {
                      revealedVerses =
                        if (revealedVerses.size == versesForPage.size) emptySet()
                        else versesForPage.map { "${it.chapter}:${it.verse}" }.toSet()
                    },
                    onOpenRangeRepeat = { showRangeSheet = true },
                  )
                }

                if (versesForPage.isEmpty()) {
                  Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 72.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    CircularProgressIndicator(color = paper.goldAccent)
                  }
                } else {
                  MushafOpenPageBody(
                    groups = groups,
                    fontSizeSp = uiState.persisted.azkarFontSizeSp,
                    tajweedEnabled = tajweedEnabled,
                    bookmarkedAyahs = uiState.persisted.bookmarkedAyahs,
                    notedAyahs = uiState.persisted.ayahNotes.keys,
                    activeVerseKey = activeVerseKey,
                    paper = paper,
                    memorizationMode = memorizationMode,
                    revealedVerses = revealedVerses,
                    onTapVerse = { verse ->
                      val vKey = "${verse.chapter}:${verse.verse}"
                      selectedVerseForDock = verse
                      if (memorizationMode) {
                        revealedVerses =
                          if (revealedVerses.contains(vKey)) revealedVerses - vKey
                          else revealedVerses + vKey
                      } else {
                        onOpenTafsir(verse)
                      }
                    },
                  )
                }
                Spacer(modifier = Modifier.height(if (focusBarsHidden) 24.dp else 138.dp))
              }
            }
          }

          else -> {
            LaunchedEffect(
              activeRecitedVerseInView,
              uiState.audioState.isPlaying,
              realSurahPages,
              reader.verses,
              mushafPageMode,
              memorizationMode,
            ) {
              if (!uiState.audioState.isPlaying) return@LaunchedEffect
              val key = activeRecitedVerseInView ?: return@LaunchedEffect
              val sNum = key.substringBefore(':').toIntOrNull() ?: return@LaunchedEffect
              val vNum = key.substringAfter(':').toIntOrNull() ?: return@LaunchedEffect
              val memOffset = if (memorizationMode) 1 else 0
              val targetIdx =
                if (mushafPageMode) {
                  val targetPage = QuranMushafIndex.findPageForVerse(sNum, vNum)
                  val chunkIdx = realSurahPages.indexOfFirst { it.pageNumber == targetPage }
                  if (chunkIdx >= 0) memOffset + chunkIdx else -1
                } else {
                  val verseIdx = reader.verses.indexOfFirst { it.chapter == sNum && it.verse == vNum }
                  if (verseIdx >= 0) memOffset + 1 + verseIdx else -1
                }
              if (targetIdx >= 0) {
                val visible = listState.layoutInfo.visibleItemsInfo.any { it.index == targetIdx }
                if (!visible) {
                  listState.animateScrollToItem(targetIdx)
                }
              }
            }

            // Full Surah mode (Mushaf real pages OR Ayah-by-Ayah list)
            LazyColumn(
              state = listState,
              modifier = Modifier.fillMaxSize(),
              contentPadding =
                PaddingValues(
                  start = 18.dp,
                  end = 18.dp,
                  top = 6.dp,
                  bottom = if (focusBarsHidden) 24.dp else 142.dp,
                ),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              if (memorizationMode) {
                item(key = "mem_banner") {
                  MemorizationControlBanner(
                    allRevealed = revealedVerses.size == reader.verses.size,
                    paper = paper,
                    onToggleRevealAll = {
                      revealedVerses =
                        if (revealedVerses.size == reader.verses.size) emptySet()
                        else reader.verses.map { "${it.chapter}:${it.verse}" }.toSet()
                    },
                    onOpenRangeRepeat = { showRangeSheet = true },
                  )
                }
              }

              if (mushafPageMode) {
                items(realSurahPages, key = { "surah_real_page_${it.pageNumber}" }) { chunk ->
                  Column(
                    modifier = Modifier.fillMaxWidth().testTag("mushaf_page_${chunk.pageNumber}"),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                  ) {
                    MushafOpenPageBody(
                      groups = chunk.groups,
                      fontSizeSp = uiState.persisted.azkarFontSizeSp,
                      tajweedEnabled = tajweedEnabled,
                      bookmarkedAyahs = uiState.persisted.bookmarkedAyahs,
                      notedAyahs = uiState.persisted.ayahNotes.keys,
                      activeVerseKey = activeVerseKey,
                      paper = paper,
                      memorizationMode = memorizationMode,
                      revealedVerses = revealedVerses,
                      onTapVerse = { verse ->
                        val vKey = "${verse.chapter}:${verse.verse}"
                        selectedVerseForDock = verse
                        if (memorizationMode) {
                          revealedVerses =
                            if (revealedVerses.contains(vKey)) revealedVerses - vKey
                            else revealedVerses + vKey
                        } else {
                          onOpenTafsir(verse)
                        }
                      },
                    )
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = paper.outerFrame.copy(alpha = 0.25f),
                      )
                      Text(
                        text = "صفحة ${toArabicDigits(chunk.pageNumber)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = paper.goldAccent,
                      )
                      HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = paper.outerFrame.copy(alpha = 0.25f),
                      )
                    }
                  }
                }
              } else {
                item(key = "line_mode_banner_${surahMeta.number}") {
                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OpenSurahTitleHeader(
                      surahMeta = surahMeta,
                      verseRange = "١ — ${toArabicDigits(surahMeta.ayahCount)} آيات",
                      paper = paper,
                    )
                    if (surahMeta.number != 1 && surahMeta.number != 9) {
                      OrnamentalWingedBasmalaBanner(
                        paper = paper,
                        fontSizeSp = uiState.persisted.azkarFontSizeSp + 2,
                      )
                    }
                  }
                }
                items(reader.verses, key = { "${it.chapter}_${it.verse}" }) { verse ->
                  val vKey = "${verse.chapter}:${verse.verse}"
                  val vSurah = SurahCatalog.find(verse.chapter)
                  val isBookmarked = uiState.persisted.bookmarkedAyahs.contains(vKey)
                  val noteText = uiState.persisted.ayahNotes[vKey].orEmpty()
                  val isHidden = memorizationMode && !revealedVerses.contains(vKey)
                  VerseLineByLineCard(
                    verse = verse,
                    surahName = vSurah.arabicName,
                    fontSizeSp = uiState.persisted.azkarFontSizeSp,
                    tajweedEnabled = tajweedEnabled,
                    isBookmarked = isBookmarked,
                    hasNote = noteText.isNotBlank(),
                    isHighlighted = vKey == activeVerseKey,
                    isHidden = isHidden,
                    paper = paper,
                    onOpenTafsir = {
                      selectedVerseForDock = verse
                      if (memorizationMode && isHidden) {
                        revealedVerses = revealedVerses + vKey
                      } else {
                        onOpenTafsir(verse)
                      }
                    },
                    onToggleBookmark = { onToggleBookmark(verse.chapter, verse.verse) },
                    onShareCard = {
                      IslamicCardGenerator.shareCard(
                        context = context,
                        title = "آية كريمة",
                        mainText = "﴿ ${verse.text} ﴾",
                        sourceText = "سورة ${vSurah.arabicName} • الآية ${toArabicDigits(verse.verse)}",
                      )
                    },
                  )
                }
              }
            }
          }
        }

        // Restore bars small floating chip when user is in Full-Screen Focus mode
        if (focusBarsHidden) {
          Surface(
            shape = RoundedCornerShape(50),
            color = paper.barBg.copy(alpha = 0.92f),
            shadowElevation = 4.dp,
            modifier =
              Modifier.align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .border(1.dp, paper.outerFrame.copy(alpha = 0.45f), RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .clickable { focusBarsHidden = false }
                .testTag("immersive_restore_pill"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Fullscreen,
                contentDescription = "إظهار الأشرطة",
                tint = paper.goldAccent,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "صفحة ${toArabicDigits(currentPageNumber)} • اضغط لإظهار القوائم",
                style = MaterialTheme.typography.labelMedium,
                color = paper.ink,
              )
            }
          }
        }

        // Bottom Progress Strip + Clean 4-Action Floating Pill Dock (Reference Images #1 & #2)
        val dockVerse = primaryDockVerse
        val currentSurahLastVerse =
          reader.verses.lastOrNull { it.chapter == surahMeta.number }?.verse
            ?: if (reader.isPageViewActive) pageEntry.verse else surahMeta.ayahCount
        val progressRatio =
          (currentSurahLastVerse.toFloat() / surahMeta.ayahCount.coerceAtLeast(1).toFloat())
            .coerceIn(0.03f, 1f)

        androidx.compose.animation.AnimatedVisibility(
          visible = !focusBarsHidden,
          enter = slideInVertically { it } + fadeIn(),
          exit = slideOutVertically { it } + fadeOut(),
          modifier = Modifier.align(Alignment.BottomCenter),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            // Optional active status pills (Auto-Scroll / Tawkid Range Repeat)
            if (autoScrollEnabled) {
              Surface(
                shape = RoundedCornerShape(50),
                color = RoyalEmeraldDeep.copy(alpha = 0.94f),
                modifier = Modifier.border(1.dp, GoldBright.copy(alpha = 0.65f), RoundedCornerShape(50)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = "تمرير تلقائي",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                  )
                  listOf(1, 2, 3).forEach { spd ->
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = if (autoScrollSpeed == spd) GoldBright else Color(0x22FFFFFF),
                      modifier =
                        Modifier.clip(RoundedCornerShape(50))
                          .clickable { autoScrollSpeed = spd },
                    ) {
                      Text(
                        text = "${toArabicDigits(spd)}x",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (autoScrollSpeed == spd) GoldButtonInk else Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                  }
                  TextButton(
                    onClick = { autoScrollEnabled = false },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                  ) {
                    Text("إيقاف", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFDF8EC))
                  }
                }
              }
            }

            val memState = uiState.memorizationRange
            if (memState.isActive) {
              Surface(
                shape = RoundedCornerShape(50),
                color = RoyalEmeraldDeep.copy(alpha = 0.95f),
                modifier = Modifier.border(1.dp, GoldBright.copy(alpha = 0.7f), RoundedCornerShape(50)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    Icons.Filled.Repeat,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text =
                      "تلقين آية ${toArabicDigits(memState.currentVerse)} (${toArabicDigits(memState.currentRepeatIndex)}/${toArabicDigits(memState.repeatPerVerse)})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFDF8EC),
                  )
                  IconButton(
                    onClick = onStopMemorizationRange,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      Icons.Filled.Stop,
                      contentDescription = "إيقاف التلقين",
                      tint = GoldBright,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }

            // Reference Images #1 & #2 Page & Verse Progress Strip
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "الصفحة ${toArabicDigits(currentPageNumber)} الجزء ${toArabicDigits(pageEntry.juz)}",
                style = MaterialTheme.typography.labelSmall,
                color = paper.ink.copy(alpha = 0.85f),
                modifier =
                  Modifier.clip(RoundedCornerShape(8.dp))
                    .clickable { showJumpSheet = true }
                    .padding(vertical = 2.dp),
              )

              Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Text(
                  text = "${toArabicDigits(currentSurahLastVerse)} / ${toArabicDigits(surahMeta.ayahCount)} آية",
                  style = MaterialTheme.typography.labelSmall,
                  color = paper.mutedInk,
                )
                LinearProgressIndicator(
                  progress = { progressRatio },
                  modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)),
                  color = paper.medallionBg,
                  trackColor = paper.outerFrame.copy(alpha = 0.25f),
                )
              }

              // Gold Page Number Pill (tap to jump to any Page/Juz/Hizb)
              Surface(
                shape = RoundedCornerShape(50),
                color = paper.medallionBg,
                modifier =
                  Modifier.clip(RoundedCornerShape(50))
                    .clickable { showJumpSheet = true }
                    .testTag("mushaf_jump_button"),
              ) {
                Text(
                  text = toArabicDigits(currentPageNumber),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = paper.medallionInk,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                )
              }
            }

            // Clean 4-Action Floating Pill Dock (مظهر | ملاحظات | حفظ | تلاوة)
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = paper.barBg.copy(alpha = 0.97f),
              tonalElevation = 4.dp,
              shadowElevation = 6.dp,
              modifier =
                Modifier.fillMaxWidth()
                  .border(1.dp, paper.outerFrame.copy(alpha = 0.42f), RoundedCornerShape(24.dp)),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                ReaderDockActionItem(
                  icon = if (paper.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                  label = "مظهر",
                  tint = paper.goldAccent,
                  labelColor = paper.ink.copy(alpha = 0.85f),
                  isActive = paper.isDark,
                  onClick = {
                    val goDark = !paper.isDark
                    onToggleAppDarkMode(goDark)
                    onSelectPaperTheme(if (goDark) MushafPaperTheme.MIDNIGHT.id else MushafPaperTheme.PARCHMENT.id)
                  },
                  modifier = Modifier.weight(1f).testTag("reader_theme_toggle_btn"),
                )

                ReaderDockActionItem(
                  icon = Icons.Outlined.EditNote,
                  label = "ملاحظات",
                  tint = paper.ink.copy(alpha = 0.85f),
                  labelColor = paper.ink.copy(alpha = 0.85f),
                  isActive = false,
                  onClick = { dockVerse?.let(onOpenTafsir) },
                  modifier = Modifier.weight(1f).testTag("quick_tafsir_btn"),
                )

                ReaderDockActionItem(
                  icon = if (memorizationMode) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                  label = "حفظ",
                  tint = if (memorizationMode) paper.goldAccent else paper.ink.copy(alpha = 0.85f),
                  labelColor = if (memorizationMode) paper.goldAccent else paper.ink.copy(alpha = 0.85f),
                  isActive = memorizationMode,
                  onClick = { memorizationMode = !memorizationMode },
                  modifier = Modifier.weight(1f).testTag("memorization_toggle"),
                )

                ReaderDockActionItem(
                  icon =
                    if (isAudioPlayingThisSurah) Icons.Filled.Pause
                    else Icons.AutoMirrored.Filled.VolumeUp,
                  label = if (isAudioPlayingThisSurah) "إيقاف" else "تلاوة",
                  tint = if (isAudioPlayingThisSurah) paper.goldAccent else paper.ink.copy(alpha = 0.85f),
                  labelColor =
                    if (isAudioPlayingThisSurah) paper.goldAccent else paper.ink.copy(alpha = 0.85f),
                  isActive = isAudioPlayingThisSurah,
                  onClick = onPlaySurah,
                  modifier = Modifier.weight(1f).testTag("play_surah_button"),
                )
              }
            }
          }
        }
      }
    }
  }

  // Reading Settings Bottom Sheet (Contains all power tools cleanly organized)
  if (showSettingsSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showSettingsSheet = false },
      sheetState = sheetState,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "إعدادات القراءة والمصحف",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )

        // Reading Mode (Page Mushaf vs Line-by-Line)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = mushafPageMode,
            onClick = { onToggleMushafMode(true) },
            leadingIcon = {
              Icon(Icons.Filled.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
            },
            label = { Text("صفحة المصحف") },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("mushaf_mode_toggle"),
          )
          FilterChip(
            selected = !mushafPageMode,
            onClick = { onToggleMushafMode(false) },
            leadingIcon = {
              Icon(
                Icons.AutoMirrored.Filled.FormatListBulleted,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
            label = { Text("آية بآية") },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          )
        }

        // Font Size & Quick Page Navigation
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "حجم الخط (${toArabicDigits(uiState.persisted.azkarFontSizeSp)})",
            style = MaterialTheme.typography.titleSmall,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { onFontSizeChange(uiState.persisted.azkarFontSizeSp - 2) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Remove, contentDescription = "تصغير الخط", modifier = Modifier.size(18.dp))
            }
            OutlinedButton(
              onClick = { onFontSizeChange(uiState.persisted.azkarFontSizeSp + 2) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Add, contentDescription = "تكبير الخط", modifier = Modifier.size(18.dp))
            }
          }
        }

        // Paper Theme Selector (including Auto, Parchment, Midnight Navy, Ivory, Emerald, OLED)
        Text(text = "لون ورق المصحف", style = MaterialTheme.typography.titleSmall)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          val paperOptions =
            listOf(
              Triple("auto", "تلقائي", if (isDarkTheme) MushafPaperTheme.MIDNIGHT else MushafPaperTheme.PARCHMENT),
              Triple(MushafPaperTheme.PARCHMENT.id, MushafPaperTheme.PARCHMENT.arabicTitle, MushafPaperTheme.PARCHMENT),
              Triple(MushafPaperTheme.MIDNIGHT.id, MushafPaperTheme.MIDNIGHT.arabicTitle, MushafPaperTheme.MIDNIGHT),
              Triple(MushafPaperTheme.IVORY.id, MushafPaperTheme.IVORY.arabicTitle, MushafPaperTheme.IVORY),
              Triple(MushafPaperTheme.EMERALD.id, MushafPaperTheme.EMERALD.arabicTitle, MushafPaperTheme.EMERALD),
              Triple(MushafPaperTheme.OLED.id, MushafPaperTheme.OLED.arabicTitle, MushafPaperTheme.OLED),
            )
          paperOptions.forEach { (optionId, label, previewTheme) ->
            val selected =
              if (optionId == "auto") uiState.persisted.mushafPaperTheme == "auto"
              else uiState.persisted.mushafPaperTheme == optionId
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
              modifier =
                Modifier.clip(MaterialTheme.shapes.small)
                  .clickable { onSelectPaperTheme(optionId) }
                  .padding(horizontal = 4.dp, vertical = 4.dp)
                  .testTag("paper_theme_$optionId"),
            ) {
              Box(
                modifier =
                  Modifier.size(40.dp)
                    .clip(CircleShape)
                    .background(previewTheme.pageBg)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline,
                      shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = if (optionId == "auto") "ت" else "أ",
                  style = MaterialTheme.typography.titleSmall,
                  color = previewTheme.ink,
                )
              }
              Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
              )
            }
          }
        }

        // Tajweed Colors toggle
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = "ألوان أحكام التجويد", style = MaterialTheme.typography.titleSmall)
            Text(
              text = "تمييز المدود والغنة والقلقلة وألف الوصل",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = tajweedEnabled,
            onCheckedChange = onToggleTajweedColors,
            modifier = Modifier.testTag("tajweed_colors_switch"),
          )
        }

        // Memorization & Auto-Scroll toggles
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = "وضع الحفظ والمراجعة", style = MaterialTheme.typography.titleSmall)
            Text(
              text = "يُخفي الآيات لتختبر حفظك بالضغط على كل آية",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(checked = memorizationMode, onCheckedChange = { memorizationMode = it })
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = "التمرير التلقائي الهادئ", style = MaterialTheme.typography.titleSmall)
            Text(
              text = "يحرّك الصفحة تلقائياً أثناء القراءة",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = autoScrollEnabled,
            onCheckedChange = { autoScrollEnabled = it },
            modifier = Modifier.testTag("quran_autoscroll_btn"),
          )
        }

        // Quick Tools Row: Jump, Repeat Range, Mark Completed
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              showSettingsSheet = false
              showJumpSheet = true
            },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Filled.ViewCarousel, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("صفحة/جزء", maxLines = 1)
          }
          OutlinedButton(
            onClick = {
              showSettingsSheet = false
              showRangeSheet = true
            },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("quran_memorization_range_btn"),
          ) {
            Icon(Icons.Filled.Repeat, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("تلقين مقطع", maxLines = 1)
          }
          OutlinedButton(
            onClick = onToggleCompleted,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("toggle_surah_done"),
          ) {
            Icon(
              Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isDone) "مكتملة" else "إتمام", maxLines = 1)
          }
        }

        // Prev / Next Page or Surah Navigation Strip
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val canPrev = if (reader.isPageViewActive) currentPageNumber > 1 else surahMeta.number > 1
          val canNext = if (reader.isPageViewActive) currentPageNumber < 604 else surahMeta.number < 114
          OutlinedButton(
            onClick = {
              showSettingsSheet = false
              if (reader.isPageViewActive) onNavigatePage(currentPageNumber - 1)
              else onNavigateSurah(surahMeta.number - 1)
            },
            enabled = canPrev,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            Text(if (reader.isPageViewActive) "الصفحة السابقة" else "السورة السابقة")
          }
          OutlinedButton(
            onClick = {
              showSettingsSheet = false
              if (reader.isPageViewActive) onNavigatePage(currentPageNumber + 1)
              else onNavigateSurah(surahMeta.number + 1)
            },
            enabled = canNext,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Text(if (reader.isPageViewActive) "الصفحة التالية" else "السورة التالية")
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
          }
        }

        HorizontalDivider()

        Text(text = "الرواية القرآنية", style = MaterialTheme.typography.titleSmall)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QuranRiwayah.entries.forEach { riwayah ->
            FilterChip(
              selected = uiState.persisted.selectedRiwayah == riwayah,
              onClick = { onSelectRiwayah(riwayah) },
              label = { Text(riwayah.arabicName) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            )
          }
        }

        HorizontalDivider()

        Text(
          text = "التلاوة الصوتية (${activeReciter?.name ?: "القارئ المختار"})",
          style = MaterialTheme.typography.titleSmall,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              showSettingsSheet = false
              showReciterSheet = true
            },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("choose_reciter_btn"),
          ) {
            Icon(
              imageVector = Icons.Filled.RecordVoiceOver,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.select_reciter_label))
          }

          OutlinedButton(
            onClick = {
              if (isDownloaded) onDeleteDownloadedSurah() else onDownloadSurah()
            },
            enabled = !isDownloading,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("download_surah_btn"),
          ) {
            Icon(
              imageVector =
                if (isDownloaded) Icons.Filled.DeleteOutline else Icons.Filled.CloudDownload,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              when {
                isDownloading -> "جاري التحميل..."
                isDownloaded -> "حذف المحمل"
                else -> "حفظ بدون نت"
              }
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  if (showJumpSheet) {
    MushafJumpSheet(
      currentPage = currentPageNumber,
      onJumpToPage = onNavigatePage,
      onDismiss = { showJumpSheet = false },
    )
  }

  if (showRangeSheet) {
    val firstVisibleVerse = reader.verses.firstOrNull()?.verse ?: 1
    MemorizationRangeSheet(
      surahName = surahMeta.arabicName,
      maxAyah = surahMeta.ayahCount,
      initialFrom = firstVisibleVerse,
      initialTo = (firstVisibleVerse + 4).coerceAtMost(surahMeta.ayahCount),
      initialRepeats = uiState.memorizationRange.repeatPerVerse,
      onStart = { from, to, repeats ->
        onStartMemorizationRange(surahMeta.number, from, to, repeats)
      },
      onDismiss = { showRangeSheet = false },
    )
  }

  val activeTafsir = uiState.activeTafsir
  if (activeTafsir != null) {
    val vKey = "${activeTafsir.verse.chapter}:${activeTafsir.verse.verse}"
    AyahStudySheet(
      activeTafsir = activeTafsir,
      isBookmarked = uiState.persisted.bookmarkedAyahs.contains(vKey),
      existingNote = uiState.persisted.ayahNotes[vKey].orEmpty(),
      selectedAyahReciterId = uiState.persisted.selectedAyahReciterId,
      onSelectTafsirSource = onSwitchTafsirSource,
      onSelectTranslation = onSwitchTranslation,
      onSelectAyahReciter = onSelectAyahReciter,
      onPlayAyah = onPlaySingleAyah,
      onLoopSingleAyah = { repeats ->
        onStartMemorizationRange(
          activeTafsir.verse.chapter,
          activeTafsir.verse.verse,
          activeTafsir.verse.verse,
          repeats,
        )
        onCloseTafsir()
      },
      onSaveNote = onSaveNote,
      onToggleBookmark = onToggleBookmark,
      onDownloadSurahTafsir = onDownloadSurahTafsir,
      onShowMessage = onShowMessage,
      onDismiss = onCloseTafsir,
    )
  }

  if (showInSurahSearchSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var inSurahQuery by remember(surahMeta.number) { mutableStateOf("") }
    var surahVerses by remember(surahMeta.number) {
      mutableStateOf(
        if (!reader.isPageViewActive && reader.verses.isNotEmpty() && reader.verses.first().chapter == surahMeta.number) {
          reader.verses
        } else {
          emptyList()
        }
      )
    }
    var isLoadingVerses by remember(surahMeta.number) { mutableStateOf(surahVerses.isEmpty()) }

    LaunchedEffect(surahMeta.number) {
      if (surahVerses.isEmpty()) {
        isLoadingVerses = true
        val loaded = onLoadSurahVerses(surahMeta.number)
        surahVerses =
          if (loaded.isNotEmpty()) loaded
          else reader.verses.filter { it.chapter == surahMeta.number }
        isLoadingVerses = false
      }
    }

    val cleanQuery = inSurahQuery.trim()
    val normQuery = remember(cleanQuery) { ArabicTextNormalizer.normalizeForSearch(cleanQuery) }
    val matchingVerses =
      remember(surahVerses, cleanQuery, normQuery) {
        if (cleanQuery.isEmpty()) {
          surahVerses
        } else {
          surahVerses.filter { v ->
            val vDigits = toArabicDigits(v.verse)
            v.verse.toString() == cleanQuery ||
              vDigits == cleanQuery ||
              (normQuery.isNotEmpty() && ArabicTextNormalizer.normalizeForSearch(v.text).contains(normQuery))
          }
        }
      }

    ModalBottomSheet(
      onDismissRequest = { showInSurahSearchSheet = false },
      sheetState = sheetState,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "البحث في سورة ${surahMeta.arabicName}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          TextButton(
            onClick = {
              showInSurahSearchSheet = false
              onOpenSearch()
            },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text("كل المصحف")
          }
        }

        OutlinedTextField(
          value = inSurahQuery,
          onValueChange = { inSurahQuery = it },
          placeholder = { Text("ابحث بكلمة أو رقم الآية داخل السورة...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          trailingIcon = {
            if (inSurahQuery.isNotEmpty()) {
              IconButton(
                onClick = { inSurahQuery = "" },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GoldBright,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.fillMaxWidth().testTag("in_surah_search_input"),
        )

        when {
          isLoadingVerses -> {
            Box(
              modifier = Modifier.fillMaxWidth().height(260.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator()
            }
          }
          matchingVerses.isEmpty() -> {
            Box(
              modifier = Modifier.fillMaxWidth().height(220.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.SearchOff,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(34.dp),
                )
                Text(
                  text = "لا توجد آية مطابقة داخل سورة ${surahMeta.arabicName}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
          else -> {
            LazyColumn(
              modifier = Modifier.fillMaxWidth().height(360.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(matchingVerses.take(80), key = { "in_surah_${it.chapter}_${it.verse}" }) { verse ->
                val targetPage = QuranMushafIndex.findPageForVerse(verse.chapter, verse.verse)
                Card(
                  onClick = {
                    showInSurahSearchSheet = false
                    selectedVerseForDock = verse
                    if (reader.isPageViewActive && mushafPageMode) {
                      onOpenAyah(verse.chapter, verse.verse)
                    } else {
                      val memOffset = if (memorizationMode) 1 else 0
                      val idx =
                        if (mushafPageMode) {
                          val chunkIdx = realSurahPages.indexOfFirst { it.pageNumber == targetPage }
                          if (chunkIdx >= 0) memOffset + chunkIdx else -1
                        } else {
                          val vIdx = reader.verses.indexOfFirst { it.chapter == verse.chapter && it.verse == verse.verse }
                          if (vIdx >= 0) memOffset + 1 + vIdx else -1
                        }
                      if (idx >= 0) {
                        coroutineScope.launch { listState.animateScrollToItem(idx) }
                      } else {
                        onOpenAyah(verse.chapter, verse.verse)
                      }
                    }
                  },
                  colors =
                    CardDefaults.cardColors(
                      containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = "﴿ ${verse.text} ﴾",
                      style = quranTextStyle(18),
                      maxLines = 3,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(
                        text = "آية ${toArabicDigits(verse.verse)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                      )
                      Text(
                        text = "صفحة ${toArabicDigits(targetPage)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
      }
    }
  }

  if (showReciterSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var reciterSearchQuery by remember { mutableStateOf("") }
    val normalizedReciterQuery =
      remember(reciterSearchQuery) { ArabicTextNormalizer.normalizeForSearch(reciterSearchQuery) }
    val filteredReciterEntries =
      remember(uiState.radioDirectory.reciters, surahMeta.number, normalizedReciterQuery) {
        uiState.radioDirectory.reciters.mapNotNull { reciter ->
          val availableMoshafs =
            reciter.moshafs.filter { it.availableSurahs.contains(surahMeta.number) }
          if (availableMoshafs.isEmpty()) return@mapNotNull null
          if (normalizedReciterQuery.isEmpty()) {
            reciter to availableMoshafs
          } else {
            val reciterMatches =
              ArabicTextNormalizer.normalizeForSearch(reciter.name).contains(normalizedReciterQuery)
            val matchingMoshafs =
              availableMoshafs.filter {
                ArabicTextNormalizer.normalizeForSearch(it.name).contains(normalizedReciterQuery)
              }
            when {
              reciterMatches -> reciter to availableMoshafs
              matchingMoshafs.isNotEmpty() -> reciter to matchingMoshafs
              else -> null
            }
          }
        }
      }

    ModalBottomSheet(
      onDismissRequest = { showReciterSheet = false },
      sheetState = sheetState,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "اختر القارئ والرواية للاستماع",
          style = MaterialTheme.typography.titleLarge,
        )
        OutlinedTextField(
          value = reciterSearchQuery,
          onValueChange = { reciterSearchQuery = it },
          placeholder = { Text("ابحث باسم القارئ أو الرواية...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          trailingIcon = {
            if (reciterSearchQuery.isNotEmpty()) {
              IconButton(
                onClick = { reciterSearchQuery = "" },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GoldBright,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.fillMaxWidth().testTag("reciter_sheet_search_input"),
        )
        if (filteredReciterEntries.isEmpty()) {
          Box(
            modifier = Modifier.fillMaxWidth().height(260.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(34.dp),
              )
              Text(
                text = "لا يوجد قارئ أو رواية مطابقة للبحث",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().height(360.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(filteredReciterEntries, key = { it.first.id }) { (reciter, availableMoshafs) ->
              Card(
                colors =
                  CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                  ),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(text = reciter.name, style = MaterialTheme.typography.titleMedium)
                  availableMoshafs.forEach { moshaf ->
                    Surface(
                      shape = MaterialTheme.shapes.small,
                      color = MaterialTheme.colorScheme.surface,
                      modifier =
                        Modifier.fillMaxWidth()
                          .minimumInteractiveComponentSize()
                          .clip(MaterialTheme.shapes.small)
                          .clickable {
                            onPlaySurahWithReciter(surahMeta.number, reciter, moshaf)
                            showReciterSheet = false
                          },
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Text(text = moshaf.name, style = MaterialTheme.typography.bodyMedium)
                        Icon(
                          imageVector = Icons.Filled.PlayArrow,
                          contentDescription = moshaf.name,
                          tint = MaterialTheme.colorScheme.primary,
                        )
                      }
                    }
                  }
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
private fun ReaderDockActionItem(
  icon: ImageVector,
  label: String,
  tint: Color,
  labelColor: Color,
  isActive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(21.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
      color = labelColor,
      maxLines = 1,
    )
  }
}

@Composable
private fun MemorizationControlBanner(
  allRevealed: Boolean,
  paper: MushafPaperTheme,
  onToggleRevealAll: () -> Unit,
  onOpenRangeRepeat: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = paper.goldAccent.copy(alpha = 0.14f),
    modifier =
      Modifier.fillMaxWidth().border(1.dp, paper.outerFrame.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "وضع الحفظ: اضغط على الآية لكشفها",
        style = MaterialTheme.typography.labelMedium,
        color = paper.ink,
        modifier = Modifier.weight(1f),
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onOpenRangeRepeat) {
          Icon(
            imageVector = Icons.Filled.Repeat,
            contentDescription = null,
            tint = paper.goldAccent,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("تلقين", color = paper.goldAccent, style = MaterialTheme.typography.labelMedium)
        }
        TextButton(onClick = onToggleRevealAll) {
          Text(
            if (allRevealed) "إخفاء الكل" else "كشف الكل",
            color = paper.goldAccent,
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }
  }
}

private fun groupVersesBySurah(verses: List<QuranVerse>): List<MushafVerseGroup> {
  val groups = ArrayList<MushafVerseGroup>()
  var currentList = ArrayList<QuranVerse>()
  var currentCh = -1
  for (v in verses) {
    if (v.chapter != currentCh) {
      if (currentList.isNotEmpty()) {
        val meta = SurahCatalog.find(currentCh)
        groups.add(MushafVerseGroup(meta, currentList, currentList.first().verse == 1))
      }
      currentList = ArrayList()
      currentList.add(v)
      currentCh = v.chapter
    } else {
      currentList.add(v)
    }
  }
  if (currentList.isNotEmpty()) {
    val meta = SurahCatalog.find(currentCh)
    groups.add(MushafVerseGroup(meta, currentList, currentList.first().verse == 1))
  }
  return groups
}

@Composable
private fun MushafOpenPageBody(
  groups: List<MushafVerseGroup>,
  fontSizeSp: Int,
  tajweedEnabled: Boolean,
  bookmarkedAyahs: Set<String>,
  notedAyahs: Set<String>,
  activeVerseKey: String?,
  paper: MushafPaperTheme,
  memorizationMode: Boolean,
  revealedVerses: Set<String>,
  onTapVerse: (QuranVerse) -> Unit,
) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(paper.pageBg)
        .border(1.4.dp, paper.outerFrame.copy(alpha = 0.72f), RoundedCornerShape(20.dp))
        .padding(4.dp)
        .border(0.75.dp, paper.goldAccent.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
        .padding(horizontal = 12.dp, vertical = 12.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      groups.forEachIndexed { idx, group ->
        if (idx > 0) {
          MushafOrnamentalCenterDivider(accentColor = paper.outerFrame)
        }

        if (group.startsAtVerseOne) {
          val firstV = group.verses.firstOrNull()?.verse ?: 1
          val lastV = group.verses.lastOrNull()?.verse ?: group.surahMeta.ayahCount
          val rangeLabel =
            if (firstV == 1 && lastV == group.surahMeta.ayahCount) {
              "١ — ${toArabicDigits(lastV)} آيات"
            } else {
              "من الآية ${toArabicDigits(firstV)} إلى الآية ${toArabicDigits(lastV)}"
            }

          OpenSurahTitleHeader(
            surahMeta = group.surahMeta,
            verseRange = rangeLabel,
            paper = paper,
          )

          if (group.surahMeta.number != 1 && group.surahMeta.number != 9) {
            OrnamentalWingedBasmalaBanner(paper = paper, fontSizeSp = fontSizeSp + 2)
          }
        }

        MushafVerseFlowText(
          verses = group.verses,
          fontSizeSp = fontSizeSp,
          tajweedEnabled = tajweedEnabled,
          bookmarkedAyahs = bookmarkedAyahs,
          notedAyahs = notedAyahs,
          activeVerseKey = activeVerseKey,
          paper = paper,
          memorizationMode = memorizationMode,
          revealedVerses = revealedVerses,
          onTapVerse = onTapVerse,
        )
      }
    }
  }
}

@Composable
private fun MushafVerseFlowText(
  verses: List<QuranVerse>,
  fontSizeSp: Int,
  tajweedEnabled: Boolean,
  bookmarkedAyahs: Set<String>,
  notedAyahs: Set<String>,
  activeVerseKey: String?,
  paper: MushafPaperTheme,
  memorizationMode: Boolean,
  revealedVerses: Set<String>,
  onTapVerse: (QuranVerse) -> Unit,
) {
  val bookmarkBg = paper.goldAccent.copy(alpha = 0.18f)
  val activeBg = paper.goldAccent.copy(alpha = 0.30f)
  val noteBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
  val baseStyle = quranTextStyle(fontSizeSp).copy(lineHeight = (fontSizeSp * 2.08f).sp)
  val badgeSizeSp = (fontSizeSp * 1.18f).sp

  val inlineContent =
    remember(verses, badgeSizeSp, paper) {
      verses.associate { verse ->
        val id = "ayah_badge_${verse.chapter}_${verse.verse}"
        id to
          InlineTextContent(
            placeholder =
              Placeholder(
                width = badgeSizeSp,
                height = badgeSizeSp,
                placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
              )
          ) {
            AyahGoldMedallion(
              number = verse.verse,
              paper = paper,
              fontSizeSp = (fontSizeSp * 0.56f).toInt().coerceIn(10, 18),
            )
          }
      }
    }

  val annotatedPage =
    remember(
      verses,
      bookmarkedAyahs,
      notedAyahs,
      activeVerseKey,
      paper,
      memorizationMode,
      revealedVerses,
      fontSizeSp,
      tajweedEnabled,
    ) {
      buildAnnotatedString {
        verses.forEachIndexed { index, verse ->
          val vKey = "${verse.chapter}:${verse.verse}"
          val isBookmarked = bookmarkedAyahs.contains(vKey)
          val hasNote = notedAyahs.contains(vKey)
          val isActive = vKey == activeVerseKey
          val hidden = memorizationMode && !revealedVerses.contains(vKey)
          val hasSajdah = verse.text.contains('۩')
          val link =
            LinkAnnotation.Clickable(
              tag = "ayah_${verse.chapter}_${verse.verse}",
              styles =
                TextLinkStyles(
                  style =
                    SpanStyle(
                      color = if (hidden) paper.goldAccent.copy(alpha = 0.55f) else paper.ink,
                      textDecoration = TextDecoration.None,
                      background =
                        when {
                          hidden -> paper.goldAccent.copy(alpha = 0.10f)
                          isActive -> activeBg
                          isBookmarked -> bookmarkBg
                          hasNote -> noteBg
                          else -> Color.Transparent
                        },
                    )
                ),
              linkInteractionListener = { onTapVerse(verse) },
            )
          withLink(link) {
            if (hidden) {
              append(" ••• اضغط للكشف ••• ")
            } else if (tajweedEnabled) {
              appendTajweedStyledText(verse.text, paper)
            } else {
              appendStyledQuranWithSajdah(verse.text, paper)
            }
            if (hasSajdah && !hidden) {
              withStyle(
                SpanStyle(
                  color = paper.goldAccent,
                  fontWeight = FontWeight.Bold,
                  fontSize = (fontSizeSp * 0.65f).sp,
                )
              ) {
                append(" (سجدة)")
              }
            }
            append(" ")
            appendInlineContent("ayah_badge_${verse.chapter}_${verse.verse}", "﴿${toArabicDigits(verse.verse)}﴾")
          }
          if (index < verses.lastIndex) {
            append("  ")
          }
        }
      }
    }

  Text(
    text = annotatedPage,
    inlineContent = inlineContent,
    style = baseStyle,
    textAlign = TextAlign.Center,
    modifier = Modifier.fillMaxWidth(),
  )
}

@Composable
private fun AyahGoldMedallion(
  number: Int,
  paper: MushafPaperTheme,
  fontSizeSp: Int,
) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .padding(1.dp)
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            listOf(
              paper.medallionBg.copy(alpha = 0.96f),
              paper.goldAccent.copy(alpha = 0.85f),
            )
          )
        )
        .border(0.8.dp, paper.outerFrame.copy(alpha = 0.7f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = toArabicDigits(number),
      fontSize = fontSizeSp.sp,
      fontWeight = FontWeight.Bold,
      color = paper.medallionInk,
      lineHeight = fontSizeSp.sp,
      textAlign = TextAlign.Center,
    )
  }
}

private fun AnnotatedString.Builder.appendStyledQuranWithSajdah(
  text: String,
  paper: MushafPaperTheme,
) {
  val sajdahIdx = text.indexOf('۩')
  if (sajdahIdx < 0) {
    append(text)
    return
  }
  append(text.substring(0, sajdahIdx))
  withStyle(SpanStyle(color = paper.goldAccent, fontWeight = FontWeight.Bold)) {
    append("۩")
  }
  if (sajdahIdx + 1 < text.length) {
    append(text.substring(sajdahIdx + 1))
  }
}

private fun AnnotatedString.Builder.appendTajweedStyledText(
  text: String,
  paper: MushafPaperTheme,
) {
  val ghunnahColor = if (paper.isDark) Color(0xFF66DFA8) else Color(0xFF107A4F)
  val maddColor = if (paper.isDark) Color(0xFFFF8F8F) else Color(0xFFB33636)
  val qalqalahColor = if (paper.isDark) Color(0xFF6FC2FF) else Color(0xFF196DB2)
  val silentColor = paper.ink.copy(alpha = 0.52f)
  val qalqalahLetters = charArrayOf('ق', 'ط', 'ب', 'ج', 'د')

  var i = 0
  while (i < text.length) {
    val ch = text[i]
    val next = text.getOrNull(i + 1)
    val next2 = text.getOrNull(i + 2)
    val color =
      when {
        ch == '۩' -> paper.goldAccent
        ch == 'ٱ' -> silentColor
        ch == '\u0653' || ch == '\u0670' -> maddColor
        next == '\u0653' || next == '\u0670' -> maddColor
        (ch == 'ن' || ch == 'م') && next == '\u0651' -> ghunnahColor
        ch in qalqalahLetters && next == '\u0652' -> qalqalahColor
        ch == '\u0651' && i > 0 && (text[i - 1] == 'ن' || text[i - 1] == 'م') -> ghunnahColor
        ch == '\u0652' && i > 0 && text[i - 1] in qalqalahLetters -> qalqalahColor
        (ch == 'ا' || ch == 'و' || ch == 'ي') && (next == '\u0653' || next2 == '\u0653') -> maddColor
        else -> null
      }
    if (color != null) {
      withStyle(SpanStyle(color = color)) { append(ch) }
    } else {
      append(ch)
    }
    i++
  }
}

@Composable
private fun OrnamentalWingedBasmalaBanner(
  paper: MushafPaperTheme,
  fontSizeSp: Int,
) {
  Box(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .border(1.dp, paper.outerFrame.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
          .background(
            brush =
              Brush.horizontalGradient(
                listOf(
                  paper.goldAccent.copy(alpha = 0.12f),
                  paper.pageBg,
                  paper.goldAccent.copy(alpha = 0.12f),
                )
              ),
            shape = RoundedCornerShape(14.dp),
          )
          .padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      ArabesqueWingOrnament(color = paper.outerFrame, modifier = Modifier.size(34.dp))
      Text(
        text = stringResource(R.string.bismillah_header),
        style = quranTextStyle(fontSizeSp),
        color = paper.ink,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
      )
      ArabesqueWingOrnament(color = paper.outerFrame, modifier = Modifier.size(34.dp))
    }
  }
}

@Composable
private fun ArabesqueWingOrnament(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.36f
    val diamond =
      Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r, cy)
        lineTo(cx, cy + r)
        lineTo(cx - r, cy)
        close()
      }
    drawPath(diamond, color = color.copy(alpha = 0.25f))
    drawPath(diamond, color = color.copy(alpha = 0.85f), style = Stroke(width = 1.1.dp.toPx()))
    drawCircle(color = color.copy(alpha = 0.7f), radius = r * 0.35f, center = Offset(cx, cy))
  }
}

@Composable
private fun OpenSurahTitleHeader(
  surahMeta: SurahMeta,
  verseRange: String,
  paper: MushafPaperTheme,
) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = "سُورَةُ ${surahMeta.arabicName}",
      style = quranTextStyle(25),
      fontWeight = FontWeight.Bold,
      color = if (paper.isDark) paper.goldAccent else paper.ink,
      textAlign = TextAlign.Center,
    )
    Text(
      text = verseRange,
      style = MaterialTheme.typography.labelMedium,
      color = paper.mutedInk,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun MushafOrnamentalCenterDivider(accentColor: Color) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    HorizontalDivider(modifier = Modifier.weight(1f), color = accentColor.copy(alpha = 0.35f))
    Canvas(modifier = Modifier.size(width = 48.dp, height = 16.dp)) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val r = 5.dp.toPx()
      val centerDiamond =
        Path().apply {
          moveTo(cx, cy - r)
          lineTo(cx + r * 1.3f, cy)
          lineTo(cx, cy + r)
          lineTo(cx - r * 1.3f, cy)
          close()
        }
      drawPath(centerDiamond, color = accentColor.copy(alpha = 0.25f))
      drawPath(centerDiamond, color = accentColor.copy(alpha = 0.85f), style = Stroke(width = 1.dp.toPx()))
      drawCircle(color = accentColor.copy(alpha = 0.65f), radius = 2.dp.toPx(), center = Offset(cx - 14.dp.toPx(), cy))
      drawCircle(color = accentColor.copy(alpha = 0.65f), radius = 2.dp.toPx(), center = Offset(cx + 14.dp.toPx(), cy))
    }
    HorizontalDivider(modifier = Modifier.weight(1f), color = accentColor.copy(alpha = 0.35f))
  }
}

@Composable
private fun MushafCornerArabesqueBackground(
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
    val len = 46.dp.toPx()
    val inset = 8.dp.toPx()

    // Subtle vertical side margin lines like classic manuscript margins
    drawLine(
      color = accentColor.copy(alpha = 0.38f),
      start = Offset(inset, len * 1.4f),
      end = Offset(inset, h - len * 1.4f),
      strokeWidth = 0.7.dp.toPx(),
    )
    drawLine(
      color = accentColor.copy(alpha = 0.38f),
      start = Offset(w - inset, len * 1.4f),
      end = Offset(w - inset, h - len * 1.4f),
      strokeWidth = 0.7.dp.toPx(),
    )

    // Delicate L-brackets + curved floral petals in all 4 outer corners
    val corners =
      listOf(
        Triple(Offset(inset, inset), 1f, 1f),
        Triple(Offset(w - inset, inset), -1f, 1f),
        Triple(Offset(inset, h - inset), 1f, -1f),
        Triple(Offset(w - inset, h - inset), -1f, -1f),
      )
    corners.forEach { (origin, dx, dy) ->
      drawLine(accentColor, origin, Offset(origin.x + len * dx, origin.y), strokeWidth = stroke.width)
      drawLine(accentColor, origin, Offset(origin.x, origin.y + len * dy), strokeWidth = stroke.width)
      val arcPath =
        Path().apply {
          moveTo(origin.x + len * 0.25f * dx, origin.y)
          quadraticTo(
            origin.x + len * 0.45f * dx,
            origin.y + len * 0.45f * dy,
            origin.x,
            origin.y + len * 0.25f * dy,
          )
        }
      drawPath(arcPath, color = accentColor, style = stroke)
      drawCircle(
        color = accentColor.copy(alpha = 0.55f),
        radius = 2.4.dp.toPx(),
        center = Offset(origin.x + 10.dp.toPx() * dx, origin.y + 10.dp.toPx() * dy),
      )
    }
  }
}

@Composable
private fun VerseLineByLineCard(
  verse: QuranVerse,
  surahName: String,
  fontSizeSp: Int,
  tajweedEnabled: Boolean,
  isBookmarked: Boolean,
  hasNote: Boolean,
  isHighlighted: Boolean,
  isHidden: Boolean,
  paper: MushafPaperTheme,
  onOpenTafsir: () -> Unit,
  onToggleBookmark: () -> Unit,
  onShareCard: () -> Unit,
) {
  val styledText =
    remember(verse.text, tajweedEnabled, paper, isHidden, verse.verse) {
      buildAnnotatedString {
        if (isHidden) {
          append("اضغط لكشف الآية ﴿${toArabicDigits(verse.verse)}﴾")
        } else {
          if (tajweedEnabled) appendTajweedStyledText(verse.text, paper)
          else appendStyledQuranWithSajdah(verse.text, paper)
          withStyle(SpanStyle(color = paper.goldAccent, fontWeight = FontWeight.Bold)) {
            append(" ﴿${toArabicDigits(verse.verse)}﴾")
          }
        }
      }
    }

  Surface(
    shape = MaterialTheme.shapes.medium,
    color =
      when {
        isHighlighted -> paper.goldAccent.copy(alpha = 0.22f)
        isBookmarked -> paper.goldAccent.copy(alpha = 0.14f)
        else -> paper.barBg
      },
    modifier =
      Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onOpenTafsir)
        .border(
          width = if (isHighlighted || isBookmarked) 1.5.dp else 1.dp,
          color =
            if (isHighlighted || isBookmarked) paper.goldAccent.copy(alpha = 0.78f)
            else paper.outerFrame.copy(alpha = 0.35f),
          shape = MaterialTheme.shapes.medium,
        )
        .testTag("verse_card_${verse.chapter}_${verse.verse}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = styledText,
        style = quranTextStyle(fontSizeSp),
        color = if (isHidden) paper.goldAccent else paper.ink,
        textAlign = TextAlign.Start,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextButton(
          onClick = onOpenTafsir,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text(
            text = if (isHidden) "كشف الآية" else "دراسة الآية والتفسير • $surahName",
            color = paper.goldAccent,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (hasNote) {
            Icon(
              imageVector = Icons.Filled.EditNote,
              contentDescription = "توجد ملاحظة محفوظة",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector =
                if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
              contentDescription = "حفظ الآية",
              tint = if (isBookmarked) paper.goldAccent else paper.ink.copy(alpha = 0.65f),
            )
          }
          IconButton(
            onClick = onShareCard,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Filled.Image,
              contentDescription = "مشاركة كبطاقة",
              tint = paper.goldAccent,
            )
          }
        }
      }
    }
  }
}

fun toArabicDigits(number: Int): String {
  val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
  return number.toString().map { ch ->
    if (ch in '0'..'9') digits[ch - '0'] else ch
  }.joinToString("")
}
