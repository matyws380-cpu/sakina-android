package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.QuranInsightsRepository
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.model.AyahAudioReciter
import com.example.model.QuranMushafIndex
import com.example.model.QuranTranslationOption
import com.example.model.SurahCatalog
import com.example.model.TafsirSource
import com.example.share.IslamicCardGenerator
import com.example.ui.ActiveTafsirState
import com.example.ui.theme.GoldCore
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.quranTextStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafJumpSheet(
  currentPage: Int,
  onJumpToPage: (Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTab by remember { mutableIntStateOf(0) }
  var pageSliderValue by remember(currentPage) { mutableFloatStateOf(currentPage.toFloat()) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "الانتقال السريع في المصحف",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        listOf("الصفحات", "الأجزاء (٣٠)", "الأحزاب (٦٠)").forEachIndexed { idx, label ->
          SegmentedButton(
            selected = selectedTab == idx,
            onClick = { selectedTab = idx },
            shape = SegmentedButtonDefaults.itemShape(idx, 3),
          ) {
            Text(label, maxLines = 1)
          }
        }
      }

      when (selectedTab) {
        0 -> {
          val pickedPage = pageSliderValue.roundToInt().coerceIn(1, 604)
          val pageDesc = QuranMushafIndex.getPageEntry(pickedPage)
          val surahName = SurahCatalog.find(pageDesc.surah).arabicName

          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "صفحة ${toArabicDigits(pickedPage)} من ٦٠٤",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "سورة $surahName • الجزء ${toArabicDigits(pageDesc.juz)} • الحزب ${toArabicDigits(pageDesc.hizb)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Slider(
                value = pageSliderValue,
                onValueChange = { pageSliderValue = it },
                valueRange = 1f..604f,
              )
              Button(
                onClick = {
                  onJumpToPage(pickedPage)
                  onDismiss()
                },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("jump_to_page_confirm_btn"),
              ) {
                Text("فتح صفحة ${toArabicDigits(pickedPage)}")
              }
            }
          }

          Text("صفحات شائعة:", style = MaterialTheme.typography.labelLarge)
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              1 to "الفاتحة (١)",
              293 to "الكهف (٢٩٣)",
              440 to "يس (٤٤٠)",
              531 to "الرحمن (٥٣١)",
              562 to "الملك (٥٦٢)",
              582 to "عمّ (٥٨٢)",
            ).forEach { (p, label) ->
              FilterChip(
                selected = pickedPage == p,
                onClick = { pageSliderValue = p.toFloat() },
                label = { Text(label) },
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
        }

        1 -> {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().height(360.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(QuranMushafIndex.juzStarts, key = { it.juz }) { juz ->
              val surahName = SurahCatalog.find(juz.surah).arabicName
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(MaterialTheme.shapes.small)
                    .clickable {
                      onJumpToPage(juz.page)
                      onDismiss()
                    },
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = "الجزء ${toArabicDigits(juz.juz)}",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = "يبدأ من سورة $surahName (آية ${toArabicDigits(juz.verse)})",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Text(
                    text = "ص ${toArabicDigits(juz.page)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                }
              }
            }
          }
        }

        else -> {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().height(360.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(QuranMushafIndex.hizbStarts, key = { it.hizb }) { hizb ->
              val surahName = SurahCatalog.find(hizb.surah).arabicName
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(MaterialTheme.shapes.small)
                    .clickable {
                      onJumpToPage(hizb.page)
                      onDismiss()
                    },
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = "الحزب ${toArabicDigits(hizb.hizb)} • الجزء ${toArabicDigits(hizb.juz)}",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = "سورة $surahName (آية ${toArabicDigits(hizb.verse)})",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Text(
                    text = "ص ${toArabicDigits(hizb.page)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                }
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyahStudySheet(
  activeTafsir: ActiveTafsirState,
  isBookmarked: Boolean,
  existingNote: String,
  selectedAyahReciterId: String,
  onSelectTafsirSource: (TafsirSource) -> Unit,
  onSelectTranslation: (QuranTranslationOption) -> Unit,
  onSelectAyahReciter: (String) -> Unit,
  onPlayAyah: (surah: Int, verse: Int, repeatLoop: Boolean) -> Unit,
  onLoopSingleAyah: (repeatCount: Int) -> Unit = {},
  onSaveNote: (surah: Int, verse: Int, note: String) -> Unit,
  onToggleBookmark: (Int, Int) -> Unit,
  onDownloadSurahTafsir: (surahNumber: Int, source: TafsirSource) -> Unit = { _, _ -> },
  onShowMessage: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val verse = activeTafsir.verse
  val surahMeta = SurahCatalog.find(verse.chapter)

  var studyTab by remember(verse) { mutableIntStateOf(0) }
  var repeatAyahLoop by remember { mutableStateOf(false) }
  var noteInput by remember(verse, existingNote) { mutableStateOf(existingNote) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "سورة ${surahMeta.arabicName} • الآية ${toArabicDigits(verse.verse)}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "صفحة ${toArabicDigits(activeTafsir.pageNumber)} • الجزء ${toArabicDigits(activeTafsir.juzNumber)}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f), MaterialTheme.shapes.medium),
      ) {
        Text(
          text = "﴿ ${verse.text} ﴾",
          style = quranTextStyle(22),
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(14.dp),
        )
      }

      // Single Ayah Reciter & Audio Playback Row
      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AyahAudioReciter.list.forEach { rec ->
              FilterChip(
                selected = rec.editionId == selectedAyahReciterId,
                onClick = { onSelectAyahReciter(rec.editionId) },
                label = { Text(rec.arabicName, maxLines = 1) },
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = { onPlayAyah(verse.chapter, verse.verse, repeatAyahLoop) },
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("play_single_ayah_btn"),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("استماع للآية")
            }
            FilterChip(
              selected = repeatAyahLoop,
              onClick = { repeatAyahLoop = !repeatAyahLoop },
              leadingIcon = {
                Icon(Icons.Filled.Repeat, contentDescription = null, modifier = Modifier.size(16.dp))
              },
              label = { Text("تكرار") },
              modifier = Modifier.minimumInteractiveComponentSize(),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "تكرار للحفظ:",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            listOf(1, 3, 5, 10).forEach { count ->
              FilterChip(
                selected = false,
                onClick = { onLoopSingleAyah(count) },
                label = { Text("${toArabicDigits(count)}×", fontWeight = FontWeight.Bold) },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("ayah_quick_loop_$count"),
              )
            }
          }
        }
      }

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        listOf("التفسير المقارن", "الترجمة", "ملاحظتي").forEachIndexed { idx, label ->
          SegmentedButton(
            selected = studyTab == idx,
            onClick = { studyTab = idx },
            shape = SegmentedButtonDefaults.itemShape(idx, 3),
          ) {
            Text(label, maxLines = 1)
          }
        }
      }

      when (studyTab) {
        0 -> {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            TafsirSource.entries.forEach { source ->
              FilterChip(
                selected = activeTafsir.selectedTafsirSource == source,
                onClick = { onSelectTafsirSource(source) },
                label = { Text(source.arabicName) },
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = "المصدر: ${activeTafsir.selectedTafsirSource.arabicName}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = activeTafsir.selectedTafsirSource.authorArabic,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (activeTafsir.isLoadingTafsir) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          } else {
            Text(
              text = activeTafsir.tafsirText,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          OutlinedButton(
            onClick = { onDownloadSurahTafsir(verse.chapter, activeTafsir.selectedTafsirSource) },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("download_surah_tafsir_btn"),
          ) {
            Icon(
              imageVector = Icons.Filled.CloudDownload,
              contentDescription = "تنزيل التفسير بدون نت",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("تنزيل ${activeTafsir.selectedTafsirSource.arabicName} لسورة ${surahMeta.arabicName} بدون نت")
          }

          val insight =
            remember(verse.chapter, verse.verse) {
              QuranInsightsRepository.findInsight(verse.chapter, verse.verse)
            }
          if (insight != null) {
            SakinaParchmentCard(
              cornerRadius = 16.dp,
              showCornerArabesque = false,
              modifier = Modifier.fillMaxWidth().testTag("ayah_insights_card"),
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
                  Text(
                    text = "أسباب النزول والمتشابهات",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = RoyalEmeraldDeep,
                  )
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldCore.copy(alpha = 0.22f),
                  ) {
                    Text(
                      text = insight.source,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = sakinaCardInk(),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                }
                Text(
                  text = insight.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
                if (!insight.asbabAlNuzul.isNullOrBlank()) {
                  Text(
                    text = insight.asbabAlNuzul,
                    style = MaterialTheme.typography.bodyMedium,
                    color = sakinaCardInk(),
                  )
                }
                if (insight.mutashabihat.isNotEmpty()) {
                  HorizontalDivider(color = GoldCore.copy(alpha = 0.3f))
                  insight.mutashabihat.forEach { m ->
                    Text(
                      text = "• $m",
                      style = MaterialTheme.typography.bodySmall,
                      color = sakinaCardMutedInk(),
                    )
                  }
                }
              }
            }
          }
        }

        1 -> {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            QuranTranslationOption.entries.forEach { option ->
              FilterChip(
                selected = activeTafsir.selectedTranslation == option,
                onClick = { onSelectTranslation(option) },
                label = { Text(option.arabicName) },
              )
            }
          }

          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  Icons.Filled.Translate,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text =
                    "ترجمة معاني القرآن (${activeTafsir.selectedTranslation.arabicName}) • ${activeTafsir.selectedTranslation.translatorName}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              HorizontalDivider()
              if (activeTafsir.isLoadingTranslation) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                  horizontalArrangement = Arrangement.Center,
                ) {
                  CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
              } else {
                Text(
                  text = activeTafsir.translationText,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        else -> {
          OutlinedTextField(
            value = noteInput,
            onValueChange = { noteInput = it },
            label = { Text("ملاحظتي وتدبّري على الآية") },
            placeholder = { Text("اكتب خاطرة أو قاعدة تدبّر...") },
            minLines = 3,
            maxLines = 6,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().testTag("ayah_note_input"),
          )
          Button(
            onClick = {
              onSaveNote(verse.chapter, verse.verse, noteInput)
              onShowMessage(if (noteInput.isBlank()) "تم مسح الملاحظة" else "تم حفظ الملاحظة للآية")
            },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("save_ayah_note_btn"),
          ) {
            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("حفظ الملاحظة")
          }
          if (existingNote.isNotBlank()) {
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Filled.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text(existingNote, style = MaterialTheme.typography.bodyMedium)
              }
            }
          }
        }
      }

      HorizontalDivider()

      Button(
        onClick = {
          IslamicCardGenerator.shareCard(
            context = context,
            title = "آية من القرآن الكريم",
            mainText = "﴿ ${verse.text} ﴾",
            sourceText = "سورة ${surahMeta.arabicName} • الآية ${toArabicDigits(verse.verse)}",
          )
        },
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("share_ayah_poster_btn"),
      ) {
        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("تصميم ومشاركة بطاقة للستوري")
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = { onToggleBookmark(verse.chapter, verse.verse) },
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isBookmarked) "محفوظة" else "حفظ")
        }
        OutlinedButton(
          onClick = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(
              ClipData.newPlainText(
                "آية وتفسير",
                "﴿ ${verse.text} ﴾\n[سورة ${surahMeta.arabicName}: ${verse.verse}]\n\n${activeTafsir.selectedTafsirSource.arabicName}:\n${activeTafsir.tafsirText}",
              )
            )
            onShowMessage("تم نسخ الآية والتفسير")
          },
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("نسخ")
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemorizationRangeSheet(
  surahName: String,
  maxAyah: Int,
  initialFrom: Int,
  initialTo: Int,
  initialRepeats: Int,
  onStart: (fromVerse: Int, toVerse: Int, repeatsPerVerse: Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var fromVerse by remember(surahName, maxAyah) { mutableIntStateOf(initialFrom.coerceIn(1, maxAyah)) }
  var toVerse by remember(surahName, maxAyah) { mutableIntStateOf(initialTo.coerceIn(fromVerse, maxAyah)) }
  var repeats by remember { mutableIntStateOf(initialRepeats.coerceIn(1, 7)) }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "تلقين وحفظ المقطع • سورة $surahName",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = "اختر نطاق الآيات وعدد مرات تكرار كل آية للمساعدة على الحفظ والمراجعة.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      SakinaParchmentCard(
        cornerRadius = 16.dp,
        showCornerArabesque = false,
        modifier = Modifier.fillMaxWidth(),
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
            Text("من الآية:", style = MaterialTheme.typography.titleSmall, color = sakinaCardInk())
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = {
                  if (fromVerse > 1) fromVerse -= 1
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) { Text("-") }
              Text(
                text = toArabicDigits(fromVerse),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = RoyalEmeraldDeep,
              )
              OutlinedButton(
                onClick = {
                  if (fromVerse < maxAyah) {
                    fromVerse += 1
                    if (toVerse < fromVerse) toVerse = fromVerse
                  }
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) { Text("+") }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("إلى الآية:", style = MaterialTheme.typography.titleSmall, color = sakinaCardInk())
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = {
                  if (toVerse > fromVerse) toVerse -= 1
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) { Text("-") }
              Text(
                text = toArabicDigits(toVerse),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = RoyalEmeraldDeep,
              )
              OutlinedButton(
                onClick = {
                  if (toVerse < maxAyah) toVerse += 1
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) { Text("+") }
            }
          }
        }
      }

      Text(
        text = "تكرار كل آية:",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(1, 3, 5, 7).forEach { count ->
          FilterChip(
            selected = repeats == count,
            onClick = { repeats = count },
            label = { Text("${toArabicDigits(count)} مرات") },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          )
        }
      }

      SakinaGoldButton(
        onClick = {
          onStart(fromVerse, toVerse, repeats)
          onDismiss()
        },
        modifier = Modifier.fillMaxWidth().testTag("start_memorization_range_btn"),
      ) {
        Icon(Icons.Filled.Repeat, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("ابدأ التلقين (${toArabicDigits(fromVerse)}–${toArabicDigits(toVerse)})")
      }
      Spacer(modifier = Modifier.height(14.dp))
    }
  }
}
