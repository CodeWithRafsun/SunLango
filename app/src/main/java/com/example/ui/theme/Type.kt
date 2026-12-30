package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PoppinsFontFamily = FontFamily(
  Font(R.font.poppins, FontWeight.Normal),
  Font(R.font.poppins, FontWeight.Medium),
  Font(R.font.poppins, FontWeight.SemiBold),
  Font(R.font.poppins, FontWeight.Bold)
)

val KalamFontFamily = FontFamily(
  Font(R.font.kalam, FontWeight.Light),
  Font(R.font.kalam, FontWeight.Normal),
  Font(R.font.kalam, FontWeight.Bold)
)

val CaveatFontFamily = FontFamily(
  Font(R.font.caveat, FontWeight.Normal),
  Font(R.font.caveat, FontWeight.Medium),
  Font(R.font.caveat, FontWeight.SemiBold),
  Font(R.font.caveat, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

fun buildSunLangoTypography(scaleFactor: Float = 1.0f): Typography = Typography(
  displayLarge = TextStyle(
    fontFamily = PoppinsFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = (46f * scaleFactor).sp,
    lineHeight = (56f * scaleFactor).sp,
    letterSpacing = (-1.0f).sp
  ),
  displayMedium = TextStyle(
    fontFamily = PoppinsFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = (32f * scaleFactor).sp,
    lineHeight = (38f * scaleFactor).sp,
    letterSpacing = (-0.5f).sp
  ),
  headlineMedium = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = (24f * scaleFactor).sp,
    lineHeight = (30f * scaleFactor).sp
  ),
  titleLarge = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = (20f * scaleFactor).sp,
    lineHeight = (26f * scaleFactor).sp
  ),
  titleMedium = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = (18f * scaleFactor).sp,
    lineHeight = (24f * scaleFactor).sp
  ),
  titleSmall = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = (14f * scaleFactor).sp,
    lineHeight = (20f * scaleFactor).sp
  ),
  bodyLarge = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = (16f * scaleFactor).sp,
    lineHeight = (24f * scaleFactor).sp
  ),
  bodyMedium = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = (14f * scaleFactor).sp,
    lineHeight = (20f * scaleFactor).sp
  ),
  bodySmall = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = (12f * scaleFactor).sp,
    lineHeight = (16f * scaleFactor).sp
  ),
  labelLarge = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = (15f * scaleFactor).sp,
    lineHeight = (20f * scaleFactor).sp
  ),
  labelMedium = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = (12f * scaleFactor).sp,
    lineHeight = (16f * scaleFactor).sp
  ),
  labelSmall = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = (11f * scaleFactor).sp,
    lineHeight = (14f * scaleFactor).sp
  )
)

// Default Typography kept for preview compatibility
val Typography = buildSunLangoTypography(1.0f)
