package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.model.SupportedLanguages
import com.example.ui.SunLangoViewModel
import com.example.ui.components.SunLangoRowDivider
import com.example.ui.components.SunLangoSettingsRow
import com.example.ui.components.SunLangoSettingsSection
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults

@Composable
fun SettingsScreen(
  viewModel: SunLangoViewModel,
  onOpenTranslationSettings: () -> Unit,
  onOpenOfflineSettings: () -> Unit,
  onOpenAppearanceSettings: () -> Unit,
  onOpenVoiceSettings: () -> Unit,
  onOpenStorageSettings: () -> Unit,
  onOpenPrivacyPolicy: () -> Unit,
  onOpenTermsOfUse: () -> Unit,
  onOpenAbout: () -> Unit,
  onOpenLicenses: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val downloadedCodes by viewModel.downloadedLanguageCodes.collectAsStateWithLifecycle()
  val historyCount by viewModel.historyCount.collectAsStateWithLifecycle()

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
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp)
        .padding(bottom = 120.dp)
    ) {
      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Settings",
        color = colors.textPrimary,
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp
      )
      Text(
        text = "Preferences, privacy & SunLango info",
        color = colors.textMuted,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 12.sp
      )

      Spacer(modifier = Modifier.height(20.dp))

      SunLangoSettingsSection(title = "TRANSLATION") {
        SunLangoSettingsRow(
          title = "Translation Settings",
          subtitle = "Engine mode, defaults, auto-detect & auto-save",
          value = prefs.translationMode.label,
          leadingIcon = Icons.Outlined.Translate,
          onClick = onOpenTranslationSettings,
          testTag = "settings_row_translation"
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Offline Translation",
          subtitle = "ML Kit models, Wi-Fi condition & storage",
          value = "${downloadedCodes.size} pack${if (downloadedCodes.size == 1) "" else "s"}",
          leadingIcon = Icons.Outlined.OfflineBolt,
          leadingTint = colors.success,
          onClick = onOpenOfflineSettings,
          testTag = "settings_row_offline"
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      SunLangoSettingsSection(title = "EXPERIENCE") {
        SunLangoSettingsRow(
          title = "Appearance",
          subtitle = "Theme, dynamic colors, font size & motion",
          value = prefs.themeMode.label,
          leadingIcon = Icons.Outlined.Palette,
          onClick = onOpenAppearanceSettings,
          testTag = "settings_row_appearance"
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Voice & Speech",
          subtitle = "TTS voice, speed, pitch & speech language",
          value = String.format("%.1fx", prefs.ttsSpeed),
          leadingIcon = Icons.Outlined.RecordVoiceOver,
          onClick = onOpenVoiceSettings,
          testTag = "settings_row_voice"
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "History & Storage",
          subtitle = "Manage local Room history, favorites & cache",
          value = "$historyCount",
          leadingIcon = Icons.Outlined.Storage,
          onClick = onOpenStorageSettings,
          testTag = "settings_row_storage"
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      SunLangoSettingsSection(title = "PRIVACY & SECURITY") {
        SunLangoSettingsRow(
          title = "Privacy Policy",
          subtitle = "Data handling, online disclosure & permissions",
          leadingIcon = Icons.Outlined.PrivacyTip,
          onClick = onOpenPrivacyPolicy,
          testTag = "settings_row_privacy"
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Terms of Use",
          subtitle = "Conditions for using SunLango",
          leadingIcon = Icons.Outlined.Description,
          onClick = onOpenTermsOfUse,
          testTag = "settings_row_terms"
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Replay Onboarding",
          subtitle = "Walk through first-launch setup again",
          value = SupportedLanguages.findByCode(prefs.appLanguage).code.uppercase(),
          leadingIcon = Icons.Outlined.RestartAlt,
          onClick = { viewModel.resetOnboarding() },
          testTag = "settings_row_replay_onboarding"
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      SunLangoSettingsSection(title = "ABOUT SUNLANGO") {
        SunLangoSettingsRow(
          title = "About & Developer Credits",
          subtitle = "CodeSun • Mahedi Hasan Rafsun",
          value = "v${BuildConfig.VERSION_NAME}",
          leadingIcon = Icons.Outlined.Info,
          onClick = onOpenAbout,
          testTag = "settings_row_about"
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Open-Source Licenses",
          subtitle = "Third-party libraries and acknowledgements",
          leadingIcon = Icons.AutoMirrored.Outlined.Article,
          onClick = onOpenLicenses,
          testTag = "settings_row_licenses"
        )
      }
    }
  }
}
