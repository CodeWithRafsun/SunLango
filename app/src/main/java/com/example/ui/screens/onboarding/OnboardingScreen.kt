package com.example.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.LanguageModelState
import com.example.data.model.ModelStatus
import com.example.data.model.SupportedLanguages
import com.example.data.model.TranslationMode
import com.example.ui.SunLangoViewModel
import com.example.ui.components.LanguageSelectorSheet
import com.example.ui.components.LargeWelcomeMascot
import com.example.ui.components.PaperStickerHeadline
import com.example.ui.components.SunLangoRowDivider
import com.example.ui.components.SunLangoSettingsRow
import com.example.ui.components.SunLangoSettingsSection
import com.example.ui.theme.KalamFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.SunBlack
import com.example.ui.theme.SunLangoThemeDefaults
import com.example.ui.theme.SunOrange
import com.example.ui.theme.SunWhite

@Composable
fun OnboardingScreen(
  viewModel: SunLangoViewModel,
  onOpenPrivacyPolicy: () -> Unit,
  onOpenTermsOfUse: () -> Unit,
  onFinished: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val animationsEnabled = SunLangoThemeDefaults.animationsEnabled
  var step by remember { mutableIntStateOf(0) } // 0..4

  BackHandler(enabled = step > 0) {
    step -= 1
  }

  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val modelStates by viewModel.modelStates.collectAsStateWithLifecycle()
  val downloadedCodes by viewModel.downloadedLanguageCodes.collectAsStateWithLifecycle()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.bg)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 560.dp)
        .align(Alignment.Center)
    ) {
      // Progress indicator on steps 1..4
      if (step > 0) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(colors.surfaceIcon)
              .border(1.dp, colors.border, RoundedCornerShape(14.dp))
              .clickable { step -= 1 }
              .testTag("onboarding_back_button"),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Previous step",
              tint = colors.textPrimary,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(16.dp))
          Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            for (i in 1..4) {
              val active = i <= step
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(4.dp)
                  .clip(CircleShape)
                  .background(if (active) colors.accent else colors.border)
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "$step/4",
            color = colors.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
          )
        }
      }

      AnimatedContent(
        targetState = step,
        transitionSpec = {
          if (!animationsEnabled) {
            fadeIn() togetherWith fadeOut()
          } else if (targetState > initialState) {
            (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
              (slideOutHorizontally { -it / 3 } + fadeOut())
          } else {
            (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
              (slideOutHorizontally { it / 3 } + fadeOut())
          }
        },
        modifier = Modifier.weight(1f),
        label = "onboardingStep"
      ) { currentStep ->
        when (currentStep) {
          0 -> WelcomeStep(onGetStarted = { step = 1 })
          1 -> PreferencesStep(
            appLanguage = prefs.appLanguage,
            sourceLang = prefs.defaultSourceLang,
            targetLang = prefs.defaultTargetLang,
            mode = prefs.translationMode,
            downloadedCodes = downloadedCodes,
            onAppLanguageChange = viewModel::setAppLanguage,
            onSourceLangChange = viewModel::setDefaultSourceLang,
            onTargetLangChange = viewModel::setDefaultTargetLang,
            onModeChange = viewModel::setTranslationMode,
            onContinue = { step = 2 }
          )
          2 -> OfflineModelsStep(
            modelStates = modelStates,
            onDownload = viewModel::downloadModel,
            onContinue = { step = 3 },
            onSkip = { step = 3 }
          )
          3 -> PrivacyStep(
            onOpenPrivacyPolicy = onOpenPrivacyPolicy,
            onOpenTermsOfUse = onOpenTermsOfUse,
            onContinue = { step = 4 }
          )
          else -> CompleteStep(
            sourceLang = prefs.defaultSourceLang,
            targetLang = prefs.defaultTargetLang,
            mode = prefs.translationMode,
            downloadedCount = downloadedCodes.size,
            onFinish = {
              viewModel.completeOnboarding()
              onFinished()
            }
          )
        }
      }
    }
  }
}

@Composable
private fun WelcomeStep(onGetStarted: () -> Unit) {
  val colors = SunLangoThemeDefaults.colors

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.bg)
  ) {
    // Large scalloped living mascot anchored at bottom (design.md §5a & §6)
    LargeWelcomeMascot(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(420.dp)
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 24.dp),
      horizontalAlignment = Alignment.Start
    ) {
      Spacer(modifier = Modifier.height(16.dp))

      // App language / brand badge
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(SunOrange)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "SunLango • by CodeSun",
          color = colors.textMuted,
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium
        )
      }

      Spacer(modifier = Modifier.height(22.dp))

      // Paper-sticker headline matching design.md §6
      PaperStickerHeadline(
        topText = "SunLango",
        bottomText = "everywhere"
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Two staggered handwritten Kalam subtitle lines
      Text(
        text = "Translate cleanly",
        color = colors.textFaint.let { if (colors.isDark) Color(0xFFA0A0A0) else it },
        fontFamily = KalamFontFamily,
        fontSize = 19.sp,
        modifier = Modifier.padding(start = 8.dp)
      )
      Text(
        text = "online or privately on-device.",
        color = colors.textFaint.let { if (colors.isDark) Color(0xFF8C8C8C) else it },
        fontFamily = KalamFontFamily,
        fontSize = 19.sp,
        modifier = Modifier.padding(start = 48.dp)
      )

      Spacer(modifier = Modifier.weight(1f))

      // White pill CTA from design.md §6
      Button(
        onClick = onGetStarted,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (colors.isDark) SunWhite else SunBlack,
          contentColor = if (colors.isDark) SunBlack else SunWhite
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(60.dp)
          .testTag("onboarding_get_started")
      ) {
        Text(
          text = "Get Started",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 16.sp
        )
      }

      Spacer(modifier = Modifier.height(28.dp))
    }
  }
}

@Composable
private fun PreferencesStep(
  appLanguage: String,
  sourceLang: String,
  targetLang: String,
  mode: TranslationMode,
  downloadedCodes: Set<String>,
  onAppLanguageChange: (String) -> Unit,
  onSourceLangChange: (String) -> Unit,
  onTargetLangChange: (String) -> Unit,
  onModeChange: (TranslationMode) -> Unit,
  onContinue: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  var activePicker by remember { mutableStateOf<String?>(null) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .navigationBarsPadding()
      .padding(horizontal = 24.dp)
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
    ) {
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = "Your preferences",
        color = colors.textPrimary,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Set your default languages and how SunLango chooses between online and offline engines.",
        color = colors.textMuted,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp
      )

      Spacer(modifier = Modifier.height(24.dp))

      SunLangoSettingsSection(title = "LANGUAGES") {
        SunLangoSettingsRow(
          title = "App language",
          value = SupportedLanguages.findByCode(appLanguage).name,
          onClick = { activePicker = "app" },
          testTag = "onboarding_app_lang_row"
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Default source",
          value = SupportedLanguages.findByCode(sourceLang).name,
          onClick = { activePicker = "source" },
          testTag = "onboarding_source_lang_row"
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Default target",
          value = SupportedLanguages.findByCode(targetLang).name,
          onClick = { activePicker = "target" },
          testTag = "onboarding_target_lang_row"
        )
      }

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text = "TRANSLATION MODE",
        color = colors.textDim,
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 0.6.sp,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
      )

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TranslationMode.entries.forEach { item ->
          val selected = item == mode
          val icon = when (item) {
            TranslationMode.AUTOMATIC -> Icons.Rounded.AutoAwesome
            TranslationMode.ONLINE -> Icons.Outlined.Public
            TranslationMode.OFFLINE -> Icons.Outlined.OfflineBolt
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(if (selected) colors.accent.copy(alpha = 0.14f) else colors.surface)
              .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) colors.accent else colors.border,
                shape = RoundedCornerShape(16.dp)
              )
              .clickable { onModeChange(item) }
              .padding(16.dp)
              .testTag("onboarding_mode_${item.name.lowercase()}"),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = if (selected) colors.accent else colors.textMuted,
              modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = item.label,
                color = colors.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
              )
              Text(
                text = item.description,
                color = colors.textMuted,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp
              )
            }
            if (selected) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Selected",
                tint = colors.accent,
                modifier = Modifier.size(22.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }

    Button(
      onClick = onContinue,
      shape = CircleShape,
      colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .testTag("onboarding_step1_continue")
    ) {
      Text(
        text = "Continue",
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
      )
    }
    Spacer(modifier = Modifier.height(20.dp))
  }

  when (activePicker) {
    "app" -> LanguageSelectorSheet(
      title = "App language",
      selectedCode = appLanguage,
      languages = SupportedLanguages.APP_UI_LANGUAGES,
      downloadedCodes = downloadedCodes,
      onSelect = { onAppLanguageChange(it.code) },
      onDismiss = { activePicker = null }
    )
    "source" -> LanguageSelectorSheet(
      title = "Default source language",
      selectedCode = sourceLang,
      includeAutoDetect = true,
      downloadedCodes = downloadedCodes,
      onSelect = { onSourceLangChange(it.code) },
      onDismiss = { activePicker = null }
    )
    "target" -> LanguageSelectorSheet(
      title = "Default target language",
      selectedCode = targetLang,
      downloadedCodes = downloadedCodes,
      onSelect = { onTargetLangChange(it.code) },
      onDismiss = { activePicker = null }
    )
  }
}

@Composable
private fun OfflineModelsStep(
  modelStates: List<LanguageModelState>,
  onDownload: (String) -> Unit,
  onContinue: () -> Unit,
  onSkip: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val offlineModels = remember(modelStates) {
    modelStates.filter { it.language.isOfflineSupported }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .navigationBarsPadding()
      .padding(horizontal = 24.dp)
  ) {
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = "Offline packs",
      color = colors.textPrimary,
      fontFamily = PoppinsFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 30.sp
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = "Download only the Google ML Kit language packs you need. Each model uses roughly 28–38 MB of device storage. Nothing downloads automatically.",
      color = colors.textMuted,
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 14.sp,
      lineHeight = 20.sp
    )

    Spacer(modifier = Modifier.height(16.dp))

    LazyColumn(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      items(offlineModels.take(18), key = { it.language.code }) { item ->
        OnboardingModelRow(state = item, onDownload = { onDownload(item.language.code) })
      }
      item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Button(
      onClick = onContinue,
      shape = CircleShape,
      colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("onboarding_offline_continue")
    ) {
      Text(
        text = "Continue",
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
      )
    }

    TextButton(
      onClick = onSkip,
      modifier = Modifier
        .align(Alignment.CenterHorizontally)
        .padding(vertical = 4.dp)
        .testTag("onboarding_offline_skip")
    ) {
      Text(
        text = "Skip for now",
        color = colors.textMuted,
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
  }
}

@Composable
private fun OnboardingModelRow(
  state: LanguageModelState,
  onDownload: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(colors.surface)
      .border(1.dp, colors.border, RoundedCornerShape(14.dp))
      .padding(horizontal = 14.dp, vertical = 12.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = state.language.name,
          color = colors.textPrimary,
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 15.sp
        )
        Text(
          text = "${state.language.nativeName} · ~${state.language.approxSizeMb} MB",
          color = colors.textMuted,
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 12.sp
        )
      }
      when (state.status) {
        ModelStatus.DOWNLOADED -> {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.CloudDone,
              contentDescription = "Downloaded",
              tint = colors.success,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Installed",
              color = colors.success,
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
        ModelStatus.DOWNLOADING -> {
          CircularProgressIndicator(
            color = colors.accent,
            strokeWidth = 2.dp,
            modifier = Modifier.size(22.dp)
          )
        }
        ModelStatus.FAILED -> {
          TextButton(onClick = onDownload) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = colors.danger, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Retry", color = colors.danger, fontFamily = PlusJakartaSansFontFamily, fontSize = 13.sp)
          }
        }
        ModelStatus.NOT_DOWNLOADED -> {
          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(colors.accent.copy(alpha = 0.14f))
              .clickable(onClick = onDownload)
              .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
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
                text = "Get",
                color = colors.accent,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
              )
            }
          }
        }
        ModelStatus.DELETING, ModelStatus.UNSUPPORTED -> {
          Icon(
            imageVector = if (state.status == ModelStatus.DELETING) Icons.Outlined.DeleteOutline else Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = colors.textDim,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
    if (state.status == ModelStatus.DOWNLOADING) {
      Spacer(modifier = Modifier.height(8.dp))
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

@Composable
private fun PrivacyStep(
  onOpenPrivacyPolicy: () -> Unit,
  onOpenTermsOfUse: () -> Unit,
  onContinue: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors

  Column(
    modifier = Modifier
      .fillMaxSize()
      .navigationBarsPadding()
      .padding(horizontal = 24.dp)
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
    ) {
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = "Your privacy",
        color = colors.textPrimary,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "SunLango is built without accounts or cloud history tracking. Here is exactly how your text is handled:",
        color = colors.textMuted,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp
      )

      Spacer(modifier = Modifier.height(22.dp))

      PrivacyPointCard(
        icon = Icons.Outlined.OfflineBolt,
        title = "On-device offline translation",
        body = "After you download a Google ML Kit language pack, offline translations are processed entirely on your device."
      )
      Spacer(modifier = Modifier.height(12.dp))
      PrivacyPointCard(
        icon = Icons.Outlined.Public,
        title = "Online translation disclosure",
        body = "Online translations send submitted text to Google's translation service through a Googletrans-compatible unofficial interface."
      )
      Spacer(modifier = Modifier.height(12.dp))
      PrivacyPointCard(
        icon = Icons.Outlined.Storage,
        title = "Local Room history",
        body = "Your history and favorites are stored locally on this device. You can pause auto-saving or delete entries anytime."
      )
      Spacer(modifier = Modifier.height(12.dp))
      PrivacyPointCard(
        icon = Icons.Outlined.Lock,
        title = "No account required",
        body = "No registration, sign-in, or personal profile is needed to use SunLango."
      )

      Spacer(modifier = Modifier.height(20.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        TextButton(
          onClick = onOpenPrivacyPolicy,
          modifier = Modifier.testTag("onboarding_privacy_policy_link")
        ) {
          Text(
            text = "Privacy Policy",
            color = colors.accent,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold
          )
        }
        TextButton(
          onClick = onOpenTermsOfUse,
          modifier = Modifier.testTag("onboarding_terms_link")
        ) {
          Text(
            text = "Terms of Use",
            color = colors.accent,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }

    Button(
      onClick = onContinue,
      shape = CircleShape,
      colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .testTag("onboarding_privacy_continue")
    ) {
      Text(
        text = "Continue",
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
      )
    }
    Spacer(modifier = Modifier.height(20.dp))
  }
}

@Composable
private fun PrivacyPointCard(
  icon: ImageVector,
  title: String,
  body: String
) {
  val colors = SunLangoThemeDefaults.colors
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(colors.surface)
      .border(1.dp, colors.border, RoundedCornerShape(16.dp))
      .padding(16.dp),
    verticalAlignment = Alignment.Top
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(colors.accent.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = colors.accent,
        modifier = Modifier.size(20.dp)
      )
    }
    Spacer(modifier = Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        color = colors.textPrimary,
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = body,
        color = colors.textMuted,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 13.sp,
        lineHeight = 18.sp
      )
    }
  }
}

@Composable
private fun CompleteStep(
  sourceLang: String,
  targetLang: String,
  mode: TranslationMode,
  downloadedCount: Int,
  onFinish: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val sourceName = SupportedLanguages.findByCode(sourceLang).name
  val targetName = SupportedLanguages.findByCode(targetLang).name

  Box(modifier = Modifier.fillMaxSize()) {
    LargeWelcomeMascot(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(340.dp)
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .navigationBarsPadding()
        .padding(horizontal = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(modifier = Modifier.height(24.dp))
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(colors.accent),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Rounded.Check,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(34.dp)
        )
      }
      Spacer(modifier = Modifier.height(18.dp))
      Text(
        text = "You're all set!",
        color = colors.textPrimary,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        textAlign = TextAlign.Center
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "$sourceName → $targetName · ${mode.label} mode\n$downloadedCount offline language model${if (downloadedCount == 1) "" else "s"} installed",
        color = colors.textMuted,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.weight(1f))

      Button(
        onClick = onFinish,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (colors.isDark) SunWhite else SunBlack,
          contentColor = if (colors.isDark) SunBlack else SunWhite
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(60.dp)
          .testTag("onboarding_finish_button")
      ) {
        Text(
          text = "Start Translating",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 16.sp
        )
      }
      Spacer(modifier = Modifier.height(28.dp))
    }
  }
}
