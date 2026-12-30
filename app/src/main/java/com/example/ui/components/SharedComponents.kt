package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LanguageInfo
import com.example.data.model.SupportedLanguages
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SunLangoSubScreenHeader(
  title: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  trailing: @Composable (() -> Unit)? = null
) {
  val colors = SunLangoThemeDefaults.colors
  Row(
    modifier = modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .padding(horizontal = 24.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(48.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(colors.surfaceIcon)
        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
        .clickable(onClick = onBack)
        .testTag("header_back_button"),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = "Navigate back",
        tint = colors.textPrimary,
        modifier = Modifier.size(20.dp)
      )
    }
    Spacer(modifier = Modifier.width(14.dp))
    Text(
      text = title,
      color = colors.textPrimary,
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 22.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f)
    )
    if (trailing != null) {
      Spacer(modifier = Modifier.width(8.dp))
      trailing()
    }
  }
}

@Composable
fun SunLangoActionIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  tint: Color = SunLangoThemeDefaults.colors.textPrimary,
  testTag: String = "",
  modifier: Modifier = Modifier
) {
  val colors = SunLangoThemeDefaults.colors
  Box(
    modifier = modifier
      .size(48.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(colors.surfaceIcon)
      .border(1.dp, colors.border, RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(20.dp)
    )
  }
}

@Composable
fun SunLangoConfirmDialog(
  title: String,
  message: String,
  confirmLabel: String,
  dismissLabel: String = "Cancel",
  isDestructive: Boolean = false,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surface,
    titleContentColor = colors.textPrimary,
    textContentColor = colors.textMuted,
    shape = RoundedCornerShape(20.dp),
    title = {
      Text(
        text = title,
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp
      )
    },
    text = {
      Text(
        text = message,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isDestructive) colors.danger else colors.accent,
          contentColor = Color.White
        ),
        modifier = Modifier.testTag("dialog_confirm_button")
      ) {
        Text(
          text = confirmLabel,
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold
        )
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("dialog_dismiss_button")
      ) {
        Text(
          text = dismissLabel,
          color = colors.textMuted,
          fontFamily = PlusJakartaSansFontFamily
        )
      }
    }
  )
}

@Composable
fun SunLangoErrorDialog(
  title: String = "Something went wrong",
  message: String,
  onDismiss: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surface,
    shape = RoundedCornerShape(20.dp),
    icon = {
      Icon(
        imageVector = Icons.Rounded.ErrorOutline,
        contentDescription = null,
        tint = colors.danger,
        modifier = Modifier.size(28.dp)
      )
    },
    title = {
      Text(
        text = title,
        color = colors.textPrimary,
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp
      )
    },
    text = {
      Text(
        text = message,
        color = colors.textMuted,
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp
      )
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White)
      ) {
        Text("OK", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.SemiBold)
      }
    }
  )
}

@Composable
fun SunLangoSettingsRow(
  title: String,
  subtitle: String? = null,
  value: String? = null,
  leadingIcon: ImageVector? = null,
  leadingTint: Color? = null,
  onClick: (() -> Unit)? = null,
  trailing: @Composable (() -> Unit)? = null,
  testTag: String = ""
) {
  val colors = SunLangoThemeDefaults.colors
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 58.dp)
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    if (leadingIcon != null) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background((leadingTint ?: colors.accent).copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = leadingTint ?: colors.accent,
          modifier = Modifier.size(18.dp)
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        color = colors.textPrimary,
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          color = colors.textMuted,
          fontFamily = PlusJakartaSansFontFamily,
          fontSize = 12.sp,
          lineHeight = 16.sp,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
    if (trailing != null) {
      Spacer(modifier = Modifier.width(10.dp))
      trailing()
    } else if (value != null || onClick != null) {
      Spacer(modifier = Modifier.width(8.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (!value.isNullOrBlank()) {
          Text(
            text = value,
            color = colors.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.width(4.dp))
        }
        if (onClick != null) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textDim,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }
}

@Composable
fun SunLangoSettingsSection(
  title: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  Column(modifier = modifier.fillMaxWidth()) {
    Text(
      text = title,
      color = colors.textDim,
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 12.sp,
      letterSpacing = 0.6.sp,
      modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
    )
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(colors.surface)
        .border(1.dp, colors.border, RoundedCornerShape(16.dp))
    ) {
      content()
    }
  }
}

@Composable
fun SunLangoRowDivider() {
  val colors = SunLangoThemeDefaults.colors
  HorizontalDivider(
    color = colors.border,
    thickness = 1.dp,
    modifier = Modifier.padding(start = 16.dp)
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelectorSheet(
  title: String,
  selectedCode: String,
  includeAutoDetect: Boolean = false,
  languages: List<LanguageInfo> = SupportedLanguages.ALL,
  downloadedCodes: Set<String> = emptySet(),
  onSelect: (LanguageInfo) -> Unit,
  onDismiss: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var query by remember { mutableStateOf("") }

  val filtered = remember(query, languages, includeAutoDetect) {
    val base = if (includeAutoDetect) listOf(SupportedLanguages.AUTO) + languages else languages
    if (query.isBlank()) base else {
      val q = query.trim().lowercase()
      base.filter {
        it.name.lowercase().contains(q) ||
          it.nativeName.lowercase().contains(q) ||
          it.code.lowercase().contains(q)
      }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colors.surface,
    contentColor = colors.textPrimary,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 560.dp)
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = title,
          color = colors.textPrimary,
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
          modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close",
            tint = colors.textMuted
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = {
          Text("Search language…", color = colors.textMuted, fontFamily = PlusJakartaSansFontFamily)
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
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = colors.accent,
          unfocusedBorderColor = colors.border,
          focusedContainerColor = colors.bg,
          unfocusedContainerColor = colors.bg,
          focusedTextColor = colors.textPrimary,
          unfocusedTextColor = colors.textPrimary,
          cursorColor = colors.accent
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("language_sheet_search")
      )

      Spacer(modifier = Modifier.height(12.dp))

      LazyColumn(modifier = Modifier.fillMaxWidth()) {
        items(filtered, key = { it.code }) { lang ->
          val isSelected = lang.code == selectedCode
          val isDownloaded = lang.code in downloadedCodes
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(if (isSelected) colors.accent.copy(alpha = 0.14f) else Color.Transparent)
              .clickable {
                onSelect(lang)
                onDismiss()
              }
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = lang.name,
                color = if (isSelected) colors.accent else colors.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 15.sp
              )
              if (lang.code != "auto") {
                Text(
                  text = "${lang.nativeName} · ${lang.code.uppercase()}",
                  color = colors.textMuted,
                  fontFamily = PlusJakartaSansFontFamily,
                  fontSize = 12.sp
                )
              }
            }
            if (isDownloaded) {
              Icon(
                imageVector = Icons.Outlined.CloudDone,
                contentDescription = "Offline ready",
                tint = colors.success,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
            } else if (lang.code != "auto" && !lang.isOfflineSupported) {
              Icon(
                imageVector = Icons.Rounded.WifiOff,
                contentDescription = "Online only",
                tint = colors.textFaint,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
            }
            if (isSelected) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      }
    }
  }
}

object SunLangoSystemUtils {
  fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
  }

  fun shareText(context: Context, text: String, title: String = "Share translation") {
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
  }

  fun formatTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val dateFmt = SimpleDateFormat("MMM d, yyyy • hh:mm a", Locale.getDefault())
    return when {
      diff < 60_000L -> "Just now"
      diff < 24 * 60 * 60 * 1000L -> "Today • ${timeFmt.format(Date(timestamp))}"
      diff < 48 * 60 * 60 * 1000L -> "Yesterday • ${timeFmt.format(Date(timestamp))}"
      else -> dateFmt.format(Date(timestamp))
    }
  }

  fun formatShortDate(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val shortDateFmt = SimpleDateFormat("MMM d", Locale.getDefault())
    return when {
      diff < 60_000L -> "Now"
      diff < 24 * 60 * 60 * 1000L -> timeFmt.format(Date(timestamp))
      diff < 48 * 60 * 60 * 1000L -> "Yesterday"
      else -> shortDateFmt.format(Date(timestamp))
    }
  }
}
