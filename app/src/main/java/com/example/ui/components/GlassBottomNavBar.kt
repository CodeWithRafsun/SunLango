package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults

enum class MainTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String
) {
  TRANSLATE(
    route = "translate",
    label = "Translate",
    selectedIcon = Icons.Rounded.Translate,
    unselectedIcon = Icons.Outlined.Translate,
    testTag = "nav_tab_translate"
  ),
  HISTORY(
    route = "history",
    label = "History",
    selectedIcon = Icons.Rounded.History,
    unselectedIcon = Icons.Outlined.History,
    testTag = "nav_tab_history"
  ),
  FAVORITES(
    route = "favorites",
    label = "Favorites",
    selectedIcon = Icons.Rounded.Favorite,
    unselectedIcon = Icons.Outlined.FavoriteBorder,
    testTag = "nav_tab_favorites"
  ),
  LANGUAGES(
    route = "languages",
    label = "Languages",
    selectedIcon = Icons.Rounded.Language,
    unselectedIcon = Icons.Outlined.Language,
    testTag = "nav_tab_languages"
  ),
  SETTINGS(
    route = "settings",
    label = "Settings",
    selectedIcon = Icons.Rounded.Settings,
    unselectedIcon = Icons.Outlined.Settings,
    testTag = "nav_tab_settings"
  )
}

/**
 * Floating iOS-inspired glassmorphism bottom navigation capsule.
 * Hides automatically when the IME keyboard is open so the keyboard never overlaps it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlassBottomNavBar(
  currentRoute: String?,
  onTabSelected: (MainTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = SunLangoThemeDefaults.colors
  val animationsEnabled = SunLangoThemeDefaults.animationsEnabled
  val isImeVisible = WindowInsets.isImeVisible

  val tabs = remember { MainTab.entries }
  val activeIndex = tabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

  AnimatedVisibility(
    visible = !isImeVisible,
    enter = if (animationsEnabled) {
      fadeIn(tween(180)) + slideInVertically(tween(240)) { it / 2 }
    } else {
      fadeIn(tween(0))
    },
    exit = if (animationsEnabled) {
      fadeOut(tween(140)) + slideOutVertically(tween(180)) { it / 2 }
    } else {
      fadeOut(tween(0))
    },
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 16.dp, vertical = 10.dp)
  ) {
    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center
    ) {
      val capsuleShape = RoundedCornerShape(34.dp)

      Box(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .height(68.dp)
          .shadow(
            elevation = if (colors.isDark) 24.dp else 16.dp,
            shape = capsuleShape,
            ambientColor = Color.Black.copy(alpha = 0.55f),
            spotColor = Color.Black.copy(alpha = 0.65f)
          )
          .clip(capsuleShape)
      ) {
        // Blurred translucent backdrop layer (API 31+ uses RenderEffect for genuine frosted glass)
        Box(
          modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                renderEffect = RenderEffect
                  .createBlurEffect(28f, 28f, Shader.TileMode.CLAMP)
                  .asComposeRenderEffect()
              }
            }
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  colors.glassFill.copy(alpha = (colors.glassFill.alpha + 0.08f).coerceAtMost(0.95f)),
                  colors.glassFill
                )
              )
            )
        )

        // Subtle glass specular top sheen + low-opacity border
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  colors.glassHighlight,
                  Color.Transparent,
                  Color.Transparent
                )
              )
            )
            .border(
              width = 0.85.dp,
              brush = Brush.verticalGradient(
                colors = listOf(
                  colors.glassBorder,
                  colors.glassBorder.copy(alpha = colors.glassBorder.alpha * 0.45f)
                )
              ),
              shape = capsuleShape
            )
        )

        // Animated sliding active capsule + tab items
        BoxWithConstraints(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
          val slotWidth = maxWidth / tabs.size
          val indicatorOffset by animateDpAsState(
            targetValue = slotWidth * activeIndex,
            animationSpec = if (animationsEnabled) {
              spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
              )
            } else {
              tween(0)
            },
            label = "glassPillOffset"
          )

          // Active tab refined pill highlight
          Box(
            modifier = Modifier
              .offset(x = indicatorOffset)
              .width(slotWidth)
              .fillMaxHeight()
              .clip(RoundedCornerShape(28.dp))
              .background(colors.glassActivePill)
              .border(
                width = 0.75.dp,
                color = colors.accent.copy(alpha = 0.35f),
                shape = RoundedCornerShape(28.dp)
              )
          )

          Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            tabs.forEachIndexed { index, tab ->
              val isSelected = index == activeIndex
              val tint by animateColorAsState(
                targetValue = if (isSelected) colors.accent else colors.textMuted,
                animationSpec = tween(if (animationsEnabled) 200 else 0),
                label = "tabTint_${tab.route}"
              )
              val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.08f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "tabScale_${tab.route}"
              )
              val interactionSource = remember { MutableInteractionSource() }

              Column(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .clip(RoundedCornerShape(28.dp))
                  .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = colors.accent),
                    role = Role.Tab,
                    onClick = { onTabSelected(tab) }
                  )
                  .testTag(tab.testTag),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Icon(
                  imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.label,
                  tint = tint,
                  modifier = Modifier
                    .size(21.dp)
                    .scale(iconScale)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = tab.label,
                  color = tint,
                  fontFamily = PlusJakartaSansFontFamily,
                  fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                  fontSize = 10.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }
      }
    }
  }
}
