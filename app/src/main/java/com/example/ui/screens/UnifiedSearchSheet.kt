package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ArabicTextNormalizer
import com.example.data.AllahNamesRepository
import com.example.data.AzkarRepository
import com.example.data.FiqhAqeedaRepository
import com.example.data.HadithBookId
import com.example.data.HadithItem
import com.example.data.ProphetsSahabaRepository
import com.example.data.RuqyahDuasRepository
import com.example.data.SeerahHistoryStoriesRepository
import com.example.designsystem.SakinaEmptyState
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.model.SurahCatalog
import com.example.ui.LibrarySubTab
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmeraldDeep

private enum class SearchScopeFilter(val id: String, val label: String) {
  ALL("all", "الكل"),
  QURAN("quran", "القرآن"),
  HADITH("hadith", "الأحاديث"),
  AZKAR("azkar", "الأذكار"),
  DUAS("duas", "الأدعية"),
  STORIES("stories", "السير والقصص"),
  FIQH("fiqh", "الفقه والعقيدة"),
  NAMES("names", "أسماء الله"),
}

private sealed interface SearchHitTarget {
  data class Surah(val surahNumber: Int) : SearchHitTarget
  data class Ayah(val surahNumber: Int, val verseNumber: Int) : SearchHitTarget
  data class Hadith(val bookId: HadithBookId, val query: String) : SearchHitTarget
  data class Azkar(val categoryId: String) : SearchHitTarget
  data object NamesAndRuqyah : SearchHitTarget
  data class Library(val subTab: LibrarySubTab) : SearchHitTarget
}

private data class UnifiedSearchHit(
  val id: String,
  val scope: SearchScopeFilter,
  val badge: String,
  val title: String,
  val snippet: String,
  val icon: ImageVector,
  val target: SearchHitTarget,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedSearchSheet(
  uiState: SakinaUiState,
  loadedHadiths: List<Pair<HadithBookId, HadithItem>>,
  onDismiss: () -> Unit,
  onSearchQuranQuery: (String) -> Unit,
  onAddRecentSearch: (String) -> Unit,
  onClearRecentSearches: () -> Unit,
  onOpenSurah: (Int) -> Unit,
  onOpenAyah: (Int, Int) -> Unit = { surah, _ -> onOpenSurah(surah) },
  onOpenHadith: (HadithBookId, String) -> Unit,
  onOpenAzkarCategory: (String) -> Unit,
  onOpenNamesRuqyah: () -> Unit,
  onOpenLibrarySubTab: (LibrarySubTab) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var query by remember { mutableStateOf("") }
  var selectedScope by remember { mutableStateOf(SearchScopeFilter.ALL) }

  val normQuery = remember(query) { ArabicTextNormalizer.normalizeForSearch(query) }

  val allResults =
    remember(normQuery, selectedScope, uiState.quranAyahSearchResults, loadedHadiths) {
      if (normQuery.length < 2) {
        emptyList()
      } else {
        val list = mutableListOf<UnifiedSearchHit>()

        if (selectedScope == SearchScopeFilter.ALL || selectedScope == SearchScopeFilter.QURAN) {
          SurahCatalog.all
            .filter {
              ArabicTextNormalizer.normalizeForSearch(it.arabicName).contains(normQuery) ||
                it.number.toString() == query.trim()
            }
            .take(8)
            .forEach { surah ->
              list.add(
                UnifiedSearchHit(
                  id = "surah_${surah.number}",
                  scope = SearchScopeFilter.QURAN,
                  badge = "سورة",
                  title = "سورة ${surah.arabicName} (${surah.ayahCount} آية)",
                  snippet = "${if (surah.isMakki) "مكية" else "مدنية"} • اضغط للقراءة الفورية في المصحف",
                  icon = Icons.Filled.MenuBook,
                  target = SearchHitTarget.Surah(surah.number),
                )
              )
            }

          uiState.quranAyahSearchResults.take(15).forEach { v ->
            val surah = SurahCatalog.find(v.chapter)
            list.add(
              UnifiedSearchHit(
                id = "ayah_${v.chapter}_${v.verse}",
                scope = SearchScopeFilter.QURAN,
                badge = "القرآن الكريم",
                title = "سورة ${surah.arabicName} • الآية ${v.verse}",
                snippet = v.text,
                icon = Icons.Filled.MenuBook,
                target = SearchHitTarget.Ayah(v.chapter, v.verse),
              )
            )
          }
        }

        if (selectedScope == SearchScopeFilter.ALL || selectedScope == SearchScopeFilter.HADITH) {
          loadedHadiths
            .asSequence()
            .filter { (_, h) -> ArabicTextNormalizer.normalizeForSearch(h.text).contains(normQuery) }
            .take(12)
            .forEach { (book, item) ->
              list.add(
                UnifiedSearchHit(
                  id = "hadith_${book.id}_${item.number}",
                  scope = SearchScopeFilter.HADITH,
                  badge = book.arabicTitle,
                  title = "حديث رقم ${item.number}${if (item.grade.isNotBlank()) " • ${item.grade}" else ""}",
                  snippet = item.text,
                  icon = Icons.Filled.AutoStories,
                  target = SearchHitTarget.Hadith(book, query.trim()),
                )
              )
            }
        }

        if (selectedScope == SearchScopeFilter.ALL || selectedScope == SearchScopeFilter.AZKAR) {
          AzkarRepository.categories.forEach { cat ->
            cat.items
              .filter {
                ArabicTextNormalizer.normalizeForSearch(it.text).contains(normQuery) ||
                  ArabicTextNormalizer.normalizeForSearch(it.virtue).contains(normQuery)
              }
              .take(5)
              .forEach { item ->
                list.add(
                  UnifiedSearchHit(
                    id = "azkar_${cat.id}_${item.id}",
                    scope = SearchScopeFilter.AZKAR,
                    badge = cat.title,
                    title = item.reference.ifBlank { cat.title },
                    snippet = item.text,
                    icon = Icons.Filled.Favorite,
                    target = SearchHitTarget.Azkar(cat.id),
                  )
                )
              }
          }
        }

        if (selectedScope == SearchScopeFilter.ALL || selectedScope == SearchScopeFilter.DUAS) {
          RuqyahDuasRepository.items
            .filter {
              ArabicTextNormalizer.normalizeForSearch(it.title).contains(normQuery) ||
                ArabicTextNormalizer.normalizeForSearch(it.arabicText).contains(normQuery)
            }
            .take(8)
            .forEach { dua ->
              list.add(
                UnifiedSearchHit(
                  id = "dua_${dua.id}",
                  scope = SearchScopeFilter.DUAS,
                  badge = dua.category,
                  title = dua.title,
                  snippet = dua.arabicText,
                  icon = Icons.Filled.Favorite,
                  target = SearchHitTarget.NamesAndRuqyah,
                )
              )
            }
        }

        if (selectedScope == SearchScopeFilter.ALL || selectedScope == SearchScopeFilter.STORIES) {
          (ProphetsSahabaRepository.prophets + ProphetsSahabaRepository.sahaba)
            .filter {
              ArabicTextNormalizer.normalizeForSearch(it.name).contains(normQuery) ||
                ArabicTextNormalizer.normalizeForSearch(it.summary).contains(normQuery)
            }
            .take(6)
            .forEach { bio ->
              list.add(
                UnifiedSearchHit(
                  id = "bio_${bio.id}",
                  scope = SearchScopeFilter.STORIES,
                  badge = if (bio.isProphet) "قصص الأنبياء" else "سير الصحابة",
                  title = bio.name,
                  snippet = bio.summary,
                  icon = Icons.Filled.Person,
                  target = SearchHitTarget.Library(LibrarySubTab.PROPHETS_SAHABA),
                )
              )
            }

          SeerahHistoryStoriesRepository.seerahChapters
            .filter {
              ArabicTextNormalizer.normalizeForSearch(it.title).contains(normQuery) ||
                ArabicTextNormalizer.normalizeForSearch(it.summary).contains(normQuery)
            }
            .take(5)
            .forEach { ch ->
              list.add(
                UnifiedSearchHit(
                  id = "seerah_${ch.id}",
                  scope = SearchScopeFilter.STORIES,
                  badge = "السيرة النبوية",
                  title = "${ch.title} • ${ch.period}",
                  snippet = ch.summary,
                  icon = Icons.Filled.AutoStories,
                  target = SearchHitTarget.Library(LibrarySubTab.PROPHETS_SAHABA),
                )
              )
            }

          SeerahHistoryStoriesRepository.quranicStories12
            .filter {
              ArabicTextNormalizer.normalizeForSearch(it.title).contains(normQuery) ||
                ArabicTextNormalizer.normalizeForSearch(it.summary).contains(normQuery)
            }
            .take(5)
            .forEach { st ->
              list.add(
                UnifiedSearchHit(
                  id = "qstory_${st.id}",
                  scope = SearchScopeFilter.STORIES,
                  badge = "قصص القرآن",
                  title = "${st.title} (${st.surahRef})",
                  snippet = st.summary,
                  icon = Icons.Filled.AutoStories,
                  target = SearchHitTarget.Library(LibrarySubTab.PROPHETS_SAHABA),
                )
              )
            }
        }

        if (selectedScope == SearchScopeFilter.ALL || selectedScope == SearchScopeFilter.FIQH) {
          FiqhAqeedaRepository.fiqhIssues
            .filter {
              ArabicTextNormalizer.normalizeForSearch(it.title).contains(normQuery) ||
                ArabicTextNormalizer.normalizeForSearch(it.agreedSummary).contains(normQuery)
            }
            .take(6)
            .forEach { issue ->
              list.add(
                UnifiedSearchHit(
                  id = "fiqh_${issue.id}",
                  scope = SearchScopeFilter.FIQH,
                  badge = "فقه • ${issue.chapter}",
                  title = issue.title,
                  snippet = issue.agreedSummary,
                  icon = Icons.Filled.Balance,
                  target = SearchHitTarget.Library(LibrarySubTab.FATWA_FIQH),
                )
              )
            }

          FiqhAqeedaRepository.aqeedaLessons
            .filter {
              ArabicTextNormalizer.normalizeForSearch(it.title).contains(normQuery) ||
                ArabicTextNormalizer.normalizeForSearch(it.explanation).contains(normQuery)
            }
            .take(4)
            .forEach { lesson ->
              list.add(
                UnifiedSearchHit(
                  id = "aqeeda_${lesson.id}",
                  scope = SearchScopeFilter.FIQH,
                  badge = "العقيدة",
                  title = lesson.title,
                  snippet = lesson.explanation,
                  icon = Icons.Filled.AutoAwesome,
                  target = SearchHitTarget.Library(LibrarySubTab.FATWA_FIQH),
                )
              )
            }
        }

        if (selectedScope == SearchScopeFilter.ALL || selectedScope == SearchScopeFilter.NAMES) {
          AllahNamesRepository.all
            .filter {
              ArabicTextNormalizer.normalizeForSearch(it.name).contains(normQuery) ||
                ArabicTextNormalizer.normalizeForSearch(it.meaning).contains(normQuery)
            }
            .take(6)
            .forEach { entry ->
              list.add(
                UnifiedSearchHit(
                  id = "name_${entry.number}",
                  scope = SearchScopeFilter.NAMES,
                  badge = "أسماء الله الحسنى",
                  title = "${entry.number}. ${entry.name}",
                  snippet = entry.meaning,
                  icon = Icons.Filled.AutoAwesome,
                  target = SearchHitTarget.NamesAndRuqyah,
                )
              )
            }
        }

        list
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().fillMaxHeight(0.9f).padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "البحث الشامل في سكينة",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("close_unified_search"),
        ) {
          Icon(imageVector = Icons.Filled.Close, contentDescription = "إغلاق البحث")
        }
      }

      OutlinedTextField(
        value = query,
        onValueChange = {
          query = it
          onSearchQuranQuery(it)
        },
        placeholder = { Text("ابحث في القرآن، الأحاديث، الأذكار، الفقه، السيرة...") },
        leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(
              onClick = {
                query = ""
                onSearchQuranQuery("")
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(imageVector = Icons.Filled.Clear, contentDescription = "مسح")
            }
          }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("unified_search_input"),
      )

      // Scope Filter Pills
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        SearchScopeFilter.entries.forEach { scope ->
          FilterChip(
            selected = selectedScope == scope,
            onClick = { selectedScope = scope },
            label = { Text(scope.label) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = RoyalEmeraldDeep,
                selectedLabelColor = GoldBright,
              ),
            modifier = Modifier.minimumInteractiveComponentSize(),
          )
        }
      }

      if (normQuery.length < 2) {
        if (uiState.persisted.recentSearches.isNotEmpty()) {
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
                imageVector = Icons.Filled.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "عمليات البحث السابقة",
                style = MaterialTheme.typography.titleSmall,
              )
            }
            TextButton(onClick = onClearRecentSearches) {
              Text("مسح الكل")
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            uiState.persisted.recentSearches.forEach { oldQ ->
              FilterChip(
                selected = false,
                onClick = {
                  query = oldQ
                  onSearchQuranQuery(oldQ)
                },
                label = { Text(oldQ) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              )
            }
          }
        }

        Text(
          text = "اقتراحات سريعة للبحث:",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 4.dp),
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf("آية الكرسي", "الصبر", "الوضوء", "الاستغفار", "عمر بن الخطاب", "الرحمة").forEach { tip ->
            FilterChip(
              selected = false,
              onClick = {
                query = tip
                onSearchQuranQuery(tip)
              },
              label = { Text(tip) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            )
          }
        }
      } else if (allResults.isEmpty()) {
        SakinaEmptyState(
          icon = Icons.Filled.SearchOff,
          title = "لا توجد نتائج مطابقة لـ «$query»",
          subtitle = "جرّب كلمة أبسط أو اختر نطاق «الكل» من الأعلى.",
          actionLabel = if (selectedScope != SearchScopeFilter.ALL) "البحث في كل الأقسام" else null,
          onAction =
            if (selectedScope != SearchScopeFilter.ALL) {
              { selectedScope = SearchScopeFilter.ALL }
            } else null,
          modifier = Modifier.padding(vertical = 16.dp),
        )
      } else {
        Text(
          text = "${allResults.size} نتيجة مطابقة",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.secondary,
        )

        LazyColumn(
          modifier = Modifier.fillMaxWidth().weight(1f),
          contentPadding = PaddingValues(bottom = 20.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(allResults, key = { it.id }) { hit ->
            SakinaQuietCard(
              cornerRadius = 16.dp,
              onClick = {
                onAddRecentSearch(query)
                onDismiss()
                when (val t = hit.target) {
                  is SearchHitTarget.Surah -> onOpenSurah(t.surahNumber)
                  is SearchHitTarget.Ayah -> onOpenAyah(t.surahNumber, t.verseNumber)
                  is SearchHitTarget.Hadith -> onOpenHadith(t.bookId, t.query)
                  is SearchHitTarget.Azkar -> onOpenAzkarCategory(t.categoryId)
                  SearchHitTarget.NamesAndRuqyah -> onOpenNamesRuqyah()
                  is SearchHitTarget.Library -> onOpenLibrarySubTab(t.subTab)
                }
              },
              modifier = Modifier.fillMaxWidth().testTag("search_hit_${hit.id}"),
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
                    imageVector = hit.icon,
                    contentDescription = null,
                    tint = RoyalEmeraldDeep,
                    modifier = Modifier.size(18.dp),
                  )
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = RoyalEmeraldDeep,
                  ) {
                    Text(
                      text = hit.badge,
                      style = MaterialTheme.typography.labelSmall,
                      color = GoldBright,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                  Spacer(modifier = Modifier.width(4.dp))
                }

                HighlightedArabicText(
                  text = hit.title,
                  query = query,
                  style = MaterialTheme.typography.titleSmall,
                  color = sakinaCardInk(),
                  maxLines = 2,
                )
                HighlightedArabicText(
                  text = hit.snippet,
                  query = query,
                  style = MaterialTheme.typography.bodySmall,
                  color = sakinaCardMutedInk(),
                  maxLines = 3,
                )
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
    }
  }
}

@Composable
private fun HighlightedArabicText(
  text: String,
  query: String,
  style: TextStyle,
  color: Color,
  maxLines: Int,
) {
  val ranges = remember(text, query) { ArabicTextNormalizer.findMatchRanges(text, query) }
  val highlightBg = MaterialTheme.colorScheme.secondaryContainer
  val highlightFg = MaterialTheme.colorScheme.primary

  val annotated =
    remember(text, ranges, highlightBg, highlightFg) {
      buildAnnotatedString {
        append(text)
        ranges.forEach { range ->
          val start = range.first.coerceIn(0, text.length)
          val end = (range.last + 1).coerceIn(start, text.length)
          if (end > start) {
            addStyle(
              style =
                SpanStyle(
                  background = highlightBg,
                  color = highlightFg,
                  fontWeight = FontWeight.Bold,
                ),
              start = start,
              end = end,
            )
          }
        }
      }
    }

  Text(
    text = annotated,
    style = style,
    color = color,
    maxLines = maxLines,
    overflow = TextOverflow.Ellipsis,
  )
}
