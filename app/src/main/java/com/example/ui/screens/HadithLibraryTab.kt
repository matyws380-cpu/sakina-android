package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ArabicTextNormalizer
import com.example.data.ExpandedHadithCatalog
import com.example.data.HadithBookId
import com.example.data.HadithItem
import com.example.designsystem.BookCoverPalette
import com.example.designsystem.SakinaEditorialBookCover
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaEmptyState
import com.example.designsystem.SakinaErrorState
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaSectionHeader
import com.example.designsystem.SakinaSourceAttributionChip
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.share.IslamicCardGenerator
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.hadithNaskhTextStyle

@Composable
fun HadithLibraryTab(
  uiState: SakinaUiState,
  onSelectBook: (HadithBookId) -> Unit,
  onQueryChange: (String) -> Unit,
  onSelectSection: (String?) -> Unit,
  onSelectTopic: (String) -> Unit = {},
  onToggleFavoriteHadith: (String) -> Unit = {},
  onOpenQuran: () -> Unit = {},
  onOpenFiqhTab: () -> Unit = {},
  onOpenSeerahTab: () -> Unit = {},
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val lib = uiState.libraryState
  val bookData = lib.hadithBookData
  var favoritesOnly by remember { mutableStateOf(false) }
  var visibleLimit by
    remember(
      lib.selectedHadithBook,
      lib.hadithQuery,
      lib.selectedHadithSection,
      lib.selectedHadithTopicId,
      favoritesOnly,
    ) {
      mutableIntStateOf(40)
    }

  val filteredHadiths =
    remember(
      bookData,
      lib.hadithQuery,
      lib.selectedHadithSection,
      lib.selectedHadithTopicId,
      favoritesOnly,
      uiState.persisted.favoriteHadiths,
    ) {
      val list = bookData?.hadiths ?: emptyList()
      val bySection =
        if (lib.selectedHadithSection == null || bookData == null) list
        else {
          val sec = bookData.sections.firstOrNull { it.sectionNumber == lib.selectedHadithSection }
          if (sec != null && sec.lastHadith >= sec.firstHadith && sec.firstHadith > 0) {
            list.filter { it.number in sec.firstHadith..sec.lastHadith }
          } else list
        }
      val byTopic =
        if (lib.selectedHadithTopicId == "all") bySection
        else bySection.filter { ExpandedHadithCatalog.matchesTopic(it.text, lib.selectedHadithTopicId) }

      val byFav =
        if (!favoritesOnly) byTopic
        else
          byTopic.filter { item ->
            uiState.persisted.favoriteHadiths.contains("${lib.selectedHadithBook.id}:${item.number}")
          }

      val q = ArabicTextNormalizer.normalizeForSearch(lib.hadithQuery)
      if (q.isEmpty()) byFav
      else
        byFav.filter {
          ArabicTextNormalizer.normalizeForSearch(it.text).contains(q) ||
            it.number.toString() == lib.hadithQuery.trim()
        }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Royal Emerald Hadith Hero Card
      item {
        SakinaEmeraldHeroCard {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_hadith_books),
              contentDescription = "كتب الحديث النبوي الشريف",
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(width = 88.dp, height = 104.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .border(1.dp, SakinaGoldBorderBrush, RoundedCornerShape(14.dp)),
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = Color(0x30C8A252),
              ) {
                Text(
                  text = "موسوعة السنة النبوية",
                  style = MaterialTheme.typography.labelSmall,
                  color = GoldBright,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
              }
              Text(
                text = lib.selectedHadithBook.arabicTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFDF8EC),
              )
              Text(
                text = lib.selectedHadithBook.authorArabic,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD6E5DD),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              if (bookData != null) {
                Text(
                  text = "${toArabicDigits(bookData.hadiths.size)} حديث • بحث بدون تشكيل وشرح موثق",
                  style = MaterialTheme.typography.labelSmall,
                  color = GoldBright.copy(alpha = 0.9f),
                )
              }
            }
          }
        }
      }

      // Classical Bookshelf matching Sakina Royal Editorial design boards
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SakinaSectionHeader(
            title = "مختارات المكتبة الكلاسيكية",
            subtitle = "تصفح أمهات الكتب والمتون المعتمدة",
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SakinaEditorialBookCover(
              title = "القرآن الكريم",
              subtitle = "المصحف والتفسير",
              palette = BookCoverPalette.ROYAL_EMERALD,
              badgeText = "مصحف",
              onClick = onOpenQuran,
              modifier = Modifier.width(136.dp).testTag("shelf_book_quran"),
              height = 176.dp,
            )
            SakinaEditorialBookCover(
              title = "صحيح البخاري",
              subtitle = "الجامع الصحيح",
              palette = BookCoverPalette.ANTIQUE_GOLD_DARK,
              badgeText = "حديث",
              onClick = { onSelectBook(HadithBookId.BUKHARI) },
              modifier = Modifier.width(136.dp).testTag("shelf_book_bukhari"),
              height = 176.dp,
            )
            SakinaEditorialBookCover(
              title = "رياض الصالحين",
              subtitle = "الإمام النووي",
              palette = BookCoverPalette.ROYAL_EMERALD,
              badgeText = "مختار",
              onClick = { onSelectBook(HadithBookId.RIYAD_SELECTIONS) },
              modifier = Modifier.width(136.dp).testTag("shelf_book_riyad"),
              height = 176.dp,
            )
            SakinaEditorialBookCover(
              title = "الفقه الميسر",
              subtitle = "المذاهب الأربعة",
              palette = BookCoverPalette.MIDNIGHT_SAPPHIRE,
              badgeText = "فقه",
              onClick = onOpenFiqhTab,
              modifier = Modifier.width(136.dp).testTag("shelf_book_fiqh"),
              height = 176.dp,
            )
            SakinaEditorialBookCover(
              title = "السيرة النبوية",
              subtitle = "الأنبياء والصحابة",
              palette = BookCoverPalette.WARM_MAHOGANY,
              badgeText = "سيرة",
              onClick = onOpenSeerahTab,
              modifier = Modifier.width(136.dp).testTag("shelf_book_seerah"),
              height = 176.dp,
            )
            SakinaEditorialBookCover(
              title = "تفسير الجلالين",
              subtitle = "والتفسير الميسر",
              palette = BookCoverPalette.ANTIQUE_GOLD_DARK,
              badgeText = "تفسير",
              onClick = onOpenQuran,
              modifier = Modifier.width(136.dp).testTag("shelf_book_tafsir"),
              height = 176.dp,
            )
          }
        }
      }

      // Hadith Books Selector
      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HadithBookId.entries.forEach { book ->
            val isSelected = lib.selectedHadithBook == book
            FilterChip(
              selected = isSelected,
              onClick = { onSelectBook(book) },
              label = { Text(book.arabicTitle) },
              leadingIcon =
                if (book.bundledAsset != null || book.isCuratedSelection) {
                  {
                    Icon(
                      Icons.Filled.Verified,
                      contentDescription = "متاح بدون نت",
                      modifier = Modifier.size(16.dp),
                    )
                  }
                } else null,
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RoyalEmeraldSurface,
                  selectedLabelColor = GoldBright,
                  selectedLeadingIconColor = GoldBright,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("hadith_book_${book.id}"),
            )
          }
        }
      }

      // Diacritic-Insensitive Search Bar
      item {
        OutlinedTextField(
          value = lib.hadithQuery,
          onValueChange = onQueryChange,
          placeholder = { Text("ابحث في ${lib.selectedHadithBook.arabicTitle} (بحث بدون تشكيل)...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          trailingIcon = {
            if (lib.hadithQuery.isNotEmpty()) {
              IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Filled.Clear, contentDescription = "مسح")
              }
            }
          },
          singleLine = true,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().testTag("hadith_search_input"),
        )
      }

      // 16 Sunnah Topic Filters + Favorites Filter
      item {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = favoritesOnly,
              onClick = { favoritesOnly = !favoritesOnly },
              leadingIcon = {
                Icon(
                  Icons.Filled.Favorite,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              label = { Text("المفضلة (${toArabicDigits(uiState.persisted.favoriteHadiths.size)})") },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("hadith_favorites_filter"),
            )
            ExpandedHadithCatalog.topics16.forEach { topic ->
              FilterChip(
                selected = lib.selectedHadithTopicId == topic.id,
                onClick = { onSelectTopic(topic.id) },
                label = { Text(topic.label) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              )
            }
          }
        }
      }

      // Book Sections / Chapters if present
      if (bookData != null && bookData.sections.isNotEmpty()) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = lib.selectedHadithSection == null,
              onClick = { onSelectSection(null) },
              label = { Text("كل الأبواب (${toArabicDigits(bookData.hadiths.size)})") },
              modifier = Modifier.minimumInteractiveComponentSize(),
            )
            bookData.sections.take(45).forEach { sec ->
              FilterChip(
                selected = lib.selectedHadithSection == sec.sectionNumber,
                onClick = { onSelectSection(sec.sectionNumber) },
                label = { Text(sec.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              )
            }
          }
        }
      }

      when {
        lib.isLoadingHadith -> {
          item {
            Column(
              modifier = Modifier.fillMaxWidth().padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              CircularProgressIndicator()
              Text(
                text = "جاري تحميل وحفظ ${lib.selectedHadithBook.arabicTitle} للاستخدام بدون نت...",
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
        }
        lib.hadithError != null -> {
          item {
            SakinaErrorState(
              icon = Icons.Filled.Refresh,
              title = "تعذر تحميل ${lib.selectedHadithBook.arabicTitle}",
              details = lib.hadithError,
              retryLabel = "إعادة التحميل",
              onRetry = { onSelectBook(lib.selectedHadithBook) },
            )
          }
        }
        filteredHadiths.isEmpty() -> {
          item {
            SakinaEmptyState(
              icon = Icons.Filled.Search,
              title = "لا توجد أحاديث مطابقة",
              subtitle = "لا توجد أحاديث مطابقة للتصفية أو عبارة البحث الحالية في هذا الكتاب.",
              actionLabel =
                if (lib.hadithQuery.isNotBlank() || favoritesOnly || lib.selectedHadithSection != null)
                  "مسح عوامل التصفية"
                else null,
              onAction =
                if (lib.hadithQuery.isNotBlank() || favoritesOnly || lib.selectedHadithSection != null) {
                  {
                    onQueryChange("")
                    onSelectSection(null)
                    favoritesOnly = false
                    onSelectTopic("all")
                  }
                } else null,
            )
          }
        }
        else -> {
          items(
            filteredHadiths.take(visibleLimit),
            key = { "${lib.selectedHadithBook.id}_${it.number}_${it.text.hashCode()}" },
          ) { hadith ->
            val favKey = "${lib.selectedHadithBook.id}:${hadith.number}"
            val isFavorite = uiState.persisted.favoriteHadiths.contains(favKey)
            HadithCard(
              bookTitle = lib.selectedHadithBook.arabicTitle,
              hadith = hadith,
              isFavorite = isFavorite,
              onToggleFavorite = { onToggleFavoriteHadith(favKey) },
              onCopy = {
                val clipboard =
                  context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(
                  ClipData.newPlainText(
                    lib.selectedHadithBook.arabicTitle,
                    "${hadith.text}\n[${lib.selectedHadithBook.arabicTitle} • حديث رقم ${hadith.number}]",
                  )
                )
                onShowMessage("تم نسخ الحديث الشريف")
              },
              onShareCard = {
                IslamicCardGenerator.shareCard(
                  context = context,
                  title = "حديث شريف",
                  mainText = hadith.text.take(260),
                  sourceText = "${lib.selectedHadithBook.arabicTitle} • رقم ${toArabicDigits(hadith.number)}",
                )
              },
            )
          }

          if (filteredHadiths.size > visibleLimit) {
            item {
              OutlinedButton(
                onClick = { visibleLimit += 50 },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
              ) {
                Text("عرض المزيد (${toArabicDigits(filteredHadiths.size - visibleLimit)} حديث متبقي)")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HadithCard(
  bookTitle: String,
  hadith: HadithItem,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  onCopy: () -> Unit,
  onShareCard: () -> Unit,
) {
  var showExplanation by remember { mutableStateOf(hadith.explanation.isNotBlank()) }
  val isSahih =
    hadith.grade.contains("صحيح") || hadith.grade.contains("متفق")

  SakinaParchmentCard(
    cornerRadius = 20.dp,
    showCornerArabesque = true,
    modifier = Modifier.fillMaxWidth().testTag("hadith_card_${hadith.number}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top editorial metadata header: Book + Hadith Number + Color-coded Grade pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f, fill = false),
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = RoyalEmeraldDeep,
            modifier = Modifier.border(1.dp, GoldCore.copy(alpha = 0.55f), RoundedCornerShape(50)),
          ) {
            Text(
              text = "حديث ${toArabicDigits(hadith.number)}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = GoldBright,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          Text(
            text = bookTitle,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = sakinaCardMutedInk(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (hadith.grade.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(50),
            color = if (isSahih) Color(0x220E6B47) else Color(0x2BC8A252),
            modifier =
              Modifier.border(
                0.8.dp,
                if (isSahih) Color(0x660E6B47) else GoldCore.copy(alpha = 0.55f),
                RoundedCornerShape(50),
              ),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              if (isSahih) {
                Icon(
                  imageVector = Icons.Filled.Verified,
                  contentDescription = null,
                  tint = sakinaCardAccentInk(),
                  modifier = Modifier.size(13.dp),
                )
              }
              Text(
                text = hadith.grade,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isSahih) sakinaCardAccentInk() else sakinaCardInk(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Framed Prophetic Matn with gold eyebrow + subtle 3.dp Gold vertical start stripe
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x0D9C7628))
            .padding(vertical = 12.dp, horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "قال رسول الله ﷺ :",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = sakinaCardAccentInk(),
        )
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.width(3.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(GoldCore)
          )
          Text(
            text = "«${hadith.text}»",
            style = hadithNaskhTextStyle(18),
            color = sakinaCardInk(),
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Scholarly Explanation (Shuruh) cleanly separated from Matn
      if (hadith.explanation.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0x14075B46),
          modifier =
            Modifier.fillMaxWidth()
              .border(0.8.dp, Color(0x28075B46), RoundedCornerShape(14.dp)),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            TextButton(
              onClick = { showExplanation = !showExplanation },
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = if (showExplanation) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = sakinaCardAccentInk(),
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (showExplanation) "الشرح والفائدة المستنبطة" else "عرض الشرح والفائدة المستنبطة",
                color = sakinaCardAccentInk(),
                fontWeight = FontWeight.Bold,
              )
              Spacer(modifier = Modifier.weight(1f))
            }
            AnimatedVisibility(visible = showExplanation) {
              Text(
                text = hadith.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = sakinaCardInk().copy(alpha = 0.88f),
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
              )
            }
          }
        }
      }

      HorizontalDivider(color = Color(0x339C7628))

      // Crisp Editorial Source & Share Pill Buttons + Bookmark/Copy
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = {
            if (hadith.explanation.isNotBlank()) {
              showExplanation = !showExplanation
            } else {
              onCopy()
            }
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.Filled.Verified,
            contentDescription = null,
            tint = sakinaCardAccentInk(),
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "المصدر",
            color = sakinaCardInk(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        OutlinedButton(
          onClick = onShareCard,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.Filled.Share,
            contentDescription = null,
            tint = sakinaCardAccentInk(),
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "مشاركة",
            color = sakinaCardInk(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
            contentDescription = if (isFavorite) "إزالة من المفضلة" else "حفظ في المفضلة",
            tint = if (isFavorite) Color(0xFF9C7628) else sakinaCardMutedInk(),
          )
        }
        IconButton(onClick = onCopy, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(
            imageVector = Icons.Filled.ContentCopy,
            contentDescription = "نسخ الحديث",
            tint = sakinaCardMutedInk(),
          )
        }
      }

      SakinaSourceAttributionChip(
        sourceText = hadith.referenceLabel.ifBlank { bookTitle },
        isScholarlyReviewed = true,
      )
    }
  }
}
