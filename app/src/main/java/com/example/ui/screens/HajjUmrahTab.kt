package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SakinaSpeechPlayer
import com.example.data.HajjUmrahAndKidsCatalog
import com.example.data.ManasikKind
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaSourceAttributionChip
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.editorialTitleStyle
import com.example.ui.theme.prayerCountdownStyle
import com.example.ui.theme.quranTextStyle

@Composable
fun HajjUmrahTab(
  uiState: SakinaUiState,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current

  var selectedKind by rememberSaveable { mutableStateOf(ManasikKind.UMRAH) }
  var isSaiMode by rememberSaveable { mutableStateOf(false) }
  var currentLap by rememberSaveable { mutableIntStateOf(0) }

  val steps =
    remember(selectedKind) {
      if (selectedKind == ManasikKind.UMRAH) HajjUmrahAndKidsCatalog.umrahSteps
      else HajjUmrahAndKidsCatalog.hajjSteps
    }
  val activeLapGuide =
    HajjUmrahAndKidsCatalog.tawafLaps[(currentLap.coerceIn(1, 7)) - 1]

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "manasik_hero_counter") {
        SakinaEmeraldHeroCard(cornerRadius = 22.dp) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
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
                    Modifier.size(38.dp)
                      .clip(CircleShape)
                      .background(Color(0x28C8A252))
                      .border(1.dp, GoldBright.copy(alpha = 0.65f), CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Explore,
                    contentDescription = "عدّاد الطواف والسعي",
                    tint = GoldBright,
                    modifier = Modifier.size(20.dp),
                  )
                }
                Column {
                  Text(
                    text = "عدّاد الطواف والسعي (٧ أشواط)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                  )
                  Text(
                    text = if (isSaiMode) "السعي بين الصفا والمروة" else "الطواف حول الكعبة المشرفة",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFDCEAE2),
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = !isSaiMode,
                onClick = {
                  isSaiMode = false
                  currentLap = 0
                },
                label = { Text("الطواف", fontWeight = FontWeight.Bold) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldBright,
                    selectedLabelColor = RoyalEmeraldDeep,
                    containerColor = RoyalEmeraldSurface,
                    labelColor = Color(0xFFFDF8EC),
                  ),
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("tawaf_mode_chip"),
              )
              FilterChip(
                selected = isSaiMode,
                onClick = {
                  isSaiMode = true
                  currentLap = 0
                },
                label = { Text("السعي", fontWeight = FontWeight.Bold) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldBright,
                    selectedLabelColor = RoyalEmeraldDeep,
                    containerColor = RoyalEmeraldSurface,
                    labelColor = Color(0xFFFDF8EC),
                  ),
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("sai_mode_chip"),
              )
            }

            Box(
              modifier = Modifier.size(146.dp),
              contentAlignment = Alignment.Center,
            ) {
              val progress = (currentLap / 7f).coerceIn(0f, 1f)
              Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 11.dp.toPx()
                drawArc(
                  color = Color(0x28FFFFFF),
                  startAngle = -90f,
                  sweepAngle = 360f,
                  useCenter = false,
                  style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                  brush = Brush.sweepGradient(listOf(GoldBright, GoldCore, Color(0xFF4ADE80))),
                  startAngle = -90f,
                  sweepAngle = 360f * progress,
                  useCenter = false,
                  style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "${toArabicDigits(currentLap)} / ٧",
                  style = prayerCountdownStyle(30),
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                )
                Text(
                  text =
                    if (currentLap >= 7) "اكتملت الأشواط!"
                    else if (currentLap == 0) "ابدأ الشوط الأول"
                    else activeLapGuide.title,
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFFDF8EC),
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color(0x24FFFFFF),
              modifier =
                Modifier.fillMaxWidth()
                  .border(0.9.dp, GoldCore.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = if (currentLap == 0) "دعاء مستحب في الشوط" else "دعاء ${activeLapGuide.title}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                  )
                  IconButton(
                    onClick = { SakinaSpeechPlayer.speakArabicGentle(context, activeLapGuide.duaText) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("tawaf_speak_dua_btn"),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                      contentDescription = "استماع للدعاء",
                      tint = GoldBright,
                    )
                  }
                }
                Text(
                  text = activeLapGuide.duaText,
                  style = quranTextStyle(18),
                  color = Color(0xFFFDF8EC),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth(),
                )
                Text(
                  text = activeLapGuide.virtueNote,
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFDCEAE2),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              SakinaGoldButton(
                onClick = {
                  if (uiState.persisted.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  }
                  if (currentLap < 7) {
                    currentLap++
                    if (currentLap == 7) {
                      onShowMessage(
                        if (isSaiMode) "تقبل الله سعيك! اكتملت أشواط السعي السبعة"
                        else "تقبل الله طوافك! صلِّ ركعتين خلف المقام"
                      )
                    }
                  } else {
                    currentLap = 0
                  }
                },
                modifier = Modifier.weight(1.4f).testTag("tawaf_increment_btn"),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(if (currentLap >= 7) "بدء دورة جديدة" else "+ إتمام شوط")
              }
              OutlinedButton(
                onClick = { currentLap = 0 },
                modifier = Modifier.weight(0.7f).minimumInteractiveComponentSize().testTag("tawaf_reset_btn"),
              ) {
                Icon(Icons.Filled.Refresh, contentDescription = "إعادة", tint = GoldBright, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تصفير", color = GoldBright)
              }
            }
          }
        }
      }

      item(key = "manasik_switcher") {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          ManasikKind.entries.forEachIndexed { idx, kind ->
            SegmentedButton(
              selected = selectedKind == kind,
              onClick = { selectedKind = kind },
              shape = SegmentedButtonDefaults.itemShape(idx, ManasikKind.entries.size),
              modifier = Modifier.testTag("manasik_kind_${kind.name}"),
            ) {
              Text(kind.arabicLabel, maxLines = 1, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      items(steps, key = { it.id }) { step ->
        SakinaParchmentCard(
          cornerRadius = 18.dp,
          showCornerArabesque = step.stepOrder == 1,
          modifier = Modifier.fillMaxWidth().testTag("manasik_step_${step.id}"),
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
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(
                  modifier =
                    Modifier.size(34.dp)
                      .clip(CircleShape)
                      .background(RoyalEmeraldDeep)
                      .border(1.dp, GoldBright, CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = toArabicDigits(step.stepOrder),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                  )
                }
                Text(
                  text = step.title,
                  style = editorialTitleStyle(18),
                  color = sakinaCardInk(),
                )
              }
              IconButton(
                onClick = {
                  SakinaSpeechPlayer.speakArabicGentle(context, "${step.title}. ${step.authenticDhikr}")
                },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("manasik_speak_${step.id}"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                  contentDescription = "استماع للذكر",
                  tint = sakinaCardAccentInk(),
                )
              }
            }

            Text(
              text = step.summary,
              style = MaterialTheme.typography.bodyMedium,
              color = sakinaCardInk(),
            )

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = RoyalEmeraldDeep.copy(alpha = 0.08f),
              modifier =
                Modifier.fillMaxWidth()
                  .border(0.8.dp, SakinaGoldBorderBrush, RoundedCornerShape(12.dp)),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = GoldCore,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "الذكر والدعاء المشروع",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = sakinaCardAccentInk(),
                  )
                }
                Text(
                  text = step.authenticDhikr,
                  style = quranTextStyle(17),
                  color = sakinaCardInk(),
                )
              }
            }

            SakinaSourceAttributionChip(
              sourceText = step.reference,
              isScholarlyReviewed = true,
            )
          }
        }
      }
    }
  }
}
