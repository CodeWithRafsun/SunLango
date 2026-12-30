package com.example.ui.screens.languages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.LanguageModelState
import com.example.data.model.ModelStatus
import com.example.ui.SunLangoViewModel
import com.example.ui.components.SunLangoActionIconButton
import com.example.ui.components.SunLangoConfirmDialog
import com.example.ui.components.SunLangoErrorDialog
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults

@Composable
fun LanguagesScreen(
  viewModel: SunLangoViewModel
) {
  val colors = SunLangoThemeDefaults.colors
  val modelStates by viewModel.modelStates.collectAsStateWithLifecycle()
  val isRefreshing by viewModel.isRefreshingModels.collectAsStateWithLifecycle()
  val modelError by viewModel.modelError.collectAsStateWithLifecycle()

  var query by remember { mutableStateOf("") }
  var filterTab by remember { mutableStateOf("all") } // all, downloaded, available
  var pendingDelete by remember { mutableStateOf<LanguageModelState?>(null) }

  LaunchedEffect(Unit) {
    viewModel.refreshModels()
  }

  val downloadedList = remember(modelStates) {
    modelStates.filter { it.status == ModelStatus.DOWNLOADED }
  }
  val approxStorageMb = remember(downloadedList) {
    downloadedList.sumOf { it.language.approxSizeMb }
  }

  val filteredModels = remember(modelStates, query, filterTab) {
    val tabFiltered = when (filterTab) {
      "downloaded" -> modelStates.filter { it.status == ModelStatus.DOWNLOADED }
      "available" -> modelStates.filter { it.status != ModelStatus.DOWNLOADED && it.status != ModelStatus.UNSUPPORTED }
      else -> modelStates
    }
    if (query.isBlank()) tabFiltered else {
      val q = query.trim().lowercase()
      tabFiltered.filter {
        it.language.name.lowercase().contains(q) ||
          it.language.nativeName.lowercase().contains(q) ||
          it.language.code.lowercase().contains(q)
      }
    }
  }

  val downloadedSection = remember(filteredModels) {
    filteredModels.filter { it.status == ModelStatus.DOWNLOADED }
  }
  val otherSection = remember(filteredModels) {
    filteredModels.filter { it.status != ModelStatus.DOWNLOADED }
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

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Languages",
            color = colors.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp
          )
          Text(
            text = "Google ML Kit offline packs",
            color = colors.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.sp
          )
        }
        SunLangoActionIconButton(
          icon = Icons.Rounded.Refresh,
          contentDescription = "Refresh installed models",
          onClick = { viewModel.refreshModels() },
          testTag = "languages_refresh_button"
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Storage summary card
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(colors.surface)
          .border(1.dp, colors.border, RoundedCornerShape(16.dp))
          .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.accent.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Outlined.Storage,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${downloadedList.size} model${if (downloadedList.size == 1) "" else "s"} installed",
            color = colors.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
          )
          Text(
            text = if (downloadedList.isEmpty()) {
              "~0 MB used • Deleting a model keeps your history"
            } else {
              "~$approxStorageMb MB approx. • History is never deleted"
            },
            color = colors.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.sp
          )
        }
        if (isRefreshing) {
          CircularProgressIndicator(
            color = colors.accent,
            strokeWidth = 2.dp,
            modifier = Modifier.size(18.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = {
          Text(
            "Search languages…",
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
          .testTag("languages_search_input")
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Filter chips: All / Downloaded / Available
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("all" to "All", "downloaded" to "Downloaded", "available" to "Available").forEach { (key, label) ->
          val selected = filterTab == key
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
              .clickable { filterTab = key }
              .padding(horizontal = 14.dp, vertical = 8.dp)
              .testTag("languages_filter_$key")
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
      }

      Spacer(modifier = Modifier.height(14.dp))

      LazyColumn(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 120.dp)
      ) {
        if (downloadedSection.isNotEmpty()) {
          item {
            Text(
              text = "DOWNLOADED MODELS",
              color = colors.textDim,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 11.sp,
              letterSpacing = 0.6.sp,
              modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
            )
          }
          items(downloadedSection, key = { "dl_${it.language.code}" }) { item ->
            LanguageModelRow(
              state = item,
              onDownload = { viewModel.downloadModel(item.language.code) },
              onRequestDelete = { pendingDelete = item }
            )
          }
        }

        if (otherSection.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "AVAILABLE LANGUAGES",
              color = colors.textDim,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 11.sp,
              letterSpacing = 0.6.sp,
              modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
            )
          }
          items(otherSection, key = { "av_${it.language.code}" }) { item ->
            LanguageModelRow(
              state = item,
              onDownload = { viewModel.downloadModel(item.language.code) },
              onRequestDelete = { pendingDelete = item }
            )
          }
        }
      }
    }
  }

  pendingDelete?.let { target ->
    SunLangoConfirmDialog(
      title = "Delete ${target.language.name} model?",
      message = "This removes the offline ML Kit language pack (~${target.language.approxSizeMb} MB) from your device. Your translation history and favorites will not be deleted.",
      confirmLabel = "Delete model",
      isDestructive = true,
      onConfirm = {
        pendingDelete = null
        viewModel.deleteModel(target.language.code)
      },
      onDismiss = { pendingDelete = null }
    )
  }

  modelError?.let { msg ->
    SunLangoErrorDialog(
      title = "Model operation issue",
      message = msg,
      onDismiss = { viewModel.clearModelError() }
    )
  }
}

@Composable
private fun LanguageModelRow(
  state: LanguageModelState,
  onDownload: () -> Unit,
  onRequestDelete: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val statusLabel = when (state.status) {
    ModelStatus.NOT_DOWNLOADED -> "Not Downloaded · ~${state.language.approxSizeMb} MB"
    ModelStatus.DOWNLOADING -> "Downloading…"
    ModelStatus.DOWNLOADED -> "Downloaded · ~${state.language.approxSizeMb} MB"
    ModelStatus.DELETING -> "Deleting…"
    ModelStatus.FAILED -> "Failed"
    ModelStatus.UNSUPPORTED -> "Unsupported offline (Online only)"
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(colors.surface)
      .border(1.dp, colors.border, RoundedCornerShape(16.dp))
      .padding(horizontal = 16.dp, vertical = 14.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = state.language.name,
          color = colors.textPrimary,
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = "${state.language.nativeName} · $statusLabel",
          color = when (state.status) {
            ModelStatus.DOWNLOADED -> colors.success
            ModelStatus.FAILED -> colors.danger
            ModelStatus.UNSUPPORTED -> colors.textFaint
            else -> colors.textMuted
          },
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 12.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Spacer(modifier = Modifier.width(10.dp))

      when (state.status) {
        ModelStatus.DOWNLOADED -> {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.CloudDone,
              contentDescription = "Downloaded",
              tint = colors.success,
              modifier = Modifier.size(18.dp)
            )
            IconButton(
              onClick = onRequestDelete,
              modifier = Modifier.testTag("delete_model_${state.language.code}")
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Delete ${state.language.name} model",
                tint = colors.danger,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
        ModelStatus.DOWNLOADING, ModelStatus.DELETING -> {
          CircularProgressIndicator(
            color = colors.accent,
            strokeWidth = 2.dp,
            modifier = Modifier.size(22.dp)
          )
        }
        ModelStatus.FAILED -> {
          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(colors.danger.copy(alpha = 0.14f))
              .clickable(onClick = onDownload)
              .padding(horizontal = 12.dp, vertical = 8.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = colors.danger,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Retry",
                color = colors.danger,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
              )
            }
          }
        }
        ModelStatus.NOT_DOWNLOADED -> {
          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(colors.accent.copy(alpha = 0.14f))
              .clickable(onClick = onDownload)
              .padding(horizontal = 14.dp, vertical = 8.dp)
              .testTag("download_model_${state.language.code}")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.CloudDownload,
                contentDescription = "Download ${state.language.name}",
                tint = colors.accent,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Download",
                color = colors.accent,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
              )
            }
          }
        }
        ModelStatus.UNSUPPORTED -> {
          Icon(
            imageVector = Icons.Rounded.WifiOff,
            contentDescription = "Online only",
            tint = colors.textFaint,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }

    if (state.status == ModelStatus.DOWNLOADING) {
      Spacer(modifier = Modifier.height(10.dp))
      LinearProgressIndicator(
        progress = { state.progress },
        color = colors.accent,
        trackColor = colors.border,
        modifier = Modifier
          .fillMaxWidth()
          .height(3.dp)
          .clip(CircleShape)
      )
    }

    if (state.status == ModelStatus.FAILED && !state.errorMessage.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = state.errorMessage,
        color = colors.danger,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 11.sp
      )
    }
  }
}
