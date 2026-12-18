package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.dp
import com.example.data.IslamicQuizRepository
import com.example.data.QuizCategory
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.theme.RoyalEmeraldDeep

@Composable
fun IslamicQuizTab(
  uiState: SakinaUiState,
  onRecordQuizScore: (Int) -> Unit,
) {
  var selectedCategory by remember { mutableStateOf(QuizCategory.ALL) }
  val quizQuestions =
    remember(selectedCategory) { IslamicQuizRepository.forCategory(selectedCategory) }
  var currentIndex by remember(selectedCategory) { mutableIntStateOf(0) }
  var selectedOption by remember(selectedCategory, currentIndex) { mutableStateOf<Int?>(null) }
  var score by remember(selectedCategory) { mutableIntStateOf(0) }
  var finished by remember(selectedCategory) { mutableStateOf(false) }

  val currentQuestion = quizQuestions.getOrNull(currentIndex)

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SakinaEmeraldHeroCard {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                  imageVector = Icons.Filled.Psychology,
                  contentDescription = "المسابقة الإسلامية",
                  tint = GoldBright,
                )
                Text(
                  text = "اختبر معرفتك الإسلامية",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFDF8EC),
                )
              }
              Surface(
                shape = RoundedCornerShape(50),
                color = Color(0x28C8A252),
                modifier = Modifier.border(1.dp, GoldCore.copy(alpha = 0.6f), RoundedCornerShape(50)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(15.dp),
                  )
                  Text(
                    text = "الأعلى: ${toArabicDigits(uiState.persisted.quizBestScore)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
            Text(
              text = "أسئلة موثقة في القرآن والسنة والأنبياء والفقه مع التفسير والمصدر الفوري.",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFDCEAE2),
            )
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QuizCategory.entries.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat.arabicTitle) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RoyalEmeraldDeep,
                  selectedLabelColor = GoldBright,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("quiz_cat_${cat.id}"),
            )
          }
        }
      }

      if (finished || currentQuestion == null) {
        item {
          SakinaParchmentCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(64.dp)
                    .clip(CircleShape)
                    .background(RoyalEmeraldDeep)
                    .border(1.5.dp, SakinaGoldBorderBrush, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEvents,
                  contentDescription = null,
                  tint = GoldBright,
                  modifier = Modifier.size(34.dp),
                )
              }
              Text(
                text = "ما شاء الله! أتممت الاختبار",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = sakinaCardInk(),
              )
              Text(
                text =
                  "نتيجتك: ${toArabicDigits(score)} من ${toArabicDigits(quizQuestions.size)} إجابة صحيحة",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = RoyalEmeraldDeep,
              )
              SakinaGoldButton(
                onClick = {
                  currentIndex = 0
                  selectedOption = null
                  score = 0
                  finished = false
                },
                modifier = Modifier.fillMaxWidth().testTag("quiz_retry_btn"),
              ) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("إعادة المحاولة")
              }
            }
          }
        }
      } else {
        item {
          SakinaParchmentCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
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
                    text = currentQuestion.category.arabicTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Text(
                  text =
                    "سؤال ${toArabicDigits(currentIndex + 1)} / ${toArabicDigits(quizQuestions.size)} • النقاط: ${toArabicDigits(score)}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardMutedInk(),
                )
              }

              LinearProgressIndicator(
                progress = { (currentIndex + 1f) / quizQuestions.size.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                color = RoyalEmeraldDeep,
                trackColor = GoldCore.copy(alpha = 0.25f),
              )

              Text(
                text = currentQuestion.question,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = sakinaCardInk(),
              )

              currentQuestion.options.forEachIndexed { optIdx, optionText ->
                val isAnswered = selectedOption != null
                val isChosen = selectedOption == optIdx
                val isCorrectOption = optIdx == currentQuestion.correctIndex

                val bg =
                  when {
                    !isAnswered -> Color.White.copy(alpha = 0.72f)
                    isCorrectOption -> Color(0xFFD7F3E2)
                    isChosen -> Color(0xFFFCE0DE)
                    else -> Color.White.copy(alpha = 0.45f)
                  }
                val borderCol =
                  when {
                    !isAnswered -> GoldCore.copy(alpha = 0.45f)
                    isCorrectOption -> RoyalEmeraldDeep
                    isChosen -> MaterialTheme.colorScheme.error
                    else -> GoldCore.copy(alpha = 0.2f)
                  }

                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = bg,
                  modifier =
                    Modifier.fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(14.dp))
                      .border(1.2.dp, borderCol, RoundedCornerShape(14.dp))
                      .clickable(enabled = !isAnswered) {
                        selectedOption = optIdx
                        if (optIdx == currentQuestion.correctIndex) {
                          score += 1
                        }
                      }
                      .testTag("quiz_option_$optIdx"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = optionText,
                      style = MaterialTheme.typography.bodyLarge,
                      fontWeight = if (isCorrectOption && isAnswered) FontWeight.Bold else FontWeight.Medium,
                      color = sakinaCardInk(),
                      modifier = Modifier.weight(1f),
                    )
                    if (isAnswered && isCorrectOption) {
                      Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "إجابة صحيحة",
                        tint = RoyalEmeraldDeep,
                        modifier = Modifier.size(20.dp),
                      )
                    } else if (isAnswered && isChosen) {
                      Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "إجابة خاطئة",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                }
              }

              if (selectedOption != null) {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = RoyalEmeraldDeep.copy(alpha = 0.08f),
                  modifier =
                    Modifier.fillMaxWidth()
                      .border(1.dp, RoyalEmeraldDeep.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Text(
                      text = currentQuestion.explanation,
                      style = MaterialTheme.typography.bodyMedium,
                      color = sakinaCardInk(),
                    )
                    Text(
                      text = "المصدر: ${currentQuestion.sourceRef}",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = RoyalEmeraldDeep,
                    )
                  }
                }

                SakinaGoldButton(
                  onClick = {
                    if (currentIndex + 1 < quizQuestions.size) {
                      currentIndex += 1
                      selectedOption = null
                    } else {
                      onRecordQuizScore(score)
                      finished = true
                    }
                  },
                  modifier = Modifier.fillMaxWidth().testTag("quiz_next_btn"),
                ) {
                  Text(
                    if (currentIndex + 1 < quizQuestions.size) "السؤال التالي"
                    else "عرض النتيجة النهائية"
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
