package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults

/**
 * Signature cutout pocket shape from design.md §7a.
 * Two raised corner tabs with a centered cutout notch at the top.
 */
class PocketCardShape : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density
  ): Outline {
    val w = size.width
    val h = size.height
    val corner = with(density) { 16.dp.toPx() }.coerceAtMost(w * 0.1f)
    val shoulder = with(density) { 10.dp.toPx() }
    val notchDepth = with(density) { 46.dp.toPx() }.coerceAtMost(h * 0.36f)
    val notchCorner = with(density) { 14.dp.toPx() }
    val tabWidth = (w * 0.17f).coerceIn(with(density) { 46.dp.toPx() }, with(density) { 68.dp.toPx() })

    val notchLeft = tabWidth
    val notchRight = w - tabWidth

    val path = Path().apply {
      moveTo(corner, 0f)
      lineTo(notchLeft - shoulder, 0f)
      quadraticTo(notchLeft, 0f, notchLeft, shoulder)
      lineTo(notchLeft, notchDepth - notchCorner)
      quadraticTo(notchLeft, notchDepth, notchLeft + notchCorner, notchDepth)
      lineTo(notchRight - notchCorner, notchDepth)
      quadraticTo(notchRight, notchDepth, notchRight, notchDepth - notchCorner)
      lineTo(notchRight, shoulder)
      quadraticTo(notchRight, 0f, notchRight + shoulder, 0f)
      lineTo(w - corner, 0f)
      quadraticTo(w, 0f, w, corner)
      lineTo(w, h - corner)
      quadraticTo(w, h, w - corner, h)
      lineTo(corner, h)
      quadraticTo(0f, h, 0f, h - corner)
      lineTo(0f, corner)
      quadraticTo(0f, 0f, corner, 0f)
      close()
    }
    return Outline.Generic(path)
  }
}

@Composable
fun SunLangoPocketCard(
  headerTitle: String,
  headerSubtitle: String,
  leftTabContent: @Composable () -> Unit,
  rightTabContent: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val shape = PocketCardShape()

  Box(modifier = modifier.fillMaxWidth()) {
    // Card surface with top pocket cutout
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(shape)
        .background(colors.surface)
        .padding(top = 56.dp, start = 20.dp, end = 20.dp, bottom = 18.dp)
    ) {
      content()
    }

    // Left corner tab content
    Box(
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(start = 15.dp, top = 12.dp)
    ) {
      leftTabContent()
    }

    // Right corner tab content
    Box(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(end = 14.dp, top = 12.dp)
    ) {
      rightTabContent()
    }

    // Centered header title nestled inside the black pocket cutout
    Column(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .padding(horizontal = 72.dp, vertical = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = headerTitle,
        color = colors.textPrimary,
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (headerSubtitle.isNotBlank()) {
        Text(
          text = headerSubtitle,
          color = colors.textMuted,
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Normal,
          fontSize = 11.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

/**
 * Paper-note stacked grid card inspired by design.md §7b for Favorites / saved cards.
 */
@Composable
fun PaperNoteCard(
  title: String,
  body: String,
  footerText: String,
  headerBadge: @Composable (() -> Unit)? = null,
  footerTrailing: @Composable (() -> Unit)? = null,
  borderColor: Color? = null,
  modifier: Modifier = Modifier
) {
  val colors = SunLangoThemeDefaults.colors
  val activeBorder = borderColor ?: colors.border

  Box(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 6.dp)
        .clip(RoundedCornerShape(4.dp))
        .border(1.dp, activeBorder, RoundedCornerShape(4.dp))
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(36.dp)
          .background(colors.surfaceHeader)
          .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = title,
          color = colors.textPrimary,
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 12.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        if (headerBadge != null) {
          Spacer(modifier = Modifier.width(6.dp))
          headerBadge()
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(92.dp)
          .background(colors.bg)
          .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = body,
          color = colors.textPrimary,
          fontFamily = com.example.ui.theme.CaveatFontFamily,
          fontSize = 18.sp,
          lineHeight = 22.sp,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
          textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(36.dp)
          .background(colors.surface)
          .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = footerText,
          color = colors.textDim,
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 11.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        if (footerTrailing != null) {
          footerTrailing()
        }
      }
    }

    // Subtle paperclip sticking 4 dp above the top-right corner
    PaperClipIcon(
      color = colors.textMuted,
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(end = 10.dp)
        .height(26.dp)
        .width(8.dp)
    )
  }
}
