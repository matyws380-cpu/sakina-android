package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SakinaSpeechPlayer
import com.example.data.HajjUmrahAndKidsCatalog
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.quranTextStyle

@Composable
fun KidsCornerTab(
  uiState: SakinaUiState,
  onToggleLessonCompleted: (String) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val allLessons = HajjUmrahAndKidsCatalog.kidsLessons
  val categories = remember { listOf("الكل") + allLessons.map { it.categoryTitle }.distinct() }
  var selectedCategory by remember { mutableStateOf("الكل") }

  val filteredLessons =
    remember(selectedCategory) {
      if (selectedCategory == "الكل") allLessons
      else allLessons.filter { it.categoryTitle == selectedCategory }
    }

  val completedIds = uiState.persisted.kidsCompletedLessonIds
  val totalPossibleStars = remember { allLessons.sumOf { it.rewardStars } }
  val earnedStars =
    remember(completedIds) {
      allLessons.filter { completedIds.contains(it.id) }.sumOf { it.rewardStars }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "kids_hero_banner") {
        SakinaEmeraldHeroCard(cornerRadius = 22.dp) {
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(
                  modifier =
                    Modifier.size(44.dp)
                      .clip(CircleShape)
                      .background(Color(0x28C8A252))
                      .border(1.2.dp, GoldBright, CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "نجوم الأشبال",
                    tint = GoldBright,
                    modifier = Modifier.size(24.dp),
                  )
                }
                Column {
                  Text(
                    text = "ركن الأشبال • البطل المسلم",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                  )
                  Text(
                    text = "تعلّم الأذكار والآداب الجميلة واستمع إليها واجمع النجوم!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFDCEAE2),
                  )
                }
              }
              Surface(
                shape = RoundedCornerShape(50),
                color = Color(0x30C8A252),
                modifier = Modifier.border(1.dp, GoldBright.copy(alpha = 0.6f), RoundedCornerShape(50)),
              ) {
                Text(
                  text = "${toArabicDigits(earnedStars)} / ${toArabicDigits(totalPossibleStars)} ★",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
              }
            }

            LinearProgressIndicator(
              progress = {
                if (totalPossibleStars > 0) earnedStars.toFloat() / totalPossibleStars.toFloat()
                else 0f
              },
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)),
              color = GoldBright,
              trackColor = Color(0x33FFFFFF),
            )
            Text(
              text = "أنجزت ${toArabicDigits(completedIds.size)} من ${toArabicDigits(allLessons.size)} دروس بنجاح",
              style = MaterialTheme.typography.labelMedium,
              color = Color(0xFFFDF8EC),
            )
          }
        }
      }

      item(key = "kids_filter_chips") {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          categories.forEach { cat ->
            val selected = selectedCategory == cat
            FilterChip(
              selected = selected,
              onClick = { selectedCategory = cat },
              label = { Text(cat, maxLines = 1, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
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

      items(filteredLessons, key = { it.id }) { lesson ->
        val isDone = completedIds.contains(lesson.id)
        SakinaParchmentCard(
          cornerRadius = 18.dp,
          showCornerArabesque = false,
          modifier = Modifier.fillMaxWidth().testTag("kids_lesson_${lesson.id}"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "${lesson.categoryTitle} • +${toArabicDigits(lesson.rewardStars)} ★",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = GoldCore,
                )
                Text(
                  text = lesson.title,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
              }
              IconButton(
                onClick = {
                  SakinaSpeechPlayer.speakArabicGentle(
                    context,
                    "${lesson.title}. ${lesson.arabicText}. ${lesson.explanationForKids}",
                  )
                },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("kids_speak_${lesson.id}"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                  contentDescription = "استماع للدرس",
                  tint = sakinaCardAccentInk(),
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = RoyalEmeraldDeep.copy(alpha = 0.08f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = lesson.arabicText,
                style = quranTextStyle(19),
                color = sakinaCardInk(),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(12.dp),
              )
            }

            Text(
              text = lesson.explanationForKids,
              style = MaterialTheme.typography.bodyMedium,
              color = sakinaCardMutedInk(),
            )

            SakinaGoldButton(
              onClick = {
                val turningDone = !isDone
                onToggleLessonCompleted(lesson.id)
                if (turningDone) {
                  onShowMessage("أحسنت يا بطل! حصلت على +${toArabicDigits(lesson.rewardStars)} ★")
                }
              },
              modifier = Modifier.fillMaxWidth().testTag("kids_complete_${lesson.id}"),
            ) {
              Icon(
                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(if (isDone) "تم الحفظ والتطبيق ★" else "حفظتُها! اجمع النجوم")
            }
          }
        }
      }
    }
  }
}
