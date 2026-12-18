package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SakinaSpeechPlayer
import com.example.core.LocalReduceMotion
import com.example.data.AzkarRepository
import com.example.data.FatimiTasbihSequence
import com.example.designsystem.RoyalWoodenTasbihRing
import com.example.designsystem.SakinaEmeraldHeroCard
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaParchmentCard
import com.example.designsystem.sakinaCardAccentInk
import com.example.designsystem.sakinaCardInk
import com.example.designsystem.sakinaCardMutedInk
import com.example.ui.SakinaUiState
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.LocalSakinaDarkMode
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.quranTextStyle
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun TasbihScreen(
  uiState: SakinaUiState,
  onIncrement: () -> Unit,
  onDecrement: () -> Unit = {},
  onResetCurrent: () -> Unit,
  onSelectTarget: (Int) -> Unit,
  onSelectDhikr: (String) -> Unit,
  onAddCustomDhikr: (String) -> Unit,
  onToggleSound: (Boolean) -> Unit = {},
  onToggleAutoSequence: (Boolean) -> Unit = {},
) {
  val context = LocalContext.current
  val persisted = uiState.persisted
  val haptics = LocalHapticFeedback.current
  val reduceMotion = LocalReduceMotion.current
  var showAddDialog by remember { mutableStateOf(false) }
  var showPresetDrawer by rememberSaveable { mutableStateOf(false) }
  var customText by remember { mutableStateOf("") }
  var ringStyle by rememberSaveable { mutableIntStateOf(0) } // 0 = الخرز الخشبي, 1 = الحلقة المضيئة
  var isSpeakingDhikr by remember { mutableStateOf(false) }

  val toneGenerator = remember {
    runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 32) }.getOrNull()
  }
  DisposableEffect(Unit) {
    onDispose {
      runCatching { toneGenerator?.release() }
      SakinaSpeechPlayer.stopSpeaking(context)
    }
  }

  val rippleProgress = remember { Animatable(0f) }
  LaunchedEffect(persisted.tasbihCurrentCount, reduceMotion) {
    if (!reduceMotion && persisted.tasbihCurrentCount > 0) {
      rippleProgress.snapTo(0f)
      rippleProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
      )
    }
  }

  val allDhikrs =
    remember(persisted.customTasbihDhikrs) {
      (persisted.customTasbihDhikrs + AzkarRepository.defaultTasbihPresets).distinct()
    }

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && !reduceMotion) 0.94f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "tasbihScale",
    )

  val autoSequence = persisted.tasbihAutoSequenceEnabled
  val target =
    if (autoSequence) FatimiTasbihSequence.targetFor(persisted.tasbihSelectedDhikr)
    else persisted.tasbihTarget
  val progress =
    if (target > 0) (persisted.tasbihCurrentCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    else ((persisted.tasbihCurrentCount % 33) / 33f)

  val animatedProgress by
    animateFloatAsState(
      targetValue = progress,
      animationSpec =
        if (reduceMotion) tween(0) else spring(stiffness = Spring.StiffnessMediumLow),
      label = "tasbihRingProgress",
    )
  val pctInt = (animatedProgress * 100f).roundToInt().coerceIn(0, 100)
  val currentDhikrLifetime =
    persisted.tasbihPerDhikrCounts[persisted.tasbihSelectedDhikr] ?: 0

  val triggerIncrement = {
    if (persisted.hapticsEnabled) {
      val isCompletingCycle = target > 0 && persisted.tasbihCurrentCount + 1 >= target
      haptics.performHapticFeedback(
        if (isCompletingCycle) HapticFeedbackType.LongPress
        else HapticFeedbackType.TextHandleMove
      )
    }
    if (persisted.tasbihSoundEnabled) {
      runCatching {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 28)
      }
    }
    onIncrement()
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // 1. Slim, Integrated Active Dhikr & Quick-Control Pill Bar (brings rosary immediately above the fold!)
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = RoyalEmeraldDeep,
        tonalElevation = 2.dp,
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, GoldCore.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier =
                Modifier.weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { showPresetDrawer = !showPresetDrawer }
                  .padding(horizontal = 6.dp, vertical = 4.dp)
                  .testTag("tasbih_dhikr_selector_pill"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = persisted.tasbihSelectedDhikr,
                style = quranTextStyle(17),
                color = Color(0xFFFDF8EC),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
              Icon(
                imageVector =
                  if (showPresetDrawer) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = "تبديل الذكر",
                tint = GoldBright,
                modifier = Modifier.size(18.dp),
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = Color(0x28C8A252),
              ) {
                Text(
                  text = "دورة ${toArabicDigits(persisted.tasbihCycles + 1)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = GoldBright,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }

              IconButton(
                onClick = {
                  if (isSpeakingDhikr) {
                    SakinaSpeechPlayer.stopSpeaking(context)
                    isSpeakingDhikr = false
                  } else {
                    isSpeakingDhikr = true
                    SakinaSpeechPlayer.speakArabicGentle(
                      context = context,
                      text = persisted.tasbihSelectedDhikr,
                      maxDurationMs = 10_000L,
                      onFinished = { isSpeakingDhikr = false },
                    )
                  }
                },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("tasbih_speak_btn"),
              ) {
                Icon(
                  imageVector =
                    if (isSpeakingDhikr) Icons.Filled.Stop else Icons.Filled.RecordVoiceOver,
                  contentDescription = if (isSpeakingDhikr) "إيقاف النطق" else "نطق الذكر",
                  tint = if (isSpeakingDhikr) GoldBright else Color(0xFFD5E3DD),
                  modifier = Modifier.size(18.dp),
                )
              }

              IconButton(
                onClick = { onToggleSound(!persisted.tasbihSoundEnabled) },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("tasbih_sound_toggle"),
              ) {
                Icon(
                  imageVector =
                    if (persisted.tasbihSoundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                    else Icons.AutoMirrored.Filled.VolumeOff,
                  contentDescription = "نغمة التسبيح",
                  tint = if (persisted.tasbihSoundEnabled) GoldBright else Color(0xFFA8BEB5),
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }

          AnimatedVisibility(visible = showPresetDrawer) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              HorizontalDivider(color = GoldCore.copy(alpha = 0.28f))
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                FilterChip(
                  selected = false,
                  onClick = { showAddDialog = true },
                  label = { Text(stringResource(R.string.tasbih_add_custom)) },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Filled.Add,
                      contentDescription = stringResource(R.string.tasbih_add_custom),
                      modifier = Modifier.size(18.dp),
                    )
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      containerColor = RoyalEmeraldSurface,
                      labelColor = GoldBright,
                      iconColor = GoldBright,
                    ),
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("tasbih_add_custom_chip"),
                )

                allDhikrs.forEach { dhikr ->
                  val selected = dhikr == persisted.tasbihSelectedDhikr
                  FilterChip(
                    selected = selected,
                    onClick = {
                      if (autoSequence) onToggleAutoSequence(false)
                      onSelectDhikr(dhikr)
                      showPresetDrawer = false
                    },
                    label = { Text(dhikr, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldBright,
                        selectedLabelColor = RoyalEmeraldDeep,
                        containerColor = RoyalEmeraldSurface,
                        labelColor = Color(0xFFFDF8EC),
                      ),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  )
                }
              }
            }
          }
        }
      }

      // 2. Framed Interactive Wooden & Gold / Modern Glowing Rosary Arena (Immediately Front & Center)
      SakinaParchmentCard(
        cornerRadius = 26.dp,
        showCornerArabesque = false,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Compact top bar inside arena: Bead Style & Fatimi 33-33-34 Sequence Toggle
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf(0 to "سبحة الخرز", 1 to "الحلقة المضيئة").forEach { (idx, label) ->
                val isSelected = ringStyle == idx
                Surface(
                  shape = RoundedCornerShape(50),
                  color = if (isSelected) RoyalEmeraldDeep else Color(0x18000000),
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(50))
                      .clickable { ringStyle = idx }
                      .then(
                        if (isSelected) Modifier.border(1.dp, GoldCore.copy(alpha = 0.65f), RoundedCornerShape(50))
                        else Modifier
                      )
                      .testTag("tasbih_style_$idx"),
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) GoldBright else sakinaCardMutedInk(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                }
              }
            }

            Surface(
              shape = RoundedCornerShape(50),
              color = if (autoSequence) RoyalEmeraldDeep else GoldCore.copy(alpha = 0.14f),
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(50))
                  .border(
                    1.dp,
                    if (autoSequence) GoldBright else GoldCore.copy(alpha = 0.45f),
                    RoundedCornerShape(50),
                  )
                  .clickable { onToggleAutoSequence(!autoSequence) }
                  .testTag("tasbih_fatimi_sequence_toggle"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Repeat,
                  contentDescription = "تسبيح فاطمي ٣٣-٣٣-٣٤",
                  tint = if (autoSequence) GoldBright else sakinaCardAccentInk(),
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "٣٣-٣٣-٣٤",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (autoSequence) GoldBright else sakinaCardAccentInk(),
                )
              }
            }
          }

          if (autoSequence) {
            val activeStepIdx = FatimiTasbihSequence.indexOf(persisted.tasbihSelectedDhikr)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              FatimiTasbihSequence.steps.forEachIndexed { idx, step ->
                val active = idx == activeStepIdx
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = if (active) RoyalEmeraldDeep else Color(0x14000000),
                  modifier =
                    Modifier.weight(1f)
                      .then(
                        if (active) Modifier.border(1.dp, GoldBright, RoundedCornerShape(10.dp))
                        else Modifier
                      ),
                ) {
                  Text(
                    text = "${step.dhikr} (${toArabicDigits(step.target)})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) GoldBright else sakinaCardMutedInk(),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                  )
                }
              }
            }
          }

          if (persisted.tasbihCurrentCount == 0 && persisted.tasbihCycles > 0) {
            Surface(
              shape = RoundedCornerShape(50),
              color = RoyalEmeraldDeep,
              modifier = Modifier.border(1.dp, GoldCore.copy(alpha = 0.7f), RoundedCornerShape(50)),
            ) {
              Text(
                text = "تمت دورة بحمد الله • تقبّل الله ذكرك",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = GoldBright,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
              )
            }
          }

          val rippleVal = rippleProgress.value
          Box(
            modifier =
              Modifier.size(288.dp)
                .scale(scale)
                .clip(RoundedCornerShape(28.dp))
                .clickable(
                  interactionSource = interactionSource,
                  indication = null,
                  onClick = triggerIncrement,
                )
                .testTag("tasbih_tap_circle"),
            contentAlignment = Alignment.Center,
          ) {
            if (ringStyle == 0) {
              RoyalWoodenTasbihRing(
                currentCount = persisted.tasbihCurrentCount,
                target = target,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              ModernGlowingTasbihRing(
                progress = animatedProgress,
                isCompleted = persisted.tasbihCurrentCount == 0 && persisted.tasbihCycles > 0,
                modifier = Modifier.fillMaxSize(),
              )
            }

            if (!reduceMotion && rippleVal > 0f && rippleVal < 1f) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                val auraRadius = size.minDimension * 0.365f + rippleVal * 16.dp.toPx()
                val ringCy = if (ringStyle == 0) size.height * 0.455f else size.height * 0.5f
                drawCircle(
                  color = GoldBright.copy(alpha = (1f - rippleVal) * 0.45f),
                  radius = auraRadius,
                  center = Offset(size.width / 2f, ringCy),
                  style = Stroke(width = 3.dp.toPx()),
                )
              }
            }

            // Inner Emerald Gold-Framed Medallion aligned with ring center
            Box(
              modifier =
                Modifier.offset(y = if (ringStyle == 0) (-12).dp else 0.dp)
                  .size(154.dp)
                  .clip(CircleShape)
                  .background(Brush.radialGradient(listOf(RoyalEmeraldMid, RoyalEmeraldDeep)))
                  .border(1.5.dp, SakinaGoldBorderBrush, CircleShape)
                  .padding(12.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = toArabicDigits(persisted.tasbihCurrentCount),
                  style = MaterialTheme.typography.displayMedium,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                )
                Text(
                  text = "مرة",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFFFDF8EC),
                )
                Text(
                  text =
                    if (target > 0) "من ${toArabicDigits(target)} • ${toArabicDigits(pctInt)}%"
                    else "ذكر مفتوح",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFC4D7CE),
                )
              }
            }
          }

          // Editorial Primary Tasbih Pill CTA matching design boards
          Surface(
            shape = RoundedCornerShape(50),
            color = RoyalEmeraldDeep,
            tonalElevation = 2.dp,
            modifier =
              Modifier.fillMaxWidth(0.82f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .border(1.2.dp, SakinaGoldBorderBrush, RoundedCornerShape(50))
                .clickable(onClick = triggerIncrement)
                .testTag("tasbih_main_pill_cta"),
          ) {
            Text(
              text = persisted.tasbihSelectedDhikr,
              style = quranTextStyle(17),
              fontWeight = FontWeight.Bold,
              color = GoldBright,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )
          }

          // Daily Goal Progress Strip ("أهداف اليوم")
          val dailyGoalTarget = if (target > 100) target else 100
          val dailyDoneCount =
            (persisted.tasbihCurrentCount + persisted.tasbihCycles * (if (target > 0) target else 33))
              .coerceAtLeast(persisted.tasbihCurrentCount)
          val dailyGoalProgress =
            (dailyDoneCount.toFloat() / dailyGoalTarget.toFloat()).coerceIn(0f, 1f)
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = RoyalEmeraldDeep.copy(alpha = 0.08f),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, GoldCore.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "أهداف اليوم",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardInk(),
                )
                Text(
                  text = "${toArabicDigits(dailyDoneCount)} / ${toArabicDigits(dailyGoalTarget)}",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = sakinaCardAccentInk(),
                )
              }
              LinearProgressIndicator(
                progress = { dailyGoalProgress },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                color = GoldCore,
                trackColor = GoldCore.copy(alpha = 0.18f),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.TouchApp,
                  contentDescription = null,
                  tint = sakinaCardAccentInk(),
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = "اضغط على السبحة للتسبيح",
                  style = MaterialTheme.typography.labelMedium,
                  color = sakinaCardMutedInk(),
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.VolumeDown,
                  contentDescription = null,
                  tint = sakinaCardAccentInk().copy(alpha = 0.8f),
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "أو بزر خفض الصوت بدون النظر للشاشة",
                  style = MaterialTheme.typography.labelSmall,
                  color = sakinaCardMutedInk(),
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(50),
              color = if (persisted.tasbihCurrentCount > 0) RoyalEmeraldDeep else Color(0x16000000),
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(50))
                  .clickable(enabled = persisted.tasbihCurrentCount > 0) {
                    if (persisted.hapticsEnabled) {
                      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onDecrement()
                  }
                  .testTag("tasbih_undo_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Undo,
                  contentDescription = "تراجع خطوة",
                  tint = if (persisted.tasbihCurrentCount > 0) GoldBright else sakinaCardMutedInk(),
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "تراجع -١",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = if (persisted.tasbihCurrentCount > 0) Color(0xFFFDF8EC) else sakinaCardMutedInk(),
                )
              }
            }
          }
        }
      }

      // 3. Target Presets Row (hidden when Fatimi auto-sequence is active since stages enforce 33-33-34)
      if (!autoSequence) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          listOf(33, 99, 100, 0).forEach { option ->
            val label =
              if (option == 0) stringResource(R.string.tasbih_open_target) else toArabicDigits(option)
            FilterChip(
              selected = persisted.tasbihTarget == option,
              onClick = { onSelectTarget(option) },
              label = { Text(label, fontWeight = FontWeight.Bold) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RoyalEmeraldSurface,
                  selectedLabelColor = GoldBright,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("tasbih_target_$option"),
            )
          }
        }
      }

      // 4. Royal Emerald Stats, Per-Dhikr Breakdown & Reset Card
      SakinaEmeraldHeroCard {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "إحصائيات التسبيح وسجل الأذكار",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFDF8EC),
          )
          val milestoneBadge =
            when {
              persisted.tasbihTotalLifetime >= 10_000L -> "وسام الذاكرين • ١٠٬٠٠٠+ تسبيحة"
              persisted.tasbihTotalLifetime >= 5_000L -> "وسام الثبات • ٥٬٠٠٠+ تسبيحة"
              persisted.tasbihTotalLifetime >= 1_000L -> "وسام المثابرة • ١٬٠٠٠+ تسبيحة"
              persisted.tasbihTotalLifetime >= 500L -> "وسام المواظبة • ٥٠٠+ تسبيحة"
              persisted.tasbihTotalLifetime >= 100L -> "وسام البداية المباركة • ١٠٠+ تسبيحة"
              else -> null
            }
          if (milestoneBadge != null) {
            Surface(
              shape = RoundedCornerShape(50),
              color = Color(0x28C8A252),
              modifier = Modifier.border(1.dp, GoldBright.copy(alpha = 0.55f), RoundedCornerShape(50)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.MilitaryTech,
                  contentDescription = null,
                  tint = GoldBright,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = milestoneBadge,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = GoldBright,
                )
              }
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            TasbihStatCard(
              label = "لهذا الذكر",
              value = toArabicDigits(currentDhikrLifetime),
              modifier = Modifier.weight(1f),
            )
            TasbihStatCard(
              label = "المجموع الكلي",
              value =
                toArabicDigits(
                  persisted.tasbihTotalLifetime.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                ),
              modifier = Modifier.weight(1f),
            )
            TasbihStatCard(
              label = "الدورات",
              value = toArabicDigits(persisted.tasbihCycles),
              modifier = Modifier.weight(1f),
            )
          }

          if (persisted.tasbihPerDhikrCounts.isNotEmpty()) {
            val topEntries =
              remember(persisted.tasbihPerDhikrCounts) {
                persisted.tasbihPerDhikrCounts.entries
                  .sortedByDescending { it.value }
                  .take(4)
              }
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              topEntries.forEach { (phrase, count) ->
                Surface(
                  shape = RoundedCornerShape(50),
                  color = Color(0x20FFFFFF),
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .border(1.dp, GoldCore.copy(alpha = 0.35f), RoundedCornerShape(50))
                      .clip(RoundedCornerShape(50))
                      .clickable {
                        if (autoSequence) onToggleAutoSequence(false)
                        onSelectDhikr(phrase)
                      },
                ) {
                  Text(
                    text = "$phrase: ${toArabicDigits(count)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color(0x22FFFFFF),
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .border(1.dp, GoldCore.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                  .clip(RoundedCornerShape(14.dp))
                  .clickable(onClick = onResetCurrent)
                  .testTag("tasbih_reset_button"),
            ) {
              Row(
                modifier = Modifier.padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  Icons.Filled.Refresh,
                  contentDescription = null,
                  tint = GoldBright,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  stringResource(R.string.tasbih_reset),
                  color = Color(0xFFFDF8EC),
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (autoSequence) Color(0x36C8A252) else Color(0x22FFFFFF),
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .border(1.dp, GoldCore.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onToggleAutoSequence(!autoSequence) },
            ) {
              Row(
                modifier = Modifier.padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Filled.Repeat,
                  contentDescription = null,
                  tint = GoldBright,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (autoSequence) "الفاطمي نشط" else "تسلسل ٣٣-٣٣-٣٤",
                  color = Color(0xFFFDF8EC),
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
    }
  }

  if (showAddDialog) {
    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = { Text(stringResource(R.string.tasbih_add_custom)) },
      text = {
        OutlinedTextField(
          value = customText,
          onValueChange = { customText = it },
          placeholder = { Text(stringResource(R.string.tasbih_custom_hint)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("custom_dhikr_input"),
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (customText.isNotBlank()) {
              onAddCustomDhikr(customText)
              customText = ""
              showAddDialog = false
              showPresetDrawer = false
            }
          },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("custom_dhikr_save"),
        ) {
          Text(stringResource(R.string.tasbih_save))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showAddDialog = false },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text(stringResource(R.string.tasbih_cancel))
        }
      },
    )
  }
}

@Composable
private fun TasbihStatCard(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color(0x20FFFFFF),
    modifier = modifier.border(1.dp, GoldCore.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = GoldBright,
        maxLines = 1,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFFD5E4DC),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ModernGlowingTasbihRing(
  progress: Float,
  isCompleted: Boolean,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalSakinaDarkMode.current
  val trackColor =
    if (isDark) Color(0x2EFFFFFF) else RoyalEmeraldDeep.copy(alpha = 0.14f)

  Canvas(modifier = modifier) {
    val strokePx = 15.dp.toPx()
    val inset = strokePx / 2f + 16.dp.toPx()
    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
    val arcTopLeft = Offset(inset, inset)

    drawArc(
      color = trackColor,
      startAngle = -90f,
      sweepAngle = 360f,
      useCenter = false,
      topLeft = arcTopLeft,
      size = arcSize,
      style = Stroke(width = strokePx, cap = StrokeCap.Round),
    )

    val sweep = (progress.coerceIn(0f, 1f) * 360f).let {
      if (isCompleted && it == 0f) 360f else it
    }
    if (sweep > 0.5f) {
      val brush =
        Brush.sweepGradient(
          colors = listOf(GoldDeep, GoldCore, GoldBright, GoldCore, GoldDeep),
          center = center,
        )
      drawArc(
        color = GoldBright.copy(alpha = 0.24f),
        startAngle = -90f,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcSize,
        style = Stroke(width = strokePx + 10.dp.toPx(), cap = StrokeCap.Round),
      )
      drawArc(
        brush = brush,
        startAngle = -90f,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )

      val radius = arcSize.width / 2f
      val angleRad = Math.toRadians((-90f + sweep).toDouble())
      val tipX = center.x + (radius * cos(angleRad)).toFloat()
      val tipY = center.y + (radius * sin(angleRad)).toFloat()
      drawCircle(
        color = GoldBright.copy(alpha = 0.4f),
        radius = strokePx * 0.85f,
        center = Offset(tipX, tipY),
      )
      drawCircle(
        color = Color(0xFFFFF8E1),
        radius = strokePx * 0.42f,
        center = Offset(tipX, tipY),
      )
    }
  }
}
