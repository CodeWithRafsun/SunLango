package com.example.ui.screens.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SupportedLanguages
import com.example.ui.SunLangoViewModel
import com.example.ui.components.PaperNoteCard
import com.example.ui.components.SmallPeekingMascot
import com.example.ui.components.SunLangoSystemUtils
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults

@Composable
fun FavoritesScreen(
  viewModel: SunLangoViewModel,
  onOpenDetail: (Long) -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val favorites by viewModel.favorites.collectAsStateWithLifecycle()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.bg)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp)
        .align(Alignment.TopCenter)
        .statusBarsPadding()
        .padding(horizontal = 24.dp)
    ) {
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Favorites",
            color = colors.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp
          )
          Text(
            text = "${favorites.size} saved translation${if (favorites.size == 1) "" else "s"}",
            color = colors.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      if (favorites.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(bottom = 110.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SmallPeekingMascot()
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "No saved favorites yet.\nTap the heart on any translation.",
              color = colors.textMuted,
              fontFamily = CaveatFontFamily,
              fontSize = 22.sp,
              textAlign = TextAlign.Center
            )
          }
        }
      } else {
        // 2-column paper-note grid from design.md §7b!
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 152.dp),
          verticalArrangement = Arrangement.spacedBy(18.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          contentPadding = PaddingValues(bottom = 120.dp),
          modifier = Modifier.weight(1f)
        ) {
          items(favorites, key = { it.id }) { item ->
            val srcCode = item.sourceLangCode.uppercase()
            val tgtCode = item.targetLangCode.uppercase()
            val tgtName = SupportedLanguages.findByCode(item.targetLangCode).name
            PaperNoteCard(
              title = "$srcCode → $tgtCode · $tgtName",
              body = item.translatedText,
              footerText = SunLangoSystemUtils.formatShortDate(item.timestamp),
              footerTrailing = {
                Icon(
                  imageVector = Icons.Rounded.Favorite,
                  contentDescription = "Remove favorite",
                  tint = colors.accent,
                  modifier = Modifier
                    .size(16.dp)
                    .clickable { viewModel.toggleFavorite(item) }
                )
              },
              modifier = Modifier.clickable { onOpenDetail(item.id) }
            )
          }
        }
      }
    }
  }
}
