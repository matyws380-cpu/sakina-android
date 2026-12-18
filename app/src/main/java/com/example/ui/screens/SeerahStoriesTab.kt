package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BiographyStory
import com.example.data.IslamicContentEntry
import com.example.data.IslamicHistoryEpoch
import com.example.data.ProphetsSahabaRepository
import com.example.data.QuranicStoryItem
import com.example.data.ScholarProfile
import com.example.data.SeerahChapter
import com.example.data.SeerahHistoryStoriesRepository
import androidx.annotation.DrawableRes
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaEmptyState
import com.example.designsystem.SakinaGoldButton
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.SakinaSourceAttributionChip
import com.example.share.IslamicCardGenerator
import com.example.ui.SakinaUiState
import com.example.ui.components.StoryArtworkMapper
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonInk
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.editorialProseStyle
import com.example.ui.theme.editorialTitleStyle

private data class UniversalStoryDetail(
  val favKey: String?,
  @DrawableRes val artworkRes: Int,
  val title: String,
  val subtitle: String,
  val body: String,
  val extraLabel: String,
  val extraBody: String,
  val sourceRef: String,
  val readingMinutes: Int = 5,
  val itemsPool: List<UniversalStoryDetail> = emptyList(),
  val itemIndex: Int = 0,
)

private fun estimateStoryMinutes(vararg parts: String): Int {
  val chars = parts.sumOf { it.length }
  return (chars / 230).coerceIn(4, 10)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProphetsSahabaTab(
  uiState: SakinaUiState,
  onSelectOnlineBiographies: () -> Unit,
  onOpenEntry: (IslamicContentEntry) -> Unit,
  onToggleFavoriteStory: (String) -> Unit = {},
) {
  var subMode by remember { mutableIntStateOf(0) } // 0 Prophets, 1 Sahaba, 2 Seerah, 3 Quran Stories, 4 History & Scholars, 5 Books
  var favoritesOnly by remember { mutableStateOf(false) }
  var activeDetail by remember { mutableStateOf<UniversalStoryDetail?>(null) }
  var isSpeakingStory by remember { mutableStateOf(false) }
  val lib = uiState.libraryState
  val favIds = uiState.persisted.favoriteStories
  val context = LocalContext.current

  DisposableEffect(activeDetail?.favKey, activeDetail?.title) {
    onDispose {
      isSpeakingStory = false
      com.example.audio.SakinaSpeechPlayer.stopSpeaking(context)
    }
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Royal Emerald Featured Prophet Hero Banner (Noah's Ark Artwork)
      item {
        val noahStory =
          remember {
            ProphetsSahabaRepository.prophets.firstOrNull {
              it.id.contains("nuh", ignoreCase = true) || it.name.contains("نوح")
            } ?: ProphetsSahabaRepository.prophets.first()
          }
        SakinaEmeraldHeroCard {
          Box(modifier = Modifier.fillMaxWidth().height(186.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_prophets_ark),
              contentDescription = "قصص الأنبياء والسيرة النبوية",
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize().alpha(0.55f),
            )
            Box(
              modifier =
                Modifier.matchParentSize()
                  .background(
                    Brush.verticalGradient(
                      colors = listOf(Color(0x28041D16), Color(0xE8041D16))
                    )
                  )
            )
            Column(
              modifier = Modifier.matchParentSize().padding(18.dp),
              verticalArrangement = Arrangement.Bottom,
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "قصة نوح عليه السلام • الصبر طريق النجاة",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFDF8EC),
              )
              Spacer(modifier = Modifier.height(10.dp))
              SakinaGoldButton(
                onClick = {
                  activeDetail =
                    UniversalStoryDetail(
                      favKey = noahStory.id,
                      artworkRes = StoryArtworkMapper.drawableForStoryId(noahStory.id),
                      title = noahStory.name,
                      subtitle = noahStory.subtitle,
                      body = noahStory.summary,
                      extraLabel = "العبرة والموقف المستفاد:",
                      extraBody = noahStory.lessons,
                      sourceRef = noahStory.sourceRef,
                      readingMinutes = 4,
                    )
                },
                modifier = Modifier.testTag("featured_noah_story_btn"),
              ) {
                Icon(
                  imageVector = Icons.Filled.PlayArrow,
                  contentDescription = null,
                  tint = GoldButtonInk,
                  modifier = Modifier.size(18.dp),
                )
                Text("قراءة القصة")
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
          val chips =
            listOf(
              Triple(0, "الأنبياء (٢٥)", Icons.Filled.AutoAwesome),
              Triple(1, "الصحابة والصحابيات (١٦)", Icons.Filled.Groups),
              Triple(2, "السيرة النبوية (١٠)", Icons.Filled.HistoryEdu),
              Triple(3, "قصص القرآن (١٢)", Icons.Filled.AutoStories),
              Triple(4, "التاريخ والعلماء", Icons.Filled.School),
              Triple(5, "كتب التراجم", Icons.Filled.MenuBook),
            )
          chips.forEach { (idx, label, icon) ->
            FilterChip(
              selected = subMode == idx,
              onClick = {
                subMode = idx
                if (idx == 5) onSelectOnlineBiographies()
              },
              label = { Text(label) },
              leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RoyalEmeraldSurface,
                  selectedLabelColor = GoldBright,
                  selectedLeadingIconColor = GoldBright,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("stories_subtab_$idx"),
            )
          }
          FilterChip(
            selected = favoritesOnly,
            onClick = { favoritesOnly = !favoritesOnly },
            label = { Text("المفضلة (${toArabicDigits(favIds.size)})") },
            leadingIcon = { Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp)) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = RoyalEmeraldSurface,
                selectedLabelColor = GoldBright,
                selectedLeadingIconColor = GoldBright,
              ),
            modifier = Modifier.minimumInteractiveComponentSize(),
          )
        }
      }

      when (subMode) {
        0, 1 -> {
          val rawList =
            if (subMode == 0) ProphetsSahabaRepository.prophets else ProphetsSahabaRepository.sahaba
          val stories = if (favoritesOnly) rawList.filter { favIds.contains(it.id) } else rawList
          if (stories.isEmpty() && favoritesOnly) {
            item {
              SakinaEmptyState(
                icon = Icons.Filled.BookmarkBorder,
                title = "لا توجد قصص محفوظة في هذا القسم",
                subtitle = "اضغط على علامة الحفظ بجوار أي قصة لتكوين مكتبتك الخاصة.",
              )
            }
          } else {
            val pool =
              stories.mapIndexed { idx, s ->
                UniversalStoryDetail(
                  favKey = s.id,
                  artworkRes = StoryArtworkMapper.drawableForStoryId(s.id),
                  title = s.name,
                  subtitle = s.subtitle,
                  body = s.summary,
                  extraLabel = "العبرة والموقف المستفاد:",
                  extraBody = s.lessons,
                  sourceRef = s.sourceRef,
                  readingMinutes = estimateStoryMinutes(s.summary, s.lessons),
                  itemIndex = idx,
                )
              }
            items(stories.indices.toList(), key = { stories[it].id }) { idx ->
              val story = stories[idx]
              val isFav = favIds.contains(story.id)
              val coverRes = StoryArtworkMapper.drawableForStoryId(story.id)
              val mins = estimateStoryMinutes(story.summary, story.lessons)
              StorySummaryCard(
                artworkRes = coverRes,
                title = story.name,
                subtitle = story.subtitle,
                summary = story.summary,
                sourceBadge = story.sourceRef,
                readingMinutes = mins,
                isFavorite = isFav,
                onToggleFavorite = { onToggleFavoriteStory(story.id) },
                onClick = {
                  activeDetail = pool[idx].copy(itemsPool = pool, itemIndex = idx)
                },
              )
            }
          }
        }

        2 -> {
          val chapters =
            if (favoritesOnly) SeerahHistoryStoriesRepository.seerahChapters.filter { favIds.contains(it.id) }
            else SeerahHistoryStoriesRepository.seerahChapters
          if (chapters.isEmpty() && favoritesOnly) {
            item {
              SakinaEmptyState(
                icon = Icons.Filled.BookmarkBorder,
                title = "لا توجد فصول سيرة محفوظة",
                subtitle = "احفظ فصول السيرة النبوية للرجوع إليها سريعاً.",
              )
            }
          } else {
            val pool =
              chapters.mapIndexed { idx, ch ->
                UniversalStoryDetail(
                  favKey = ch.id,
                  artworkRes = StoryArtworkMapper.drawableForStoryId(ch.id),
                  title = ch.title,
                  subtitle = ch.period,
                  body = "${ch.summary}\n\n${ch.details}",
                  extraLabel = "العبرة المستفادة:",
                  extraBody = ch.lessons,
                  sourceRef = ch.sourceRef,
                  readingMinutes = ch.readingMinutes,
                  itemIndex = idx,
                )
              }
            items(chapters.indices.toList(), key = { chapters[it].id }) { idx ->
              val ch = chapters[idx]
              val isFav = favIds.contains(ch.id)
              val coverRes = StoryArtworkMapper.drawableForStoryId(ch.id)
              StorySummaryCard(
                artworkRes = coverRes,
                title = "${toArabicDigits(ch.order)}. ${ch.title}",
                subtitle = ch.period,
                summary = ch.summary,
                sourceBadge = ch.sourceRef,
                readingMinutes = ch.readingMinutes,
                isFavorite = isFav,
                onToggleFavorite = { onToggleFavoriteStory(ch.id) },
                onClick = {
                  activeDetail = pool[idx].copy(itemsPool = pool, itemIndex = idx)
                },
              )
            }
          }
        }

        3 -> {
          val qStories =
            if (favoritesOnly) SeerahHistoryStoriesRepository.quranicStories12.filter { favIds.contains(it.id) }
            else SeerahHistoryStoriesRepository.quranicStories12
          if (qStories.isEmpty() && favoritesOnly) {
            item {
              SakinaEmptyState(
                icon = Icons.Filled.BookmarkBorder,
                title = "لا توجد قصص قرآنية محفوظة",
                subtitle = "يمكنك حفظ القصص القرآنية التي تود إعادة تدبرها.",
              )
            }
          } else {
            val pool =
              qStories.mapIndexed { idx, qs ->
                UniversalStoryDetail(
                  favKey = qs.id,
                  artworkRes = StoryArtworkMapper.drawableForStoryId(qs.id),
                  title = qs.title,
                  subtitle = qs.surahRef,
                  body = qs.summary,
                  extraLabel = "الدروس والعبر القرآنية:",
                  extraBody = qs.lessons,
                  sourceRef = qs.surahRef,
                  readingMinutes = qs.readingMinutes,
                  itemIndex = idx,
                )
              }
            items(qStories.indices.toList(), key = { qStories[it].id }) { idx ->
              val qs = qStories[idx]
              val isFav = favIds.contains(qs.id)
              val coverRes = StoryArtworkMapper.drawableForStoryId(qs.id)
              StorySummaryCard(
                artworkRes = coverRes,
                title = qs.title,
                subtitle = qs.surahRef,
                summary = qs.summary,
                sourceBadge = qs.surahRef,
                readingMinutes = qs.readingMinutes,
                isFavorite = isFav,
                onToggleFavorite = { onToggleFavoriteStory(qs.id) },
                onClick = {
                  activeDetail = pool[idx].copy(itemsPool = pool, itemIndex = idx)
                },
              )
            }
          }
        }

        4 -> {
          item {
            Text(
              text = "محطات التاريخ والحضارة الإسلامية",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          items(SeerahHistoryStoriesRepository.historyEpochs, key = { it.id }) { ep: IslamicHistoryEpoch ->
            val coverRes = StoryArtworkMapper.drawableForStoryId(ep.id)
            StorySummaryCard(
              artworkRes = coverRes,
              title = ep.title,
              subtitle = ep.yearsHijri,
              summary = ep.highlights,
              sourceBadge = ep.sourceRef,
              readingMinutes = ep.readingMinutes,
              isFavorite = favIds.contains(ep.id),
              onToggleFavorite = { onToggleFavoriteStory(ep.id) },
              onClick = {
                activeDetail =
                  UniversalStoryDetail(
                    favKey = ep.id,
                    artworkRes = coverRes,
                    title = ep.title,
                    subtitle = ep.yearsHijri,
                    body = ep.highlights,
                    extraLabel = "الإسهامات العلمية والحضارية:",
                    extraBody = ep.civilizationContributions,
                    sourceRef = ep.sourceRef,
                    readingMinutes = ep.readingMinutes,
                  )
              },
            )
          }

          item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "موسوعة أئمة الفقه والحديث والتفسير",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          items(SeerahHistoryStoriesRepository.scholars, key = { it.id }) { sch: ScholarProfile ->
            val coverRes = StoryArtworkMapper.drawableForStoryId(sch.id)
            StorySummaryCard(
              artworkRes = coverRes,
              title = sch.name,
              subtitle = "${sch.discipline} • ${sch.eraAndPlace}",
              summary = sch.biography,
              sourceBadge = sch.famousWorks,
              readingMinutes = 3,
              isFavorite = favIds.contains(sch.id),
              onToggleFavorite = { onToggleFavoriteStory(sch.id) },
              onClick = {
                activeDetail =
                  UniversalStoryDetail(
                    favKey = sch.id,
                    artworkRes = coverRes,
                    title = sch.name,
                    subtitle = "${sch.discipline} • ${sch.eraAndPlace}",
                    body = sch.biography,
                    extraLabel = "أشهر مؤلفاته ومنهجه:",
                    extraBody = "${sch.famousWorks}\n\nالمنهج: ${sch.quoteOrMethodology}",
                    sourceRef = "سير أعلام النبلاء وتراجم الأئمة",
                    readingMinutes = 3,
                  )
              },
            )
          }
        }

        else -> {
          if (lib.isLoadingMedia) {
            item {
              Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
              }
            }
          } else {
            items(lib.mediaEntries, key = { it.id }) { entry ->
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onOpenEntry(entry) },
              ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(entry.title, style = MaterialTheme.typography.titleMedium)
                  Text(
                    entry.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  val story = activeDetail
  if (story != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { activeDetail = null },
      sheetState = sheetState,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(174.dp)
              .clip(RoundedCornerShape(20.dp)),
        ) {
          Image(
            painter = painterResource(id = story.artworkRes),
            contentDescription = story.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xCC061C15))
                  )
                )
          )
          Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomStart).padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = story.title,
                style = editorialTitleStyle(22),
                color = Color(0xFFFDF8EC),
              )
              Text(
                text = story.subtitle,
                style = MaterialTheme.typography.labelLarge,
                color = GoldBright,
              )
            }
            Surface(shape = RoundedCornerShape(50), color = Color(0xAA041D16)) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = GoldBright)
                Text("${toArabicDigits(story.readingMinutes)} د", style = MaterialTheme.typography.labelSmall, color = GoldBright)
              }
            }
          }
        }

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = story.body,
            style = editorialProseStyle(16),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(16.dp),
          )
        }
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = story.extraLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(text = story.extraBody, style = editorialProseStyle(15))
          }
        }

        SakinaSourceAttributionChip(sourceText = story.sourceRef)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SakinaGoldButton(
            onClick = {
              if (isSpeakingStory) {
                isSpeakingStory = false
                com.example.audio.SakinaSpeechPlayer.stopSpeaking(context)
              } else {
                isSpeakingStory = true
                val spoken = "${story.title}. ${story.body}. ${story.extraLabel} ${story.extraBody}"
                com.example.audio.SakinaSpeechPlayer.speakArabicGentle(
                  context = context,
                  text = spoken,
                  speechRate = 0.90f,
                  utteranceId = "story_tts_${story.favKey ?: story.title.hashCode()}",
                  maxDurationMs = 240_000L,
                  onFinished = { isSpeakingStory = false },
                )
              }
            },
            modifier = Modifier.weight(1f).testTag("story_listen_btn"),
          ) {
            Icon(
              imageVector = if (isSpeakingStory) Icons.Filled.Stop else Icons.Filled.VolumeUp,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Text(if (isSpeakingStory) "إيقاف القراءة" else "استمع للقصة")
          }

          OutlinedButton(
            onClick = {
              IslamicCardGenerator.shareCard(
                context = context,
                title = story.title,
                mainText = "${story.body.take(220)}\n\n${story.extraBody}",
                sourceText = story.sourceRef,
              )
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("story_share_btn"),
          ) {
            Text("مشاركة")
          }
        }

        if (story.itemsPool.size > 1) {
          val hasPrev = story.itemIndex > 0
          val hasNext = story.itemIndex < story.itemsPool.lastIndex
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                if (hasPrev) {
                  val targetIdx = story.itemIndex - 1
                  activeDetail = story.itemsPool[targetIdx].copy(itemsPool = story.itemsPool, itemIndex = targetIdx)
                }
              },
              enabled = hasPrev,
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("story_prev_btn"),
            ) {
              Text("القصة السابقة")
            }
            OutlinedButton(
              onClick = {
                if (hasNext) {
                  val targetIdx = story.itemIndex + 1
                  activeDetail = story.itemsPool[targetIdx].copy(itemsPool = story.itemsPool, itemIndex = targetIdx)
                }
              },
              enabled = hasNext,
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("story_next_btn"),
            ) {
              Text("القصة التالية")
            }
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun StorySummaryCard(
  @DrawableRes artworkRes: Int,
  title: String,
  subtitle: String,
  summary: String,
  sourceBadge: String,
  readingMinutes: Int,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  onClick: () -> Unit,
) {
  SakinaParchmentCard(
    cornerRadius = 20.dp,
    showCornerArabesque = false,
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Image(
        painter = painterResource(id = artworkRes),
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.size(width = 88.dp, height = 84.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, Color(0x44C8A252), RoundedCornerShape(14.dp)),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = title,
          style = editorialTitleStyle(17),
          color = sakinaCardInk(),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "$subtitle • ${toArabicDigits(readingMinutes)} د",
          style = MaterialTheme.typography.labelMedium,
          color = Color(0xFF9C7628),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = summary,
          style = MaterialTheme.typography.bodySmall,
          color = sakinaCardMutedInk(),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = sourceBadge,
          style = MaterialTheme.typography.labelSmall,
          color = sakinaCardAccentInk(),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
          contentDescription = "حفظ القصة",
          tint = if (isFavorite) Color(0xFF9C7628) else sakinaCardMutedInk(),
        )
      }
    }
  }
}
