package com.example.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.SunLangoRowDivider
import com.example.ui.components.SunLangoSettingsRow
import com.example.ui.components.SunLangoSettingsSection
import com.example.ui.components.SunLangoSubScreenHeader
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.SunLangoThemeDefaults

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
  val colors = SunLangoThemeDefaults.colors
  val context = LocalContext.current

  Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
    SunLangoSubScreenHeader(title = "Privacy Policy", onBack = onBack)
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp)
        .padding(bottom = 32.dp)
    ) {
      PolicyBanner(
        title = "SunLango Privacy Policy",
        subtitle = "Effective date: December 30, 2026 • Developed by CodeSun"
      )
      Spacer(modifier = Modifier.height(16.dp))

      PolicySection(
        number = "1",
        title = "No Account Registration",
        body = "SunLango does not require account registration, sign-in, passwords, or personal user profiles. You can use core translation features immediately after first-launch setup."
      )
      PolicySection(
        number = "2",
        title = "Local History & Preferences",
        body = "Your translation history and favorites are stored locally on your device in a Room SQLite database. Application preferences and onboarding completion status are stored locally using Android Jetpack DataStore. SunLango does not intentionally upload your translation history to CodeSun servers and does not log your translation content."
      )
      PolicySection(
        number = "3",
        title = "Offline Translation (Google ML Kit)",
        body = "After you explicitly download a language model in the Languages tab or onboarding, offline translations and language detection run on-device using Google ML Kit. Downloading models requires an internet connection and may contact Google services to fetch model files. You can remove downloaded models at any time without deleting your local history."
      )
      PolicySection(
        number = "4",
        title = "Online Translation Disclosure (Googletrans Interface)",
        body = "When you use Online mode or Automatic mode with an active connection, the text you submit for translation is transmitted over HTTPS to Google's translation services through a Googletrans-compatible unofficial HTTP interface (translate.googleapis.com). Because this communicates with an external third-party service, SunLango cannot guarantee how third-party services handle or process submitted text. Use Offline mode with downloaded ML Kit packs for sensitive text."
      )
      PolicySection(
        number = "5",
        title = "Your Controls & Deletion Rights",
        body = "You can disable automatic history saving, delete individual history entries, bulk-delete multiple entries, clear all history, clear temporary cache, reset preferences, or delete downloaded offline ML Kit models directly from the app at any time."
      )
      PolicySection(
        number = "6",
        title = "Third-Party SDKs & Libraries",
        body = "• Google ML Kit Translation & Language Identification (on-device inference and model download)\n• AndroidX Jetpack Compose, Navigation, Room & DataStore (UI and local storage)\n• OkHttp (HTTPS networking for online translation)\n• Android System TextToSpeech & RecognizerIntent (speech synthesis and optional voice input)"
      )
      PolicySection(
        number = "7",
        title = "Android Permissions",
        body = "• INTERNET: Required for online translation and downloading requested ML Kit offline language models.\n• ACCESS_NETWORK_STATE: Used in Automatic mode to check connectivity and switch cleanly between online and offline engines.\n• No broad storage, contacts, location, or camera permissions are requested. Voice input delegates to the device's system speech recognizer."
      )
      PolicySection(
        number = "8",
        title = "Developer Contact & Updates",
        body = "SunLango is developed by Mahedi Hasan Rafsun under CodeSun. This policy may be updated alongside new releases of SunLango. For updates and project information, visit https://codesunorg.vercel.app."
      )

      Spacer(modifier = Modifier.height(10.dp))
      Button(
        onClick = {
          runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://codesunorg.vercel.app")))
          }
        },
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth().height(50.dp)
      ) {
        Text("Visit CodeSun Website", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
      }
    }
  }
}

@Composable
fun TermsOfUseScreen(onBack: () -> Unit) {
  val colors = SunLangoThemeDefaults.colors

  Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
    SunLangoSubScreenHeader(title = "Terms of Use", onBack = onBack)
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp)
        .padding(bottom = 32.dp)
    ) {
      PolicyBanner(
        title = "Terms of Use",
        subtitle = "SunLango • CodeSun • Updated December 30, 2026"
      )
      Spacer(modifier = Modifier.height(16.dp))

      PolicySection(
        number = "1",
        title = "Acceptance of Terms",
        body = "By using SunLango, you agree to these terms regarding online and offline translation tools provided by CodeSun."
      )
      PolicySection(
        number = "2",
        title = "Translation Accuracy",
        body = "Automated machine translations (both online and on-device ML Kit) may occasionally be inaccurate or incomplete. Do not rely solely on automated translations for critical medical, legal, financial, or safety decisions."
      )
      PolicySection(
        number = "3",
        title = "Third-Party Unofficial Interface",
        body = "Online translation uses a Googletrans-compatible unofficial interface to Google's translation endpoint. Availability, rate limits, and behavior of external third-party services may change without notice."
      )
      PolicySection(
        number = "4",
        title = "Offline Storage Responsibility",
        body = "Offline language models are downloaded explicitly by you and consume device storage. You remain responsible for managing your device's available storage and local history."
      )
      PolicySection(
        number = "5",
        title = "Ownership & Branding",
        body = "SunLango and its custom mascot artwork are developed by Mahedi Hasan Rafsun / CodeSun. Open-source components remain governed by their respective licenses."
      )
    }
  }
}

@Composable
fun LicensesScreen(onBack: () -> Unit) {
  val colors = SunLangoThemeDefaults.colors
  val libs = listOf(
    "Jetpack Compose & Material 3" to "Apache License 2.0 · Google / AndroidX",
    "AndroidX Room & DataStore" to "Apache License 2.0 · Google / AndroidX",
    "AndroidX Navigation Compose" to "Apache License 2.0 · Google / AndroidX",
    "Google ML Kit Translate & Language ID" to "Google APIs / ML Kit Terms of Service",
    "OkHttp" to "Apache License 2.0 · Square, Inc.",
    "Kotlin Coroutines" to "Apache License 2.0 · JetBrains s.r.o.",
    "Google Fonts (Poppins, Kalam, Caveat, Plus Jakarta Sans)" to "SIL Open Font License 1.1"
  )

  Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
    SunLangoSubScreenHeader(title = "Open-Source Licenses", onBack = onBack)
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
      SunLangoSettingsSection(title = "THIRD-PARTY LIBRARIES") {
        libs.forEachIndexed { idx, (name, license) ->
          if (idx > 0) SunLangoRowDivider()
          SunLangoSettingsRow(title = name, subtitle = license)
        }
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun AboutScreen(
  onBack: () -> Unit,
  onOpenLicenses: () -> Unit,
  onOpenPrivacyPolicy: () -> Unit
) {
  val colors = SunLangoThemeDefaults.colors
  val context = LocalContext.current

  Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
    SunLangoSubScreenHeader(title = "About SunLango", onBack = onBack)
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp)
        .padding(bottom = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(modifier = Modifier.height(10.dp))

      // Zoomed SunLango mascot logo
      Image(
        painter = painterResource(id = R.drawable.ic_launcher_foreground_art),
        contentDescription = "SunLango app emblem",
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .size(108.dp)
          .clip(RoundedCornerShape(26.dp))
          .border(1.5.dp, colors.accent.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
      )

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "SunLango",
        color = colors.textPrimary,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp
      )
      Text(
        text = "Developed by CodeSun",
        color = colors.accent,
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Excellence in Every Line.",
        color = colors.textMuted,
        fontFamily = CaveatFontFamily,
        fontSize = 22.sp
      )

      Spacer(modifier = Modifier.height(22.dp))

      SunLangoSettingsSection(title = "DEVELOPER & APPLICATION") {
        SunLangoSettingsRow(title = "Application", value = "SunLango")
        SunLangoRowDivider()
        SunLangoSettingsRow(title = "Version", value = "${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
        SunLangoRowDivider()
        SunLangoSettingsRow(title = "Developer", value = "Mahedi Hasan Rafsun")
        SunLangoRowDivider()
        SunLangoSettingsRow(title = "Organization", value = "CodeSun")
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Official Website",
          subtitle = "https://codesunorg.vercel.app",
          leadingIcon = Icons.Outlined.Language,
          onClick = {
            runCatching {
              context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://codesunorg.vercel.app")))
            }
          }
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      SunLangoSettingsSection(title = "ACKNOWLEDGEMENTS & LEGAL") {
        SunLangoSettingsRow(
          title = "Open-Source Licenses",
          subtitle = "Google ML Kit, Jetpack Compose, Room, OkHttp & Fonts",
          onClick = onOpenLicenses
        )
        SunLangoRowDivider()
        SunLangoSettingsRow(
          title = "Privacy Policy",
          subtitle = "Local-first storage & online translation disclosure",
          onClick = onOpenPrivacyPolicy
        )
      }

      Spacer(modifier = Modifier.height(30.dp))

      // Subtle professional developer signature
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
          .clip(CircleShape)
          .background(colors.surface)
          .border(1.dp, colors.border, CircleShape)
          .padding(horizontal = 18.dp, vertical = 10.dp)
      ) {
        Text(
          text = "Crafted with precision by CodeSun.",
          color = colors.textMuted,
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 12.sp,
          textAlign = TextAlign.Center
        )
      }
    }
  }
}

@Composable
private fun PolicyBanner(title: String, subtitle: String) {
  val colors = SunLangoThemeDefaults.colors
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(colors.surface)
      .border(1.dp, colors.border, RoundedCornerShape(16.dp))
      .padding(16.dp)
  ) {
    Text(
      text = title,
      color = colors.textPrimary,
      fontFamily = PoppinsFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 19.sp
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = subtitle,
      color = colors.accent,
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 12.sp,
      fontWeight = FontWeight.Medium
    )
  }
}

@Composable
private fun PolicySection(number: String, title: String, body: String) {
  val colors = SunLangoThemeDefaults.colors
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 14.dp)
      .clip(RoundedCornerShape(16.dp))
      .background(colors.surface)
      .border(1.dp, colors.border, RoundedCornerShape(16.dp))
      .padding(16.dp)
  ) {
    Text(
      text = "$number. $title",
      color = colors.textPrimary,
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 15.sp
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = body,
      color = colors.textMuted,
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 13.sp,
      lineHeight = 20.sp
    )
  }
}
