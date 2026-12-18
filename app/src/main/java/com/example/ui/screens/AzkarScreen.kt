package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import java.util.Calendar
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SakinaSpeechPlayer
import com.example.core.ArabicTextNormalizer
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaEmptyState
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaQuietCard
import com.example.designsystem.SakinaSourceAttributionChip
import com.example.model.AzkarCategory
import com.example.model.DhikrItem
import com.example.share.IslamicCardGenerator
import com.example.ui.AzkarSubTab
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.theme.LocalSakinaDarkMode
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.ParchmentMutedInk
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.azkarCalmTextStyle
import com.example.ui.theme.quranTextStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AzkarScreen(
  uiState: SakinaUiState,
  onSelectSubTab: (AzkarSubTab) -> Unit,
  onOpenCategory: (String) -> Unit,
  onCloseCategory: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onDecrementDhikr: (String, Int) -> Unit,
  onResetCategory: (AzkarCategory) -> Unit,
  onFontSizeChange: (Int) -> Unit,
  onIncrementTasbih: () -> Unit,
  onDecrementTasbih: () -> Unit = {},
  onResetTasbih: () -> Unit,
  onSelectTasbihTarget: (Int) -> Unit,
  onSelectTasbihDhikr: (String) -> Unit,
  onAddCustomTasbihDhikr: (String) -> Unit,
  onToggleTasbihSound: (Boolean) -> Unit = {},
  onToggleTasbihAutoSequence: (Boolean) -> Unit = {},
  onToggleFavoriteDua: (String) -> Unit = {},
  onAddPersonalDua: (String) -> Unit = {},
  onRemovePersonalDua: (String) -> Unit = {},
  onPlayAudioStream: (url: String, title: String, subtitle: String) -> Unit = { _, _, _ -> },
  onShowMessage: (String) -> Unit,
) {
  val selectedCategory =
    uiState.categories.firstOrNull { it.id == uiState.activeAzkarCategoryId }

  if (selectedCategory != null) {
    BackHandler { onCloseCategory() }
    AzkarCategoryDetailView(
      category = selectedCategory,
      remainingCounts = uiState.persisted.azkarRemainingCounts,
      fontSizeSp = uiState.persisted.azkarFontSizeSp,
      hapticsEnabled = uiState.persisted.hapticsEnabled,
      onBack = onCloseCategory,
      onDecrementDhikr = onDecrementDhikr,
      onResetCategory = { onResetCategory(selectedCategory) },
      onFontSizeChange = onFontSizeChange,
    )
  } else {
    val isDark = LocalSakinaDarkMode.current
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
      // Sleek Custom Editorial Pill Switcher (replaces rigid Material SegmentedButton checkmarks)
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isDark) Color(0xFF10251D) else Color(0xFFEBE4D3),
        modifier =
          Modifier.widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .border(1.dp, GoldCore.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          val subTabs =
            listOf(
              Triple(AzkarSubTab.AZKAR, stringResource(R.string.segment_azkar), "azkar_subtab_azkar"),
              Triple(AzkarSubTab.TASBIH, stringResource(R.string.segment_tasbih), "azkar_subtab_tasbih"),
              Triple(AzkarSubTab.NAMES_RUQYAH, "الأسماء والرقية", "azkar_subtab_names"),
            )
          subTabs.forEach { (tab, label, tag) ->
            val selected = uiState.azkarSubTab == tab
            val pillBg by
              animateColorAsState(
                targetValue = if (selected) RoyalEmeraldDeep else Color.Transparent,
                label = "azkarTabBg_${tab.name}",
              )
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(14.dp))
                  .background(pillBg)
                  .then(
                    if (selected) Modifier.border(1.dp, GoldCore.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    else Modifier
                  )
                  .clickable { onSelectSubTab(tab) }
                  .padding(horizontal = 8.dp, vertical = 10.dp)
                  .testTag(tag),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color =
                  if (selected) GoldBright
                  else if (isDark) Color(0xFFC9D9D2) else ParchmentInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      when (uiState.azkarSubTab) {
        AzkarSubTab.AZKAR ->
          AzkarCategoriesListView(
            categories = uiState.categories,
            remainingCounts = uiState.persisted.azkarRemainingCounts,
            searchQuery = uiState.searchQuery,
            fontSizeSp = uiState.persisted.azkarFontSizeSp,
            hapticsEnabled = uiState.persisted.hapticsEnabled,
            tasbihDhikr = uiState.persisted.tasbihSelectedDhikr,
            tasbihCount = uiState.persisted.tasbihCurrentCount,
            onSearchQueryChange = onSearchQueryChange,
            onOpenCategory = onOpenCategory,
            onDecrementDhikr = onDecrementDhikr,
            onIncrementTasbih = onIncrementTasbih,
            onOpenTasbihTab = { onSelectSubTab(AzkarSubTab.TASBIH) },
          )
        AzkarSubTab.TASBIH ->
          TasbihScreen(
            uiState = uiState,
            onIncrement = onIncrementTasbih,
            onDecrement = onDecrementTasbih,
            onResetCurrent = onResetTasbih,
            onSelectTarget = onSelectTasbihTarget,
            onSelectDhikr = onSelectTasbihDhikr,
            onAddCustomDhikr = onAddCustomTasbihDhikr,
            onToggleSound = onToggleTasbihSound,
            onToggleAutoSequence = onToggleTasbihAutoSequence,
          )
        AzkarSubTab.NAMES_RUQYAH ->
          NamesAndRuqyahScreen(
            fontSizeSp = uiState.persisted.azkarFontSizeSp,
            favoriteDuaIds = uiState.persisted.favoriteDuas,
            personalDuas = uiState.persisted.personalDuas,
            onToggleFavoriteDua = onToggleFavoriteDua,
            onAddPersonalDua = onAddPersonalDua,
            onRemovePersonalDua = onRemovePersonalDua,
            onPlayAudioStream = onPlayAudioStream,
            onSelectNameForTasbih = { dhikrText ->
              onSelectTasbihDhikr(dhikrText)
              onSelectSubTab(AzkarSubTab.TASBIH)
            },
            onShowMessage = onShowMessage,
          )
      }
    }
  }
}

@Composable
private fun AzkarCategoriesListView(
  categories: List<AzkarCategory>,
  remainingCounts: Map<String, Int>,
  searchQuery: String,
  fontSizeSp: Int,
  hapticsEnabled: Boolean,
  tasbihDhikr: String,
  tasbihCount: Int,
  onSearchQueryChange: (String) -> Unit,
  onOpenCategory: (String) -> Unit,
  onDecrementDhikr: (String, Int) -> Unit,
  onIncrementTasbih: () -> Unit,
  onOpenTasbihTab: () -> Unit,
) {
  val context = LocalContext.current
  var speakingDhikrId by remember { mutableStateOf<String?>(null) }
  DisposableEffect(Unit) {
    onDispose { SakinaSpeechPlayer.stopSpeaking(context) }
  }
  val normQuery = ArabicTextNormalizer.normalizeForSearch(searchQuery)
  val matchingItems =
    if (normQuery.isEmpty()) emptyList()
    else categories.flatMap { it.items }.filter {
      ArabicTextNormalizer.normalizeForSearch(it.text).contains(normQuery) ||
        ArabicTextNormalizer.normalizeForSearch(it.reference).contains(normQuery) ||
        ArabicTextNormalizer.normalizeForSearch(it.virtue).contains(normQuery)
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
        val suggestedCategoryId =
          when (currentHour) {
            in 4..10 -> "morning"
            in 11..14 -> "after_prayer"
            in 15..20 -> "evening"
            else -> "sleep"
          }
        val suggestedCat =
          categories.firstOrNull { it.id == suggestedCategoryId } ?: categories.firstOrNull()

        if (suggestedCat != null) {
          val totalCount = suggestedCat.items.size.coerceAtLeast(1)
          val doneCount =
            suggestedCat.items.count { (remainingCounts[it.id] ?: it.targetCount) == 0 }
          val progress = doneCount.toFloat() / totalCount.toFloat()

          SakinaEmeraldHeroCard(
            cornerRadius = 20.dp,
            onClick = { onOpenCategory(suggestedCat.id) },
            modifier = Modifier.testTag("azkar_time_wird_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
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
                      Modifier.size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x28C8A252))
                        .border(1.dp, GoldBright.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = categoryIcon(suggestedCat.id),
                      contentDescription = suggestedCat.title,
                      tint = GoldBright,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = "وِرْدُ الوقت الحالي • ${suggestedCat.title}",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = GoldBright,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text =
                        if (doneCount == totalCount) "أتممت هذا الورد بحمد الله"
                        else "${toArabicDigits(doneCount)} من ${toArabicDigits(totalCount)} ذكر مكتمل",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFFDCEAE2),
                    )
                  }
                }
                SakinaGoldButton(
                  onClick = { onOpenCategory(suggestedCat.id) },
                  modifier = Modifier.testTag("open_suggested_wird_btn"),
                ) {
                  Text(if (doneCount == totalCount) "مراجعة" else "افتح الورد")
                }
              }
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)),
                color = GoldBright,
                trackColor = Color(0x28FFFFFF),
              )
            }
          }
        }
      }

      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = onSearchQueryChange,
          placeholder = { Text(stringResource(R.string.search_azkar_hint)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = stringResource(R.string.search_azkar_hint),
            )
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchQueryChange("") },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Filled.Clear,
                  contentDescription = stringResource(R.string.reset_progress),
                )
              }
            }
          },
          singleLine = true,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().testTag("azkar_search_input"),
        )
      }

      if (normQuery.isNotEmpty()) {
        if (matchingItems.isEmpty()) {
          item {
            SakinaEmptyState(
              icon = Icons.Filled.SearchOff,
              title = stringResource(R.string.empty_search_title),
              subtitle = stringResource(R.string.empty_search_subtitle),
            )
          }
        } else {
          items(matchingItems, key = { it.id }) { item ->
            val remaining = remainingCounts[item.id] ?: item.targetCount
            DhikrCard(
              item = item,
              remaining = remaining,
              fontSizeSp = fontSizeSp,
              hapticsEnabled = hapticsEnabled,
              isSpeaking = speakingDhikrId == item.id,
              onToggleSpeak = {
                if (speakingDhikrId == item.id) {
                  SakinaSpeechPlayer.stopSpeaking(context)
                  speakingDhikrId = null
                } else {
                  speakingDhikrId = item.id
                  SakinaSpeechPlayer.speakDhikrHuman(
                    context = context,
                    dhikrId = item.id,
                    text = item.text,
                    maxDurationMs = 60_000L,
                    onFinished = {
                      if (speakingDhikrId == item.id) speakingDhikrId = null
                    },
                  )
                }
              },
              onTapCount = { onDecrementDhikr(item.id, item.targetCount) },
            )
          }
        }
      } else {
        // 2-Column Royal Emerald-Gold Azkar Grid (inspired by luxury mockup sheet 2)
        items(categories.chunked(2), key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            pair.forEach { category ->
              val totalItems = category.items.size
              val completedItems =
                category.items.count { (remainingCounts[it.id] ?: it.targetCount) == 0 }
              AzkarGridTile(
                category = category,
                completedCount = completedItems,
                totalCount = totalItems,
                onClick = { onOpenCategory(category.id) },
                modifier = Modifier.weight(1f),
              )
            }
            if (pair.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }

        // Interactive Live Mini Tasbih Card at bottom of Azkar grid
        item {
          val haptics = LocalHapticFeedback.current
          SakinaEmeraldHeroCard(
            onClick = onOpenTasbihTab,
            modifier = Modifier.testTag("azkar_live_tasbih_card"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = tasbihDhikr,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "العداد الحالي: ${toArabicDigits(tasbihCount)} • اضغط للسبحة الكاملة",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFDDEAE2),
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              SakinaGoldButton(
                onClick = {
                  if (hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  }
                  onIncrementTasbih()
                },
                modifier = Modifier.testTag("azkar_mini_tasbih_increment"),
              ) {
                Text("زيادة (+١)")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AzkarGridTile(
  category: AzkarCategory,
  completedCount: Int,
  totalCount: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalSakinaDarkMode.current
  val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
  val isDone = totalCount > 0 && completedCount == totalCount

  val (bgStart, bgEnd, accentColor) =
    when (category.id) {
      "morning", "waking_up" ->
        if (isDark) Triple(Color(0xFF2B2213), Color(0xFF1C150B), GoldBright)
        else Triple(Color(0xFFFFF6E2), Color(0xFFFBE7BF), Color(0xFF9C6B14))
      "evening", "sleep" ->
        if (isDark) Triple(Color(0xFF152232), Color(0xFF0C1520), Color(0xFFA8D0EE))
        else Triple(Color(0xFFEDF3F8), Color(0xFFDCE7F2), Color(0xFF244C70))
      "after_prayer", "mosque", "wudu_clothing" ->
        if (isDark) Triple(Color(0xFF112C23), Color(0xFF0A1D17), GoldBright)
        else Triple(Color(0xFFEAF6EE), Color(0xFFD7EDE0), RoyalEmeraldDeep)
      "duas", "distress", "sickness_visit" ->
        if (isDark) Triple(Color(0xFF2B191D), Color(0xFF1B0F12), Color(0xFFF2B5B5))
        else Triple(Color(0xFFFCF0EE), Color(0xFFF6DFDA), Color(0xFF843535))
      else ->
        if (isDark) Triple(Color(0xFF172822), Color(0xFF0E1B16), GoldBright)
        else Triple(Color(0xFFFBF6E8), Color(0xFFF2E8D0), RoyalEmeraldDeep)
    }

  val titleColor = if (isDark) Color(0xFFFDF8EC) else ParchmentInk
  val subtitleColor = if (isDark) Color(0xFFC4D5CD) else ParchmentMutedInk
  val iconCircleBg = if (isDark) Color(0x28FFFFFF) else accentColor.copy(alpha = 0.12f)
  val borderBrush =
    Brush.linearGradient(
      listOf(
        accentColor.copy(alpha = if (isDone) 0.85f else 0.35f),
        GoldCore.copy(alpha = if (isDone) 0.7f else 0.25f),
      )
    )

  val shape = RoundedCornerShape(20.dp)
  Box(
    modifier =
      modifier
        .height(142.dp)
        .clip(shape)
        .background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
        .border(if (isDone) 1.4.dp else 1.dp, borderBrush, shape)
        .clickable(onClick = onClick)
        .padding(14.dp)
        .testTag("azkar_category_${category.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(CircleShape)
              .background(iconCircleBg)
              .border(1.dp, accentColor.copy(alpha = 0.35f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = categoryIcon(category.id),
            contentDescription = category.title,
            tint = accentColor,
            modifier = Modifier.size(20.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color =
            if (isDone) GoldCore
            else if (isDark) Color(0x24FFFFFF)
            else accentColor.copy(alpha = 0.10f),
        ) {
          Text(
            text = "${toArabicDigits(completedCount)}/${toArabicDigits(totalCount)}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isDone) RoyalEmeraldDeep else accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = category.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = titleColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = category.subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = subtitleColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)),
          color = if (isDone) GoldCore else accentColor,
          trackColor = if (isDark) Color(0x28FFFFFF) else accentColor.copy(alpha = 0.16f),
        )
      }
    }
  }
}

@Composable
private fun AzkarCategoryDetailView(
  category: AzkarCategory,
  remainingCounts: Map<String, Int>,
  fontSizeSp: Int,
  hapticsEnabled: Boolean,
  onBack: () -> Unit,
  onDecrementDhikr: (String, Int) -> Unit,
  onResetCategory: () -> Unit,
  onFontSizeChange: (Int) -> Unit,
) {
  val context = LocalContext.current
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()
  var speakingDhikrId by remember { mutableStateOf<String?>(null) }
  DisposableEffect(category.id) {
    onDispose {
      SakinaSpeechPlayer.stopSpeaking(context)
      speakingDhikrId = null
    }
  }
  val completedItems =
    category.items.count { (remainingCounts[it.id] ?: it.targetCount) == 0 }
  val totalRemainingRepetitions =
    category.items.sumOf { (remainingCounts[it.id] ?: it.targetCount).coerceAtLeast(0) }
  val progress =
    if (category.items.isNotEmpty()) completedItems.toFloat() / category.items.size.toFloat()
    else 0f

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
      Surface(
        color = RoyalEmeraldDeep,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f),
            ) {
              IconButton(
                onClick = onBack,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("azkar_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = stringResource(R.string.back_button_desc),
                  tint = GoldBright,
                )
              }
              Text(
                text = category.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFDF8EC),
              )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { onFontSizeChange(fontSizeSp - 2) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Filled.Remove,
                  contentDescription = stringResource(R.string.font_size_label),
                  tint = GoldBright,
                )
              }
              IconButton(
                onClick = { onFontSizeChange(fontSizeSp + 2) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Filled.Add,
                  contentDescription = stringResource(R.string.font_size_label),
                  tint = GoldBright,
                )
              }
              TextButton(
                onClick = onResetCategory,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("azkar_reset_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription = stringResource(R.string.reset_progress),
                  tint = GoldBright,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.reset_progress), color = GoldBright)
              }
            }
          }

          LinearProgressIndicator(
            progress = { progress },
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = GoldBright,
            trackColor = Color(0x33FFFFFF),
          )
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "الأذكار المكتملة: ${toArabicDigits(completedItems)} / ${toArabicDigits(category.items.size)}",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFD5E3DD),
            )
            Text(
              text =
                if (totalRemainingRepetitions == 0) "اكتمل الورد اليومي"
                else "المتبقي ${toArabicDigits(totalRemainingRepetitions)} تسبيحة",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = GoldBright,
            )
          }
        }
      }

      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (completedItems == category.items.size && category.items.isNotEmpty()) {
          item(key = "category_completed_banner") {
            SakinaEmeraldHeroCard(cornerRadius = 18.dp) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = GoldBright,
                  modifier = Modifier.size(24.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "تقبّل الله طاعتك",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                  )
                  Text(
                    text = "أتممت جميع أذكار ${category.title} بحمد الله.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFDF8EC),
                  )
                }
              }
            }
          }
        }

        itemsIndexed(category.items, key = { _, item -> item.id }) { index, item ->
          val remaining = remainingCounts[item.id] ?: item.targetCount
          DhikrCard(
            item = item,
            remaining = remaining,
            fontSizeSp = fontSizeSp,
            hapticsEnabled = hapticsEnabled,
            isSpeaking = speakingDhikrId == item.id,
            onToggleSpeak = {
              if (speakingDhikrId == item.id) {
                SakinaSpeechPlayer.stopSpeaking(context)
                speakingDhikrId = null
              } else {
                speakingDhikrId = item.id
                SakinaSpeechPlayer.speakDhikrHuman(
                  context = context,
                  dhikrId = item.id,
                  text = item.text,
                  maxDurationMs = 60_000L,
                  onFinished = {
                    if (speakingDhikrId == item.id) speakingDhikrId = null
                  },
                )
              }
            },
            onTapCount = {
              val isCompletingNow = remaining == 1
              onDecrementDhikr(item.id, item.targetCount)
              if (isCompletingNow) {
                val nextIndex =
                  ((index + 1 until category.items.size) + (0 until index)).firstOrNull { idx ->
                    val candidate = category.items[idx]
                    (remainingCounts[candidate.id] ?: candidate.targetCount) > 0
                  }
                if (nextIndex != null) {
                  coroutineScope.launch {
                    delay(220)
                    listState.animateScrollToItem(nextIndex)
                  }
                }
              }
            },
          )
        }
      }
    }
  }
}

@Composable
private fun DhikrCard(
  item: DhikrItem,
  remaining: Int,
  fontSizeSp: Int,
  hapticsEnabled: Boolean,
  isSpeaking: Boolean = false,
  onToggleSpeak: () -> Unit = {},
  onTapCount: () -> Unit,
) {
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val isCompleted = remaining == 0

  val contentAlpha = if (isCompleted) 0.72f else 1f
  val counterBg by
    animateColorAsState(
      targetValue = if (isCompleted) RoyalEmeraldDeep else GoldCore.copy(alpha = 0.22f),
      label = "dhikrCounterBg_${item.id}",
    )

  SakinaQuietCard(
    cornerRadius = 20.dp,
    onClick = {
      if (!isCompleted) {
        if (hapticsEnabled) {
          haptics.performHapticFeedback(
            if (remaining == 1) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
          )
        }
        onTapCount()
      }
    },
    modifier = Modifier.fillMaxWidth().testTag("dhikr_card_${item.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().alpha(contentAlpha).padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = item.text,
        style = azkarCalmTextStyle(fontSizeSp),
        color = sakinaCardInk(),
        textAlign = TextAlign.Start,
      )

      if (item.virtue.isNotBlank()) {
        Text(
          text = item.virtue,
          style = MaterialTheme.typography.bodyMedium,
          color = sakinaCardMutedInk(),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SakinaSourceAttributionChip(
          sourceText = item.reference,
          modifier = Modifier.weight(1f),
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          IconButton(
            onClick = onToggleSpeak,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("dhikr_speak_${item.id}"),
          ) {
            Icon(
              imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
              contentDescription = if (isSpeaking) "إيقاف القراءة" else "استماع للذكر",
              tint = if (isSpeaking) GoldBright else sakinaCardAccentInk(),
            )
          }

          IconButton(
            onClick = {
              IslamicCardGenerator.shareCard(
                context = context,
                title = "ذكر ودعاء",
                mainText = item.text,
                sourceText = item.reference,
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

          IconButton(
            onClick = {
              val intent =
                Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_TEXT, "${item.text}\n(${item.reference})")
                }
              context.startActivity(
                Intent.createChooser(intent, context.getString(R.string.share_dhikr))
              )
            },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Filled.Share,
              contentDescription = stringResource(R.string.share_dhikr),
              tint = sakinaCardMutedInk(),
            )
          }

          Surface(
            shape = CircleShape,
            color = counterBg,
            modifier = Modifier.border(1.dp, GoldCore.copy(alpha = 0.65f), CircleShape),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (isCompleted) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = stringResource(R.string.completed_label),
                  tint = GoldBright,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(R.string.completed_label),
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                )
              } else {
                Text(
                  text = "${toArabicDigits(remaining)} / ${toArabicDigits(item.targetCount)}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardAccentInk(),
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun categoryIcon(id: String): ImageVector =
  when (id) {
    "morning", "waking_up" -> Icons.Filled.WbSunny
    "evening" -> Icons.Filled.NightsStay
    "after_prayer", "mosque" -> Icons.Filled.Mosque
    "sleep" -> Icons.Filled.Bedtime
    "home_exit_enter" -> Icons.Filled.Home
    "food_drink" -> Icons.Filled.Restaurant
    "travel" -> Icons.Filled.FlightTakeoff
    "weather_moon" -> Icons.Filled.Cloud
    "distress" -> Icons.Filled.SelfImprovement
    "wudu_clothing" -> Icons.Filled.WaterDrop
    "sickness_visit" -> Icons.Filled.LocalHospital
    "duas" -> Icons.Filled.Favorite
    else -> Icons.Filled.MenuBook
  }
