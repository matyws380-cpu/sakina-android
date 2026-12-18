package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BiographyStory
import com.example.designsystem.KaabaCompassEmblem
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.SakinaSourceAttributionChip
import com.example.designsystem.sakinaPressScale
import com.example.model.DailyHadith
import com.example.model.DashboardCardId
import com.example.model.SurahCatalog
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.editorialProseStyle
import com.example.ui.theme.hadithNaskhTextStyle
import kotlin.math.roundToInt

@Composable
fun HomeQuickCategoriesGrid(
  onOpenQuran: () -> Unit,
  onOpenAzkar: () -> Unit,
  onOpenNamesRuqyah: () -> Unit,
  onOpenDreams: () -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.red < 0.25f

  val card1Bg = if (isDark) Color(0xFF10201A) else Color(0xFFE0EFE5)
  val card2Bg = if (isDark) Color(0xFF1B160D) else Color(0xFFF6ECD5)
  val card3Bg = if (isDark) Color(0xFF0E1B20) else Color(0xFFD8EAF0)
  val card4Bg = if (isDark) Color(0xFF1C140F) else Color(0xFFF0DCC2)

  val inkColor = if (isDark) Color(0xFFF8F3E8) else Color(0xFF082D22)
  val subColor = if (isDark) Color(0xFFBCC9C1) else Color(0xFF3E594F)
  val icon1Tint = if (isDark) Color(0xFF6BDFB7) else Color(0xFF085440)
  val icon2Tint = if (isDark) GoldBright else Color(0xFF8C6317)
  val icon3Tint = if (isDark) Color(0xFF7FD5CB) else Color(0xFF0E5A64)
  val icon4Tint = if (isDark) Color(0xFFF0BA7D) else Color(0xFF915226)
  val borderTint = if (isDark) GoldBright.copy(alpha = 0.42f) else GoldCore.copy(alpha = 0.34f)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "أقسام سكينة",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "وصول سريع",
        style = MaterialTheme.typography.labelMedium,
        color = GoldCore,
        fontWeight = FontWeight.SemiBold,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      PastelCategoryTile(
        title = "المصحف الشريف",
        subtitle = "١١٤ سورة • قراءة واستماع",
        icon = Icons.Filled.MenuBook,
        containerColor = card1Bg,
        borderColor = borderTint,
        inkColor = inkColor,
        subColor = subColor,
        iconTint = icon1Tint,
        onClick = onOpenQuran,
        modifier = Modifier.weight(1f).testTag("home_cat_quran"),
      )
      PastelCategoryTile(
        title = "الأذكار والحصن",
        subtitle = "الصباح والمساء والنوم",
        icon = Icons.Filled.Favorite,
        containerColor = card2Bg,
        borderColor = borderTint,
        inkColor = inkColor,
        subColor = subColor,
        iconTint = icon2Tint,
        onClick = onOpenAzkar,
        modifier = Modifier.weight(1f).testTag("home_cat_azkar"),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      PastelCategoryTile(
        title = "الرقية والأسماء",
        subtitle = "الأسماء الحسنى والأدعية",
        icon = Icons.Filled.AutoAwesome,
        containerColor = card3Bg,
        borderColor = borderTint,
        inkColor = inkColor,
        subColor = subColor,
        iconTint = icon3Tint,
        onClick = onOpenNamesRuqyah,
        modifier = Modifier.weight(1f).testTag("home_cat_ruqyah"),
      )
      PastelCategoryTile(
        title = "تعبير الرؤى",
        subtitle = "المعبر الذكي وموسوعة الرموز",
        icon = Icons.Filled.NightsStay,
        containerColor = card4Bg,
        borderColor = borderTint,
        inkColor = inkColor,
        subColor = subColor,
        iconTint = icon4Tint,
        onClick = onOpenDreams,
        modifier = Modifier.weight(1f).testTag("home_cat_dreams"),
      )
    }
  }
}

@Composable
private fun PastelCategoryTile(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  containerColor: Color,
  borderColor: Color,
  inkColor: Color,
  subColor: Color,
  iconTint: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
  val tileBrush =
    Brush.verticalGradient(
      colors = listOf(containerColor, containerColor.copy(alpha = 0.84f))
    )
  Box(
    modifier =
      modifier
        .height(112.dp)
        .clip(RoundedCornerShape(22.dp))
        .background(tileBrush)
        .border(1.dp, borderColor, RoundedCornerShape(22.dp))
        .clickable(
          interactionSource = interactionSource,
          indication = androidx.compose.material3.ripple(),
          onClick = onClick,
        )
        .sakinaPressScale(interactionSource, pressedScale = 0.97f),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(13.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(iconTint.copy(alpha = 0.16f))
            .border(0.9.dp, iconTint.copy(alpha = 0.36f), RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = iconTint,
          modifier = Modifier.size(20.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = inkColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = subColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun HomeQiblaAndWirdBentoRow(
  cityName: String,
  bearingDegrees: Double,
  lastReadSurah: Int,
  lastReadPage: Int,
  completedSurahsCount: Int,
  onOpenQibla: () -> Unit,
  onContinueReading: (Int) -> Unit,
) {
  val surahMeta = SurahCatalog.find(lastReadSurah)
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Right in RTL: الورد اليومي
    SakinaParchmentCard(
      onClick = { onContinueReading(lastReadSurah) },
      showCornerArabesque = false,
      modifier = Modifier.weight(1f).height(152.dp).testTag("home_khatma_summary_card"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "الورد اليومي",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = sakinaCardInk(),
          maxLines = 1,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Image(
          painter = painterResource(id = R.drawable.img_mushaf_luxury),
          contentDescription = "الورد اليومي",
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.size(width = 88.dp, height = 56.dp)
              .clip(RoundedCornerShape(12.dp))
              .border(1.dp, GoldCore.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          shape = RoundedCornerShape(50),
          color = RoyalEmeraldDeep,
          modifier = Modifier.border(0.8.dp, GoldCore, RoundedCornerShape(50)),
        ) {
          Text(
            text = "${surahMeta.arabicName} • ص $lastReadPage",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = GoldBright,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }

    // Left in RTL: اتجاه القبلة
    SakinaParchmentCard(
      onClick = onOpenQibla,
      showCornerArabesque = false,
      modifier = Modifier.weight(1f).height(152.dp).testTag("home_qibla_mini_card"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "اتجاه القبلة",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = sakinaCardInk(),
          maxLines = 1,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(62.dp)) {
          Canvas(modifier = Modifier.size(62.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension * 0.45f
            drawCircle(color = EmeraldPrimary.copy(alpha = 0.12f), radius = r, center = c)
            drawCircle(color = GoldCore, radius = r, center = c, style = Stroke(width = 1.6.dp.toPx()))
          }
          KaabaCompassEmblem(modifier = Modifier.size(34.dp))
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = RoyalEmeraldDeep,
          modifier = Modifier.border(0.8.dp, GoldCore, RoundedCornerShape(50)),
        ) {
          Text(
            text = "${bearingDegrees.roundToInt()}° • $cityName",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = GoldBright,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}

@Composable
fun QiblaMiniDashboardCard(
  cityName: String,
  bearingDegrees: Double,
  onOpenFullCompass: () -> Unit,
) {
  SakinaParchmentCard(
    onClick = onOpenFullCompass,
    showCornerArabesque = false,
    modifier = Modifier.testTag("home_qibla_mini_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Explore,
            contentDescription = "اتجاه القبلة",
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "اتجاه القبلة • $cityName",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
        }
        Text(
          text = "زاوية الانحراف عن الشمال: ${bearingDegrees.roundToInt()}°",
          style = MaterialTheme.typography.bodyMedium,
          color = sakinaCardMutedInk(),
        )
        Text(
          text = "افتح البوصلة التفاعلية ←",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
        Canvas(modifier = Modifier.size(72.dp)) {
          val c = Offset(size.width / 2f, size.height / 2f)
          val r = size.minDimension * 0.45f
          drawCircle(color = EmeraldPrimary.copy(alpha = 0.14f), radius = r, center = c)
          drawCircle(color = GoldCore, radius = r, center = c, style = Stroke(width = 2.dp.toPx()))
          rotate(degrees = bearingDegrees.toFloat(), pivot = c) {
            drawLine(
              color = GoldCore,
              start = c,
              end = Offset(c.x, c.y - r * 0.78f),
              strokeWidth = 3.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawCircle(
              color = GoldCore,
              radius = 4.dp.toPx(),
              center = Offset(c.x, c.y - r * 0.78f),
            )
          }
        }
        KaabaCompassEmblem(modifier = Modifier.size(26.dp))
      }
    }
  }
}

@Composable
fun KhatmaWorshipSummaryCard(
  lastReadSurah: Int,
  lastReadPage: Int,
  completedSurahsCount: Int,
  prayersDoneToday: Int,
  streakDays: Int,
  onContinueReading: (Int) -> Unit,
  onOpenCalendar: () -> Unit,
) {
  val surahMeta = SurahCatalog.find(lastReadSurah)
  val progressFraction = (completedSurahsCount / 114f).coerceIn(0f, 1f)

  SakinaParchmentCard(
    showCornerArabesque = false,
    modifier = Modifier.testTag("home_khatma_summary_card"),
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
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.MenuBook,
            contentDescription = "الورد والعبادات",
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "وردك القرآني والختمة",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = RoyalEmeraldDeep,
        ) {
          Text(
            text = "التزام: $streakDays يوم",
            style = MaterialTheme.typography.labelMedium,
            color = GoldBright,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = "آخر موضع: سورة ${surahMeta.arabicName} • صفحة $lastReadPage من 604",
        style = MaterialTheme.typography.bodyMedium,
        color = sakinaCardMutedInk(),
      )

      LinearProgressIndicator(
        progress = { progressFraction },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
        color = MaterialTheme.colorScheme.primary,
        trackColor = GoldCore.copy(alpha = 0.25f),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "السور المكتملة: $completedSurahsCount / 114",
          style = MaterialTheme.typography.labelMedium,
          color = sakinaCardMutedInk(),
        )
        Text(
          text = "صلوات اليوم: $prayersDoneToday / 5",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SakinaGoldButton(
          onClick = { onContinueReading(lastReadSurah) },
          modifier = Modifier.weight(1f),
        ) {
          Text("مواصلة الورد")
        }
        OutlinedButton(
          onClick = onOpenCalendar,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Text("خطة الختمة", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun DailyHadithCard(
  hadith: DailyHadith,
  onOpenLibrary: () -> Unit,
) {
  SakinaQuietCard(cornerRadius = 22.dp) {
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
            imageVector = Icons.Filled.FormatQuote,
            contentDescription = "حديث اليوم",
            tint = GoldCore,
          )
          Text(
            text = "حديث اليوم النبوي",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = RoyalEmeraldDeep,
        ) {
          Text(
            text = hadith.grade,
            style = MaterialTheme.typography.labelSmall,
            color = GoldBright,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = hadith.text,
        style = hadithNaskhTextStyle(17),
        color = sakinaCardInk(),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SakinaSourceAttributionChip(
          sourceText = hadith.source,
          modifier = Modifier.weight(1f, fill = false),
        )
        TextButton(onClick = onOpenLibrary) {
          Text("موسوعة الحديث", color = sakinaCardAccentInk(), fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun DailyDhikrSummaryCard(
  dhikrText: String,
  reference: String,
  onOpenAzkar: () -> Unit,
) {
  SakinaQuietCard(cornerRadius = 22.dp) {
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
            imageVector = Icons.Filled.Favorite,
            contentDescription = "الذكر اليومي",
            tint = sakinaCardAccentInk(),
          )
          Text(
            text = "الذكر اليومي",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
        }
        TextButton(onClick = onOpenAzkar) {
          Text("فتح الأذكار", color = sakinaCardAccentInk(), fontWeight = FontWeight.Bold)
        }
      }
      Text(
        text = dhikrText,
        style = hadithNaskhTextStyle(16),
        color = sakinaCardInk(),
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
      )
      SakinaSourceAttributionChip(sourceText = reference)
    }
  }
}

@Composable
fun DailyStoryCard(
  story: BiographyStory,
  onOpenStories: () -> Unit,
) {
  val artworkRes = StoryArtworkMapper.drawableForStoryId(story.id)
  SakinaParchmentCard(cornerRadius = 22.dp, showCornerArabesque = false, onClick = onOpenStories) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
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
            imageVector = Icons.Filled.AutoStories,
            contentDescription = "قصة اليوم",
            tint = GoldCore,
          )
          Text(
            text = "قصة اليوم من السيرة والأنبياء",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
        }
        TextButton(onClick = onOpenStories) {
          Text("اقرأ القصة", color = sakinaCardAccentInk(), fontWeight = FontWeight.Bold)
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Image(
          painter = painterResource(id = artworkRes),
          contentDescription = story.name,
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.size(width = 96.dp, height = 84.dp)
              .clip(RoundedCornerShape(14.dp))
              .border(1.dp, GoldCore.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
        )
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "${story.name} — ${story.subtitle}",
            style = MaterialTheme.typography.titleSmall,
            color = sakinaCardAccentInk(),
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = story.summary,
            style = editorialProseStyle(14),
            color = sakinaCardMutedInk(),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      SakinaSourceAttributionChip(sourceText = story.sourceRef)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardCustomizerSheet(
  cardOrderIds: List<String>,
  hiddenCardIds: Set<String>,
  onMoveCard: (fromIndex: Int, toIndex: Int) -> Unit,
  onToggleCardVisibility: (String) -> Unit,
  onResetDefault: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "تخصيص الصفحة الرئيسية",
          style = MaterialTheme.typography.titleLarge,
        )
        TextButton(onClick = onResetDefault) {
          Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("افتراضي")
        }
      }
      Text(
        text = "رتّب البطاقات أو أخفِ ما لا تحتاج إليه لصفحة رئيسية مخصصة لك",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      LazyColumn(
        modifier = Modifier.fillMaxWidth().height(380.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        itemsIndexed(cardOrderIds, key = { _, id -> id }) { index, id ->
          val card = DashboardCardId.fromId(id) ?: return@itemsIndexed
          val visible = !hiddenCardIds.contains(id)
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { if (index > 0) onMoveCard(index, index - 1) },
                  enabled = index > 0,
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Filled.ArrowUpward, contentDescription = "تحريك لأعلى")
                }
                IconButton(
                  onClick = { if (index < cardOrderIds.lastIndex) onMoveCard(index, index + 1) },
                  enabled = index < cardOrderIds.lastIndex,
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Filled.ArrowDownward, contentDescription = "تحريك لأسفل")
                }
              }
              Text(
                text = card.arabicLabel,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
              )
              Switch(
                checked = visible,
                onCheckedChange = { onToggleCardVisibility(id) },
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
