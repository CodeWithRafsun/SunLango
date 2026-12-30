package com.example.ui.screens.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FontSizeScale
import com.example.data.model.SupportedLanguages
import com.example.data.model.ThemeMode
import com.example.data.model.TranslationMode
import com.example.ui.SunLangoViewModel
import com.example.ui.components.LanguageSelectorSheet
import com.example.ui.components.SunLangoConfirmDialog
import com.example.ui.components.SunLangoRowDivider
import com.example.ui.components.SunLangoSettingsRow
import com.example.ui.components.SunLangoSettingsSection
import com.example.ui.components.SunLangoSubScreenHeader
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults
import java.io.File

@Composable
fun TranslationSettingsScreen(
  viewModel: SunLangoViewModel,
  onBack: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val downloadedCodes by viewModel.downloadedLanguageCodes.collectAsStateWithLifecycle()
  var picker by remember { mutableStateOf<String?>(null) }

  Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
    SunLangoSubScreenHeader(title = "Translation", onBack = onBack)
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
      SunLangoSettingsSection(title = "ENGINE MODE") {
        TranslationMode.entries.forEachIndexed { idx, mode ->
          if (idx > 0) SunLangoRowDivider()
          SunLangoSettingsRow(
            title = mode.label,
            subtitle = mode.description,
            leadingIcon = when (mode) {
              TranslationMode.AUTOMATIC -> Icons.Outlined.AutoAwesome
              TranslationMode.ONLINE -> Icons.Outlined.Public
              TranslationMode.OFFLINE -> Icons.Outlined.OfflineBolt
            },
            onClick = { viewModel.setTranslationMode(mode) },
            trailing = {
              if (prefs.translationMode == mode) {
                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = colors.accent)
              }
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      SunLangoSettingsSection(title = "DEFAULT LANGUAGES") {
        SunLangoSettingsRow(
          title = "App language",
          value = SupportedLanguages.findByCode(prefs.appLanguage).name,
          onClick = { picker = "app" }
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Default source language",
          value = SupportedLanguages.findByCode(prefs.defaultSourceLang).name,
          onClick = { picker = "source" }
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Default target language",
          value = SupportedLanguages.findByCode(prefs.defaultTargetLang).name,
          onClick = { picker = "target" }
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      SunLangoSettingsSection(title = "BEHAVIOR") {
        SunLangoSettingsRow(
          title = "Automatic language detection",
          subtitle = "Detect source text language automatically",
          trailing = {
            Switch(
              checked = prefs.autoDetectLanguage,
              onCheckedChange = viewModel::setAutoDetectLanguage,
              colors = sunSwitchColors()
            )
          }
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Auto-save translation history",
          subtitle = "Store completed translations locally in Room",
          trailing = {
            Switch(
              checked = prefs.autoSaveHistory,
              onCheckedChange = viewModel::setAutoSaveHistory,
              colors = sunSwitchColors()
            )
          }
        )
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  when (picker) {
    "app" -> LanguageSelectorSheet(
      title = "App language",
      selectedCode = prefs.appLanguage,
      languages = SupportedLanguages.APP_UI_LANGUAGES,
      downloadedCodes = downloadedCodes,
      onSelect = { viewModel.setAppLanguage(it.code) },
      onDismiss = { picker = null }
    )
    "source" -> LanguageSelectorSheet(
      title = "Default source",
      selectedCode = prefs.defaultSourceLang,
      includeAutoDetect = true,
      downloadedCodes = downloadedCodes,
      onSelect = { viewModel.setDefaultSourceLang(it.code) },
      onDismiss = { picker = null }
    )
    "target" -> LanguageSelectorSheet(
      title = "Default target",
      selectedCode = prefs.defaultTargetLang,
      downloadedCodes = downloadedCodes,
      onSelect = { viewModel.setDefaultTargetLang(it.code) },
      onDismiss = { picker = null }
    )
  }
}

@Composable
fun OfflineSettingsScreen(
  viewModel: SunLangoViewModel,
  onBack: () -> Unit,
  onOpenLanguages: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val downloadedCodes by viewModel.downloadedLanguageCodes.collectAsStateWithLifecycle()
  val approxMb = viewModel.estimatedStorageMb()

  Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
    SunLangoSubScreenHeader(title = "Offline Translation", onBack = onBack)
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
      SunLangoSettingsSection(title = "INSTALLED MODELS") {
        SunLangoSettingsRow(
          title = "Downloaded ML Kit packs",
          subtitle = "Approximate storage used: ~$approxMb MB",
          value = "${downloadedCodes.size} installed",
          leadingIcon = Icons.Outlined.OfflineBolt,
          leadingTint = colors.success,
          onClick = onOpenLanguages
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Manage & download languages",
          subtitle = "Download new packs or delete installed ones",
          leadingIcon = Icons.Outlined.Language,
          onClick = onOpenLanguages
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      SunLangoSettingsSection(title = "DOWNLOAD PREFERENCES") {
        SunLangoSettingsRow(
          title = "Wi-Fi only downloads",
          subtitle = "Restrict ML Kit model downloads to Wi-Fi networks",
          leadingIcon = Icons.Outlined.Wifi,
          trailing = {
            Switch(
              checked = prefs.requireWifiForModels,
              onCheckedChange = viewModel::setRequireWifiForModels,
              colors = sunSwitchColors()
            )
          }
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "Deleting an offline language model frees its disk space without deleting your saved translation history or favorites.",
        color = colors.textMuted,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        modifier = Modifier.padding(horizontal = 6.dp)
      )
    }
  }
}

@Composable
fun AppearanceSettingsScreen(
  viewModel: SunLangoViewModel,
  onBack: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()

  Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
    SunLangoSubScreenHeader(title = "Appearance", onBack = onBack)
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
      SunLangoSettingsSection(title = "THEME") {
        ThemeMode.entries.forEachIndexed { idx, mode ->
          if (idx > 0) SunLangoRowDivider()
          SunLangoSettingsRow(
            title = mode.label,
            subtitle = when (mode) {
              ThemeMode.DARK -> "Pure black + orange signature theme"
              ThemeMode.LIGHT -> "Warm paper light theme"
              ThemeMode.SYSTEM -> "Follow Android system setting"
            },
            onClick = { viewModel.setThemeMode(mode) },
            trailing = {
              if (prefs.themeMode == mode) {
                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = colors.accent)
              }
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      SunLangoSettingsSection(title = "COLOR & FONT") {
        SunLangoSettingsRow(
          title = "Dynamic colors",
          subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            "Adapt accent color to your wallpaper (Android 12+)"
          } else {
            "Requires Android 12 or higher"
          },
          trailing = {
            Switch(
              checked = prefs.dynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
              onCheckedChange = viewModel::setDynamicColors,
              enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
              colors = sunSwitchColors()
            )
          }
        )
        SunLangoRowDivider()
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
          Text(
            text = "Font size",
            color = colors.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FontSizeScale.entries.forEach { scale ->
              val selected = prefs.fontSizeScale == scale
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (selected) colors.accent else colors.surfaceChip)
                  .clickable { viewModel.setFontSizeScale(scale) }
                  .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = scale.label,
                  color = if (selected) Color.White else colors.textMuted,
                  fontFamily = PlusJakartaSansFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 13.sp
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      SunLangoSettingsSection(title = "MOTION") {
        SunLangoSettingsRow(
          title = "Animations & mascot motion",
          subtitle = "Enable smooth transitions, blinking, and breathing",
          trailing = {
            Switch(
              checked = prefs.animationsEnabled,
              onCheckedChange = viewModel::setAnimationsEnabled,
              colors = sunSwitchColors()
            )
          }
        )
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun VoiceSettingsScreen(
  viewModel: SunLangoViewModel,
  onBack: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val voices by viewModel.availableVoices.collectAsStateWithLifecycle()
  var showSpeechLangPicker by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
    SunLangoSubScreenHeader(title = "Voice & Speech", onBack = onBack)
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
      SunLangoSettingsSection(title = "TEXT-TO-SPEECH") {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Speech speed",
              color = colors.textPrimary,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 15.sp,
              modifier = Modifier.weight(1f)
            )
            Text(
              text = String.format("%.2fx", prefs.ttsSpeed),
              color = colors.accent,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp
            )
          }
          Slider(
            value = prefs.ttsSpeed,
            onValueChange = viewModel::setTtsSpeed,
            valueRange = 0.5f..2.0f,
            colors = SliderDefaults.colors(
              thumbColor = colors.accent,
              activeTrackColor = colors.accent,
              inactiveTrackColor = colors.border
            )
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Speech pitch",
              color = colors.textPrimary,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 15.sp,
              modifier = Modifier.weight(1f)
            )
            Text(
              text = String.format("%.2fx", prefs.ttsPitch),
              color = colors.accent,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp
            )
          }
          Slider(
            value = prefs.ttsPitch,
            onValueChange = viewModel::setTtsPitch,
            valueRange = 0.5f..2.0f,
            colors = SliderDefaults.colors(
              thumbColor = colors.accent,
              activeTrackColor = colors.accent,
              inactiveTrackColor = colors.border
            )
          )
        }
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Speech & recognition language",
          value = SupportedLanguages.findByCode(prefs.speechLanguage).name,
          onClick = { showSpeechLangPicker = true }
        )
        SunLangoRowDivider()
        Box(modifier = Modifier.padding(16.dp)) {
          Button(
            onClick = {
              viewModel.speakText("Hello! This is SunLango by CodeSun.", prefs.speechLanguage)
            },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(48.dp)
          ) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Test Voice", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.SemiBold)
          }
        }
      }

      if (voices.isNotEmpty()) {
        Spacer(modifier = Modifier.height(18.dp))
        SunLangoSettingsSection(title = "INSTALLED VOICES") {
          SunLangoSettingsRow(
            title = "System default voice",
            onClick = { viewModel.setTtsVoiceName("") },
            trailing = {
              if (prefs.ttsVoiceName.isBlank()) {
                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = colors.accent)
              }
            }
          )
          voices.take(12).forEach { voice ->
            SunLangoRowDivider()
            SunLangoSettingsRow(
              title = voice.displayLabel,
              subtitle = voice.name,
              onClick = { viewModel.setTtsVoiceName(voice.name) },
              trailing = {
                if (prefs.ttsVoiceName == voice.name) {
                  Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = colors.accent)
                }
              }
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showSpeechLangPicker) {
    LanguageSelectorSheet(
      title = "Speech language",
      selectedCode = prefs.speechLanguage,
      includeAutoDetect = true,
      onSelect = { viewModel.setSpeechLanguage(it.code) },
      onDismiss = { showSpeechLangPicker = false }
    )
  }
}

@Composable
fun StorageSettingsScreen(
  viewModel: SunLangoViewModel,
  onBack: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenFavorites: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val context = LocalContext.current
  val historyCount by viewModel.historyCount.collectAsStateWithLifecycle()
  val favoriteCount by viewModel.favoriteCount.collectAsStateWithLifecycle()
  var showClearAllConfirm by remember { mutableStateOf(false) }
  var showClearNonFavConfirm by remember { mutableStateOf(false) }
  var showResetPrefsConfirm by remember { mutableStateOf(false) }

  val cacheBytes = remember {
    fun dirSize(dir: File?): Long {
      if (dir == null || !dir.exists()) return 0L
      return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }
    dirSize(context.cacheDir)
  }
  val cacheKb = (cacheBytes / 1024L).coerceAtLeast(0L)

  Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
    SunLangoSubScreenHeader(title = "History & Storage", onBack = onBack)
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
      SunLangoSettingsSection(title = "LOCAL DATA") {
        SunLangoSettingsRow(
          title = "Translation history",
          subtitle = "Stored privately in local Room database",
          value = "$historyCount",
          onClick = onOpenHistory
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Saved favorites",
          subtitle = "View and manage starred translations",
          value = "$favoriteCount",
          onClick = onOpenFavorites
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      SunLangoSettingsSection(title = "MAINTENANCE") {
        SunLangoSettingsRow(
          title = "Clear temporary cache",
          subtitle = "Current app cache: ${cacheKb} KB",
          leadingIcon = Icons.Outlined.CleaningServices,
          onClick = {
            runCatching { context.cacheDir.deleteRecursively() }
            viewModel.showToast("Temporary cache cleared")
          }
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Clear non-favorite history",
          subtitle = "Keep starred favorites, remove everything else",
          leadingIcon = Icons.Outlined.DeleteOutline,
          leadingTint = colors.accent,
          onClick = { showClearNonFavConfirm = true }
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Clear all history",
          subtitle = "Permanently deletes all local entries & favorites",
          leadingIcon = Icons.Outlined.DeleteOutline,
          leadingTint = colors.danger,
          onClick = { showClearAllConfirm = true }
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Reset preferences",
          subtitle = "Restore default languages, theme & voice settings",
          leadingIcon = Icons.Outlined.RestartAlt,
          leadingTint = colors.danger,
          onClick = { showResetPrefsConfirm = true }
        )
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showClearNonFavConfirm) {
    SunLangoConfirmDialog(
      title = "Clear non-favorite history?",
      message = "All unstarred translations will be removed. Your favorites remain safe.",
      confirmLabel = "Clear",
      isDestructive = true,
      onConfirm = {
        showClearNonFavConfirm = false
        viewModel.clearNonFavoriteHistory()
      },
      onDismiss = { showClearNonFavConfirm = false }
    )
  }

  if (showClearAllConfirm) {
    SunLangoConfirmDialog(
      title = "Clear all history?",
      message = "This permanently deletes every translation stored on this device.",
      confirmLabel = "Clear all",
      isDestructive = true,
      onConfirm = {
        showClearAllConfirm = false
        viewModel.clearAllHistory()
      },
      onDismiss = { showClearAllConfirm = false }
    )
  }

  if (showResetPrefsConfirm) {
    SunLangoConfirmDialog(
      title = "Reset app preferences?",
      message = "Restores theme, font size, voice settings, and default languages. History and offline models are untouched.",
      confirmLabel = "Reset",
      isDestructive = true,
      onConfirm = {
        showResetPrefsConfirm = false
        viewModel.resetAllPreferences()
      },
      onDismiss = { showResetPrefsConfirm = false }
    )
  }
}

@Composable
private fun sunSwitchColors() = SwitchDefaults.colors(
  checkedThumbColor = Color.White,
  checkedTrackColor = SunLangoThemeDefaults.colors.accent,
  uncheckedThumbColor = SunLangoThemeDefaults.colors.textMuted,
  uncheckedTrackColor = SunLangoThemeDefaults.colors.surfaceChip,
  uncheckedBorderColor = SunLangoThemeDefaults.colors.border
)
