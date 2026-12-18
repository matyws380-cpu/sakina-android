package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BiographyStory
import com.example.data.HadithBookId
import com.example.data.HadithItem
import com.example.data.IslamicContentEntry
import com.example.data.LibraryMediaFilter
import com.example.data.ProphetsSahabaRepository
import com.example.data.ReligiousNewsItem
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaEmptyState
import com.example.designsystem.SakinaErrorState
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.SakinaSectionTransition
import com.example.designsystem.SakinaSourceAttributionChip
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.model.MoshafInfo
import com.example.model.QuranRadioStation
import com.example.model.ReciterInfo
import com.example.share.IslamicCardGenerator
import com.example.ui.LibrarySubTab
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.editorialProseStyle
import com.example.ui.theme.editorialTitleStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicLibraryScreen(
  uiState: SakinaUiState,
  onSelectSubTab: (LibrarySubTab) -> Unit,
  onSelectHadithBook: (HadithBookId) -> Unit,
  onUpdateHadithQuery: (String) -> Unit,
  onSelectHadithSection: (String?) -> Unit,
  onSelectHadithTopic: (String) -> Unit = {},
  onToggleFavoriteHadith: (String) -> Unit = {},
  onToggleFavoriteStory: (String) -> Unit = {},
  onSelectMediaFilter: (LibraryMediaFilter) -> Unit,
  onLoadMoreMedia: () -> Unit,
  onOpenMediaDetail: (IslamicContentEntry) -> Unit,
  onCloseMediaDetail: () -> Unit,
  onLoadNewsFeed: (String, Boolean) -> Unit,
  onRadioSearchChange: (String) -> Unit,
  onPlayRadio: (QuranRadioStation) -> Unit,
  onToggleAudioPlayPause: () -> Unit,
  onToggleFavoriteRadio: (Int) -> Unit,
  onPlaySurahWithReciter: (Int, ReciterInfo, MoshafInfo) -> Unit,
  onRefreshRadios: () -> Unit,
  onRecordQuizScore: (Int) -> Unit = {},
  onInterpretDreamAi: (String) -> Unit = {},
  onAnalyzeDreamOffline: (String) -> Unit = {},
  onClearDreamAiResult: () -> Unit = {},
  onSaveDreamJournal: (String, String, String, String, Boolean) -> Unit = { _, _, _, _, _ -> },
  onDeleteDreamJournal: (String) -> Unit = {},
  onOpenSleepAzkar: () -> Unit = {},
  onToggleKidsLesson: (String) -> Unit = {},
  onOpenQuran: () -> Unit = {},
  onShowMessage: (String) -> Unit,
) {
  val lib = uiState.libraryState

  Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    // Top Horizontal Section Switcher (Crisp, non-truncated labels)
    Row(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val tabs =
        listOf(
          Triple(LibrarySubTab.HADITH, "الحديث", Icons.Filled.Book),
          Triple(LibrarySubTab.FATWA_FIQH, "الفقه والفتاوى", Icons.AutoMirrored.Filled.LibraryBooks),
          Triple(LibrarySubTab.PROPHETS_SAHABA, "الأنبياء والسيرة", Icons.Filled.HistoryEdu),
          Triple(LibrarySubTab.HAJJ_UMRAH, "الحج والعمرة", Icons.Filled.Explore),
          Triple(LibrarySubTab.KIDS_CORNER, "ركن الأشبال", Icons.Filled.Star),
          Triple(LibrarySubTab.DREAMS, "تعبير الرؤى", Icons.Filled.NightsStay),
          Triple(LibrarySubTab.QUIZ, "المسابقة", Icons.Filled.Psychology),
          Triple(LibrarySubTab.NEWS, "الأخبار", Icons.Filled.Newspaper),
          Triple(LibrarySubTab.RADIO_RECITERS, "الإذاعات", Icons.Filled.Radio),
        )
      tabs.forEach { (tab, label, icon) ->
        FilterChip(
          selected = lib.subTab == tab,
          onClick = { onSelectSubTab(tab) },
          leadingIcon = {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
          },
          label = { Text(label, maxLines = 1, fontWeight = if (lib.subTab == tab) FontWeight.Bold else FontWeight.Normal) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = RoyalEmeraldDeep,
              selectedLabelColor = GoldBright,
              selectedLeadingIconColor = GoldBright,
            ),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("lib_tab_${tab.name}"),
        )
      }
    }

    SakinaSectionTransition(targetState = lib.subTab) { activeSubTab ->
      when (activeSubTab) {
        LibrarySubTab.HADITH ->
          HadithLibraryTab(
            uiState = uiState,
            onSelectBook = onSelectHadithBook,
            onQueryChange = onUpdateHadithQuery,
            onSelectSection = onSelectHadithSection,
            onSelectTopic = onSelectHadithTopic,
            onToggleFavoriteHadith = onToggleFavoriteHadith,
            onOpenQuran = onOpenQuran,
            onOpenFiqhTab = { onSelectSubTab(LibrarySubTab.FATWA_FIQH) },
            onOpenSeerahTab = { onSelectSubTab(LibrarySubTab.PROPHETS_SAHABA) },
            onShowMessage = onShowMessage,
          )
        LibrarySubTab.FATWA_FIQH ->
          FatwaFiqhLibraryTab(
            uiState = uiState,
            onSelectFilter = onSelectMediaFilter,
            onLoadMore = onLoadMoreMedia,
            onOpenEntry = onOpenMediaDetail,
          )
        LibrarySubTab.PROPHETS_SAHABA ->
          ProphetsSahabaTab(
            uiState = uiState,
            onSelectOnlineBiographies = {
              onSelectMediaFilter(LibraryMediaFilter.PROPHETS_STORIES)
            },
            onOpenEntry = onOpenMediaDetail,
            onToggleFavoriteStory = onToggleFavoriteStory,
          )
        LibrarySubTab.HAJJ_UMRAH ->
          HajjUmrahTab(
            uiState = uiState,
            onShowMessage = onShowMessage,
          )
        LibrarySubTab.KIDS_CORNER ->
          KidsCornerTab(
            uiState = uiState,
            onToggleLessonCompleted = onToggleKidsLesson,
            onShowMessage = onShowMessage,
          )
        LibrarySubTab.DREAMS ->
          DreamInterpretationTab(
            uiState = uiState,
            onInterpretAi = onInterpretDreamAi,
            onAnalyzeOffline = onAnalyzeDreamOffline,
            onClearAiResult = onClearDreamAiResult,
            onSaveJournal = onSaveDreamJournal,
            onDeleteJournal = onDeleteDreamJournal,
            onOpenSleepAzkar = onOpenSleepAzkar,
            onShowMessage = onShowMessage,
          )
        LibrarySubTab.QUIZ ->
          IslamicQuizTab(
            uiState = uiState,
            onRecordQuizScore = onRecordQuizScore,
          )
        LibrarySubTab.NEWS ->
          ReligiousNewsTab(
            uiState = uiState,
            onSelectFeed = { feed, force -> onLoadNewsFeed(feed, force) },
          )
        LibrarySubTab.RADIO_RECITERS ->
          RadioScreen(
            uiState = uiState,
            onSearchQueryChange = onRadioSearchChange,
            onPlayRadio = onPlayRadio,
            onTogglePlayPause = onToggleAudioPlayPause,
            onToggleFavoriteRadio = onToggleFavoriteRadio,
            onPlaySurahWithReciter = onPlaySurahWithReciter,
            onRefresh = onRefreshRadios,
          )
      }
    }
  }

  // Full Reader Sheet for Fatwas / Fiqh Books / Sunnah Books
  val detail = lib.activeMediaDetail
  if (detail != null) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = onCloseMediaDetail,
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
          text = detail.title,
          style = editorialTitleStyle(22),
          color = MaterialTheme.colorScheme.primary,
        )
        SakinaSourceAttributionChip(
          sourceText = "المصدر / الإعداد: ${detail.author}",
          isScholarlyReviewed = true,
        )
        if (lib.isLoadingMediaDetail) {
          CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        SakinaQuietCard(
          cornerRadius = 16.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = detail.fullBody,
            style = editorialProseStyle(16),
            color = sakinaCardInk(),
            modifier = Modifier.padding(16.dp),
          )
        }

        if (!detail.attachmentUrl.isNullOrBlank()) {
          SakinaGoldButton(
            onClick = {
              runCatching {
                context.startActivity(
                  Intent(Intent.ACTION_VIEW, Uri.parse(detail.attachmentUrl))
                )
              }
            },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
              "فتح / تحميل الكتاب (${detail.attachmentType ?: "ملف"} ${detail.attachmentSize.orEmpty()})".trim()
            )
          }
        }

        OutlinedButton(
          onClick = {
            val clipboard =
              context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(
              ClipData.newPlainText(detail.title, "${detail.title}\n\n${detail.fullBody}")
            )
            onShowMessage("تم النسخ بنجاح")
          },
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("نسخ النص")
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}





@Composable
private fun ReligiousNewsTab(
  uiState: SakinaUiState,
  onSelectFeed: (String, Boolean) -> Unit,
) {
  val context = LocalContext.current
  val lib = uiState.libraryState

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SakinaEmeraldHeroCard {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "الأخبار الدينية المباشرة",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = GoldBright,
              )
              Text(
                text = "مستجدات الأزهر والأوقاف والفتوى والعالم الإسلامي",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFDCEAE2),
              )
            }
            IconButton(
              onClick = { onSelectFeed(lib.newsFilter, true) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "تحديث الأخبار",
                tint = GoldBright,
              )
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(
            "azhar" to "الأزهر والأوقاف",
            "fatwa_news" to "أخبار الفتوى",
            "islamic_world" to "العالم الإسلامي",
          ).forEach { (key, title) ->
            FilterChip(
              selected = lib.newsFilter == key,
              onClick = { onSelectFeed(key, false) },
              label = { Text(title) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RoyalEmeraldDeep,
                  selectedLabelColor = GoldBright,
                ),
              modifier = Modifier.minimumInteractiveComponentSize(),
            )
          }
        }
      }

      if (lib.isLoadingNews) {
        item {
          Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
      } else if (lib.newsError != null) {
        item {
          SakinaErrorState(
            icon = Icons.Filled.Refresh,
            title = "تعذر تحميل موجز الأخبار الدينية",
            details = lib.newsError,
            retryLabel = "تحديث الأخبار",
            onRetry = { onSelectFeed(lib.newsFilter, true) },
          )
        }
      } else if (lib.newsItems.isEmpty()) {
        item {
          SakinaEmptyState(
            icon = Icons.Filled.Newspaper,
            title = "لا توجد أخبار محملة حالياً",
            subtitle = "اضغط للتحديث وجلب أحدث أخبار الأزهر والعالم الإسلامي.",
            actionLabel = "تحديث الآن",
            onAction = { onSelectFeed(lib.newsFilter, true) },
          )
        }
      } else {
        items(lib.newsItems, key = { it.link }) { news: ReligiousNewsItem ->
          SakinaParchmentCard(
            cornerRadius = 18.dp,
            showCornerArabesque = false,
            onClick = {
              runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(news.link)))
              }
            },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = RoyalEmeraldDeep,
                ) {
                  Text(
                    text = news.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                  contentDescription = "فتح الخبر",
                  tint = RoyalEmeraldDeep,
                  modifier = Modifier.size(18.dp),
                )
              }
              Text(
                text = news.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = sakinaCardInk(),
              )
              if (news.publishedAt.isNotBlank()) {
                Text(
                  text = news.publishedAt,
                  style = MaterialTheme.typography.labelSmall,
                  color = sakinaCardMutedInk(),
                )
              }
            }
          }
        }
      }
    }
  }
}
