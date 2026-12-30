package com.example.ui.screens.translate

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SupportedLanguages
import com.example.data.model.TranslationEngine
import com.example.data.model.TranslationMode
import com.example.ui.SunLangoViewModel
import com.example.ui.components.LanguageSelectorSheet
import com.example.ui.components.SmallPeekingMascot
import com.example.ui.components.SunLangoPocketCard
import com.example.ui.components.SunLangoSystemUtils
import com.example.ui.components.SunSparkleIcon
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults
import java.util.Locale

@Composable
fun TranslateScreen(
  viewModel: SunLangoViewModel,
  onOpenSettings: () -> Unit,
  onOpenLanguages: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val context = LocalContext.current
  val state by viewModel.translateState.collectAsStateWithLifecycle()
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val downloadedCodes by viewModel.downloadedLanguageCodes.collectAsStateWithLifecycle()

  var isInputFocused by remember { mutableStateOf(false) }
  var pickingSource by remember { mutableStateOf(false) }
  var pickingTarget by remember { mutableStateOf(false) }
  var sparkleRotation by remember { mutableFloatStateOf(0f) }
  val animatedSparkleRot by animateFloatAsState(
    targetValue = sparkleRotation,
    animationSpec = tween(400),
    label = "sparkleSpin"
  )

  val speechLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
    if (result.resultCode == Activity.RESULT_OK) {
      val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
      val best = spoken?.firstOrNull()
      if (!best.isNullOrBlank()) {
        viewModel.onSourceTextChange(best)
      }
    }
  }

  val sourceInfo = SupportedLanguages.findByCode(state.sourceLang)
  val targetInfo = SupportedLanguages.findByCode(state.targetLang)
  val detectedInfo = state.detectedLangCode?.let { SupportedLanguages.findByCode(it) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.bg)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .align(Alignment.TopCenter)
        .statusBarsPadding()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp)
        .padding(bottom = 120.dp)
    ) {
      Spacer(modifier = Modifier.height(10.dp))

      // Top Header matching design.md §7
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "SunLango",
            color = colors.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp
          )
          Text(
            text = when (prefs.translationMode) {
              TranslationMode.AUTOMATIC -> "Auto • Online + ML Kit"
              TranslationMode.ONLINE -> "Online • Googletrans"
              TranslationMode.OFFLINE -> "Offline • On-Device ML Kit"
            },
            color = colors.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.sp
          )
        }

        // Mode toggle sparkle button (signature design.md header button)
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceIcon)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .clickable {
              sparkleRotation += 180f
              val nextMode = when (prefs.translationMode) {
                TranslationMode.AUTOMATIC -> TranslationMode.OFFLINE
                TranslationMode.OFFLINE -> TranslationMode.ONLINE
                TranslationMode.ONLINE -> TranslationMode.AUTOMATIC
              }
              viewModel.setTranslationMode(nextMode)
              viewModel.showToast("Mode: ${nextMode.label}")
            }
            .testTag("translate_mode_sparkle_button"),
          contentAlignment = Alignment.Center
        ) {
          SunSparkleIcon(
            color = colors.accent,
            modifier = Modifier
              .size(22.dp)
              .rotate(animatedSparkleRot)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Mode selector chips
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        TranslationMode.entries.forEach { mode ->
          val selected = prefs.translationMode == mode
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
              .clickable { viewModel.setTranslationMode(mode) }
              .padding(horizontal = 14.dp, vertical = 9.dp)
              .testTag("mode_chip_${mode.name.lowercase()}"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = mode.label,
              color = if (selected) {
                if (colors.isDark) Color.Black else Color.White
              } else {
                colors.textMuted
              },
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 13.sp
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Peeking scalloped mascot perched behind the input card (design.md §5b)
      Box(modifier = Modifier.fillMaxWidth()) {
        SmallPeekingMascot(
          lookingRight = isInputFocused || state.sourceText.isNotBlank(),
          blinkTrigger = state.mascotBlinkTrigger,
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 0.dp)
        )

        // Source text input card overlapping the mascot's lower edge
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface)
            .border(
              width = if (isInputFocused) 1.5.dp else 1.dp,
              color = if (isInputFocused) colors.accent else colors.border,
              shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
          // Language selector bar inside top of card
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            LanguagePill(
              label = if (state.sourceLang == "auto" && detectedInfo != null) {
                "${detectedInfo.name} (Auto)"
              } else {
                sourceInfo.name
              },
              isOfflineReady = state.sourceLang != "auto" && state.sourceLang in downloadedCodes,
              onClick = { pickingSource = true },
              modifier = Modifier
                .weight(1f)
                .testTag("source_language_button")
            )

            IconButton(
              onClick = { viewModel.swapLanguages() },
              modifier = Modifier.testTag("swap_languages_button")
            ) {
              Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = "Swap languages",
                tint = colors.accent,
                modifier = Modifier.size(22.dp)
              )
            }

            LanguagePill(
              label = targetInfo.name,
              isOfflineReady = state.targetLang in downloadedCodes,
              onClick = { pickingTarget = true },
              modifier = Modifier
                .weight(1f)
                .testTag("target_language_button")
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Text input field
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 104.dp)
          ) {
            if (state.sourceText.isEmpty()) {
              Text(
                text = "Type or paste text to translate…",
                color = colors.textMuted,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 16.sp
              )
            }
            BasicTextField(
              value = state.sourceText,
              onValueChange = viewModel::onSourceTextChange,
              textStyle = TextStyle(
                color = colors.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 16.sp,
                lineHeight = 23.sp
              ),
              cursorBrush = SolidColor(colors.accent),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 104.dp)
                .onFocusChanged { isInputFocused = it.isFocused }
                .testTag("source_text_input")
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Bottom toolbar inside input card
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            IconButton(
              onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                  putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                  val speechLang = prefs.speechLanguage.takeIf { it != "auto" }
                    ?: state.sourceLang.takeIf { it != "auto" }
                    ?: Locale.getDefault().toLanguageTag()
                  putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLang)
                  putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to translate")
                }
                runCatching { speechLauncher.launch(intent) }
                  .onFailure { viewModel.showToast("Voice recognition is not available on this device.") }
              },
              modifier = Modifier.testTag("voice_input_button")
            ) {
              Icon(
                imageVector = Icons.Outlined.Mic,
                contentDescription = "Voice input",
                tint = colors.textMuted,
                modifier = Modifier.size(20.dp)
              )
            }

            if (state.sourceText.isNotBlank()) {
              IconButton(
                onClick = {
                  val speakLang = state.detectedLangCode ?: state.sourceLang
                  viewModel.speakText(state.sourceText, speakLang)
                },
                modifier = Modifier.testTag("speak_source_button")
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = "Listen to original text",
                  tint = colors.textMuted,
                  modifier = Modifier.size(20.dp)
                )
              }

              IconButton(
                onClick = { viewModel.clearSourceText() },
                modifier = Modifier.testTag("clear_source_button")
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Clear text",
                  tint = colors.textMuted,
                  modifier = Modifier.size(20.dp)
                )
              }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
              onClick = { viewModel.translateCurrent() },
              enabled = !state.isTranslating && state.sourceText.isNotBlank(),
              shape = CircleShape,
              colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = Color.White,
                disabledContainerColor = colors.surfaceChip,
                disabledContentColor = colors.textDim
              ),
              modifier = Modifier
                .height(48.dp)
                .testTag("translate_submit_button")
            ) {
              if (state.isTranslating) {
                CircularProgressIndicator(
                  color = Color.White,
                  strokeWidth = 2.dp,
                  modifier = Modifier.size(18.dp)
                )
              } else {
                Text(
                  text = "Translate",
                  fontFamily = PlusJakartaSansFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp
                )
              }
            }
          }
        }
      }

      // Error banner if translation fails
      AnimatedVisibility(visible = !state.errorMessage.isNullOrBlank()) {
        Column {
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(colors.danger.copy(alpha = 0.14f))
              .border(1.dp, colors.danger.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = state.errorMessage.orEmpty(),
              color = colors.danger,
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 13.sp,
              modifier = Modifier.weight(1f)
            )
            if (state.errorMessage.orEmpty().contains("model", ignoreCase = true)) {
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Models",
                color = colors.accent,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                modifier = Modifier
                  .clickable(onClick = onOpenLanguages)
                  .padding(horizontal = 6.dp, vertical = 4.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Signature Pocket Card for Translation Result (design.md §7a)
      AnimatedVisibility(
        visible = state.translatedText.isNotBlank() || state.isTranslating,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(150))
      ) {
        val engine = state.lastEngine
        SunLangoPocketCard(
          headerTitle = targetInfo.name,
          headerSubtitle = engine?.displayLabel ?: "Translating…",
          leftTabContent = {
            if (engine == TranslationEngine.ML_KIT_OFFLINE) {
              Icon(
                imageVector = Icons.Outlined.OfflineBolt,
                contentDescription = "Offline ML Kit",
                tint = colors.success,
                modifier = Modifier.size(20.dp)
              )
            } else {
              SunSparkleIcon(color = colors.accent, modifier = Modifier.size(20.dp))
            }
          },
          rightTabContent = {
            Icon(
              imageVector = if (state.isCurrentFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = "Favorite translation",
              tint = if (state.isCurrentFavorite) colors.accent else colors.textMuted,
              modifier = Modifier
                .size(22.dp)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  onClick = { viewModel.toggleCurrentFavorite() }
                )
                .testTag("result_favorite_button")
            )
          }
        ) {
          if (state.isTranslating && state.translatedText.isBlank()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
              contentAlignment = Alignment.Center
            ) {
              CircularProgressIndicator(color = colors.accent, strokeWidth = 2.5.dp)
            }
          } else {
            Text(
              text = state.translatedText,
              color = colors.textPrimary,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 20.sp,
              lineHeight = 28.sp,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("translated_result_text")
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              IconButton(
                onClick = {
                  viewModel.speakText(state.translatedText, state.targetLang)
                },
                modifier = Modifier.testTag("result_speak_button")
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = "Listen to translation",
                  tint = colors.accent,
                  modifier = Modifier.size(20.dp)
                )
              }
              IconButton(
                onClick = {
                  SunLangoSystemUtils.copyToClipboard(context, "SunLango translation", state.translatedText)
                  viewModel.showToast("Copied to clipboard")
                },
                modifier = Modifier.testTag("result_copy_button")
              ) {
                Icon(
                  imageVector = Icons.Outlined.ContentCopy,
                  contentDescription = "Copy translation",
                  tint = colors.textMuted,
                  modifier = Modifier.size(20.dp)
                )
              }
              IconButton(
                onClick = {
                  val shareBody = "${state.sourceText}\n\n${state.translatedText}\n— Translated with SunLango"
                  SunLangoSystemUtils.shareText(context, shareBody)
                },
                modifier = Modifier.testTag("result_share_button")
              ) {
                Icon(
                  imageVector = Icons.Outlined.Share,
                  contentDescription = "Share translation",
                  tint = colors.textMuted,
                  modifier = Modifier.size(20.dp)
                )
              }
              Spacer(modifier = Modifier.weight(1f))
              if (engine != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = if (engine == TranslationEngine.ML_KIT_OFFLINE) {
                      Icons.Outlined.OfflineBolt
                    } else {
                      Icons.Outlined.Public
                    },
                    contentDescription = null,
                    tint = colors.textDim,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = engine.shortLabel,
                    color = colors.textDim,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp
                  )
                }
              }
            }
          }
        }
      }

      // Friendly handwritten prompt when empty
      if (state.translatedText.isBlank() && !state.isTranslating) {
        Spacer(modifier = Modifier.height(18.dp))
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "Ready when you are",
            color = colors.accent,
            fontFamily = CaveatFontFamily,
            fontSize = 24.sp
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = if (downloadedCodes.isEmpty()) {
              "Online translation is ready right now. Download ML Kit packs in Languages for offline travel."
            } else {
              "${downloadedCodes.size} offline language pack${if (downloadedCodes.size == 1) "" else "s"} ready on this device."
            },
            color = colors.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Manage offline packs",
              color = colors.accent,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              modifier = Modifier
                .clip(CircleShape)
                .background(colors.accent.copy(alpha = 0.14f))
                .clickable(onClick = onOpenLanguages)
                .padding(horizontal = 14.dp, vertical = 9.dp)
            )
            Text(
              text = "Settings",
              color = colors.textMuted,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 13.sp,
              modifier = Modifier
                .clip(CircleShape)
                .background(colors.surfaceChip)
                .clickable(onClick = onOpenSettings)
                .padding(horizontal = 14.dp, vertical = 9.dp)
            )
          }
        }
      }
    }
  }

  if (pickingSource) {
    LanguageSelectorSheet(
      title = "Translate from",
      selectedCode = state.sourceLang,
      includeAutoDetect = true,
      downloadedCodes = downloadedCodes,
      onSelect = { viewModel.setSourceLang(it.code) },
      onDismiss = { pickingSource = false }
    )
  }

  if (pickingTarget) {
    LanguageSelectorSheet(
      title = "Translate to",
      selectedCode = state.targetLang,
      downloadedCodes = downloadedCodes,
      onSelect = { viewModel.setTargetLang(it.code) },
      onDismiss = { pickingTarget = false }
    )
  }
}

@Composable
private fun LanguagePill(
  label: String,
  isOfflineReady: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = SunLangoThemeDefaults.colors
  Row(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(colors.surfaceChip)
      .border(1.dp, colors.border, RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center
  ) {
    if (isOfflineReady) {
      Icon(
        imageVector = Icons.Outlined.OfflineBolt,
        contentDescription = "Offline ready",
        tint = colors.success,
        modifier = Modifier.size(14.dp)
      )
      Spacer(modifier = Modifier.width(4.dp))
    }
    Text(
      text = label,
      color = colors.textPrimary,
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 13.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f, fill = false)
    )
    Spacer(modifier = Modifier.width(2.dp))
    Icon(
      imageVector = Icons.Rounded.KeyboardArrowDown,
      contentDescription = null,
      tint = colors.textMuted,
      modifier = Modifier.size(16.dp)
    )
  }
}
