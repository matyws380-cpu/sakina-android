package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Download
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.AqeedaLessonEntry
import com.example.data.FiqhAqeedaRepository
import com.example.data.FiqhIssueEntry
import com.example.data.FiqhMadhabFilter
import com.example.data.IslamicContentEntry
import com.example.data.LibraryMediaFilter
import com.example.designsystem.GoldenScalesEmblem
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaErrorState
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.SakinaSourceAttributionChip
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.editorialProseStyle
import androidx.compose.material.icons.filled.Refresh

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FatwaFiqhLibraryTab(
  uiState: SakinaUiState,
  onSelectFilter: (LibraryMediaFilter) -> Unit,
  onLoadMore: () -> Unit,
  onOpenEntry: (IslamicContentEntry) -> Unit,
) {
  val lib = uiState.libraryState
  // mode 0 = Online IslamHouse (Fatwas/Books), mode 1 = Offline 4-Madhab Fiqh, mode 2 = Offline Aqeeda
  var fiqhSectionMode by remember { mutableIntStateOf(1) }
  var selectedMadhab by remember { mutableStateOf(FiqhMadhabFilter.ALL) }
  var activeIssue by remember { mutableStateOf<FiqhIssueEntry?>(null) }

  val filteredIssues =
    remember(selectedMadhab) {
      when (selectedMadhab) {
        FiqhMadhabFilter.AGREED -> FiqhAqeedaRepository.fiqhIssues.filter { it.isAgreedUpon }
        else -> FiqhAqeedaRepository.fiqhIssues
      }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Royal Emerald Fiqh & Fatwa Hero Card with Manuscript Artwork & Golden Scales Emblem
      item {
        SakinaEmeraldHeroCard {
          Box(modifier = Modifier.fillMaxWidth()) {
            Image(
              painter = painterResource(id = R.drawable.img_fiqh_manuscript_ink),
              contentDescription = "مخطوطات الفقه الإسلامي",
              contentScale = ContentScale.Crop,
              alpha = 0.16f,
              modifier = Modifier.matchParentSize(),
            )
            Row(
              modifier = Modifier.fillMaxWidth().padding(18.dp),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GoldenScalesEmblem(modifier = Modifier.size(64.dp))
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "الفقه الإسلامي والفتاوى",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                )
                Text(
                  text = "العبادات والمعاملات • عرض ميسر للمذاهب الأربعة مع الدليل الشرعي والفتاوى الموثوقة",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFDCEAE2),
                )
              }
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = fiqhSectionMode == 1,
            onClick = { fiqhSectionMode = 1 },
            leadingIcon = { Icon(Icons.Filled.Balance, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text("الفقه والمذاهب الأربعة") },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = RoyalEmeraldSurface,
                selectedLabelColor = GoldBright,
                selectedLeadingIconColor = GoldBright,
              ),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("fiqh_4madhab_chip"),
          )
          FilterChip(
            selected = fiqhSectionMode == 2,
            onClick = { fiqhSectionMode = 2 },
            leadingIcon = { Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text("أصول العقيدة والآداب") },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = RoyalEmeraldSurface,
                selectedLabelColor = GoldBright,
                selectedLeadingIconColor = GoldBright,
              ),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("aqeeda_chip"),
          )
          listOf(
            LibraryMediaFilter.FATWAS,
            LibraryMediaFilter.FIQH_BOOKS,
            LibraryMediaFilter.SUNNAH_BOOKS,
          ).forEach { f ->
            FilterChip(
              selected = fiqhSectionMode == 0 && lib.selectedMediaFilter == f,
              onClick = {
                fiqhSectionMode = 0
                onSelectFilter(f)
              },
              label = { Text(f.label) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RoyalEmeraldSurface,
                  selectedLabelColor = GoldBright,
                ),
              modifier = Modifier.minimumInteractiveComponentSize(),
            )
          }
        }
      }

      when (fiqhSectionMode) {
        1 -> {
          item {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FiqhMadhabFilter.entries.forEach { m ->
                FilterChip(
                  selected = selectedMadhab == m,
                  onClick = { selectedMadhab = m },
                  label = { Text(m.label) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                )
              }
            }
          }

          items(filteredIssues, key = { it.id }) { issue ->
            val focusedMadhabText =
              when (selectedMadhab) {
                FiqhMadhabFilter.HANAFI -> "المذهب الحنفي: ${issue.hanafiOpinion}"
                FiqhMadhabFilter.MALIKI -> "المذهب المالكي: ${issue.malikiOpinion}"
                FiqhMadhabFilter.SHAFII -> "المذهب الشافعي: ${issue.shafiiOpinion}"
                FiqhMadhabFilter.HANBALI -> "المذهب الحنبلي: ${issue.hanbaliOpinion}"
                else -> issue.agreedSummary
              }
            SakinaParchmentCard(
              cornerRadius = 18.dp,
              showCornerArabesque = false,
              onClick = { activeIssue = issue },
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
                  Surface(shape = RoundedCornerShape(50), color = Color(0x1E075B46)) {
                    Text(
                      text = issue.chapter,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = sakinaCardInk(),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                  }
                  if (issue.isAgreedUpon) {
                    Surface(shape = RoundedCornerShape(50), color = Color(0x33C8A252)) {
                      Text(
                        text = "متفق عليه غالباً",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = sakinaCardInk(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                }
                Text(
                  text = issue.title,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
                Text(text = focusedMadhabText, style = MaterialTheme.typography.bodyMedium, color = sakinaCardMutedInk())
                Text(
                  text = "الدليل: ${issue.evidence}",
                  style = MaterialTheme.typography.labelMedium,
                  color = sakinaCardInk(),
                )
              }
            }
          }
        }

        2 -> {
          items(FiqhAqeedaRepository.aqeedaLessons, key = { it.id }) { lesson: AqeedaLessonEntry ->
            SakinaQuietCard(
              cornerRadius = 18.dp,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(shape = RoundedCornerShape(50), color = Color(0x33C8A252)) {
                  Text(
                    text = lesson.pillarLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = sakinaCardInk(),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Text(text = lesson.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = sakinaCardInk())
                Text(text = lesson.explanation, style = editorialProseStyle(15), color = sakinaCardInk())
                Surface(shape = MaterialTheme.shapes.small, color = Color(0x18075B46)) {
                  Text(
                    text = "الدليل: ${lesson.quranAndSunnahProof}",
                    style = MaterialTheme.typography.labelMedium,
                    color = sakinaCardInk(),
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                  )
                }
                Text(
                  text = "الثمرة الإيمانية: ${lesson.practicalFruit}",
                  style = MaterialTheme.typography.bodySmall,
                  color = sakinaCardMutedInk(),
                )
              }
            }
          }
        }

        else -> {
          if (lib.isLoadingMedia && lib.mediaEntries.isEmpty()) {
            item {
              Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
              }
            }
          } else if (lib.mediaError != null && lib.mediaEntries.isEmpty()) {
            item {
              SakinaErrorState(
                icon = Icons.Filled.Refresh,
                title = "تعذر تحميل المكتبة الفقهية",
                details = lib.mediaError,
                retryLabel = "إعادة المحاولة",
                onRetry = { onSelectFilter(lib.selectedMediaFilter) },
              )
            }
          } else {
            items(lib.mediaEntries, key = { it.id }) { entry ->
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onOpenEntry(entry) },
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  if (entry.summary.isNotBlank()) {
                    Text(
                      text = entry.summary,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = entry.author,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f),
                    )
                    if (!entry.attachmentType.isNullOrBlank()) {
                      Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                          Icon(
                            Icons.Filled.Download,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                          )
                          Text(
                            text = entry.attachmentType.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }

            item {
              OutlinedButton(
                onClick = onLoadMore,
                enabled = !lib.isLoadingMedia,
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
              ) {
                Text(if (lib.isLoadingMedia) "جاري التحميل..." else "تحميل المزيد")
              }
            }
          }
        }
      }
    }
  }

  val issue = activeIssue
  if (issue != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = { activeIssue = null }, sheetState = sheetState) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(text = issue.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        SakinaSourceAttributionChip(
          sourceText = "عرض مقارن معتمد للمذاهب الأربعة",
          isScholarlyReviewed = true,
        )
        Text(text = issue.agreedSummary, style = editorialProseStyle(15))
        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
          Text(
            text = "الدليل الشرعي: ${issue.evidence}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
          )
        }
        HorizontalDivider()
        Text("أقوال المذاهب الفقهية الأربعة:", style = MaterialTheme.typography.titleMedium)
        listOf(
          "المذهب الحنفي" to issue.hanafiOpinion,
          "المذهب المالكي" to issue.malikiOpinion,
          "المذهب الشافعي" to issue.shafiiOpinion,
          "المذهب الحنبلي" to issue.hanbaliOpinion,
        ).forEach { (madhab, opinion) ->
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(madhab, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
              Text(opinion, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}
