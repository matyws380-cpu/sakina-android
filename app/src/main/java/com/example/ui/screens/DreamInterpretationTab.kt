package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.DreamInterpretationRepository
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaEmptyState
import com.example.designsystem.SakinaErrorState
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.SakinaSourceAttributionChip
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.model.DreamAiAnalysisResult
import com.example.model.DreamCategory
import com.example.model.DreamJournalEntry
import com.example.ui.DreamAiUiState
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.editorialProseStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DreamInterpretationTab(
  uiState: SakinaUiState,
  onInterpretAi: (String) -> Unit,
  onAnalyzeOffline: (String) -> Unit,
  onClearAiResult: () -> Unit,
  onSaveJournal: (title: String, dreamText: String, summary: String, classification: String, isAiAssisted: Boolean) -> Unit,
  onDeleteJournal: (String) -> Unit,
  onOpenSleepAzkar: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  // 0 = المعبر الذكي, 1 = موسوعة الرموز, 2 = الآداب النبوية, 3 = دفتر رؤاي
  var sectionIndex by rememberSaveable { mutableIntStateOf(0) }
  var dreamTitle by rememberSaveable { mutableStateOf("") }
  var dreamInput by rememberSaveable { mutableStateOf("") }
  var symbolQuery by rememberSaveable { mutableStateOf("") }
  var selectedSymbolCategory by remember { mutableStateOf<DreamCategory?>(null) }

  val context = LocalContext.current
  val dreamAiState = uiState.libraryState.dreamAiState
  val journalEntries = uiState.persisted.dreamJournalEntries

  val filteredSymbols =
    remember(symbolQuery, selectedSymbolCategory) {
      DreamInterpretationRepository.searchSymbols(symbolQuery, selectedSymbolCategory)
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Hero Banner
      item(key = "dreams_hero") {
        SakinaEmeraldHeroCard {
          Box(modifier = Modifier.fillMaxWidth()) {
            Image(
              painter = painterResource(id = R.drawable.vec_islamic_stars_banner),
              contentDescription = null,
              contentScale = ContentScale.Crop,
              alpha = 0.25f,
              modifier = Modifier.matchParentSize(),
            )
            Row(
              modifier = Modifier.fillMaxWidth().padding(18.dp),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier.size(58.dp)
                    .clip(CircleShape)
                    .background(Color(0x28C8A252))
                    .border(1.2.dp, SakinaGoldBorderBrush, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.NightsStay,
                  contentDescription = "تعبير الرؤى وآدابها",
                  tint = GoldBright,
                  modifier = Modifier.size(28.dp),
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "تعبير الرؤى وآدابها",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                )
                Text(
                  text = "استرشاد شرعي لطيف بالضوابط النبوية + موسوعة الرموز بدون نت ودفتر خاص بك",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFDCEAE2),
                )
              }
            }
          }
        }
      }

      // Section Pills
      item(key = "dreams_sections") {
        val pills =
          listOf(
            Triple(0, "المعبر الذكي", Icons.Filled.Psychology),
            Triple(1, "موسوعة الرموز (${toArabicDigits(DreamInterpretationRepository.symbols.size)})", Icons.Filled.Book),
            Triple(2, "الآداب النبوية", Icons.Filled.Verified),
            Triple(3, "دفتر رؤاي (${toArabicDigits(journalEntries.size)})", Icons.Filled.MenuBook),
          )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          pills.forEach { (idx, label, icon) ->
            FilterChip(
              selected = sectionIndex == idx,
              onClick = { sectionIndex = idx },
              leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
              label = { Text(label, fontWeight = if (sectionIndex == idx) FontWeight.Bold else FontWeight.Normal) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RoyalEmeraldSurface,
                  selectedLabelColor = GoldBright,
                  selectedLeadingIconColor = GoldBright,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("dream_subtab_$idx"),
            )
          }
        }
      }

      when (sectionIndex) {
        0 -> {
          item(key = "dream_ai_composer") {
            SakinaParchmentCard(
              cornerRadius = 20.dp,
              showCornerArabesque = false,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "اكتب تفاصيل الرؤيا بإيجاز",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
                Text(
                  text = "تنبيه مهم: تعبير الرؤى اجتهاد وظنّ استئناسي لا يُبنى عليه حكم شرعي أو قرار مصيري.",
                  style = MaterialTheme.typography.labelSmall,
                  color = sakinaCardMutedInk(),
                )

                OutlinedTextField(
                  value = dreamTitle,
                  onValueChange = { dreamTitle = it },
                  label = { Text("عنوان مختصر للرؤيا (اختياري)") },
                  singleLine = true,
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.fillMaxWidth().testTag("dream_title_input"),
                )

                OutlinedTextField(
                  value = dreamInput,
                  onValueChange = { dreamInput = it },
                  label = { Text("ما الذي رأيته في منامك؟") },
                  placeholder = { Text("مثال: رأيت أنني أتوضأ بماء صافٍ وأصلي في المسجد...") },
                  minLines = 3,
                  maxLines = 6,
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.fillMaxWidth().testTag("dream_text_input"),
                )

                SakinaGoldButton(
                  onClick = { onInterpretAi(dreamInput) },
                  modifier = Modifier.fillMaxWidth().testTag("dream_interpret_ai_btn"),
                ) {
                  Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                  Text("تفسير الرؤيا بالمعبر الذكي")
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedButton(
                    onClick = {
                      if (dreamInput.trim().isEmpty()) {
                        onShowMessage("اكتب وصف الرؤيا أولاً لاستخلاص رموزها")
                      } else {
                        onAnalyzeOffline(dreamInput)
                      }
                    },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("dream_analyze_offline_btn"),
                  ) {
                    Icon(Icons.Filled.OfflineBolt, contentDescription = null, modifier = Modifier.size(16.dp), tint = sakinaCardAccentInk())
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("استخلاص بدون نت", color = sakinaCardInk())
                  }
                  OutlinedButton(
                    onClick = {
                      if (dreamInput.trim().isEmpty()) {
                        onShowMessage("اكتب نص الرؤيا لحفظها في دفترك")
                      } else {
                        onSaveJournal(dreamTitle, dreamInput, "", "رؤيا محفوظة", false)
                        dreamTitle = ""
                        onShowMessage("تم حفظ الرؤيا في دفترك الشخصي")
                      }
                    },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("dream_save_draft_btn"),
                  ) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = sakinaCardAccentInk())
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حفظ سريع بالدفتر", color = sakinaCardInk())
                  }
                }
              }
            }
          }

          when (dreamAiState) {
            DreamAiUiState.Idle -> Unit
            DreamAiUiState.Loading -> {
              item(key = "dream_ai_loading") {
                SakinaParchmentCard(cornerRadius = 18.dp, showCornerArabesque = false) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    CircularProgressIndicator(color = RoyalEmeraldDeep)
                    Text(
                      text = "جاري تحليل الرموز واستحضار الضوابط الشرعية...",
                      style = MaterialTheme.typography.bodyMedium,
                      color = sakinaCardInk(),
                      textAlign = TextAlign.Center,
                    )
                  }
                }
              }
            }

            is DreamAiUiState.Error -> {
              item(key = "dream_ai_error") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  SakinaErrorState(
                    icon = Icons.Filled.OfflineBolt,
                    title = "تعذر إتمام التفسير المتصل",
                    details = dreamAiState.message,
                    retryLabel = "استخلاص الرموز بدون نت",
                    onRetry = { onAnalyzeOffline(dreamInput) },
                  )
                  TextButton(
                    onClick = onClearAiResult,
                    modifier = Modifier.align(Alignment.End),
                  ) {
                    Text("إغلاق")
                  }
                }
              }
            }

            is DreamAiUiState.Success -> {
              item(key = "dream_ai_result") {
                DreamAnalysisResultCard(
                  result = dreamAiState.result,
                  onCopy = {
                    val res = dreamAiState.result
                    val clipText =
                      buildString {
                        appendLine("التصنيف: ${res.classification}")
                        appendLine(res.summary)
                        if (res.matchedSymbols.isNotEmpty()) {
                          appendLine("\nدلالات الرموز:")
                          res.matchedSymbols.forEach { (sym, meaning) ->
                            appendLine("• $sym: $meaning")
                          }
                        }
                        if (res.practicalAdvice.isNotBlank()) {
                          appendLine("\nالتوجيه الإيماني:\n${res.practicalAdvice}")
                        }
                      }
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("تعبير الرؤيا", clipText))
                    onShowMessage("تم نسخ التفسير")
                  },
                  onSaveToJournal = {
                    onSaveJournal(
                      dreamTitle,
                      dreamInput,
                      dreamAiState.result.summary,
                      dreamAiState.result.classification,
                      dreamAiState.result.isFromAi,
                    )
                    onShowMessage("تم حفظ الرؤيا وتفسيرها في دفتر رؤاي")
                  },
                  onDismiss = onClearAiResult,
                )
              }
            }
          }
        }

        1 -> {
          item(key = "symbols_search") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(
                value = symbolQuery,
                onValueChange = { symbolQuery = it },
                placeholder = { Text("ابحث عن رمز (ماء، كعبة، مطر، مفتاح، سفر...)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                  if (symbolQuery.isNotEmpty()) {
                    IconButton(onClick = { symbolQuery = "" }) {
                      Icon(Icons.Filled.Clear, contentDescription = "مسح")
                    }
                  }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("dream_symbol_search_input"),
              )

              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                FilterChip(
                  selected = selectedSymbolCategory == null,
                  onClick = { selectedSymbolCategory = null },
                  label = { Text("الكل") },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = RoyalEmeraldDeep,
                      selectedLabelColor = GoldBright,
                    ),
                )
                DreamCategory.entries.forEach { cat ->
                  FilterChip(
                    selected = selectedSymbolCategory == cat,
                    onClick = { selectedSymbolCategory = if (selectedSymbolCategory == cat) null else cat },
                    label = { Text(cat.arabicTitle) },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalEmeraldDeep,
                        selectedLabelColor = GoldBright,
                      ),
                  )
                }
              }
            }
          }

          if (filteredSymbols.isEmpty()) {
            item(key = "symbols_empty") {
              SakinaEmptyState(
                icon = Icons.Filled.Search,
                title = "لا توجد رموز مطابقة",
                subtitle = "جرّب البحث بكلمة مفردة مثل (ماء، نور، مسجد، مطر) أو اختر «الكل».",
                actionLabel = if (symbolQuery.isNotBlank() || selectedSymbolCategory != null) "عرض جميع الرموز" else null,
                onAction =
                  if (symbolQuery.isNotBlank() || selectedSymbolCategory != null) {
                    {
                      symbolQuery = ""
                      selectedSymbolCategory = null
                    }
                  } else null,
              )
            }
          } else {
            items(filteredSymbols, key = { it.id }) { sym ->
              SakinaQuietCard(
                cornerRadius = 18.dp,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = sym.keyword,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = sakinaCardInk(),
                      modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(50), color = Color(0x1E075B46)) {
                      Text(
                        text = sym.category.arabicTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = sakinaCardAccentInk(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                      )
                    }
                  }
                  Text(
                    text = sym.classicalMeaning,
                    style = editorialProseStyle(15),
                    color = sakinaCardInk(),
                  )
                  if (sym.positiveIndicators.isNotBlank()) {
                    Text(
                      text = "بشارة ومعانٍ: ${sym.positiveIndicators}",
                      style = MaterialTheme.typography.bodySmall,
                      color = sakinaCardAccentInk(),
                    )
                  }
                  Text(
                    text = "التوجيه: ${sym.advisoryNote} (${sym.sourceRef})",
                    style = MaterialTheme.typography.labelSmall,
                    color = sakinaCardMutedInk(),
                  )
                }
              }
            }
          }
        }

        2 -> {
          items(DreamInterpretationRepository.etiquetteRules, key = { it.id }) { rule ->
            SakinaParchmentCard(
              cornerRadius = 18.dp,
              showCornerArabesque = false,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = rule.title,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
                Text(
                  text = rule.guidance,
                  style = MaterialTheme.typography.bodyMedium,
                  color = sakinaCardInk(),
                )
                Surface(shape = RoundedCornerShape(10.dp), color = Color(0x18075B46)) {
                  Text(
                    text = "المستند النبوي: ${rule.reference}",
                    style = MaterialTheme.typography.labelSmall,
                    color = sakinaCardAccentInk(),
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                  )
                }
              }
            }
          }

          item(key = "dreams_sleep_azkar_link") {
            SakinaGoldButton(
              onClick = onOpenSleepAzkar,
              modifier = Modifier.fillMaxWidth().testTag("dream_open_sleep_azkar_btn"),
            ) {
              Icon(Icons.Filled.Bedtime, contentDescription = null, modifier = Modifier.size(18.dp))
              Text("قراءة أذكار النوم والتحصين قبل المنام")
            }
          }
        }

        else -> {
          if (journalEntries.isEmpty()) {
            item(key = "journal_empty") {
              SakinaEmptyState(
                icon = Icons.Filled.MenuBook,
                title = "دفتر الرؤى فارغ حالياً",
                subtitle = "احفظ رؤاك الصالحة وتفسيراتها هنا لتبقى محفوظة على جهازك فقط.",
                actionLabel = "كتابة رؤيا جديدة",
                onAction = { sectionIndex = 0 },
              )
            }
          } else {
            items(journalEntries, key = { it.id }) { entry ->
              DreamJournalCard(
                entry = entry,
                onDelete = { onDeleteJournal(entry.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DreamAnalysisResultCard(
  result: DreamAiAnalysisResult,
  onCopy: () -> Unit,
  onSaveToJournal: () -> Unit,
  onDismiss: () -> Unit,
) {
  SakinaParchmentCard(
    cornerRadius = 20.dp,
    showCornerArabesque = false,
    modifier = Modifier.fillMaxWidth().testTag("dream_result_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(shape = RoundedCornerShape(50), color = RoyalEmeraldDeep) {
          Text(
            text = result.classification,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = GoldBright,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
          )
        }
        Surface(shape = RoundedCornerShape(50), color = Color(0x28C8A252)) {
          Text(
            text =
              when {
                result.isFromCache && result.isFromAi -> "من الذاكرة المحلية • 0 بايت"
                !result.isFromAi -> "تحليل محلي • بدون نت"
                else -> "المعبر الذكي"
              },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = result.summary,
        style = editorialProseStyle(16),
        color = sakinaCardInk(),
      )

      SakinaSourceAttributionChip(
        sourceText = "الضوابط النبوية لتعبير الرؤى",
        isScholarlyReviewed = true,
      )

      if (result.matchedSymbols.isNotEmpty()) {
        Surface(shape = RoundedCornerShape(14.dp), color = Color(0x16075B46)) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "دلالات الرموز:",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = sakinaCardAccentInk(),
            )
            result.matchedSymbols.forEach { (sym, meaning) ->
              Text(
                text = "• $sym: $meaning",
                style = MaterialTheme.typography.bodyMedium,
                color = sakinaCardInk(),
              )
            }
          }
        }
      }

      if (result.practicalAdvice.isNotBlank()) {
        Text(
          text = "التوجيه الإيماني: ${result.practicalAdvice}",
          style = MaterialTheme.typography.bodyMedium,
          color = sakinaCardAccentInk(),
          fontWeight = FontWeight.SemiBold,
        )
      }

      if (result.etiquetteReminder.isNotBlank()) {
        Text(
          text = result.etiquetteReminder,
          style = MaterialTheme.typography.labelSmall,
          color = sakinaCardMutedInk(),
        )
      }

      HorizontalDivider(color = GoldCore.copy(alpha = 0.25f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SakinaGoldButton(
          onClick = onSaveToJournal,
          modifier = Modifier.weight(1f).testTag("dream_save_result_btn"),
        ) {
          Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
          Text("حفظ بالدفتر")
        }
        IconButton(onClick = onCopy, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(Icons.Filled.ContentCopy, contentDescription = "نسخ", tint = sakinaCardAccentInk())
        }
        TextButton(onClick = onDismiss) {
          Text("إخفاء", color = sakinaCardMutedInk())
        }
      }
    }
  }
}

@Composable
private fun DreamJournalCard(
  entry: DreamJournalEntry,
  onDelete: () -> Unit,
) {
  val dateLabel =
    remember(entry.createdAtMillis, entry.hijriDate) {
      val timeFmt = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale("ar")).format(Date(entry.createdAtMillis))
      if (entry.hijriDate.isNotBlank()) "${entry.hijriDate} • $timeFmt" else timeFmt
    }
  SakinaParchmentCard(
    cornerRadius = 18.dp,
    showCornerArabesque = false,
    modifier = Modifier.fillMaxWidth().testTag("dream_journal_card_${entry.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(shape = RoundedCornerShape(50), color = Color(0x1E075B46)) {
          Text(
            text = entry.classification,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = sakinaCardAccentInk(),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = dateLabel,
            style = MaterialTheme.typography.labelSmall,
            color = sakinaCardMutedInk(),
          )
          IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "حذف الرؤيا",
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
      Text(
        text = entry.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = sakinaCardInk(),
      )
      Text(
        text = entry.dreamText,
        style = MaterialTheme.typography.bodyMedium,
        color = sakinaCardInk(),
      )
      if (entry.interpretationSummary.isNotBlank()) {
        Surface(shape = RoundedCornerShape(10.dp), color = Color(0x18C8A252)) {
          Text(
            text = entry.interpretationSummary,
            style = MaterialTheme.typography.bodySmall,
            color = sakinaCardInk(),
            modifier = Modifier.fillMaxWidth().padding(10.dp),
          )
        }
      }
    }
  }
}
