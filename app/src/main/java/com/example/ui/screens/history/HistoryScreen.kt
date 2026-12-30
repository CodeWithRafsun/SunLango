package com.example.ui.screens.history

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.TranslationEntity
import com.example.data.model.SupportedLanguages
import com.example.data.model.TranslationEngine
import com.example.ui.SunLangoViewModel
import com.example.ui.components.SmallPeekingMascot
import com.example.ui.components.SunLangoActionIconButton
import com.example.ui.components.SunLangoConfirmDialog
import com.example.ui.components.SunLangoSystemUtils
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(
  viewModel: SunLangoViewModel,
  onOpenDetail: (Long) -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val context = LocalContext.current
  val allHistory by viewModel.allHistory.collectAsStateWithLifecycle()

  var query by remember { mutableStateOf("") }
  var selectedLangFilter by remember { mutableStateOf<String?>(null) }
  var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
  var showClearAllDialog by remember { mutableStateOf(false) }
  var showDeleteSelectedDialog by remember { mutableStateOf(false) }
  var pendingSingleDelete by remember { mutableStateOf<TranslationEntity?>(null) }

  val isSelectionMode = selectedIds.isNotEmpty()

  val availableFilterLangs = remember(allHistory) {
    allHistory.flatMap { listOf(it.sourceLangCode, it.targetLangCode) }
      .filter { it != "auto" }
      .distinct()
      .sortedBy { SupportedLanguages.findByCode(it).name }
  }

  val filteredHistory = remember(allHistory, query, selectedLangFilter) {
    allHistory.filter { item ->
      val matchesQuery = query.isBlank() ||
        item.sourceText.contains(query, ignoreCase = true) ||
        item.translatedText.contains(query, ignoreCase = true)
      val matchesLang = selectedLangFilter == null ||
        item.sourceLangCode == selectedLangFilter ||
        item.targetLangCode == selectedLangFilter
      matchesQuery && matchesLang
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.bg)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.TopCenter)
        .statusBarsPadding()
        .padding(horizontal = 24.dp)
    ) {
      Spacer(modifier = Modifier.height(10.dp))

      // Header switches cleanly between normal and multi-select bulk-delete mode
      if (isSelectionMode) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          SunLangoActionIconButton(
            icon = Icons.Rounded.Close,
            contentDescription = "Cancel selection",
            onClick = { selectedIds = emptySet() },
            testTag = "history_cancel_selection"
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${selectedIds.size} selected",
              color = colors.textPrimary,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp
            )
            Text(
              text = "Tap items to toggle selection",
              color = colors.textMuted,
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 12.sp
            )
          }
          SunLangoActionIconButton(
            icon = Icons.Outlined.DeleteOutline,
            contentDescription = "Delete selected",
            tint = colors.danger,
            onClick = { showDeleteSelectedDialog = true },
            testTag = "history_delete_selected_button"
          )
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "History",
              color = colors.textPrimary,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 26.sp
            )
            Text(
              text = "${allHistory.size} local entr${if (allHistory.size == 1) "y" else "ies"} • stored on-device",
              color = colors.textMuted,
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 12.sp
            )
          }
          if (allHistory.isNotEmpty()) {
            SunLangoActionIconButton(
              icon = Icons.Outlined.DeleteOutline,
              contentDescription = "Clear all history",
              tint = colors.danger,
              onClick = { showClearAllDialog = true },
              testTag = "history_clear_all_button"
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Search input
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = {
          Text(
            "Search your translations…",
            color = colors.textMuted,
            fontFamily = PlusJakartaSansFontFamily
          )
        },
        leadingIcon = {
          Icon(Icons.Outlined.Search, contentDescription = null, tint = colors.textMuted)
        },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(onClick = { query = "" }) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = colors.textMuted)
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = colors.accent,
          unfocusedBorderColor = colors.border,
          focusedContainerColor = colors.surface,
          unfocusedContainerColor = colors.surface,
          focusedTextColor = colors.textPrimary,
          unfocusedTextColor = colors.textPrimary,
          cursorColor = colors.accent
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("history_search_input")
      )

      // Language filter chips
      if (availableFilterLangs.isNotEmpty()) {
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          item {
            Icon(
              imageVector = Icons.Outlined.FilterList,
              contentDescription = "Filter by language",
              tint = colors.textMuted,
              modifier = Modifier
                .padding(end = 2.dp)
                .size(18.dp)
            )
          }
          item {
            FilterPill(
              label = "All",
              selected = selectedLangFilter == null,
              onClick = { selectedLangFilter = null }
            )
          }
          items(availableFilterLangs, key = { it }) { code ->
            FilterPill(
              label = SupportedLanguages.findByCode(code).name,
              selected = selectedLangFilter == code,
              onClick = {
                selectedLangFilter = if (selectedLangFilter == code) null else code
              }
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (filteredHistory.isEmpty()) {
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
              text = if (allHistory.isEmpty()) {
                "No translations yet.\nYour history lives here locally."
              } else {
                "No matches for your search."
              },
              color = colors.textMuted,
              fontFamily = CaveatFontFamily,
              fontSize = 22.sp,
              textAlign = TextAlign.Center
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(bottom = 120.dp)
        ) {
          items(filteredHistory, key = { it.id }) { item ->
            val isSelected = item.id in selectedIds
            HistoryEntryCard(
              entry = item,
              isSelectionMode = isSelectionMode,
              isSelected = isSelected,
              onClick = {
                if (isSelectionMode) {
                  selectedIds = if (isSelected) selectedIds - item.id else selectedIds + item.id
                } else {
                  onOpenDetail(item.id)
                }
              },
              onLongClick = {
                selectedIds = if (isSelected) selectedIds - item.id else selectedIds + item.id
              },
              onCopyOriginal = {
                SunLangoSystemUtils.copyToClipboard(context, "Original text", item.sourceText)
                viewModel.showToast("Original copied")
              },
              onCopyTranslated = {
                SunLangoSystemUtils.copyToClipboard(context, "Translation", item.translatedText)
                viewModel.showToast("Translation copied")
              },
              onShare = {
                SunLangoSystemUtils.shareText(
                  context,
                  "${item.sourceText}\n\n${item.translatedText}\n— SunLango"
                )
              },
              onToggleFavorite = { viewModel.toggleFavorite(item) },
              onDelete = { pendingSingleDelete = item }
            )
          }
        }
      }
    }
  }

  if (showClearAllDialog) {
    SunLangoConfirmDialog(
      title = "Clear all history?",
      message = "This permanently deletes all ${allHistory.size} locally stored translations including favorites from this device.",
      confirmLabel = "Clear all",
      isDestructive = true,
      onConfirm = {
        showClearAllDialog = false
        viewModel.clearAllHistory()
      },
      onDismiss = { showClearAllDialog = false }
    )
  }

  if (showDeleteSelectedDialog) {
    SunLangoConfirmDialog(
      title = "Delete selected entries?",
      message = "Remove ${selectedIds.size} selected translation${if (selectedIds.size == 1) "" else "s"} from local history?",
      confirmLabel = "Delete",
      isDestructive = true,
      onConfirm = {
        val toDelete = selectedIds.toList()
        selectedIds = emptySet()
        showDeleteSelectedDialog = false
        viewModel.deleteHistoryItems(toDelete)
      },
      onDismiss = { showDeleteSelectedDialog = false }
    )
  }

  pendingSingleDelete?.let { entry ->
    SunLangoConfirmDialog(
      title = "Delete entry?",
      message = "Remove this translation from your local history?",
      confirmLabel = "Delete",
      isDestructive = true,
      onConfirm = {
        pendingSingleDelete = null
        viewModel.deleteHistoryItem(entry.id)
      },
      onDismiss = { pendingSingleDelete = null }
    )
  }
}

@Composable
private fun FilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .background(
        if (selected) {
          if (colors.isDark) Color.White else Color.Black
        } else {
          colors.surfaceChip
        }
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 7.dp)
  ) {
    Text(
      text = label,
      color = if (selected) {
        if (colors.isDark) Color.Black else Color.White
      } else {
        colors.textMuted
      },
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 12.sp
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryEntryCard(
  entry: TranslationEntity,
  isSelectionMode: Boolean,
  isSelected: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onCopyOriginal: () -> Unit,
  onCopyTranslated: () -> Unit,
  onShare: () -> Unit,
  onToggleFavorite: () -> Unit,
  onDelete: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val srcName = SupportedLanguages.findByCode(entry.sourceLangCode).name
  val tgtName = SupportedLanguages.findByCode(entry.targetLangCode).name
  val engineLabel = if (entry.engineId == TranslationEngine.ML_KIT_OFFLINE.id) "ML Kit" else "Online"

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(if (isSelected) colors.accent.copy(alpha = 0.12f) else colors.surface)
      .border(
        width = if (isSelected) 1.5.dp else 1.dp,
        color = if (isSelected) colors.accent else colors.border,
        shape = RoundedCornerShape(16.dp)
      )
      .combinedClickable(
        onClick = onClick,
        onLongClick = onLongClick
      )
      .padding(14.dp)
      .testTag("history_card_${entry.id}")
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      if (isSelectionMode) {
        Icon(
          imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
          contentDescription = if (isSelected) "Selected" else "Not selected",
          tint = if (isSelected) colors.accent else colors.textMuted,
          modifier = Modifier
            .size(22.dp)
            .padding(end = 4.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = "$srcName → $tgtName",
        color = colors.accent,
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        modifier = Modifier.weight(1f)
      )
      Text(
        text = "$engineLabel · ${SunLangoSystemUtils.formatShortDate(entry.timestamp)}",
        color = colors.textDim,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 11.sp
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = entry.sourceText,
      color = colors.textMuted,
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 13.sp,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = entry.translatedText,
      color = colors.textPrimary,
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 16.sp,
      maxLines = 3,
      overflow = TextOverflow.Ellipsis
    )

    if (!isSelectionMode) {
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
      ) {
        Text(
          text = "Orig",
          color = colors.textMuted,
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 11.sp,
          modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onCopyOriginal)
            .padding(horizontal = 8.dp, vertical = 6.dp)
        )
        IconButton(onClick = onCopyTranslated) {
          Icon(
            imageVector = Icons.Outlined.ContentCopy,
            contentDescription = "Copy translation",
            tint = colors.textMuted,
            modifier = Modifier.size(18.dp)
          )
        }
        IconButton(onClick = onShare) {
          Icon(
            imageVector = Icons.Outlined.Share,
            contentDescription = "Share translation",
            tint = colors.textMuted,
            modifier = Modifier.size(18.dp)
          )
        }
        IconButton(onClick = onToggleFavorite) {
          Icon(
            imageVector = if (entry.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = "Toggle favorite",
            tint = if (entry.isFavorite) colors.accent else colors.textMuted,
            modifier = Modifier.size(18.dp)
          )
        }
        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = "Delete entry",
            tint = colors.textDim,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}
