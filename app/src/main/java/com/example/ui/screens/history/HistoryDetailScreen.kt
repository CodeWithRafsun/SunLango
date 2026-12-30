package com.example.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SupportedLanguages
import com.example.data.model.TranslationEngine
import com.example.ui.SunLangoViewModel
import com.example.ui.components.SunLangoActionIconButton
import com.example.ui.components.SunLangoConfirmDialog
import com.example.ui.components.SunLangoPocketCard
import com.example.ui.components.SunLangoSubScreenHeader
import com.example.ui.components.SunLangoSystemUtils
import com.example.ui.components.SunSparkleIcon
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults

@Composable
fun HistoryDetailScreen(
  entryId: Long,
  viewModel: SunLangoViewModel,
  onBack: () -> Unit,
  onOpenInTranslator: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val context = LocalContext.current
  val entryFlow = remember(entryId) { viewModel.observeHistoryItem(entryId) }
  val entry by entryFlow.collectAsStateWithLifecycle(initialValue = null)
  var showDeleteConfirm by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.bg)
  ) {
    SunLangoSubScreenHeader(
      title = "Details",
      onBack = onBack,
      trailing = {
        entry?.let { item ->
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SunLangoActionIconButton(
              icon = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = "Favorite",
              tint = if (item.isFavorite) colors.accent else colors.textPrimary,
              onClick = { viewModel.toggleFavorite(item) },
              testTag = "detail_favorite_button"
            )
            SunLangoActionIconButton(
              icon = Icons.Outlined.DeleteOutline,
              contentDescription = "Delete",
              tint = colors.danger,
              onClick = { showDeleteConfirm = true },
              testTag = "detail_delete_button"
            )
          }
        }
      }
    )

    val item = entry
    if (item == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "This entry is no longer available.",
          color = colors.textMuted,
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 15.sp
        )
      }
    } else {
      val srcInfo = SupportedLanguages.findByCode(item.sourceLangCode)
      val tgtInfo = SupportedLanguages.findByCode(item.targetLangCode)
      val isOffline = item.engineId == TranslationEngine.ML_KIT_OFFLINE.id
      val engineLabel = if (isOffline) {
        TranslationEngine.ML_KIT_OFFLINE.displayLabel
      } else {
        TranslationEngine.GOOGLETRANS_ONLINE.displayLabel
      }

      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .align(Alignment.CenterHorizontally)
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp)
      ) {
        // Metadata chip bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = if (isOffline) Icons.Outlined.OfflineBolt else Icons.Outlined.Public,
            contentDescription = null,
            tint = if (isOffline) colors.success else colors.accent,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = engineLabel,
              color = colors.textPrimary,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp
            )
            Text(
              text = SunLangoSystemUtils.formatTimestamp(item.timestamp),
              color = colors.textMuted,
              fontFamily = PlusJakartaSansFontFamily,
              fontSize = 12.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Original text block
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
            .padding(18.dp)
        ) {
          Text(
            text = "ORIGINAL • ${srcInfo.name.uppercase()}",
            color = colors.textDim,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = item.sourceText,
            color = colors.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 17.sp,
            lineHeight = 25.sp
          )
          Spacer(modifier = Modifier.height(14.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
              onClick = {
                SunLangoSystemUtils.copyToClipboard(context, "Original text", item.sourceText)
                viewModel.showToast("Original copied")
              },
              shape = CircleShape
            ) {
              Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Copy", fontFamily = PlusJakartaSansFontFamily, fontSize = 13.sp)
            }
            OutlinedButton(
              onClick = { viewModel.speakText(item.sourceText, item.sourceLangCode) },
              shape = CircleShape
            ) {
              Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Listen", fontFamily = PlusJakartaSansFontFamily, fontSize = 13.sp)
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Translated text signature PocketCard
        SunLangoPocketCard(
          headerTitle = tgtInfo.name,
          headerSubtitle = "Translation",
          leftTabContent = { SunSparkleIcon(color = colors.accent, modifier = Modifier.size(18.dp)) },
          rightTabContent = {
            Icon(
              imageVector = if (isOffline) Icons.Outlined.OfflineBolt else Icons.Outlined.Public,
              contentDescription = null,
              tint = if (isOffline) colors.success else colors.textMuted,
              modifier = Modifier.size(18.dp)
            )
          }
        ) {
          Text(
            text = item.translatedText,
            color = colors.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 20.sp,
            lineHeight = 28.sp
          )
          Spacer(modifier = Modifier.height(16.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = {
                SunLangoSystemUtils.copyToClipboard(context, "Translation", item.translatedText)
                viewModel.showToast("Translation copied")
              },
              shape = CircleShape,
              colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White)
            ) {
              Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Copy", fontFamily = PlusJakartaSansFontFamily, fontSize = 13.sp)
            }
            OutlinedButton(
              onClick = { viewModel.speakText(item.translatedText, item.targetLangCode) },
              shape = CircleShape
            ) {
              Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Listen", fontFamily = PlusJakartaSansFontFamily, fontSize = 13.sp)
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Share + Open in translator actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedButton(
            onClick = {
              SunLangoSystemUtils.shareText(
                context,
                "${item.sourceText}\n\n${item.translatedText}\n— Translated with SunLango"
              )
            },
            shape = CircleShape,
            modifier = Modifier
              .weight(1f)
              .height(52.dp)
              .testTag("detail_share_button")
          ) {
            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Share", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Medium)
          }

          Button(
            onClick = {
              viewModel.loadIntoTranslator(item)
              onOpenInTranslator()
            },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
            modifier = Modifier
              .weight(1f)
              .height(52.dp)
              .testTag("detail_reopen_button")
          ) {
            Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Re-open", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }
  }

  if (showDeleteConfirm) {
    SunLangoConfirmDialog(
      title = "Delete entry?",
      message = "Remove this translation from your local history?",
      confirmLabel = "Delete",
      isDestructive = true,
      onConfirm = {
        showDeleteConfirm = false
        viewModel.deleteHistoryItem(entryId)
        onBack()
      },
      onDismiss = { showDeleteConfirm = false }
    )
  }
}
