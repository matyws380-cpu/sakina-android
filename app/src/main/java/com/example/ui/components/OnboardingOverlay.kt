package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.designsystem.GoldenLanternVector
import com.example.designsystem.IslamicGeometricLattice
import com.example.designsystem.SakinaGoldBorderBrush
import com.example.designsystem.SakinaGoldButton
import com.example.model.CityLocation
import com.example.model.PresetCities
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCore
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.RoyalEmeraldSurface
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingOverlay(
  selectedCity: CityLocation,
  isUsingGpsCity: Boolean = false,
  initialName: String,
  onSelectCity: (CityLocation) -> Unit,
  onFinish: (userName: String) -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { 3 })
  val scope = rememberCoroutineScope()
  var displayName by remember(initialName) { mutableStateOf(initialName) }

  val quickCities =
    remember {
      listOf("cairo", "makkah", "madinah", "riyadh", "dubai", "amman", "jerusalem", "casablanca")
        .map { PresetCities.findById(it) }
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(RoyalEmeraldSurface, RoyalEmeraldMid, Color(0xFF063226), RoyalEmeraldDeep)
          )
        )
  ) {
    // Subtle luminous champagne radial aura
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.radialGradient(
              colors = listOf(GoldBright.copy(alpha = 0.14f), Color.Transparent)
            )
          )
    )

    IslamicGeometricLattice(
      modifier = Modifier.fillMaxSize(),
      lineColor = Color(0x22D1A64B),
      animateRotation = true,
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 24.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "سَكِينة",
          fontFamily = AmiriFontFamily,
          fontSize = 32.sp,
          fontWeight = FontWeight.Bold,
          color = GoldBright,
        )
        TextButton(
          onClick = { onFinish(displayName) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("onboarding_skip_btn"),
        ) {
          Text("تخطي", color = Color(0xFFF6EFE0), fontWeight = FontWeight.SemiBold)
        }
      }

      HorizontalPager(
        state = pagerState,
        modifier = Modifier.weight(1f).widthIn(max = 560.dp).fillMaxWidth(),
      ) { page ->
        when (page) {
          0 -> {
            Column(
              modifier = Modifier.fillMaxSize(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .height(232.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.4.dp, SakinaGoldBorderBrush, RoundedCornerShape(28.dp)),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_mushaf_luxury),
                  contentDescription = "المصحف الشريف",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier =
                    Modifier.fillMaxSize()
                      .background(
                        Brush.verticalGradient(
                          listOf(Color.Transparent, Color(0xAA041F17))
                        )
                      )
                )
              }
              Spacer(modifier = Modifier.height(24.dp))
              Text(
                text = "اقرأ القرآن الكريم\nبكل خشوع وطمأنينة",
                fontFamily = AmiriFontFamily,
                fontSize = 28.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                color = GoldBright,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text =
                  "المصحف الشريف كاملاً بدون إنترنت، تفاسير موثوقة، أحاديث نبوية، دليل الحج والعمرة، ركن الأشبال، أذكار حصن المسلم، وإذاعات القرآن في منصة واحدة.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE4ECE7),
                textAlign = TextAlign.Center,
              )
            }
          }

          1 -> {
            Column(
              modifier = Modifier.fillMaxSize(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              GoldenLanternVector(modifier = Modifier.size(144.dp))
              Spacer(modifier = Modifier.height(18.dp))
              Text(
                text = "خشوع في الصلاة... وسكينة في يومك",
                fontFamily = AmiriFontFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = GoldBright,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text =
                  "ميزة الخشوع التلقائي تحجب عنك التطبيقات المشتتة عند دخول وقت الصلاة، مع منبّهات أذان وإقامة دقيقة حتى في الوضع الصامت.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE4ECE7),
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(20.dp))
              OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                singleLine = true,
                label = { Text("كيف تحب أن نناديك؟ (اختياري)") },
                placeholder = { Text("مثال: أحمد محمد") },
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldBright,
                    unfocusedBorderColor = GoldBright.copy(alpha = 0.45f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLabelColor = GoldBright,
                    unfocusedLabelColor = Color(0xFFD5E3DD),
                  ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
              )
            }
          }

          else -> {
            Column(
              modifier = Modifier.fillMaxSize(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.3.dp, SakinaGoldBorderBrush, RoundedCornerShape(24.dp)),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_mosque_golden_sky),
                  contentDescription = "مواقيت الصلاة",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
              }
              Spacer(modifier = Modifier.height(16.dp))
              Text(
                text = "مدينتك ومواقيت الصلاة",
                fontFamily = AmiriFontFamily,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = GoldBright,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(8.dp))
              Surface(
                shape = RoundedCornerShape(50),
                color = Color(0x28F4D788),
                modifier =
                  Modifier.border(0.9.dp, GoldCore.copy(alpha = 0.55f), RoundedCornerShape(50)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text =
                      if (isUsingGpsCity) "تم التحديد تلقائياً: ${selectedCity.arabicName}"
                      else "الموقع الحالي: ${selectedCity.arabicName} • أو اختر مدينتك:",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldBright,
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                quickCities.forEach { city ->
                  val isSelected = !isUsingGpsCity && selectedCity.id == city.id
                  FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCity(city) },
                    label = { Text(city.arabicName) },
                    leadingIcon =
                      if (isSelected) {
                        {
                          Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                          )
                        }
                      } else null,
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldBright,
                        selectedLabelColor = RoyalEmeraldDeep,
                        containerColor = Color(0x26FFFFFF),
                        labelColor = Color.White,
                      ),
                  )
                }
              }
            }
          }
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 12.dp),
      ) {
        repeat(3) { index ->
          val active = pagerState.currentPage == index
          Box(
            modifier =
              Modifier.height(8.dp)
                .width(if (active) 28.dp else 8.dp)
                .clip(CircleShape)
                .background(if (active) GoldBright else Color(0x55FFFFFF))
                .clickable { scope.launch { pagerState.animateScrollToPage(index) } }
          )
        }
      }

      SakinaGoldButton(
        onClick = {
          if (pagerState.currentPage < 2) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
          } else {
            onFinish(displayName)
          }
        },
        modifier =
          Modifier.widthIn(max = 560.dp)
            .fillMaxWidth()
            .testTag("onboarding_next_btn"),
      ) {
        Text(
          text = if (pagerState.currentPage < 2) "التالي" else "ابدأ مع سكينة",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
    }
  }
}
