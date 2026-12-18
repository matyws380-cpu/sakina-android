package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ArabicTextNormalizer
import com.example.data.ProphetsSahabaRepository
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.model.MoshafInfo
import com.example.model.QuranMushafIndex
import com.example.model.QuranRiwayah
import com.example.model.QuranTranslationOption
import com.example.model.QuranVerse
import com.example.model.ReciterInfo
import com.example.model.SurahCatalog
import com.example.model.SurahMeta
import com.example.model.TafsirSource
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonInk
import com.example.ui.theme.GoldCore
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.quranTextStyle

@Composable
fun QuranMushafScreen(
  uiState: SakinaUiState,
  quranAyahSearchResults: List<QuranVerse>,
  onSearchQueryChange: (String) -> Unit,
  onSelectRiwayah: (QuranRiwayah) -> Unit,
  onSelectPaperTheme: (String) -> Unit,
  onToggleAppDarkMode: (Boolean) -> Unit = {},
  onOpenSurah: (Int) -> Unit,
  onOpenPage: (Int) -> Unit = {},
  onSyncSwipedPage: (Int) -> Unit = onOpenPage,
  onLoadPageVerses: suspend (Int) -> List<QuranVerse> = { emptyList() },
  onLoadSurahVerses: suspend (Int) -> List<QuranVerse> = { emptyList() },
  onOpenSearch: () -> Unit = {},
  onOpenAyah: (Int, Int) -> Unit = { surah, verse ->
    onOpenPage(QuranMushafIndex.findPageForVerse(surah, verse))
  },
  onOpenRadio: () -> Unit = {},
  onCloseSurah: () -> Unit,
  onToggleSurahCompleted: (Int) -> Unit,
  onToggleMushafMode: (Boolean) -> Unit,
  onToggleTajweedColors: (Boolean) -> Unit = {},
  onFontSizeChange: (Int) -> Unit,
  onPlaySurah: (Int) -> Unit,
  onPlaySurahWithReciter: (Int, ReciterInfo, MoshafInfo) -> Unit,
  onDownloadSurah: (Int) -> Unit,
  onDeleteDownloadedSurah: (Int) -> Unit,
  onOpenTafsir: (QuranVerse) -> Unit,
  onCloseTafsir: () -> Unit,
  onSwitchTafsirSource: (TafsirSource) -> Unit = {},
  onSwitchTranslation: (QuranTranslationOption) -> Unit = {},
  onSelectAyahReciter: (String) -> Unit = {},
  onPlaySingleAyah: (Int, Int, Boolean) -> Unit = { _, _, _ -> },
  onSaveAyahNote: (Int, Int, String) -> Unit = { _, _, _ -> },
  onToggleBookmark: (Int, Int) -> Unit,
  onStartMemorizationRange: (surah: Int, fromVerse: Int, toVerse: Int, repeats: Int) -> Unit =
    { _, _, _, _ -> },
  onStopMemorizationRange: () -> Unit = {},
  onDownloadSurahTafsir: (Int, TafsirSource) -> Unit = { _, _ -> },
  onShowMessage: (String) -> Unit,
) {
  val reader = uiState.surahReader
  if (reader.surahNumber != null || reader.pageNumber != null) {
    val activeSurah = reader.surahNumber ?: reader.verses.firstOrNull()?.chapter ?: 1
    BackHandler { onCloseSurah() }
    SurahReaderView(
      uiState = uiState,
      surahMeta = SurahCatalog.find(activeSurah),
      onBack = onCloseSurah,
      onRetry = {
        if (reader.isPageViewActive && reader.pageNumber != null) {
          onOpenPage(reader.pageNumber)
        } else {
          onOpenSurah(activeSurah)
        }
      },
      onSelectRiwayah = onSelectRiwayah,
      onSelectPaperTheme = onSelectPaperTheme,
      onToggleAppDarkMode = onToggleAppDarkMode,
      onToggleCompleted = { onToggleSurahCompleted(activeSurah) },
      onToggleMushafMode = onToggleMushafMode,
      onToggleTajweedColors = onToggleTajweedColors,
      onFontSizeChange = onFontSizeChange,
      onPlaySurah = { onPlaySurah(activeSurah) },
      onPlaySurahWithReciter = onPlaySurahWithReciter,
      onDownloadSurah = { onDownloadSurah(activeSurah) },
      onDeleteDownloadedSurah = { onDeleteDownloadedSurah(activeSurah) },
      onNavigateSurah = onOpenSurah,
      onNavigatePage = onOpenPage,
      onSyncSwipedPage = onSyncSwipedPage,
      onLoadPageVerses = onLoadPageVerses,
      onLoadSurahVerses = onLoadSurahVerses,
      onOpenSearch = onOpenSearch,
      onOpenAyah = onOpenAyah,
      onOpenTafsir = onOpenTafsir,
      onCloseTafsir = onCloseTafsir,
      onSwitchTafsirSource = onSwitchTafsirSource,
      onSwitchTranslation = onSwitchTranslation,
      onSelectAyahReciter = onSelectAyahReciter,
      onPlaySingleAyah = onPlaySingleAyah,
      onSaveNote = onSaveAyahNote,
      onToggleBookmark = onToggleBookmark,
      onStartMemorizationRange = onStartMemorizationRange,
      onStopMemorizationRange = onStopMemorizationRange,
      onDownloadSurahTafsir = onDownloadSurahTafsir,
      onShowMessage = onShowMessage,
    )
  } else {
    SurahIndexView(
      uiState = uiState,
      quranAyahSearchResults = quranAyahSearchResults,
      onSearchQueryChange = onSearchQueryChange,
      onSelectRiwayah = onSelectRiwayah,
      onOpenSurah = onOpenSurah,
      onOpenPage = onOpenPage,
      onOpenAyah = onOpenAyah,
      onOpenRadio = onOpenRadio,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SurahIndexView(
  uiState: SakinaUiState,
  quranAyahSearchResults: List<QuranVerse>,
  onSearchQueryChange: (String) -> Unit,
  onSelectRiwayah: (QuranRiwayah) -> Unit,
  onOpenSurah: (Int) -> Unit,
  onOpenPage: (Int) -> Unit,
  onOpenAyah: (Int, Int) -> Unit,
  onOpenRadio: () -> Unit,
) {
  var showKhatmDuaSheet by remember { mutableStateOf(false) }
  var showJumpSheet by remember { mutableStateOf(false) }
  var selectedSectionTab by remember { mutableIntStateOf(0) } // 0=السور, 1=الأجزاء, 2=المحفوظات, 3=الروايات

  val query = uiState.surahSearchQuery.trim()
  val normalizedQuery = remember(query) { ArabicTextNormalizer.normalize(query) }
  val filteredSurahs =
    remember(normalizedQuery, query) {
      if (query.isEmpty()) SurahCatalog.all
      else {
        SurahCatalog.all.filter { surah ->
          ArabicTextNormalizer.normalize(surah.arabicName).contains(normalizedQuery) ||
            surah.number.toString() == query ||
            toArabicDigits(surah.number) == query
        }
      }
    }

  val surahStartPages =
    remember {
      IntArray(115) { s ->
        if (s in 1..114) QuranMushafIndex.findPageForVerse(s, 1) else 1
      }
    }

  val completedCount = uiState.persisted.completedSurahs.size
  val khatmaProgress = completedCount / 114f
  val lastSurah = SurahCatalog.find(uiState.persisted.lastReadSurahNumber)
  val lastPage = uiState.persisted.lastReadPageNumber.coerceIn(1, 604)
  val lastPageMeta = remember(lastPage) { QuranMushafIndex.getPageEntry(lastPage) }
  val dailySurahWird =
    ((114 - completedCount).coerceAtLeast(1) + uiState.persisted.khatmaTargetDays - 1) /
      uiState.persisted.khatmaTargetDays
  val activeMoshafId = uiState.persisted.selectedMoshafId

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // 1. Royal Emerald Continue Reading & Khatma Hero Card (Inspired by Reference #4 + #1)
      item(key = "mushaf_hero") {
        SakinaEmeraldHeroCard(cornerRadius = 24.dp) {
          Box(modifier = Modifier.fillMaxWidth()) {
            Image(
              painter = painterResource(id = R.drawable.img_mushaf_luxury),
              contentDescription = "المصحف الشريف",
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize().alpha(0.28f),
            )
            Box(
              modifier =
                Modifier.matchParentSize()
                  .background(
                    Brush.verticalGradient(
                      listOf(Color(0x88062B20), Color(0xF0041D16))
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
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x28C8A252))
                        .border(1.dp, GoldBright.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.AutoStories,
                      contentDescription = stringResource(R.string.khatma_progress_title),
                      tint = GoldBright,
                      modifier = Modifier.size(19.dp),
                    )
                  }
                  Column {
                    Text(
                      text = "المصحف الشريف",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFFFDF8EC),
                    )
                    Text(
                      text = "${uiState.persisted.selectedRiwayah.arabicName} • يعمل دون إنترنت",
                      style = MaterialTheme.typography.labelSmall,
                      color = GoldBright.copy(alpha = 0.88f),
                    )
                  }
                }
                val pagesReadCount = uiState.persisted.readQuranPages.size.coerceIn(0, 604)
                Surface(
                  shape = RoundedCornerShape(50),
                  color = Color(0x33C8A252),
                  modifier =
                    Modifier.border(0.9.dp, GoldBright.copy(alpha = 0.55f), RoundedCornerShape(50)),
                ) {
                  Text(
                    text = "${toArabicDigits(pagesReadCount)} / ٦٠٤ ص • ${toArabicDigits(completedCount)} سورة",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }

              // Continue Reading Inner Card
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0x26FFFFFF),
                modifier =
                  Modifier.fillMaxWidth()
                    .border(1.dp, GoldCore.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                      Text(
                        text = "متابعة القراءة",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                      )
                      Text(
                        text = "سورة ${lastSurah.arabicName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                      )
                      Text(
                        text =
                          "صفحة ${toArabicDigits(lastPage)} • الجزء ${toArabicDigits(lastPageMeta.juz)} • الورد ${toArabicDigits(dailySurahWird)} سورة",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD5E4DC),
                      )
                    }
                    SakinaGoldButton(
                      onClick = { onOpenPage(lastPage) },
                      cornerRadius = 14.dp,
                      modifier = Modifier.testTag("continue_mushaf_page_btn"),
                    ) {
                      Text(text = stringResource(R.string.continue_reading))
                      Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = GoldButtonInk,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                  val pageProgressFraction = (uiState.persisted.readQuranPages.size / 604f).coerceIn(0f, 1f)
                  LinearProgressIndicator(
                    progress = { maxOf(pageProgressFraction, khatmaProgress).coerceAtLeast(0.02f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    color = GoldBright,
                    trackColor = Color(0x28FFFFFF),
                  )
                }
              }

              // Quick Utility Pills (Page/Juz Jump • Radio • Khatm Dua)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color(0x22FFFFFF),
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(14.dp))
                      .border(1.dp, GoldCore.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                      .clickable { showJumpSheet = true }
                      .testTag("mushaf_jump_index_btn"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.ViewCarousel,
                      contentDescription = null,
                      tint = GoldBright,
                      modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "صفحة / جزء",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFFFDF8EC),
                      maxLines = 1,
                    )
                  }
                }

                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color(0x22FFFFFF),
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(14.dp))
                      .border(1.dp, GoldCore.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                      .clickable(onClick = onOpenRadio)
                      .testTag("mushaf_quick_radio_btn"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Radio,
                      contentDescription = null,
                      tint = GoldBright,
                      modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "إذاعة القرآن",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFFFDF8EC),
                      maxLines = 1,
                    )
                  }
                }

                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color(0x22FFFFFF),
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(14.dp))
                      .border(1.dp, GoldCore.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                      .clickable { showKhatmDuaSheet = true }
                      .testTag("khatm_dua_btn"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.AutoAwesome,
                      contentDescription = "دعاء ختم القرآن الكريم",
                      tint = GoldBright,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 2. Clean Rounded Search Bar (Inspired by Reference #1 & #3)
      item(key = "mushaf_search_bar") {
        OutlinedTextField(
          value = uiState.surahSearchQuery,
          onValueChange = onSearchQueryChange,
          placeholder = { Text("ابحث باسم السورة، رقمها، أو بأي آية...") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = stringResource(R.string.search_surah_hint),
              tint = MaterialTheme.colorScheme.secondary,
            )
          },
          trailingIcon = {
            if (uiState.surahSearchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchQueryChange("") },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Filled.Clear,
                  contentDescription = stringResource(R.string.reset_progress),
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(18.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
              focusedBorderColor = GoldCore,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.fillMaxWidth().testTag("surah_search_input"),
        )
      }

      // 3. Offline Ayah Search Matches (jumps directly to the exact Mushaf page & highlights verse)
      if (query.length >= 2 && quranAyahSearchResults.isNotEmpty()) {
        item(key = "ayah_search_header") {
          Text(
            text = "نتائج الآيات (${toArabicDigits(quranAyahSearchResults.size)}) • اضغط للانتقال للصفحة:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        items(
          quranAyahSearchResults.take(25),
          key = { "hit_${it.chapter}_${it.verse}" },
        ) { verseHit ->
          val sMeta = SurahCatalog.find(verseHit.chapter)
          val targetPage = surahStartPages.getOrElse(verseHit.chapter) { 1 }.let {
            QuranMushafIndex.findPageForVerse(verseHit.chapter, verseHit.verse)
          }
          SakinaParchmentCard(
            cornerRadius = 16.dp,
            showCornerArabesque = false,
            onClick = { onOpenAyah(verseHit.chapter, verseHit.verse) },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "﴿ ${verseHit.text} ﴾",
                style = quranTextStyle(19),
                color = sakinaCardInk(),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "سورة ${sMeta.arabicName} • الآية ${toArabicDigits(verseHit.verse)}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardAccentInk(),
                )
                Text(
                  text = "صفحة ${toArabicDigits(targetPage)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = sakinaCardMutedInk(),
                )
              }
            }
          }
        }
      }

      // 4. Clean Segmented Pills (السور | الأجزاء | المحفوظات | الروايات) - Inspired by Reference #4
      item(key = "mushaf_filter_pills") {
        val bookmarkTotal = uiState.persisted.bookmarkedAyahs.size + uiState.persisted.ayahNotes.size
        val tabs =
          listOf(
            0 to "السور (${toArabicDigits(filteredSurahs.size)})",
            1 to "الأجزاء (٣٠)",
            2 to if (bookmarkTotal > 0) "المحفوظات (${toArabicDigits(bookmarkTotal)})" else "المحفوظات",
            3 to "الروايات",
          )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          tabs.forEach { (idx, label) ->
            val selected = selectedSectionTab == idx
            Surface(
              shape = RoundedCornerShape(50),
              color = if (selected) RoyalEmeraldDeep else MaterialTheme.colorScheme.surface,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(50))
                  .border(
                    width = 1.dp,
                    color = if (selected) GoldBright else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(50),
                  )
                  .clickable { selectedSectionTab = idx }
                  .testTag("mushaf_segment_$idx"),
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) GoldBright else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              )
            }
          }
        }
      }

      // 5. Active Section Content
      when (selectedSectionTab) {
        0 -> {
          if (filteredSurahs.isEmpty()) {
            item(key = "no_surah_found") {
              SakinaParchmentCard(showCornerArabesque = false) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(20.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = "لا توجد سورة مطابقة للبحث",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = sakinaCardInk(),
                  )
                  Text(
                    text = "جرّب البحث باسم السورة بدون تشكيل أو برقم السورة من ١ إلى ١١٤",
                    style = MaterialTheme.typography.bodySmall,
                    color = sakinaCardMutedInk(),
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          } else {
            items(filteredSurahs, key = { it.number }) { surah ->
              val isDone = uiState.persisted.completedSurahs.contains(surah.number)
              val isAudioDownloaded =
                uiState.surahDownloads.downloadedKeys.contains("${activeMoshafId}_${surah.number}")
              SurahRowCard(
                surah = surah,
                startPage = surahStartPages.getOrElse(surah.number) { 1 },
                isCompleted = isDone,
                isAudioDownloaded = isAudioDownloaded,
                onClick = { onOpenSurah(surah.number) },
              )
            }
          }
        }

        1 -> {
          items(QuranMushafIndex.juzStarts, key = { "juz_${it.juz}" }) { juz ->
            val startSurah = SurahCatalog.find(juz.surah)
            SakinaParchmentCard(
              cornerRadius = 18.dp,
              showCornerArabesque = false,
              onClick = { onOpenPage(juz.page) },
              modifier = Modifier.fillMaxWidth().testTag("juz_card_${juz.juz}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                OctagonalSurahBadge(number = juz.juz, isCompleted = false)
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "الجزء ${toArabicDigits(juz.juz)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = sakinaCardInk(),
                  )
                  Text(
                    text =
                      "يبدأ من سورة ${startSurah.arabicName} • الآية ${toArabicDigits(juz.verse)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = sakinaCardMutedInk(),
                  )
                }
                Surface(
                  shape = RoundedCornerShape(50),
                  color = sakinaCardAccentInk(),
                ) {
                  Text(
                    text = "ص ${toArabicDigits(juz.page)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
            }
          }
        }

        2 -> {
          if (uiState.persisted.bookmarkedAyahs.isEmpty() && uiState.persisted.ayahNotes.isEmpty()) {
            item(key = "bookmarks_empty") {
              SakinaParchmentCard(showCornerArabesque = false) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Bookmark,
                    contentDescription = null,
                    tint = GoldCore,
                    modifier = Modifier.size(34.dp),
                  )
                  Text(
                    text = "لا توجد آيات محفوظة أو تدبّرات بعد",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = sakinaCardInk(),
                  )
                  Text(
                    text = "اضغط على أي آية أثناء القراءة لإضافتها إلى المفضلة أو كتابة تدبّر شخصي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = sakinaCardMutedInk(),
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          } else {
            if (uiState.persisted.bookmarkedAyahs.isNotEmpty()) {
              item(key = "bookmarks_section_title") {
                Text(
                  text = "الآيات المحفوظة (${toArabicDigits(uiState.persisted.bookmarkedAyahs.size)})",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              items(uiState.persisted.bookmarkedAyahs.toList(), key = { "bm_$it" }) { key ->
                val parts = key.split(":")
                val sNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
                val vNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
                val sName = SurahCatalog.find(sNum).arabicName
                val pNum = QuranMushafIndex.findPageForVerse(sNum, vNum)
                SakinaParchmentCard(
                  cornerRadius = 16.dp,
                  showCornerArabesque = false,
                  onClick = { onOpenAyah(sNum, vNum) },
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      Icon(Icons.Filled.Bookmark, contentDescription = null, tint = GoldCore)
                      Column {
                        Text(
                          text = "سورة $sName • آية ${toArabicDigits(vNum)}",
                          style = MaterialTheme.typography.titleSmall,
                          fontWeight = FontWeight.Bold,
                          color = sakinaCardInk(),
                        )
                        Text(
                          text = "صفحة ${toArabicDigits(pNum)}",
                          style = MaterialTheme.typography.labelSmall,
                          color = sakinaCardMutedInk(),
                        )
                      }
                    }
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                      contentDescription = null,
                      tint = sakinaCardAccentInk(),
                    )
                  }
                }
              }
            }

            if (uiState.persisted.ayahNotes.isNotEmpty()) {
              item(key = "notes_section_title") {
                Text(
                  text = "ملاحظاتي وتدبّراتي (${toArabicDigits(uiState.persisted.ayahNotes.size)})",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              items(uiState.persisted.ayahNotes.entries.toList(), key = { "note_${it.key}" }) { (key, note) ->
                val parts = key.split(":")
                val sNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
                val vNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
                val sName = SurahCatalog.find(sNum).arabicName
                SakinaParchmentCard(
                  cornerRadius = 16.dp,
                  showCornerArabesque = false,
                  onClick = { onOpenAyah(sNum, vNum) },
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.EditNote,
                        contentDescription = null,
                        tint = sakinaCardAccentInk(),
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text = "سورة $sName • آية ${toArabicDigits(vNum)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = sakinaCardAccentInk(),
                      )
                    }
                    Text(
                      text = note,
                      style = MaterialTheme.typography.bodyMedium,
                      color = sakinaCardInk(),
                      maxLines = 3,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }

        3 -> {
          items(QuranRiwayah.entries, key = { it.id }) { riwayah ->
            val selected = uiState.persisted.selectedRiwayah == riwayah
            if (selected) {
              SakinaEmeraldHeroCard(
                cornerRadius = 18.dp,
                onClick = { onSelectRiwayah(riwayah) },
                modifier = Modifier.testTag("riwayah_chip_${riwayah.id}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(16.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = riwayah.arabicName,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = GoldBright,
                    )
                    Text(
                      text =
                        if (riwayah == QuranRiwayah.HAFS_UTHMANI) "مُدمج ويعمل بدون إنترنت"
                        else "يُحفظ تلقائياً بعد أول قراءة",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFFD5E4DC),
                    )
                  }
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "مختارة",
                    tint = GoldBright,
                  )
                }
              }
            } else {
              SakinaParchmentCard(
                cornerRadius = 18.dp,
                showCornerArabesque = false,
                onClick = { onSelectRiwayah(riwayah) },
                modifier = Modifier.testTag("riwayah_chip_${riwayah.id}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(16.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = riwayah.arabicName,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = sakinaCardInk(),
                    )
                    Text(
                      text =
                        if (riwayah == QuranRiwayah.HAFS_UTHMANI) "مُدمج ويعمل بدون إنترنت"
                        else "متاح عبر الإنترنت مع التخزين المحلي",
                      style = MaterialTheme.typography.labelSmall,
                      color = sakinaCardMutedInk(),
                    )
                  }
                  Icon(
                    imageVector = Icons.Filled.MenuBook,
                    contentDescription = null,
                    tint = RoyalEmeraldMid,
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showJumpSheet) {
    MushafJumpSheet(
      currentPage = lastPage,
      onJumpToPage = onOpenPage,
      onDismiss = { showJumpSheet = false },
    )
  }

  if (showKhatmDuaSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showKhatmDuaSheet = false },
      sheetState = sheetState,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "دعاء ختم القرآن الكريم",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        SakinaParchmentCard(showCornerArabesque = true) {
          Text(
            text = ProphetsSahabaRepository.khatmQuranDua,
            style =
              quranTextStyle(21).copy(
                lineHeight = TextUnit(21 * 1.75f, TextUnitType.Sp)
              ),
            color = sakinaCardInk(),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(18.dp),
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun SurahRowCard(
  surah: SurahMeta,
  startPage: Int,
  isCompleted: Boolean,
  isAudioDownloaded: Boolean,
  onClick: () -> Unit,
) {
  val isDark = com.example.ui.theme.LocalSakinaDarkMode.current
  val pillBg =
    if (isDark) Color(0x28FFFFFF)
    else if (surah.isMakki) Color(0x1EE09F3E) else Color(0x1E0B6B50)
  val pillFg =
    if (isDark) GoldBright
    else if (surah.isMakki) Color(0xFF7D5310) else RoyalEmeraldDeep

  SakinaParchmentCard(
    cornerRadius = 18.dp,
    showCornerArabesque = false,
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("surah_item_${surah.number}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      OctagonalSurahBadge(
        number = surah.number,
        isCompleted = isCompleted,
      )

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "سورة ${surah.arabicName}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = pillBg,
          ) {
            Text(
              text = if (surah.isMakki) "مكية" else "مدنية",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = pillFg,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = "${toArabicDigits(surah.ayahCount)} آية • صفحة ${toArabicDigits(startPage)}",
          style = MaterialTheme.typography.bodySmall,
          color = sakinaCardMutedInk(),
        )
      }

      if (isAudioDownloaded) {
        Icon(
          imageVector = Icons.Filled.DownloadDone,
          contentDescription = "تلاوة محملة",
          tint = sakinaCardAccentInk(),
          modifier = Modifier.size(20.dp),
        )
      }

      if (isCompleted) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = stringResource(R.string.surah_completed_badge),
          tint = sakinaCardAccentInk(),
        )
      } else {
        Icon(
          imageVector = Icons.Filled.MenuBook,
          contentDescription = surah.arabicName,
          tint = GoldCore,
        )
      }
    }
  }
}

@Composable
private fun OctagonalSurahBadge(
  number: Int,
  isCompleted: Boolean,
) {
  val fillColor = if (isCompleted) RoyalEmeraldDeep else Color(0xFFF3E7C9)
  val borderColor = if (isCompleted) GoldBright else GoldCore
  val textColor = if (isCompleted) GoldBright else RoyalEmeraldDeep

  Box(
    modifier = Modifier.size(44.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val side = size.minDimension * 0.70f
      val topLeft = (size.minDimension - side) / 2f
      drawRect(
        color = fillColor,
        topLeft = androidx.compose.ui.geometry.Offset(topLeft, topLeft),
        size = androidx.compose.ui.geometry.Size(side, side),
      )
      rotate(45f) {
        drawRect(
          color = fillColor,
          topLeft = androidx.compose.ui.geometry.Offset(topLeft, topLeft),
          size = androidx.compose.ui.geometry.Size(side, side),
        )
        drawRect(
          color = borderColor,
          topLeft = androidx.compose.ui.geometry.Offset(topLeft, topLeft),
          size = androidx.compose.ui.geometry.Size(side, side),
          style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx()),
        )
      }
      drawRect(
        color = borderColor,
        topLeft = androidx.compose.ui.geometry.Offset(topLeft, topLeft),
        size = androidx.compose.ui.geometry.Size(side, side),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx()),
      )
    }
    Text(
      text = toArabicDigits(number),
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = textColor,
    )
  }
}
