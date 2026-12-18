package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ArabicTextNormalizer
import com.example.data.AllahNameEntry
import com.example.data.AllahNamesRepository
import com.example.data.RuqyahDuasRepository
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaEmptyState
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.SakinaSourceAttributionChip
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.share.IslamicCardGenerator
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.azkarCalmTextStyle
import com.example.ui.theme.quranTextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NamesAndRuqyahScreen(
  fontSizeSp: Int,
  favoriteDuaIds: Set<String> = emptySet(),
  personalDuas: List<String> = emptyList(),
  onToggleFavoriteDua: (String) -> Unit = {},
  onAddPersonalDua: (String) -> Unit = {},
  onRemovePersonalDua: (String) -> Unit = {},
  onPlayAudioStream: (url: String, title: String, subtitle: String) -> Unit = { _, _, _ -> },
  onSelectNameForTasbih: (String) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  var sectionIndex by remember { mutableIntStateOf(0) }
  var namesQuery by remember { mutableStateOf("") }
  var personalDuaDraft by remember { mutableStateOf("") }
  var selectedName by remember { mutableStateOf<AllahNameEntry?>(null) }
  var selectedDuaCategory by remember { mutableStateOf("الكل") }
  var favoritesOnly by remember { mutableStateOf(false) }

  val filteredNames =
    remember(namesQuery) {
      val q = ArabicTextNormalizer.normalizeForSearch(namesQuery)
      if (q.isEmpty()) AllahNamesRepository.all
      else
        AllahNamesRepository.all.filter {
          ArabicTextNormalizer.normalizeForSearch(it.name).contains(q) ||
            ArabicTextNormalizer.normalizeForSearch(it.meaning).contains(q)
        }
    }

  val filteredDuas =
    remember(selectedDuaCategory, favoritesOnly, favoriteDuaIds) {
      val byCat =
        if (selectedDuaCategory == "الكل") RuqyahDuasRepository.items
        else RuqyahDuasRepository.items.filter { it.category == selectedDuaCategory }
      if (favoritesOnly) byCat.filter { favoriteDuaIds.contains(it.id) } else byCat
    }

  val segColors =
    SegmentedButtonDefaults.colors(
      activeContainerColor = RoyalEmeraldDeep,
      activeContentColor = GoldBright,
      activeBorderColor = GoldCore,
    )

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
      Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        SakinaEmeraldHeroCard(cornerRadius = 18.dp) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text =
                  when (sectionIndex) {
                    0 -> "أسماء الله الحسنى"
                    1 -> "الرقية الشرعية والأدعية"
                    else -> "دفتر أدعيتي الخاصة"
                  },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFDF8EC),
              )
              Text(
                text =
                  when (sectionIndex) {
                    0 -> "ولله الأسماء الحسنى فادعوه بها • تسعة وتسعون اسماً"
                    1 -> "أدعية مأثورة وتلاوات صوتية للتحصين والسكينة"
                    else -> "احفظ مناجاتك وأدعيتك الخاصة لتلازمك في خلواتك"
                  },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFDCEAE2),
              )
            }
            Box(
              modifier =
                Modifier.size(38.dp)
                  .clip(CircleShape)
                  .background(Color(0x28C8A252))
                  .border(1.dp, SakinaGoldBorderBrush, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }

      SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
      ) {
        SegmentedButton(
          selected = sectionIndex == 0,
          onClick = { sectionIndex = 0 },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
          colors = segColors,
          modifier = Modifier.testTag("names_tab_btn"),
        ) {
          Text("الأسماء", maxLines = 1, fontWeight = FontWeight.Bold)
        }
        SegmentedButton(
          selected = sectionIndex == 1,
          onClick = { sectionIndex = 1 },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
          colors = segColors,
          modifier = Modifier.testTag("ruqyah_tab_btn"),
        ) {
          Text("الرقية والأدعية", maxLines = 1, fontWeight = FontWeight.Bold)
        }
        SegmentedButton(
          selected = sectionIndex == 2,
          onClick = { sectionIndex = 2 },
          shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
          colors = segColors,
          modifier = Modifier.testTag("personal_duas_tab_btn"),
        ) {
          Text("أدعيتي الخاصة", maxLines = 1, fontWeight = FontWeight.Bold)
        }
      }

      if (sectionIndex == 0) {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          item {
            OutlinedTextField(
              value = namesQuery,
              onValueChange = { namesQuery = it },
              placeholder = { Text("ابحث في أسماء الله الحسنى...") },
              leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
              trailingIcon = {
                if (namesQuery.isNotEmpty()) {
                  IconButton(onClick = { namesQuery = "" }) {
                    Icon(Icons.Filled.Clear, contentDescription = null)
                  }
                }
              },
              singleLine = true,
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          if (filteredNames.isEmpty()) {
            item {
              SakinaEmptyState(
                icon = Icons.Filled.Search,
                title = "لم يتم العثور على اسم مطابق",
                subtitle = "جرّب البحث باسم آخر من أسماء الله الحسنى أو امسح كلمة البحث.",
                actionLabel = if (namesQuery.isNotBlank()) "مسح البحث" else null,
                onAction = if (namesQuery.isNotBlank()) { { namesQuery = "" } } else null,
              )
            }
          }

          items(filteredNames.chunked(2)) { pair ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              pair.forEach { entry ->
                val cardShape = RoundedCornerShape(18.dp)
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(cardShape)
                      .background(
                        Brush.verticalGradient(
                          colors = listOf(RoyalEmeraldSurface, RoyalEmeraldMid, RoyalEmeraldDeep)
                        )
                      )
                      .border(1.1.dp, SakinaGoldBorderBrush, cardShape)
                      .clickable { selectedName = entry }
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier.size(30.dp)
                          .clip(CircleShape)
                          .background(Color(0x28C8A252))
                          .border(1.dp, GoldCore.copy(alpha = 0.7f), CircleShape),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = toArabicDigits(entry.number),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GoldBright,
                      )
                    }
                    Text(
                      text = entry.name,
                      style = quranTextStyle(24),
                      color = GoldBright,
                      textAlign = TextAlign.Center,
                    )
                    Text(
                      text = entry.meaning,
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFFDCEAE2),
                      textAlign = TextAlign.Center,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
              if (pair.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      } else if (sectionIndex == 1) {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Ruqyah Audio Recitation Strip
          item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Headphones,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "الرقية الشرعية والتحصين الصوتي:",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                RuqyahDuasRepository.audioTracks.forEach { track ->
                  SakinaEmeraldHeroCard(
                    cornerRadius = 16.dp,
                    onClick = {
                      onPlayAudioStream(track.streamUrl, track.title, track.reciterName)
                    },
                    modifier = Modifier.width(230.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(12.dp),
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Box(
                        modifier =
                          Modifier.size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0x28C8A252))
                            .border(1.dp, GoldCore.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          imageVector = Icons.Filled.PlayArrow,
                          contentDescription = track.title,
                          tint = GoldBright,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = track.title,
                          style = MaterialTheme.typography.labelLarge,
                          fontWeight = FontWeight.Bold,
                          color = Color(0xFFFDF8EC),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                          text = track.reciterName,
                          style = MaterialTheme.typography.labelSmall,
                          color = GoldBright,
                          maxLines = 1,
                        )
                      }
                    }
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
                selected = favoritesOnly,
                onClick = { favoritesOnly = !favoritesOnly },
                leadingIcon = {
                  Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text("المفضلة (${toArabicDigits(favoriteDuaIds.size)})") },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalEmeraldDeep,
                    selectedLabelColor = GoldBright,
                    selectedLeadingIconColor = GoldBright,
                  ),
                modifier = Modifier.minimumInteractiveComponentSize(),
              )
              RuqyahDuasRepository.categories.forEach { category ->
                FilterChip(
                  selected = selectedDuaCategory == category,
                  onClick = { selectedDuaCategory = category },
                  label = { Text(category) },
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

          if (filteredDuas.isEmpty()) {
            item {
              SakinaEmptyState(
                icon = Icons.Filled.Favorite,
                title = "لا توجد أدعية في هذه الفئة",
                subtitle =
                  if (favoritesOnly) "اضغط على أيقونة الحفظ لإضافة أدعية الرقية والمأثورات إلى مفضلتك."
                  else "جرّب اختيار فئة أخرى من الأعلى.",
                actionLabel = "عرض كل الأدعية",
                onAction = {
                  favoritesOnly = false
                  selectedDuaCategory = "الكل"
                },
              )
            }
          }

          items(filteredDuas, key = { it.id }) { dua ->
            val isFav = favoriteDuaIds.contains(dua.id)
            SakinaQuietCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = sakinaCardAccentInk(),
                ) {
                  Text(
                    text = "${dua.category} • ${dua.title}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                  )
                }

                Text(
                  text = dua.arabicText,
                  style = azkarCalmTextStyle(fontSizeSp),
                  color = sakinaCardInk(),
                )

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  SakinaSourceAttributionChip(
                    sourceText = dua.source,
                    isScholarlyReviewed = true,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  Row {
                    IconButton(
                      onClick = { onToggleFavoriteDua(dua.id) },
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Icon(
                        imageVector = if (isFav) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "حفظ الدعاء",
                        tint = if (isFav) GoldCore else sakinaCardMutedInk(),
                      )
                    }
                    IconButton(
                      onClick = {
                        val cb =
                          context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cb?.setPrimaryClip(
                          ClipData.newPlainText("دعاء", "${dua.arabicText}\n(${dua.source})")
                        )
                        onShowMessage("تم نسخ الدعاء")
                      },
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = "نسخ الدعاء",
                        tint = sakinaCardMutedInk(),
                      )
                    }
                    IconButton(
                      onClick = {
                        IslamicCardGenerator.shareCard(
                          context = context,
                          title = dua.title,
                          mainText = dua.arabicText,
                          sourceText = dua.source,
                        )
                      },
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Image,
                        contentDescription = "مشاركة بطاقة",
                        tint = sakinaCardAccentInk(),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            SakinaParchmentCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "أضف دعاءً جديداً إلى دفترك الخاص",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardAccentInk(),
                )
                OutlinedTextField(
                  value = personalDuaDraft,
                  onValueChange = { personalDuaDraft = it },
                  placeholder = { Text("اكتب الدعاء أو المناجاة هنا...") },
                  minLines = 3,
                  maxLines = 5,
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.fillMaxWidth().testTag("personal_dua_input"),
                )
                SakinaGoldButton(
                  onClick = {
                    val trimmed = personalDuaDraft.trim()
                    if (trimmed.isNotEmpty()) {
                      onAddPersonalDua(trimmed)
                      personalDuaDraft = ""
                      onShowMessage("تم حفظ الدعاء في دفترك الخاص")
                    }
                  },
                  enabled = personalDuaDraft.isNotBlank(),
                  modifier = Modifier.fillMaxWidth().testTag("add_personal_dua_btn"),
                ) {
                  Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("حفظ الدعاء")
                }
              }
            }
          }

          if (personalDuas.isEmpty()) {
            item {
              SakinaEmptyState(
                icon = Icons.Filled.AutoAwesome,
                title = "دفتر أدعيتك الخاصة فارغ حالياً",
                subtitle = "اكتب الأدعية التي تدعو بها لنفسك وأهلك وأحبابك لتجدها هنا دائماً.",
              )
            }
          } else {
            items(personalDuas.withIndex().toList(), key = { "pdua_${it.index}_${it.value.hashCode()}" }) {
              (idx, duaText) ->
              SakinaQuietCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(18.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Text(
                    text = duaText,
                    style = azkarCalmTextStyle(fontSizeSp),
                    color = sakinaCardInk(),
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "دعاء خاص",
                      style = MaterialTheme.typography.labelMedium,
                      color = sakinaCardAccentInk(),
                      fontWeight = FontWeight.Bold,
                    )
                    Row {
                      IconButton(
                        onClick = {
                          val cb =
                            context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                          cb?.setPrimaryClip(ClipData.newPlainText("دعاء خاص", duaText))
                          onShowMessage("تم نسخ الدعاء")
                        },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                      ) {
                        Icon(
                          Icons.Filled.ContentCopy,
                          contentDescription = "نسخ الدعاء",
                          tint = sakinaCardMutedInk(),
                        )
                      }
                      IconButton(
                        onClick = {
                          IslamicCardGenerator.shareCard(
                            context = context,
                            title = "دعاء ومناجاة",
                            mainText = duaText,
                            sourceText = "من دفتر أدعيتي في سكينة",
                          )
                        },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                      ) {
                        Icon(
                          Icons.Filled.Image,
                          contentDescription = "مشاركة بطاقة",
                          tint = sakinaCardAccentInk(),
                        )
                      }
                      IconButton(
                        onClick = {
                          onRemovePersonalDua(duaText)
                          onShowMessage("تم حذف الدعاء")
                        },
                        modifier =
                          Modifier.minimumInteractiveComponentSize()
                            .testTag("delete_personal_dua_$idx"),
                      ) {
                        Icon(
                          Icons.Filled.DeleteOutline,
                          contentDescription = "حذف الدعاء",
                          tint = MaterialTheme.colorScheme.error,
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
  }

  val activeName = selectedName
  if (activeName != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { selectedName = null },
      sheetState = sheetState,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = activeName.name,
          style = quranTextStyle(40),
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = activeName.meaning,
          style = MaterialTheme.typography.bodyLarge,
          textAlign = TextAlign.Center,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SakinaGoldButton(
            onClick = {
              onSelectNameForTasbih("يا ${activeName.name}")
              selectedName = null
            },
            modifier = Modifier.weight(1f),
          ) {
            Text("تسبيح بالاسم")
          }
          OutlinedButton(
            onClick = {
              IslamicCardGenerator.shareCard(
                context = context,
                title = "من أسماء الله الحسنى",
                mainText = "${activeName.name}\n\n${activeName.meaning}",
                sourceText = "ولله الأسماء الحسنى فادعوه بها",
              )
            },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Text("مشاركة بطاقة")
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

