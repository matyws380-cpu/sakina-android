package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

val LocalSakinaDarkMode = compositionLocalOf { false }

private val SakinaDarkColorScheme =
  darkColorScheme(
    primary = LuminousEmerald,
    onPrimary = LuminousEmeraldOnPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkEmeraldOnContainer,
    secondary = LuminousGold,
    onSecondary = DarkGoldOnSecondary,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = DarkGoldOnContainer,
    tertiary = SoftTealDark,
    onTertiary = LuminousEmeraldOnPrimary,
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = DarkEmeraldOnContainer,
    background = NightForestBackground,
    onBackground = IvoryText,
    surface = NightForestSurface,
    onSurface = IvoryText,
    surfaceVariant = NightForestSurfaceVariant,
    onSurfaceVariant = MutedSageText,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
  )

private val SakinaLightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = LuxuryGold,
    onSecondary = LuxuryGoldOnSecondary,
    secondaryContainer = SoftGoldContainer,
    onSecondaryContainer = SoftGoldOnContainer,
    tertiary = DeepTeal,
    onTertiary = EmeraldOnPrimary,
    tertiaryContainer = DeepTealContainer,
    onTertiaryContainer = DeepTealOnContainer,
    background = IvoryBackground,
    onBackground = InkDark,
    surface = CrispSurface,
    onSurface = InkDark,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedOliveText,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
  )

val SakinaShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
  )

@Composable
fun SakinaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) SakinaDarkColorScheme else SakinaLightColorScheme

  CompositionLocalProvider(LocalSakinaDarkMode provides darkTheme) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = SakinaTypography,
      shapes = SakinaShapes,
      content = content,
    )
  }
}
