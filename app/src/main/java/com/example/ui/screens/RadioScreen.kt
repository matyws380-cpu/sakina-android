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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.core.ArabicTextNormalizer
import com.example.designsystem.AudioWaveformBars
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaEmptyState
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.model.MoshafInfo
import com.example.model.QuranRadioStation
import com.example.model.ReciterInfo
import com.example.model.SurahCatalog
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonInk
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep

private enum class RadioCategoryFilter(val label: String) {
  ALL("الكل"),
  OFFICIAL("إذاعات رسمية"),
  RECITERS("تلاوات القراء"),
  RUQYAH_SEERAH("الرقية والسيرة"),
  FAVORITES("المفضلة"),
}

private fun classifyStation(station: QuranRadioStation): RadioCategoryFilter {
  val name = station.name
  return when {
    name.contains("رقية") ||
      name.contains("الرقية") ||
      name.contains("السيرة") ||
      name.contains("تفسير") ||
      name.contains("فتاوى") -> RadioCategoryFilter.RUQYAH_SEERAH
    name.contains("القاهرة") ||
      name.contains("السعودية") ||
      name.contains("الحرم") ||
      name.contains("الشارقة") ||
      name.contains("العامة") ||
      name.contains("الخشوع") ||
      name.contains("المجود") -> RadioCategoryFilter.OFFICIAL
    else -> RadioCategoryFilter.RECITERS
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadioScreen(
  uiState: SakinaUiState,
  onSearchQueryChange: (String) -> Unit,
  onPlayRadio: (QuranRadioStation) -> Unit,
  onTogglePlayPause: () -> Unit,
  onToggleFavoriteRadio: (Int) -> Unit,
  onPlaySurahWithReciter: (Int, ReciterInfo, MoshafInfo) -> Unit,
  onRefresh: () -> Unit,
) {
  var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = Live Radios, 1 = Reciters
  var selectedCategory by remember { mutableStateOf(RadioCategoryFilter.ALL) }
  var activeReciterForSheet by remember { mutableStateOf<Pair<ReciterInfo, MoshafInfo>?>(null) }

  val normQuery = remember(uiState.radioSearchQuery) {
    ArabicTextNormalizer.normalizeForSearch(uiState.radioSearchQuery)
  }
  val favs = uiState.persisted.favoriteRadioIds
  val activeRadio =
    remember(uiState.radioDirectory.radios, uiState.audioState.currentUrl) {
      val url = uiState.audioState.currentUrl
      if (url.isNullOrBlank()) null
      else uiState.radioDirectory.radios.firstOrNull { it.url == url }
    }

  val filteredRadios =
    remember(uiState.radioDirectory.radios, normQuery, favs, selectedCategory) {
      val byCategory =
        when (selectedCategory) {
          RadioCategoryFilter.ALL -> uiState.radioDirectory.radios
          RadioCategoryFilter.FAVORITES ->
            uiState.radioDirectory.radios.filter { favs.contains(it.id) }
          else -> uiState.radioDirectory.radios.filter { classifyStation(it) == selectedCategory }
        }
      val bySearch =
        if (normQuery.isEmpty()) byCategory
        else byCategory.filter { ArabicTextNormalizer.normalizeForSearch(it.name).contains(normQuery) }
      bySearch.sortedByDescending { favs.contains(it.id) }
    }

  val filteredReciters =
    remember(uiState.radioDirectory.reciters, normQuery) {
      if (normQuery.isEmpty()) uiState.radioDirectory.reciters
      else
        uiState.radioDirectory.reciters.filter { rec ->
          ArabicTextNormalizer.normalizeForSearch(rec.name).contains(normQuery) ||
            rec.moshafs.any { ArabicTextNormalizer.normalizeForSearch(it.name).contains(normQuery) }
        }
    }

  val segColors =
    SegmentedButtonDefaults.colors(
      activeContainerColor = RoyalEmeraldDeep,
      activeContentColor = GoldBright,
      activeBorderColor = GoldCore,
    )

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SakinaEmeraldHeroCard {
          Box(modifier = Modifier.fillMaxWidth()) {
            Image(
              painter = painterResource(id = R.drawable.vec_radio_waves),
              contentDescription = null,
              contentScale = ContentScale.Crop,
              alpha = 0.24f,
              modifier = Modifier.matchParentSize(),
            )
            Column(
              modifier = Modifier.fillMaxWidth().padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = stringResource(R.string.radio_screen_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFDF8EC),
                  )
                  Text(
                    text =
                      "${toArabicDigits(uiState.radioDirectory.radios.size)} إذاعة مباشرة • ${toArabicDigits(uiState.radioDirectory.reciters.size)} قارئ",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldBright,
                  )
                  if (uiState.persisted.dataSaverEnabled) {
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = Color(0x28C8A252),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.DataSaverOn,
                          contentDescription = null,
                          tint = GoldBright,
                          modifier = Modifier.size(13.dp),
                        )
                        Text(
                          text = "توفير الإنترنت: جودة اقتصادية مفعلة",
                          style = MaterialTheme.typography.labelSmall,
                          color = Color(0xFFFDF8EC),
                          fontWeight = FontWeight.SemiBold,
                        )
                      }
                    }
                  }
                }
                IconButton(
                  onClick = onRefresh,
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .clip(CircleShape)
                      .background(Color(0x28C8A252))
                      .border(1.dp, GoldCore.copy(alpha = 0.65f), CircleShape)
                      .testTag("refresh_radios_btn"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.retry_load),
                    tint = GoldBright,
                  )
                }
              }

              if (activeRadio != null) {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color(0x26FFFFFF),
                  modifier =
                    Modifier.fillMaxWidth()
                      .border(1.dp, GoldCore.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    AudioWaveformBars(
                      isPlaying = uiState.audioState.isPlaying,
                      barColor = GoldBright,
                      maxHeight = 20.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = if (uiState.audioState.isPlaying) "يُبث الآن" else "متوقف مؤقتاً",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                      )
                      Text(
                        text = activeRadio.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDF8EC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    IconButton(
                      onClick = onTogglePlayPause,
                      modifier =
                        Modifier.minimumInteractiveComponentSize()
                          .clip(CircleShape)
                          .background(GoldBright),
                    ) {
                      Icon(
                        imageVector =
                          if (uiState.audioState.isPlaying) Icons.Filled.Pause
                          else Icons.Filled.PlayArrow,
                        contentDescription = activeRadio.name,
                        tint = GoldButtonInk,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      item {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = selectedSubTab == 0,
            onClick = { selectedSubTab = 0 },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            colors = segColors,
            modifier = Modifier.testTag("radio_tab_live"),
          ) {
            Text(stringResource(R.string.tab_live_radios), fontWeight = FontWeight.Bold)
          }
          SegmentedButton(
            selected = selectedSubTab == 1,
            onClick = { selectedSubTab = 1 },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            colors = segColors,
            modifier = Modifier.testTag("radio_tab_reciters"),
          ) {
            Text(stringResource(R.string.tab_reciters), fontWeight = FontWeight.Bold)
          }
        }
      }

      if (selectedSubTab == 0) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            RadioCategoryFilter.entries.forEach { category ->
              val selected = selectedCategory == category
              FilterChip(
                selected = selected,
                onClick = { selectedCategory = category },
                label = { Text(category.label, fontWeight = FontWeight.Bold) },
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
      }

      if (uiState.radioDirectory.isLoading) {
        item {
          LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)),
            color = sakinaCardAccentInk(),
            trackColor = GoldCore.copy(alpha = 0.25f),
          )
        }
      }

      item {
        OutlinedTextField(
          value = uiState.radioSearchQuery,
          onValueChange = onSearchQueryChange,
          placeholder = { Text(stringResource(R.string.search_radio_hint)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = stringResource(R.string.search_radio_hint),
            )
          },
          trailingIcon = {
            if (uiState.radioSearchQuery.isNotEmpty()) {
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
          modifier = Modifier.fillMaxWidth().testTag("radio_search_input"),
        )
      }

      if (selectedSubTab == 0) {
        val quickStations =
          uiState.radioDirectory.radios.filter { favs.contains(it.id) }.ifEmpty {
            uiState.radioDirectory.radios.take(4)
          }
        if (normQuery.isEmpty() && quickStations.isNotEmpty()) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = if (favs.isNotEmpty()) "بث سريع من مفضلتك" else "بث سريع لأشهر الإذاعات",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                quickStations.forEach { station ->
                  val isCurrent = uiState.audioState.currentUrl == station.url
                  val isPlaying = isCurrent && uiState.audioState.isPlaying
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isCurrent) RoyalEmeraldDeep else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier =
                      Modifier.width(172.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                          1.dp,
                          if (isCurrent) GoldBright else GoldCore.copy(alpha = 0.35f),
                          RoundedCornerShape(14.dp),
                        )
                        .clickable {
                          if (isCurrent) onTogglePlayPause() else onPlayRadio(station)
                        },
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = station.name,
                        tint = if (isCurrent) GoldBright else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text = station.name,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCurrent) Color(0xFFFDF8EC) else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
            }
          }
        }
        if (filteredRadios.isEmpty()) {
          item {
            SakinaEmptyState(
              icon = Icons.Filled.Radio,
              title =
                if (selectedCategory == RadioCategoryFilter.FAVORITES)
                  "لا توجد إذاعات مفضلة بعد"
                else "لم يتم العثور على إذاعات مطابقة",
              subtitle = "اضغط على أيقونة القلب لإضافة أي إذاعة إلى مفضلتك أو جرّب كلمة بحث أخرى.",
              actionLabel =
                if (selectedCategory != RadioCategoryFilter.ALL || uiState.radioSearchQuery.isNotBlank())
                  "عرض كل الإذاعات"
                else null,
              onAction =
                if (selectedCategory != RadioCategoryFilter.ALL || uiState.radioSearchQuery.isNotBlank()) {
                  {
                    selectedCategory = RadioCategoryFilter.ALL
                    onSearchQueryChange("")
                  }
                } else null,
            )
          }
        } else {
          items(filteredRadios, key = { it.id }) { station ->
            val isCurrent = uiState.audioState.currentUrl == station.url
            val isPlaying = isCurrent && uiState.audioState.isPlaying
            val isFav = favs.contains(station.id)

            RadioStationCard(
              station = station,
              categoryLabel = classifyStation(station).label,
              isPlaying = isPlaying,
              isCurrent = isCurrent,
              isFavorite = isFav,
              onPlayClick = {
                if (isCurrent) onTogglePlayPause() else onPlayRadio(station)
              },
              onToggleFavorite = { onToggleFavoriteRadio(station.id) },
            )
          }
        }
      } else {
        if (filteredReciters.isEmpty()) {
          item {
            SakinaEmptyState(
              icon = Icons.Filled.RecordVoiceOver,
              title = "لا يوجد قراء مطابقون للبحث",
              subtitle = "تحقق من اسم القارئ أو الرواية وجرّب مرة أخرى.",
              actionLabel = if (uiState.radioSearchQuery.isNotBlank()) "مسح البحث" else null,
              onAction = if (uiState.radioSearchQuery.isNotBlank()) { { onSearchQueryChange("") } } else null,
            )
          }
        } else {
          items(filteredReciters, key = { it.id }) { reciter ->
            ReciterDirectoryCard(
              reciter = reciter,
              onSelectMoshaf = { moshaf ->
                activeReciterForSheet = reciter to moshaf
              },
            )
          }
        }
      }
    }
  }

  val sheetSelection = activeReciterForSheet
  if (sheetSelection != null) {
    val (reciter, moshaf) = sheetSelection
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { activeReciterForSheet = null },
      sheetState = sheetState,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = reciter.name,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = moshaf.name,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        LazyColumn(
          modifier = Modifier.fillMaxWidth().height(360.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          val availableList =
            SurahCatalog.all.filter { moshaf.availableSurahs.contains(it.number) }
          items(availableList, key = { it.number }) { surah ->
            SakinaParchmentCard(
              cornerRadius = 14.dp,
              showCornerArabesque = false,
              onClick = {
                onPlaySurahWithReciter(surah.number, reciter, moshaf)
                activeReciterForSheet = null
              },
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${toArabicDigits(surah.number)}. سورة ${surah.arabicName}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
                Icon(
                  imageVector = Icons.Filled.PlayArrow,
                  contentDescription = surah.arabicName,
                  tint = sakinaCardAccentInk(),
                )
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun RadioStationCard(
  station: QuranRadioStation,
  categoryLabel: String,
  isPlaying: Boolean,
  isCurrent: Boolean,
  isFavorite: Boolean,
  onPlayClick: () -> Unit,
  onToggleFavorite: () -> Unit,
) {
  val rowContent: @Composable () -> Unit = {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(46.dp)
            .clip(CircleShape)
            .background(if (isCurrent) GoldBright else RoyalEmeraldDeep)
            .border(1.dp, GoldCore.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector =
            if (isPlaying) Icons.Filled.Pause
            else if (isCurrent) Icons.Filled.PlayArrow
            else Icons.Filled.Radio,
          contentDescription = station.name,
          tint = if (isCurrent) GoldButtonInk else GoldBright,
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = station.name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = if (isCurrent) Color(0xFFFDF8EC) else sakinaCardInk(),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = if (isCurrent) Color(0x28C8A252) else RoyalEmeraldDeep,
          ) {
            Text(
              text = stringResource(R.string.live_badge),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = GoldBright,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
          Text(
            text = categoryLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (isCurrent) Color(0xFFD5E4DC) else sakinaCardMutedInk(),
          )
        }
      }

      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector =
            if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
          contentDescription = station.name,
          tint =
            if (isFavorite) GoldCore
            else if (isCurrent) Color(0xFFDCEAE2)
            else sakinaCardMutedInk(),
        )
      }
    }
  }

  if (isCurrent) {
    SakinaEmeraldHeroCard(
      cornerRadius = 18.dp,
      onClick = onPlayClick,
      modifier = Modifier.fillMaxWidth().testTag("radio_station_${station.id}"),
    ) {
      rowContent()
    }
  } else {
    SakinaParchmentCard(
      cornerRadius = 18.dp,
      showCornerArabesque = false,
      onClick = onPlayClick,
      modifier = Modifier.fillMaxWidth().testTag("radio_station_${station.id}"),
    ) {
      rowContent()
    }
  }
}

@Composable
private fun ReciterDirectoryCard(
  reciter: ReciterInfo,
  onSelectMoshaf: (MoshafInfo) -> Unit,
) {
  SakinaParchmentCard(
    cornerRadius = 18.dp,
    showCornerArabesque = false,
    modifier = Modifier.fillMaxWidth().testTag("reciter_card_${reciter.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(CircleShape)
              .background(RoyalEmeraldDeep)
              .border(1.dp, GoldCore.copy(alpha = 0.7f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.RecordVoiceOver,
            contentDescription = reciter.name,
            tint = GoldBright,
            modifier = Modifier.size(20.dp),
          )
        }
        Text(
          text = reciter.name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = sakinaCardInk(),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        reciter.moshafs.take(3).forEach { moshaf ->
          FilterChip(
            selected = true,
            onClick = { onSelectMoshaf(moshaf) },
            label = { Text(moshaf.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = moshaf.name,
                modifier = Modifier.size(16.dp),
              )
            },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = RoyalEmeraldDeep,
                selectedLabelColor = GoldBright,
                selectedLeadingIconColor = GoldBright,
              ),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          )
        }
      }
    }
  }
}
