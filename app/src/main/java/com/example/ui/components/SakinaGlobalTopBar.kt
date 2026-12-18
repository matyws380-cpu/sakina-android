package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid

@Composable
fun SakinaGlobalTopBar(
  title: String,
  subtitle: String? = null,
  showBackButton: Boolean = false,
  onBackClick: () -> Unit = {},
  locationChipText: String? = null,
  onLocationClick: (() -> Unit)? = null,
  onSearchClick: () -> Unit,
  onSettingsClick: () -> Unit,
  onCustomizeClick: (() -> Unit)? = null,
  isDarkTheme: Boolean = false,
  onToggleDarkMode: (() -> Unit)? = null,
) {
  val topBarGradient =
    if (isDarkTheme) {
      Brush.verticalGradient(listOf(Color(0xFF0E1815), Color(0xFF060B09)))
    } else {
      Brush.verticalGradient(listOf(Color(0xFF0C523F), RoyalEmeraldMid, RoyalEmeraldDeep))
    }

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .background(topBarGradient)
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_mosque_golden_sky),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.matchParentSize().alpha(if (isDarkTheme) 0.14f else 0.22f),
    )

    // Soft top champagne-gold aura glow
    Box(
      modifier =
        Modifier.matchParentSize()
          .background(
            Brush.horizontalGradient(
              listOf(
                GoldBright.copy(alpha = 0.08f),
                Color.Transparent,
                GoldBright.copy(alpha = 0.05f),
              )
            )
          )
    )

    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (showBackButton) {
            TopBarGoldIconBtn(
              icon = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "رجوع",
              onClick = onBackClick,
              testTag = "top_bar_back_btn",
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFFCF7EB),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
              Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = GoldBright.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (locationChipText != null && onLocationClick != null) {
            Surface(
              shape = RoundedCornerShape(50),
              color = Color(0x2EF4D788),
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .border(1.dp, SakinaGoldBorderBrush, RoundedCornerShape(50))
                  .clip(RoundedCornerShape(50))
                  .clickable(onClick = onLocationClick)
                  .testTag("top_bar_location_pill"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.LocationOn,
                  contentDescription = "الموقع",
                  tint = GoldBright,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = locationChipText,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFFFCF7EB),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          TopBarGoldIconBtn(
            icon = Icons.Filled.Search,
            contentDescription = "البحث الشامل",
            onClick = onSearchClick,
            testTag = "home_unified_search_bar",
          )

          if (onToggleDarkMode != null) {
            TopBarGoldIconBtn(
              icon = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
              contentDescription = if (isDarkTheme) "الوضع النهاري" else "الوضع الليلي",
              onClick = onToggleDarkMode,
              testTag = "top_bar_theme_toggle",
            )
          }

          if (onCustomizeClick != null) {
            TopBarGoldIconBtn(
              icon = Icons.Filled.Tune,
              contentDescription = "تخصيص الرئيسية",
              onClick = onCustomizeClick,
              testTag = "home_customize_button",
            )
          }

          TopBarGoldIconBtn(
            icon = Icons.Filled.Settings,
            contentDescription = "الإعدادات",
            onClick = onSettingsClick,
            testTag = "top_bar_settings_btn",
          )
        }
      }

      // Tapering metallic gold hairline along bottom edge
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(1.2.dp)
            .background(
              Brush.horizontalGradient(
                listOf(
                  Color.Transparent,
                  GoldBright.copy(alpha = 0.55f),
                  GoldBright.copy(alpha = 0.72f),
                  GoldBright.copy(alpha = 0.55f),
                  Color.Transparent,
                )
              )
            )
      )
    }
  }
}

@Composable
private fun TopBarGoldIconBtn(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(CircleShape)
          .background(
            Brush.verticalGradient(
              listOf(Color(0x30FFFFFF), Color(0x16000000))
            )
          )
          .border(1.dp, SakinaGoldBorderBrush, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = GoldBright,
        modifier = Modifier.size(19.dp),
      )
    }
  }
}
