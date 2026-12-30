package com.example.ui.theme

import android.app.Activity
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.FontSizeScale
import com.example.data.model.ThemeMode

@Immutable
data class SunLangoExtendedColors(
  val isDark: Boolean,
  val bg: Color,
  val surface: Color,
  val surfaceHeader: Color,
  val surfaceChip: Color,
  val surfaceIcon: Color,
  val textPrimary: Color,
  val textMuted: Color,
  val textDim: Color,
  val textFaint: Color,
  val border: Color,
  val borderPress: Color,
  val accent: Color,
  val stickerYellow: Color,
  val danger: Color,
  val success: Color,
  val glassFill: Color,
  val glassBorder: Color,
  val glassActivePill: Color,
  val glassHighlight: Color,
  val inkOnAccent: Color
)

val DarkExtendedColors = SunLangoExtendedColors(
  isDark = true,
  bg = SunBlack,
  surface = SunSurface,
  surfaceHeader = SunSurfaceHeader,
  surfaceChip = SunSurfaceChip,
  surfaceIcon = SunSurfaceIcon,
  textPrimary = SunWhite,
  textMuted = SunMuted,
  textDim = SunDim,
  textFaint = SunFaint,
  border = SunBorder,
  borderPress = SunBorderPress,
  accent = SunOrange,
  stickerYellow = SunYellow,
  danger = SunDanger,
  success = SunSuccess,
  glassFill = Color(0xCC161618),
  glassBorder = Color(0x38FFFFFF),
  glassActivePill = Color(0x2EFF6B00),
  glassHighlight = Color(0x22FFFFFF),
  inkOnAccent = SunWhite
)

val LightExtendedColors = SunLangoExtendedColors(
  isDark = false,
  bg = SunLightBg,
  surface = SunLightSurface,
  surfaceHeader = SunLightSurfaceHeader,
  surfaceChip = SunLightSurfaceChip,
  surfaceIcon = SunLightSurfaceIcon,
  textPrimary = SunLightInk,
  textMuted = SunLightMuted,
  textDim = SunLightDim,
  textFaint = SunLightFaint,
  border = SunLightBorder,
  borderPress = SunLightBorderPress,
  accent = SunOrange,
  stickerYellow = SunYellow,
  danger = SunLightDanger,
  success = SunLightSuccess,
  glassFill = Color(0xD9FFFFFF),
  glassBorder = Color(0x24000000),
  glassActivePill = Color(0x22FF6B00),
  glassHighlight = Color(0x66FFFFFF),
  inkOnAccent = SunWhite
)

val LocalSunLangoColors = staticCompositionLocalOf { DarkExtendedColors }
val LocalAnimationsEnabled = staticCompositionLocalOf { true }
val LocalFontScale = staticCompositionLocalOf { 1.0f }

private val SunDarkColorScheme = darkColorScheme(
  primary = SunOrange,
  onPrimary = SunWhite,
  primaryContainer = Color(0xFF331800),
  onPrimaryContainer = SunYellow,
  secondary = SunYellow,
  onSecondary = SunBlack,
  background = SunBlack,
  onBackground = SunWhite,
  surface = SunSurface,
  onSurface = SunWhite,
  surfaceVariant = SunSurfaceHeader,
  onSurfaceVariant = SunMuted,
  outline = SunBorder,
  outlineVariant = SunBorderPress,
  error = SunDanger,
  onError = SunWhite
)

private val SunLightColorScheme = lightColorScheme(
  primary = SunOrange,
  onPrimary = SunWhite,
  primaryContainer = Color(0xFFFFE6D1),
  onPrimaryContainer = Color(0xFF4F2100),
  secondary = SunYellow,
  onSecondary = SunBlack,
  background = SunLightBg,
  onBackground = SunLightInk,
  surface = SunLightSurface,
  onSurface = SunLightInk,
  surfaceVariant = SunLightSurfaceHeader,
  onSurfaceVariant = SunLightMuted,
  outline = SunLightBorder,
  outlineVariant = SunLightBorderPress,
  error = SunLightDanger,
  onError = SunWhite
)

private val SunShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp)
)

object SunLangoThemeDefaults {
  val colors: SunLangoExtendedColors
    @Composable get() = LocalSunLangoColors.current

  val animationsEnabled: Boolean
    @Composable get() = LocalAnimationsEnabled.current
}

@Composable
fun SunLangoTheme(
  themeMode: ThemeMode = ThemeMode.DARK,
  dynamicColor: Boolean = false,
  fontSizeScale: FontSizeScale = FontSizeScale.NORMAL,
  animationsEnabled: Boolean = true,
  content: @Composable () -> Unit
) {
  val context = LocalContext.current
  val systemDark = isSystemInDarkTheme()
  val isDark = when (themeMode) {
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
    ThemeMode.SYSTEM -> systemDark
  }

  val baseColorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    isDark -> SunDarkColorScheme
    else -> SunLightColorScheme
  }

  val extended = if (isDark) {
    DarkExtendedColors.copy(
      accent = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        baseColorScheme.primary
      } else {
        SunOrange
      },
      glassActivePill = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        baseColorScheme.primary.copy(alpha = 0.22f)
      } else {
        Color(0x2EFF6B00)
      }
    )
  } else {
    LightExtendedColors.copy(
      accent = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        baseColorScheme.primary
      } else {
        SunOrange
      },
      glassActivePill = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        baseColorScheme.primary.copy(alpha = 0.16f)
      } else {
        Color(0x22FF6B00)
      }
    )
  }

  val systemAnimScale = runCatching {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
  }.getOrDefault(1f)
  val effectiveAnimations = animationsEnabled && systemAnimScale > 0f

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = !isDark
          isAppearanceLightNavigationBars = !isDark
        }
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.Transparent.toArgb()
        @Suppress("DEPRECATION")
        window.navigationBarColor = Color.Transparent.toArgb()
      }
    }
  }

  CompositionLocalProvider(
    LocalSunLangoColors provides extended,
    LocalAnimationsEnabled provides effectiveAnimations,
    LocalFontScale provides fontSizeScale.factor
  ) {
    MaterialTheme(
      colorScheme = baseColorScheme,
      typography = buildSunLangoTypography(fontSizeScale.factor),
      shapes = SunShapes,
      content = content
    )
  }
}
