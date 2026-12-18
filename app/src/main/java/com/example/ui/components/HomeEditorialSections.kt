package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.SakinaSectionHeader
import com.example.designsystem.SakinaWorshipProgressCard
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.model.RecentContentItem
import com.example.model.RecentContentType
import com.example.model.SurahCatalog
import com.example.ui.SakinaUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import java.util.Calendar

@Composable
fun HomeGreetingHeaderBanner(
  userName: String,
  hijriDate: String,
  gregorianDate: String,
) {
  val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
  val greetingPrefix =
    when {
      hour < 12 -> "صباح الخير والبركة"
      hour < 17 -> "طاب يومك بذكر الله"
      else -> "مساء السكينة والطمأنينة"
    }
  val title =
    if (userName.isNotBlank()) "مرحباً $userName في سكينة"
    else "مرحباً بك في سكينة"

  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        fontFamily = AmiriFontFamily,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      val dateStr =
        listOf(hijriDate, gregorianDate).filter { it.isNotBlank() }.joinToString(" • ")
      if (dateStr.isNotBlank()) {
        Text(
          text = "$greetingPrefix • $dateStr",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun HomeWorshipProgressSection(
  uiState: SakinaUiState,
  onOpenProgress: () -> Unit,
) {
  val prayersDone = uiState.persisted.dailyPrayersCompleted.size
  val sunnahDone = uiState.persisted.dailySunnahCompleted.size
  val azkarItems = uiState.categories.sumOf { it.items.size }.coerceAtLeast(1)
  val azkarCompletedCount =
    uiState.persisted.azkarRemainingCounts.count { (_, rem) -> rem == 0 }
  val quranPagesReadToday = uiState.persisted.readQuranPages.size.coerceAtMost(20)

  val scoreFraction =
    remember(prayersDone, sunnahDone, azkarCompletedCount, quranPagesReadToday) {
      val prayerWeight = (prayersDone / 5f).coerceIn(0f, 1f) * 0.50f
      val azkarWeight = (azkarCompletedCount / 6f).coerceIn(0f, 1f) * 0.25f
      val quranWeight = (quranPagesReadToday / 4f).coerceIn(0f, 1f) * 0.15f
      val sunnahWeight = (sunnahDone / 3f).coerceIn(0f, 1f) * 0.10f
      (prayerWeight + azkarWeight + quranWeight + sunnahWeight).coerceIn(0f, 1f)
    }

  val subtitleText =
    "الصلوات $prayersDone/5 • السنن $sunnahDone • أذكار منجزة $azkarCompletedCount • التزام ${uiState.persisted.worshipStreakDays} يوم"

  SakinaWorshipProgressCard(
    progressPercent = (scoreFraction * 100f).toInt(),
    prayersDone = prayersDone,
    azkarProgressLabel = subtitleText,
    onClick = onOpenProgress,
    modifier = Modifier.testTag("home_worship_progress_card"),
  )
}

@Composable
fun HomeRecentHistoryRow(
  recentItems: List<RecentContentItem>,
  onOpenRecent: (RecentContentItem) -> Unit,
) {
  if (recentItems.isEmpty()) return
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    SakinaSectionHeader(
      title = "آخر ما قرأت واستمعت",
      actionLabel = "${recentItems.size} عناصر",
    )
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      recentItems.take(8).forEach { item ->
        val icon =
          when (item.type) {
            RecentContentType.QURAN_SURAH, RecentContentType.MUSHAF_PAGE -> Icons.Filled.MenuBook
            RecentContentType.HADITH_BOOK -> Icons.Filled.FormatQuote
            RecentContentType.LIBRARY_ARTICLE -> Icons.AutoMirrored.Filled.MenuBook
            RecentContentType.RADIO_STREAM -> Icons.Filled.Radio
            RecentContentType.AZKAR_CATEGORY -> Icons.Filled.Favorite
          }
        SakinaQuietCard(
          cornerRadius = 18.dp,
          onClick = { onOpenRecent(item) },
          modifier = Modifier.width(194.dp).testTag("recent_item_${item.id}"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = item.type.arabicLabel,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              Icon(
                imageVector = icon,
                contentDescription = item.title,
                tint = GoldCore,
                modifier = Modifier.size(16.dp),
              )
            }
            Text(
              text = item.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = sakinaCardInk(),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = item.subtitle,
              style = MaterialTheme.typography.labelSmall,
              color = sakinaCardMutedInk(),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
fun HomeFavoritesSummaryStrip(
  uiState: SakinaUiState,
  onOpenFavoritesSheet: () -> Unit,
) {
  val totalFavorites =
    uiState.persisted.bookmarkedAyahs.size +
      uiState.persisted.favoriteHadiths.size +
      uiState.persisted.favoriteStories.size +
      uiState.persisted.favoriteDuas.size +
      uiState.persisted.favoriteRadioIds.size

  SakinaParchmentCard(
    cornerRadius = 18.dp,
    showCornerArabesque = false,
    onClick = onOpenFavoritesSheet,
    modifier = Modifier.testTag("home_favorites_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(CircleShape)
              .background(GoldCore.copy(alpha = 0.16f))
              .border(1.dp, GoldCore.copy(alpha = 0.5f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Bookmark,
            contentDescription = "المفضلة",
            tint = sakinaCardAccentInk(),
            modifier = Modifier.size(20.dp),
          )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "مفضلتك وعلاماتك المحفوظة",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = sakinaCardInk(),
          )
          Text(
            text =
              if (totalFavorites > 0)
                "آيات ${uiState.persisted.bookmarkedAyahs.size} • أحاديث ${uiState.persisted.favoriteHadiths.size} • أدعية ${uiState.persisted.favoriteDuas.size} • قصص ${uiState.persisted.favoriteStories.size}"
              else "احفظ الآيات والأحاديث والأدعية للوصول السريع من هنا",
            style = MaterialTheme.typography.labelSmall,
            color = sakinaCardMutedInk(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Surface(
        shape = RoundedCornerShape(50),
        color = RoyalEmeraldDeep,
        modifier = Modifier.border(0.8.dp, GoldCore, RoundedCornerShape(50)),
      ) {
        Text(
          text = if (totalFavorites > 0) "$totalFavorites محفوظ" else "عرض",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = GoldBright,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesOverviewSheet(
  uiState: SakinaUiState,
  onOpenBookmark: (Int, Int) -> Unit,
  onOpenHadith: () -> Unit,
  onOpenStories: () -> Unit,
  onOpenAzkar: () -> Unit,
  onOpenRadio: () -> Unit,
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "المفضلة والعلامات",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        TextButton(onClick = onDismiss) { Text("إغلاق") }
      }

      LazyColumn(
        modifier = Modifier.fillMaxWidth().height(380.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val bookmarks = uiState.persisted.bookmarkedAyahs.toList()
        if (bookmarks.isNotEmpty()) {
          item {
            Text(
              text = "الآيات المحفوظة (${bookmarks.size})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          items(bookmarks, key = { "bm_$it" }) { key ->
            val parts = key.split(":")
            val surahNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
            val verseNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
            val meta = SurahCatalog.find(surahNum)
            SakinaQuietCard(
              cornerRadius = 14.dp,
              onClick = {
                onDismiss()
                onOpenBookmark(surahNum, verseNum)
              },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "سورة ${meta.arabicName} • الآية $verseNum",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
                Text(
                  text = "فتح",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardAccentInk(),
                )
              }
            }
          }
        }

        item {
          HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
          Text(
            text = "مفضلات الأقسام الأخرى",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        item {
          FavoriteSectionShortcutRow(
            title = "الأحاديث النبوية المحفوظة",
            count = uiState.persisted.favoriteHadiths.size,
            icon = Icons.Filled.FormatQuote,
            onClick = {
              onDismiss()
              onOpenHadith()
            },
          )
        }
        item {
          FavoriteSectionShortcutRow(
            title = "الأدعية والأذكار المفضلة",
            count = uiState.persisted.favoriteDuas.size,
            icon = Icons.Filled.Favorite,
            onClick = {
              onDismiss()
              onOpenAzkar()
            },
          )
        }
        item {
          FavoriteSectionShortcutRow(
            title = "قصص السيرة والأنبياء المحفوظة",
            count = uiState.persisted.favoriteStories.size,
            icon = Icons.Filled.AutoAwesome,
            onClick = {
              onDismiss()
              onOpenStories()
            },
          )
        }
        item {
          FavoriteSectionShortcutRow(
            title = "الإذاعات المفضلة",
            count = uiState.persisted.favoriteRadioIds.size,
            icon = Icons.Filled.Radio,
            onClick = {
              onDismiss()
              onOpenRadio()
            },
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun FavoriteSectionShortcutRow(
  title: String,
  count: Int,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  SakinaQuietCard(cornerRadius = 14.dp, onClick = onClick) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(icon, contentDescription = title, tint = GoldCore, modifier = Modifier.size(19.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium, color = sakinaCardInk())
      }
      Text(
        text = "$count محفوظ",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = sakinaCardAccentInk(),
      )
    }
  }
}

@Composable
fun HomeCuratedShortcutsSection(
  onQuran: () -> Unit,
  onMorningAzkar: () -> Unit,
  onTasbih: () -> Unit,
  onQuietWorship: () -> Unit,
  onNamesRuqyah: () -> Unit,
  onDreams: () -> Unit,
  onLibrary: () -> Unit,
  onRadio: () -> Unit,
  onCalendar: () -> Unit,
  onProgress: () -> Unit,
  onQibla: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    HomeQuickCategoriesGrid(
      onOpenQuran = onQuran,
      onOpenAzkar = onMorningAzkar,
      onOpenNamesRuqyah = onNamesRuqyah,
      onOpenDreams = onDreams,
    )

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CuratedPillShortcut(
        title = "السبحة",
        icon = Icons.Outlined.TouchApp,
        modifier = Modifier.testTag("quick_tasbih"),
        onClick = onTasbih,
      )
      CuratedPillShortcut(
        title = "وضع السكينة",
        icon = Icons.Filled.Spa,
        modifier = Modifier.testTag("quick_quiet_worship"),
        onClick = onQuietWorship,
      )
      CuratedPillShortcut(
        title = "المكتبة",
        icon = Icons.Filled.AutoAwesome,
        modifier = Modifier.testTag("quick_library"),
        onClick = onLibrary,
      )
      CuratedPillShortcut(
        title = "الإذاعات",
        icon = Icons.Filled.Radio,
        modifier = Modifier.testTag("quick_radio"),
        onClick = onRadio,
      )
      CuratedPillShortcut(
        title = "التقويم والزكاة",
        icon = Icons.Filled.CalendarMonth,
        modifier = Modifier.testTag("quick_calendar"),
        onClick = onCalendar,
      )
      CuratedPillShortcut(
        title = "رحلتي",
        icon = Icons.Filled.TrendingUp,
        modifier = Modifier.testTag("quick_progress"),
        onClick = onProgress,
      )
      CuratedPillShortcut(
        title = "القبلة",
        icon = Icons.Filled.Explore,
        modifier = Modifier.testTag("quick_qibla"),
        onClick = onQibla,
      )
    }
  }
}

@Composable
private fun CuratedPillShortcut(
  title: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .border(1.dp, GoldCore.copy(alpha = 0.35f), RoundedCornerShape(50))
        .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(17.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}
