package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.domain.HijriCalendarHelper
import com.example.domain.SunnahCatalog
import com.example.model.SurahCatalog
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.prayerCountdownStyle
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorshipCalendarScreen(
  uiState: SakinaUiState,
  onSelectKhatmaDays: (Int) -> Unit,
  onContinueKhatma: (Int) -> Unit,
  onToggleSunnahHabit: (String) -> Unit,
  onAdjustQadaPrayer: (String, Int) -> Unit = { _, _ -> },
  onAdjustQadaFasting: (Int) -> Unit = {},
) {
  val context = LocalContext.current
  var monthOffset by remember { mutableIntStateOf(0) }
  var showZakatSheet by remember { mutableStateOf(false) }
  var showTravelFiqhSheet by remember { mutableStateOf(false) }
  val grid =
    remember(monthOffset, uiState.nowMillis / 86_400_000L) {
      HijriCalendarHelper.buildMonthGrid(monthOffset, uiState.nowMillis)
    }

  val completedSurahs = uiState.persisted.completedSurahs.size
  val remainingSurahs = (114 - completedSurahs).coerceAtLeast(0)
  val targetDays = uiState.persisted.khatmaTargetDays
  val dailySurahsNeeded =
    if (remainingSurahs == 0) 0
    else (remainingSurahs + targetDays - 1) / targetDays
  val lastSurah = SurahCatalog.find(uiState.persisted.lastReadSurahNumber)

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Royal Emerald Worship Analytics Hero
      item {
        SakinaEmeraldHeroCard {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "لوحة العبادة والالتزام",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFDF8EC),
                )
                Text(
                  text = "متابعة الختمة، السنن اليومية، والتقويم الهجري",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFDCEAE2),
                )
              }
              Surface(
                shape = RoundedCornerShape(50),
                color = Color(0x28C8A252),
                modifier = Modifier.border(1.dp, GoldCore.copy(alpha = 0.65f), RoundedCornerShape(50)),
              ) {
                Text(
                  text = "${toArabicDigits(uiState.persisted.worshipStreakDays)} يوم",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              EmeraldWorshipStatTile(
                title = "سلسلة الالتزام",
                value = "${toArabicDigits(uiState.persisted.worshipStreakDays)} يوم",
                icon = Icons.Filled.LocalFireDepartment,
                modifier = Modifier.weight(1f),
              )
              EmeraldWorshipStatTile(
                title = "السنن اليوم",
                value =
                  "${toArabicDigits(uiState.persisted.dailySunnahCompleted.size)} / ${toArabicDigits(SunnahCatalog.dailyHabits.size)}",
                icon = Icons.Filled.Star,
                modifier = Modifier.weight(1f),
              )
              EmeraldWorshipStatTile(
                title = "دقائق الخشوع",
                value = "${toArabicDigits(uiState.persisted.totalKhushuMinutes)} د",
                icon = Icons.Filled.SelfImprovement,
                modifier = Modifier.weight(1f),
              )
            }

            HorizontalDivider(color = GoldCore.copy(alpha = 0.25f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              EmeraldWorshipStatTile(
                title = "قراءة القرآن",
                value = "${toArabicDigits(uiState.persisted.readingMinutesTotal)} د",
                icon = Icons.Filled.AutoStories,
                modifier = Modifier.weight(1f),
              )
              EmeraldWorshipStatTile(
                title = "الاستماع",
                value = "${toArabicDigits(uiState.persisted.listeningMinutesTotal)} د",
                icon = Icons.Filled.Headphones,
                modifier = Modifier.weight(1f),
              )
              EmeraldWorshipStatTile(
                title = "مجموع التسبيح",
                value = toArabicDigits(uiState.persisted.tasbihTotalLifetime.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()),
                icon = Icons.Filled.TouchApp,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Smart Khatma Planner Card
      item {
        var showCustomKhatmaDialog by remember { mutableStateOf(false) }
        var customDaysInput by remember { mutableStateOf("$targetDays") }

        SakinaParchmentCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                    Modifier.size(34.dp)
                      .clip(CircleShape)
                      .background(RoyalEmeraldDeep)
                      .border(1.dp, GoldCore.copy(alpha = 0.7f), CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.AutoStories,
                    contentDescription = "مخطط الختمة الذكي",
                    tint = GoldBright,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Text(
                  text = "مخطط الختمة المتعدد",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
              }
              val pagesRead = uiState.persisted.readQuranPages.size.coerceIn(0, 604)
              Surface(
                shape = RoundedCornerShape(50),
                color = RoyalEmeraldDeep,
              ) {
                Text(
                  text = "${toArabicDigits(pagesRead)} / ٦٠٤ ص • ${toArabicDigits(completedSurahs)} / ١١٤ سورة",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            val pageProgress = (uiState.persisted.readQuranPages.size / 604f).coerceIn(0f, 1f)
            LinearProgressIndicator(
              progress = { maxOf(pageProgress, completedSurahs / 114f) },
              modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
              color = RoyalEmeraldDeep,
              trackColor = GoldCore.copy(alpha = 0.25f),
            )

            Text(
              text = "اختر خطة الختمة (${toArabicDigits(targetDays)} يوماً):",
              style = MaterialTheme.typography.labelMedium,
              color = sakinaCardMutedInk(),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf(15, 30, 60, 90).forEach { days ->
                FilterChip(
                  selected = targetDays == days,
                  onClick = { onSelectKhatmaDays(days) },
                  label = { Text("${toArabicDigits(days)} ي") },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = RoyalEmeraldDeep,
                      selectedLabelColor = GoldBright,
                    ),
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .testTag("khatma_days_$days"),
                )
              }
              val isCustom = targetDays !in listOf(15, 30, 60, 90)
              FilterChip(
                selected = isCustom,
                onClick = {
                  customDaysInput = "$targetDays"
                  showCustomKhatmaDialog = true
                },
                label = { Text("مخصص") },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalEmeraldDeep,
                    selectedLabelColor = GoldBright,
                  ),
                modifier = Modifier.weight(1.2f).minimumInteractiveComponentSize(),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val approxPages = ((604 + targetDays - 1) / targetDays).coerceAtLeast(1)
              Text(
                text =
                  if (dailySurahsNeeded == 0) "ما شاء الله! أتممت الختمة"
                  else
                    "الورد: ~${toArabicDigits(approxPages)} صفحة أو ${toArabicDigits(dailySurahsNeeded)} سورة يومياً",
                style = MaterialTheme.typography.bodyMedium,
                color = RoyalEmeraldDeep,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
              )
              SakinaGoldButton(
                onClick = { onContinueKhatma(lastSurah.number) },
              ) {
                Text("تابع ${lastSurah.arabicName}")
              }
            }
          }
        }

        if (showCustomKhatmaDialog) {
          AlertDialog(
            onDismissRequest = { showCustomKhatmaDialog = false },
            title = { Text("تحديد مدة ختمة مخصصة") },
            text = {
              OutlinedTextField(
                value = customDaysInput,
                onValueChange = { customDaysInput = it },
                label = { Text("عدد الأيام (من ٧ إلى ١٨٠ يوماً)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )
            },
            confirmButton = {
              TextButton(
                onClick = {
                  val parsed = customDaysInput.toIntOrNull()?.coerceIn(7, 180) ?: 30
                  onSelectKhatmaDays(parsed)
                  showCustomKhatmaDialog = false
                }
              ) {
                Text("حفظ الخطة")
              }
            },
            dismissButton = {
              TextButton(onClick = { showCustomKhatmaDialog = false }) {
                Text("إلغاء")
              }
            },
          )
        }
      }

      // Zakat Calculator Royal Launch Card
      item {
        SakinaEmeraldHeroCard(cornerRadius = 20.dp) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f).padding(end = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0x28C8A252))
                    .border(1.2.dp, SakinaGoldBorderBrush, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.Calculate,
                  contentDescription = "حاسبة الزكاة",
                  tint = GoldBright,
                )
              }
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "حاسبة الزكاة الشرعية",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFDF8EC),
                )
                Text(
                  text = "زكاة المال والذهب (٢.٥٪) وزكاة الفطر للأسرة",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFDCEAE2),
                )
              }
            }
            SakinaGoldButton(
              onClick = { showZakatSheet = true },
              modifier = Modifier.testTag("open_zakat_calc_btn"),
            ) {
              Text("احسب")
            }
          }
        }
      }

      // Hijri Monthly Calendar Card
      item {
        SakinaParchmentCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = { monthOffset -= 1 },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                  contentDescription = "الشهر السابق",
                  tint = sakinaCardAccentInk(),
                )
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CalendarMonth,
                  contentDescription = null,
                  tint = sakinaCardAccentInk(),
                )
                Text(
                  text = "${grid.monthTitleArabic} ${toArabicDigits(grid.hijriYear)} هـ",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
              }

              IconButton(
                onClick = { monthOffset += 1 },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                  contentDescription = "الشهر التالي",
                  tint = sakinaCardAccentInk(),
                )
              }
            }

            val weekDays = listOf("س", "ح", "ن", "ث", "ر", "خ", "ج")
            Row(modifier = Modifier.fillMaxWidth()) {
              weekDays.forEach { dayName ->
                Text(
                  text = dayName,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardMutedInk(),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.weight(1f),
                )
              }
            }

            val paddedCells = List(grid.leadingEmptySlots) { null } + grid.cells
            val rows = paddedCells.chunked(7)
            rows.forEach { week ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                for (i in 0 until 7) {
                  val cell = week.getOrNull(i)
                  if (cell == null) {
                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                  } else {
                    val bgColor =
                      when {
                        cell.isToday -> RoyalEmeraldDeep
                        cell.isWhiteDay -> GoldBright.copy(alpha = 0.28f)
                        cell.eventLabel != null -> RoyalEmeraldDeep.copy(alpha = 0.12f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                      }
                    val fgColor =
                      when {
                        cell.isToday -> GoldBright
                        else -> sakinaCardInk()
                      }
                    val cellBorder =
                      when {
                        cell.isToday -> GoldBright.copy(alpha = 0.85f)
                        cell.isWhiteDay -> GoldCore.copy(alpha = 0.7f)
                        else -> Color.Transparent
                      }
                    Box(
                      modifier =
                        Modifier.weight(1f)
                          .aspectRatio(1f)
                          .clip(RoundedCornerShape(10.dp))
                          .background(bgColor)
                          .border(1.dp, cellBorder, RoundedCornerShape(10.dp)),
                      contentAlignment = Alignment.Center,
                    ) {
                      Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                          text = toArabicDigits(cell.hijriDay),
                          style = prayerCountdownStyle(14),
                          color = fgColor,
                          fontWeight =
                            if (cell.isToday || cell.isWhiteDay) FontWeight.Bold else FontWeight.Medium,
                        )
                        if (cell.isWhiteDay || cell.eventLabel != null) {
                          Box(
                            modifier =
                              Modifier.size(4.dp)
                                .clip(CircleShape)
                                .background(
                                  if (cell.isToday) GoldBright else sakinaCardAccentInk()
                                )
                          )
                        }
                      }
                    }
                  }
                }
              }
            }

            HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))

            Text(
              text = "الأحداث والمواسم الإيمانية في ${grid.monthTitleArabic}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = sakinaCardInk(),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              grid.eventItems.forEachIndexed { idx, ev ->
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color =
                    if (ev.isTodayOrActive) RoyalEmeraldDeep
                    else Color(0x149C7628),
                  modifier =
                    Modifier.fillMaxWidth()
                      .border(
                        1.dp,
                        if (ev.isTodayOrActive) GoldBright.copy(alpha = 0.85f)
                        else GoldCore.copy(alpha = 0.35f),
                        RoundedCornerShape(16.dp),
                      )
                      .testTag("hijri_event_card_$idx"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color =
                        if (ev.isTodayOrActive) GoldBright
                        else RoyalEmeraldDeep,
                    ) {
                      Text(
                        text = ev.hijriDateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color =
                          if (ev.isTodayOrActive) RoyalEmeraldDeep
                          else GoldBright,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                      )
                    }

                    Column(
                      modifier = Modifier.weight(1f),
                      verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Text(
                          text = ev.title,
                          style = MaterialTheme.typography.titleSmall,
                          fontWeight = FontWeight.Bold,
                          color =
                            if (ev.isTodayOrActive) Color(0xFFFDF8EC)
                            else sakinaCardInk(),
                          modifier = Modifier.weight(1f),
                        )
                        Surface(
                          shape = RoundedCornerShape(50),
                          color =
                            if (ev.isTodayOrActive) Color(0x28FFFFFF)
                            else Color(0x1E075B46),
                        ) {
                          Text(
                            text = if (ev.isTodayOrActive) "اليوم • ${ev.categoryLabel}" else ev.categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color =
                              if (ev.isTodayOrActive) GoldBright
                              else sakinaCardAccentInk(),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                          )
                        }
                      }
                      Text(
                        text = ev.virtueHint,
                        style = MaterialTheme.typography.bodySmall,
                        color =
                          if (ev.isTodayOrActive) Color(0xFFDCEAE2)
                          else sakinaCardMutedInk(),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Interactive Hijri <-> Gregorian Date Converter Card
      item {
        HijriGregorianConverterCard(nowMillis = uiState.nowMillis)
      }

      // Daily Sunnah & Worship Tracker
      item {
        SakinaQuietCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "السنن والعبادات اليومية",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = sakinaCardInk(),
            )
            SunnahCatalog.dailyHabits.forEachIndexed { idx, habit ->
              val checked = uiState.persisted.dailySunnahCompleted.contains(habit.id)
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onToggleSunnahHabit(habit.id) }
                    .padding(vertical = 8.dp, horizontal = 6.dp)
                    .testTag("sunnah_${habit.id}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = sakinaCardInk(),
                  )
                  Text(
                    text = habit.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = sakinaCardMutedInk(),
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                  imageVector =
                    if (checked) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                  contentDescription = habit.title,
                  tint =
                    if (checked) sakinaCardAccentInk() else sakinaCardMutedInk(),
                )
              }
              if (idx < SunnahCatalog.dailyHabits.lastIndex) {
                HorizontalDivider(color = GoldCore.copy(alpha = 0.25f))
              }
            }
          }
        }
      }

      // Friday Sunnahs Checklist Card
      item {
        val fridayCompletedCount =
          SunnahCatalog.fridaySunnahs.count {
            uiState.persisted.dailySunnahCompleted.contains(it.id)
          }
        SakinaParchmentCard(
          cornerRadius = 20.dp,
          modifier = Modifier.fillMaxWidth().testTag("friday_sunnahs_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "سنن يوم الجمعة المبارك",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = sakinaCardInk(),
              )
              Surface(shape = RoundedCornerShape(50), color = RoyalEmeraldDeep) {
                Text(
                  text =
                    "${toArabicDigits(fridayCompletedCount)} / ${toArabicDigits(SunnahCatalog.fridaySunnahs.size)}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
            SunnahCatalog.fridaySunnahs.forEachIndexed { idx, habit ->
              val checked = uiState.persisted.dailySunnahCompleted.contains(habit.id)
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onToggleSunnahHabit(habit.id) }
                    .padding(vertical = 8.dp, horizontal = 6.dp)
                    .testTag("friday_sunnah_${habit.id}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = sakinaCardInk(),
                  )
                  Text(
                    text = habit.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = sakinaCardMutedInk(),
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                  imageVector =
                    if (checked) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                  contentDescription = habit.title,
                  tint = if (checked) sakinaCardAccentInk() else sakinaCardMutedInk(),
                )
              }
              if (idx < SunnahCatalog.fridaySunnahs.lastIndex) {
                HorizontalDivider(color = GoldCore.copy(alpha = 0.25f))
              }
            }
          }
        }
      }
      // Missed Worship (Qada Prayers & Fasting) Tracker
      item {
        val qadaPrayers = uiState.persisted.qadaPrayers
        val totalQadaPrayers = qadaPrayers.values.sum()
        val qadaFasting = uiState.persisted.qadaFastingDays
        val prayerRows =
          listOf(
            "FAJR" to "صلاة الفجر",
            "DHUHR" to "صلاة الظهر",
            "ASR" to "صلاة العصر",
            "MAGHRIB" to "صلاة المغرب",
            "ISHA" to "صلاة العشاء",
          )

        SakinaParchmentCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                Icon(
                  imageVector = Icons.Filled.History,
                  contentDescription = null,
                  tint = sakinaCardAccentInk(),
                )
                Text(
                  text = "متتبع قضاء الفوائت",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
              }
              Surface(shape = RoundedCornerShape(50), color = RoyalEmeraldDeep) {
                Text(
                  text = "${toArabicDigits(totalQadaPrayers)} صلاة • ${toArabicDigits(qadaFasting)} صوم",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
            Text(
              text = "أضف ما فاتك لتقضيه بالتدريج، واضغط (-) عند قضاء كل فرض أو يوم صيام.",
              style = MaterialTheme.typography.bodySmall,
              color = sakinaCardMutedInk(),
            )

            prayerRows.forEach { (key, label) ->
              val count = qadaPrayers[key] ?: 0
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  IconButton(
                    onClick = { onAdjustQadaPrayer(key, -1) },
                    enabled = count > 0,
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .testTag("qada_prayer_${key.lowercase()}_minus"),
                  ) {
                    Icon(
                      Icons.Filled.Remove,
                      contentDescription = "إنقاص $label",
                      tint = if (count > 0) sakinaCardAccentInk() else sakinaCardMutedInk().copy(alpha = 0.4f),
                    )
                  }
                  Text(
                    text = toArabicDigits(count),
                    style = prayerCountdownStyle(17),
                    fontWeight = FontWeight.Bold,
                    color = sakinaCardAccentInk(),
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.Center,
                  )
                  IconButton(
                    onClick = { onAdjustQadaPrayer(key, 1) },
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .testTag("qada_prayer_${key.lowercase()}_plus"),
                  ) {
                    Icon(
                      Icons.Filled.Add,
                      contentDescription = "إضافة $label",
                      tint = sakinaCardAccentInk(),
                    )
                  }
                }
              }
            }

            HorizontalDivider(color = GoldCore.copy(alpha = 0.25f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "أيام الصيام الفائتة (قضاء)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = sakinaCardInk(),
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                IconButton(
                  onClick = { onAdjustQadaFasting(-1) },
                  enabled = qadaFasting > 0,
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("qada_fasting_minus"),
                ) {
                  Icon(
                    Icons.Filled.Remove,
                    contentDescription = "إنقاص أيام القضاء",
                    tint =
                      if (qadaFasting > 0) sakinaCardAccentInk() else sakinaCardMutedInk().copy(alpha = 0.4f),
                  )
                }
                Text(
                  text = toArabicDigits(qadaFasting),
                  style = prayerCountdownStyle(17),
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardAccentInk(),
                  modifier = Modifier.width(36.dp),
                  textAlign = TextAlign.Center,
                )
                IconButton(
                  onClick = { onAdjustQadaFasting(1) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("qada_fasting_plus"),
                ) {
                  Icon(
                    Icons.Filled.Add,
                    contentDescription = "إضافة يوم قضاء",
                    tint = sakinaCardAccentInk(),
                  )
                }
              }
            }
          }
        }
      }

      // Travel Fiqh Royal Launch Card
      item {
        SakinaEmeraldHeroCard(cornerRadius = 20.dp) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f).padding(end = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0x28C8A252))
                    .border(1.2.dp, SakinaGoldBorderBrush, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.FlightTakeoff,
                  contentDescription = "فقه السفر",
                  tint = GoldBright,
                )
              }
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "أحكام السفر والجمع والقصر",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFDF8EC),
                )
                Text(
                  text = "مسافة القصر، صفتا الجمع، ودعاء السفر المأثور",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFDCEAE2),
                )
              }
            }
            SakinaGoldButton(
              onClick = { showTravelFiqhSheet = true },
              modifier = Modifier.testTag("open_travel_fiqh_btn"),
            ) {
              Text("عرض")
            }
          }
        }
      }
    }
  }

  if (showZakatSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showZakatSheet = false },
      sheetState = sheetState,
    ) {
      ZakatCalculatorContent()
    }
  }

  if (showTravelFiqhSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showTravelFiqhSheet = false },
      sheetState = sheetState,
    ) {
      TravelFiqhSheetContent(
        onCopyDua = { duaText ->
          val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
          cb?.setPrimaryClip(ClipData.newPlainText("دعاء السفر", duaText))
        }
      )
    }
  }
}

@Composable
private fun ZakatCalculatorContent() {
  var zakatTab by remember { mutableIntStateOf(0) } // 0 = المال والذهب, 1 = زكاة الفطر
  var cashText by remember { mutableStateOf("") }
  var goldGramsText by remember { mutableStateOf("") }
  var goldPriceText by remember { mutableStateOf("3800") }
  var debtText by remember { mutableStateOf("") }
  var fitrMembers by remember { mutableIntStateOf(4) }
  var fitrAmountPerPersonText by remember { mutableStateOf("35") }

  val cash = cashText.toDoubleOrNull() ?: 0.0
  val goldGrams = goldGramsText.toDoubleOrNull() ?: 0.0
  val goldPricePerGram = (goldPriceText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
  val debt = debtText.toDoubleOrNull() ?: 0.0

  val nisabThreshold = 85.0 * goldPricePerGram
  val netWealth = (cash + (goldGrams * goldPricePerGram) - debt).coerceAtLeast(0.0)
  val isZakatDue = netWealth >= nisabThreshold && nisabThreshold > 0.0
  val zakatAmount = if (isZakatDue) netWealth * 0.025 else 0.0
  val fitrPerPerson = (fitrAmountPerPersonText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
  val totalFitr = fitrMembers * fitrPerPerson

  val fmt = remember { NumberFormat.getNumberInstance(Locale("ar")) }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = "حاسبة الزكاة الشرعية",
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )

    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      listOf("زكاة المال والذهب", "زكاة الفطر").forEachIndexed { idx, label ->
        SegmentedButton(
          selected = zakatTab == idx,
          onClick = { zakatTab = idx },
          shape = SegmentedButtonDefaults.itemShape(idx, 2),
          modifier = Modifier.testTag("zakat_tab_$idx"),
        ) {
          Text(label, maxLines = 1)
        }
      }
    }

    if (zakatTab == 0) {
      Text(
        text = "نصاب الزكاة يعادل قيمة ٨٥ جرام ذهب عيار ٢١ (تُخرج بنسبة ٢.٥٪ إذا حال الحول).",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      OutlinedTextField(
        value = cashText,
        onValueChange = { cashText = it },
        label = { Text("المدخرات والنقد المتاح") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("zakat_cash_input"),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = goldGramsText,
          onValueChange = { goldGramsText = it },
          label = { Text("الذهب (بالجرام)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = goldPriceText,
          onValueChange = { goldPriceText = it },
          label = { Text("سعر الجرام الحالي") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }
      OutlinedTextField(
        value = debtText,
        onValueChange = { debtText = it },
        label = { Text("الديون المستحقة عليك (تُخصم)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      SakinaParchmentCard(
        cornerRadius = 16.dp,
        showCornerArabesque = false,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "قيمة النصاب الحالية: ${fmt.format(nisabThreshold.toLong())}",
            style = MaterialTheme.typography.labelMedium,
            color = sakinaCardMutedInk(),
          )
          Text(
            text = "صافي الوعاء الزكوي: ${fmt.format(netWealth.toLong())}",
            style = MaterialTheme.typography.bodyMedium,
            color = sakinaCardInk(),
          )
          Text(
            text =
              if (isZakatDue) "الزكاة الواجبة: ${fmt.format(zakatAmount.toLong())}"
              else "لم يبلغ صافي المال حدّ النصاب الشرعي بعد",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = RoyalEmeraldDeep,
          )
        }
      }
    } else {
      Text(
        text = "مقدار زكاة الفطر صاع من غالب قوت البلد عن كل فرد (تقريباً ٢.٥ - ٣ كجم أرز أو قمح أو قيمتها نقداً حسب دار الإفتاء ببلدك) وتجب قبل صلاة عيد الفطر.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "عدد أفراد الأسرة المعالين:",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { if (fitrMembers > 1) fitrMembers -= 1 },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("fitr_members_minus"),
          ) {
            Icon(Icons.Filled.Remove, contentDescription = "إنقاص فرد")
          }
          Text(
            text = toArabicDigits(fitrMembers),
            style = prayerCountdownStyle(18),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(34.dp),
            textAlign = TextAlign.Center,
          )
          IconButton(
            onClick = { fitrMembers += 1 },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("fitr_members_plus"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = "إضافة فرد")
          }
        }
      }

      OutlinedTextField(
        value = fitrAmountPerPersonText,
        onValueChange = { fitrAmountPerPersonText = it },
        label = { Text("قيمة زكاة الفطر للفرد الواحد") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("fitr_amount_input"),
      )

      SakinaParchmentCard(
        cornerRadius = 16.dp,
        showCornerArabesque = false,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "الإجمالي لعدد ${toArabicDigits(fitrMembers)} أفراد:",
            style = MaterialTheme.typography.labelMedium,
            color = sakinaCardMutedInk(),
          )
          Text(
            text = "الواجب إخراجه: ${fmt.format(totalFitr.toLong())}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = RoyalEmeraldDeep,
          )
          Text(
            text = "وقت الأفضلية: من غروب شمس ليلة العيد وحتى قبيل خروج الإمام لصلاة العيد.",
            style = MaterialTheme.typography.labelSmall,
            color = sakinaCardMutedInk(),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun EmeraldWorshipStatTile(
  title: String,
  value: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color(0xFF0A2F24),
    modifier =
      modifier.border(
        width = 1.dp,
        color = GoldCore.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
      ),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = GoldBright,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = value,
        style = prayerCountdownStyle(15),
        fontWeight = FontWeight.Bold,
        color = Color(0xFFFDF8EC),
        textAlign = TextAlign.Center,
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFFBED0C8),
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun TravelFiqhSheetContent(
  onCopyDua: (String) -> Unit,
) {
  var copied by remember { mutableStateOf(false) }
  val travelDua =
    "اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ، وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ، اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا الْبِرَّ وَالتَّقْوَى، وَمِنَ الْعَمَلِ مَا تَرْضَى..."

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = "أحكام السفر والجمع والقصر",
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )

    listOf(
      "١. مسافة السفر المبيحة للقصر" to
        "قدّر جمهور الفقهاء مسافة القصر بنحو ٨٠ إلى ٨٣ كيلومتراً فأكثر عند مجاوزة بنيان البلد الذي تقيم فيه.",
      "٢. القصر في الصلاة الرباعية" to
        "تُقصر الصلوات الرباعية (الظهر، العصر، العشاء) إلى ركعتين، أما الفجر فتبقى ركعتين والمغرب ثلاث ركعات بلا قصر.",
      "٣. الجمع (تقديم أو تأخير)" to
        "يجوز للمسافر الجمع بين الظهر والعصر في وقت أحدهما، وبين المغرب والعشاء في وقت أحدهما عند الحاجة أو المشقة.",
      "٤. مدة الإقامة" to
        "إذا نوى المسافر الإقامة في بلد أربعة أيام فأقل قصر الصلاة؛ فإن نوى الإقامة أكثر من ذلك أتمّ الصلاة عند جمهور أهل العلم.",
    ).forEach { (title, body) ->
      SakinaParchmentCard(
        cornerRadius = 16.dp,
        showCornerArabesque = false,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = RoyalEmeraldDeep,
          )
          Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = sakinaCardInk(),
          )
        }
      }
    }

    SakinaEmeraldHeroCard(cornerRadius = 18.dp) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "دعاء السفر المأثور (صحيح مسلم)",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = GoldBright,
        )
        Text(
          text = travelDua,
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFFDF8EC),
        )
        SakinaGoldButton(
          onClick = {
            onCopyDua(travelDua)
            copied = true
          },
          modifier = Modifier.fillMaxWidth().testTag("copy_travel_dua_btn"),
        ) {
          Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (copied) "تم نسخ دعاء السفر" else "نسخ دعاء السفر")
        }
      }
    }
    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun HijriGregorianConverterCard(nowMillis: Long) {
  val todayCal =
    remember(nowMillis / 86_400_000L) {
      java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
  val initGYear = todayCal.get(java.util.Calendar.YEAR)
  val initGMonth = todayCal.get(java.util.Calendar.MONTH) + 1
  val initGDay = todayCal.get(java.util.Calendar.DAY_OF_MONTH)
  val initHijri =
    remember(initGYear, initGMonth, initGDay) {
      HijriCalendarHelper.convertGregorianToHijri(initGYear, initGMonth, initGDay)
    }

  var mode by remember { mutableIntStateOf(0) } // 0 = ميلادي -> هجري, 1 = هجري -> ميلادي
  var year by remember { mutableIntStateOf(initGYear) }
  var month by remember { mutableIntStateOf(initGMonth) }
  var day by remember { mutableIntStateOf(initGDay) }

  val converted =
    remember(mode, year, month, day) {
      if (mode == 0) HijriCalendarHelper.convertGregorianToHijri(year, month, day)
      else HijriCalendarHelper.convertHijriToGregorian(year, month, day)
    }

  val sourceMonthName =
    if (mode == 0) HijriCalendarHelper.gregorianMonthsArabic.getOrElse(month - 1) { "" }
    else HijriCalendarHelper.hijriMonths.getOrElse(month - 1) { "" }

  SakinaParchmentCard(
    cornerRadius = 20.dp,
    showCornerArabesque = false,
    modifier = Modifier.fillMaxWidth().testTag("hijri_converter_card"),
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
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.SwapHoriz,
            contentDescription = "محوّل التاريخ",
            tint = sakinaCardAccentInk(),
          )
          Text(
            text = "محوّل التاريخ الهجري والميلادي",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
        }
        TextButton(
          onClick = {
            if (mode == 0) {
              year = initGYear
              month = initGMonth
              day = initGDay
            } else {
              year = initHijri.year
              month = initHijri.month1Based
              day = initHijri.day
            }
          },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text("اليوم", color = sakinaCardAccentInk(), fontWeight = FontWeight.Bold)
        }
      }

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        listOf("ميلادي ← هجري", "هجري ← ميلادي").forEachIndexed { idx, label ->
          SegmentedButton(
            selected = mode == idx,
            onClick = {
              if (mode != idx) {
                mode = idx
                if (idx == 0) {
                  year = initGYear
                  month = initGMonth
                  day = initGDay
                } else {
                  year = initHijri.year
                  month = initHijri.month1Based
                  day = initHijri.day
                }
              }
            },
            shape = SegmentedButtonDefaults.itemShape(idx, 2),
            modifier = Modifier.testTag("converter_mode_$idx"),
          ) {
            Text(label, maxLines = 1)
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DateStepperCell(
          label = "اليوم",
          valueText = toArabicDigits(day),
          onMinus = {
            val maxD = if (mode == 0) 31 else 30
            day = if (day <= 1) maxD else day - 1
          },
          onPlus = {
            val maxD = if (mode == 0) 31 else 30
            day = if (day >= maxD) 1 else day + 1
          },
          modifier = Modifier.weight(1f),
        )
        DateStepperCell(
          label = "الشهر",
          valueText = sourceMonthName,
          onMinus = { month = if (month <= 1) 12 else month - 1 },
          onPlus = { month = if (month >= 12) 1 else month + 1 },
          modifier = Modifier.weight(1.3f),
        )
        DateStepperCell(
          label = "السنة",
          valueText = toArabicDigits(year),
          onMinus = { year = (year - 1).coerceAtLeast(1) },
          onPlus = { year += 1 },
          modifier = Modifier.weight(1.1f),
        )
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = RoyalEmeraldDeep,
        modifier = Modifier.fillMaxWidth().border(1.dp, GoldCore.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text =
              if (mode == 0) "الموافق بالهجري:"
              else "الموافق بالميلادي:",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFDCEAE2),
          )
          Text(
            text =
              "${converted.weekdayArabic}، ${toArabicDigits(converted.day)} ${converted.monthNameArabic} ${toArabicDigits(converted.year)} " +
                if (mode == 0) "هـ" else "م",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = GoldBright,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

@Composable
private fun DateStepperCell(
  label: String,
  valueText: String,
  onMinus: () -> Unit,
  onPlus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = sakinaCardMutedInk(),
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        IconButton(onClick = onMinus, modifier = Modifier.size(34.dp)) {
          Icon(Icons.Filled.Remove, contentDescription = "إنقاص $label", modifier = Modifier.size(16.dp))
        }
        Text(
          text = valueText,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = sakinaCardInk(),
          maxLines = 1,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onPlus, modifier = Modifier.size(34.dp)) {
          Icon(Icons.Filled.Add, contentDescription = "زيادة $label", modifier = Modifier.size(16.dp))
        }
      }
    }
  }
}


