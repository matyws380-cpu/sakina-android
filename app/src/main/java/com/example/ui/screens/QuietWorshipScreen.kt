package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SakinaSpeechPlayer
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonInk
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.prayerCountdownStyle
import com.example.ui.theme.quranTextStyle
import kotlinx.coroutines.delay

private data class ContemplationPhrase(
  val title: String,
  val arabicText: String,
  val source: String,
)

private val quietContemplationPhrases =
  listOf(
    ContemplationPhrase(
      title = "طمأنينة القلب",
      arabicText = "﴿ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾",
      source = "سورة الرعد • ٢٨",
    ),
    ContemplationPhrase(
      title = "سكينة الفرج",
      arabicText = "﴿ فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا ﴾",
      source = "سورة الشرح • ٥-٦",
    ),
    ContemplationPhrase(
      title = "معية الله",
      arabicText = "﴿ وَهُوَ مَعَكُمْ أَيْنَ مَا كُنتُمْ ﴾",
      source = "سورة الحديد • ٤",
    ),
    ContemplationPhrase(
      title = "التسبيح الهادئ",
      arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
      source = "متفق عليه",
    ),
    ContemplationPhrase(
      title = "دعاء الأنس",
      arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْأُنْسَ بِقُرْبِكَ وَطُمَأْنِينَةَ الذِّكْرِ",
      source = "مناجاة هادئة",
    ),
  )

@Composable
fun QuietWorshipScreen(
  fontSizeSp: Int,
  onOpenQuran: () -> Unit,
  onOpenAzkar: () -> Unit,
) {
  val context = LocalContext.current
  var selectedMinutes by rememberSaveable { mutableIntStateOf(15) }
  var remainingSeconds by rememberSaveable { mutableIntStateOf(15 * 60) }
  var isRunning by rememberSaveable { mutableStateOf(false) }
  var dimCalmMode by rememberSaveable { mutableStateOf(false) }
  var selectedPhraseIndex by rememberSaveable { mutableIntStateOf(0) }
  var isSpeaking by remember { mutableStateOf(false) }

  val phrase = quietContemplationPhrases[selectedPhraseIndex.coerceIn(0, quietContemplationPhrases.lastIndex)]

  DisposableEffect(Unit) {
    onDispose {
      SakinaSpeechPlayer.stopSpeaking(context)
    }
  }

  LaunchedEffect(isRunning, remainingSeconds) {
    if (isRunning && remainingSeconds > 0) {
      delay(1000L)
      remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
      if (remainingSeconds == 0) {
        isRunning = false
      }
    }
  }

  val containerTint by
    animateColorAsState(
      targetValue = if (dimCalmMode) Color(0xFF030B08) else Color(0xFF051812),
      animationSpec = tween(420),
      label = "quietDimTint",
    )

  val mins = remainingSeconds / 60
  val secs = remainingSeconds % 60
  val formattedTimer =
    "${toArabicDigits(mins).padStart(2, '٠')}:${toArabicDigits(secs).padStart(2, '٠')}"

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Hero Sanctuary Card matching Design Board #1 ("وضع السكينة")
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(containerTint)
            .border(1.2.dp, SakinaGoldBorderBrush, RoundedCornerShape(28.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_mosque_golden_sky),
          contentDescription = "خلفية وضع السكينة الهادئ",
          contentScale = ContentScale.Crop,
          modifier = Modifier.matchParentSize().alpha(if (dimCalmMode) 0.14f else 0.34f),
        )
        Box(
          modifier =
            Modifier.matchParentSize()
              .background(
                Brush.verticalGradient(
                  listOf(
                    Color(0x55041D16),
                    Color(0xAA041D16),
                    Color(0xEE03140F),
                  )
                )
              )
        )

        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = Color(0x30C8A252),
            modifier = Modifier.border(0.9.dp, GoldCore.copy(alpha = 0.55f), RoundedCornerShape(50)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = "خلوة ذكر وتلاوة هادئة",
                style = MaterialTheme.typography.labelMedium,
                color = GoldBright,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Text(
            text = "وضع السكينة",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFDF8EC),
          )
          Text(
            text = "واجهة هادئة للقراءة والذكر والتدبر بعيداً عن الضوضاء",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFD5E4DC),
            textAlign = TextAlign.Center,
          )

          Text(
            text = formattedTimer,
            style = prayerCountdownStyle(40),
            fontWeight = FontWeight.Bold,
            color = GoldBright,
            modifier = Modifier.testTag("quiet_worship_timer_text"),
          )

          // Duration Presets
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            listOf(5, 15, 30).forEach { m ->
              val selected = selectedMinutes == m
              FilterChip(
                selected = selected,
                onClick = {
                  selectedMinutes = m
                  remainingSeconds = m * 60
                  isRunning = false
                },
                label = { Text("${toArabicDigits(m)} د", fontWeight = FontWeight.Bold) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldBright,
                    selectedLabelColor = GoldButtonInk,
                    containerColor = RoyalEmeraldSurface.copy(alpha = 0.78f),
                    labelColor = Color(0xFFFDF8EC),
                  ),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("quiet_duration_$m"),
              )
            }
          }

          // Play / Pause & Reset Calm Timer
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            IconButton(
              onClick = {
                isRunning = false
                remainingSeconds = selectedMinutes * 60
              },
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .background(Color(0x28FFFFFF))
                  .testTag("quiet_timer_reset"),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "إعادة ضبط المؤقت",
                tint = Color(0xFFFDF8EC),
              )
            }

            Surface(
              shape = CircleShape,
              color = GoldBright,
              tonalElevation = 4.dp,
              modifier =
                Modifier.size(72.dp)
                  .clip(CircleShape)
                  .border(2.dp, Color(0xFFFFF3C6), CircleShape)
                  .clickable {
                    if (remainingSeconds == 0) {
                      remainingSeconds = selectedMinutes * 60
                    }
                    isRunning = !isRunning
                  }
                  .testTag("quiet_timer_toggle"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                  contentDescription = if (isRunning) "إيقاف مؤقت" else "بدء الجلسة",
                  tint = RoyalEmeraldDeep,
                  modifier = Modifier.size(36.dp),
                )
              }
            }

            IconButton(
              onClick = {
                if (isSpeaking) {
                  SakinaSpeechPlayer.stopSpeaking(context)
                  isSpeaking = false
                } else {
                  isSpeaking = true
                  SakinaSpeechPlayer.speakArabicGentle(
                    context = context,
                    text = phrase.arabicText,
                    maxDurationMs = 14_000L,
                    onFinished = { isSpeaking = false },
                  )
                }
              },
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .background(Color(0x28FFFFFF))
                  .testTag("quiet_speak_phrase"),
            ) {
              Icon(
                imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.RecordVoiceOver,
                contentDescription = if (isSpeaking) "إيقاف القراءة" else "استماع للعبارة",
                tint = GoldBright,
              )
            }
          }
        }
      }

      // Contemplation Selector Card
      SakinaQuietCard(cornerRadius = 22.dp) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            quietContemplationPhrases.forEachIndexed { idx, item ->
              FilterChip(
                selected = selectedPhraseIndex == idx,
                onClick = { selectedPhraseIndex = idx },
                label = { Text(item.title) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalEmeraldDeep,
                    selectedLabelColor = GoldBright,
                  ),
                modifier = Modifier.minimumInteractiveComponentSize(),
              )
            }
          }

          Text(
            text = phrase.arabicText,
            style = quranTextStyle(fontSizeSp.coerceIn(19, 26)),
            color = sakinaCardInk(),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
          Text(
            text = phrase.source,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = sakinaCardAccentInk(),
          )
        }
      }

      // Night Calm Toggle + Quick Jump to Mushaf & Azkar
      SakinaQuietCard(cornerRadius = 20.dp) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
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
              Icon(
                imageVector = Icons.Filled.Bedtime,
                contentDescription = null,
                tint = sakinaCardAccentInk(),
              )
              Column {
                Text(
                  text = "إضاءة خافتة للتأمل",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
                Text(
                  text = "يهدئ خلفية الشاشة للذكر الليلي والقراءة المريحة",
                  style = MaterialTheme.typography.labelSmall,
                  color = sakinaCardMutedInk(),
                )
              }
            }
            Switch(
              checked = dimCalmMode,
              onCheckedChange = { dimCalmMode = it },
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = GoldBright,
                  checkedTrackColor = RoyalEmeraldDeep,
                ),
              modifier = Modifier.testTag("quiet_dim_switch"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onOpenQuran,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("quiet_open_quran"),
            ) {
              Icon(
                imageVector = Icons.Filled.MenuBook,
                contentDescription = null,
                tint = sakinaCardAccentInk(),
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("فتح المصحف", color = sakinaCardInk())
            }
            OutlinedButton(
              onClick = onOpenAzkar,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("quiet_open_azkar"),
            ) {
              Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = sakinaCardAccentInk(),
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("فتح الأذكار", color = sakinaCardInk())
            }
          }

          Text(
            text = "ملحوظة: وضع السكينة مساحة تأمل اختيارية لا تؤثر على عمل قفل الخشوع التلقائي وقت الفريضة.",
            style = MaterialTheme.typography.labelSmall,
            color = sakinaCardMutedInk(),
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}
