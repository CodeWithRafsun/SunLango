package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.GlassBottomNavBar
import com.example.ui.components.MainTab
import com.example.ui.components.SunLangoErrorDialog
import com.example.ui.screens.favorites.FavoritesScreen
import com.example.ui.screens.history.HistoryDetailScreen
import com.example.ui.screens.history.HistoryScreen
import com.example.ui.screens.languages.LanguagesScreen
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.screens.settings.AboutScreen
import com.example.ui.screens.settings.AppearanceSettingsScreen
import com.example.ui.screens.settings.LicensesScreen
import com.example.ui.screens.settings.OfflineSettingsScreen
import com.example.ui.screens.settings.PrivacyPolicyScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.settings.StorageSettingsScreen
import com.example.ui.screens.settings.TermsOfUseScreen
import com.example.ui.screens.settings.TranslationSettingsScreen
import com.example.ui.screens.settings.VoiceSettingsScreen
import com.example.ui.screens.translate.TranslateScreen
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SunLangoThemeDefaults
import kotlinx.coroutines.delay

object NavRoutes {
  const val ONBOARDING = "onboarding"
  const val TRANSLATE = "translate"
  const val HISTORY = "history"
  const val FAVORITES = "favorites"
  const val LANGUAGES = "languages"
  const val SETTINGS = "settings"
  const val HISTORY_DETAIL = "history_detail/{entryId}"
  const val SETTINGS_TRANSLATION = "settings/translation"
  const val SETTINGS_OFFLINE = "settings/offline"
  const val SETTINGS_APPEARANCE = "settings/appearance"
  const val SETTINGS_VOICE = "settings/voice"
  const val SETTINGS_STORAGE = "settings/storage"
  const val SETTINGS_PRIVACY = "settings/privacy_policy"
  const val SETTINGS_TERMS = "settings/terms_of_use"
  const val SETTINGS_ABOUT = "settings/about"
  const val SETTINGS_LICENSES = "settings/licenses"

  fun historyDetail(entryId: Long) = "history_detail/$entryId"
}

private val MainTabRoutes = MainTab.entries.map { it.route }.toSet()

@Composable
fun SunLangoApp(viewModel: SunLangoViewModel) {
  val colors = SunLangoThemeDefaults.colors
  val animationsEnabled = SunLangoThemeDefaults.animationsEnabled
  val preferencesLoaded by viewModel.preferencesLoaded.collectAsStateWithLifecycle()
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
  val ttsError by viewModel.ttsError.collectAsStateWithLifecycle()

  // Wait for DataStore to hydrate before choosing start destination (prevents onboarding flash)
  if (!preferencesLoaded) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(colors.bg),
      contentAlignment = Alignment.Center
    ) {
      CircularProgressIndicator(color = colors.accent)
    }
    return
  }

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route
  val showBottomBar = currentRoute in MainTabRoutes

  // React to onboarding replay from Settings
  LaunchedEffect(prefs.onboardingCompleted) {
    if (!prefs.onboardingCompleted && currentRoute != NavRoutes.ONBOARDING && currentRoute != NavRoutes.SETTINGS_PRIVACY && currentRoute != NavRoutes.SETTINGS_TERMS) {
      navController.navigate(NavRoutes.ONBOARDING) {
        popUpTo(0) { inclusive = true }
      }
    }
  }

  // Auto-dismiss toast notification
  LaunchedEffect(toastMessage) {
    if (toastMessage != null) {
      delay(2200L)
      viewModel.consumeToast()
    }
  }

  val navigateToTab: (MainTab) -> Unit = { tab ->
    navController.navigate(tab.route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.bg)
  ) {
    NavHost(
      navController = navController,
      startDestination = if (prefs.onboardingCompleted) NavRoutes.TRANSLATE else NavRoutes.ONBOARDING,
      enterTransition = { fadeIn(tween(if (animationsEnabled) 220 else 0)) },
      exitTransition = { fadeOut(tween(if (animationsEnabled) 180 else 0)) },
      popEnterTransition = { fadeIn(tween(if (animationsEnabled) 220 else 0)) },
      popExitTransition = { fadeOut(tween(if (animationsEnabled) 180 else 0)) },
      modifier = Modifier.fillMaxSize()
    ) {
      composable(NavRoutes.ONBOARDING) {
        OnboardingScreen(
          viewModel = viewModel,
          onOpenPrivacyPolicy = { navController.navigate(NavRoutes.SETTINGS_PRIVACY) },
          onOpenTermsOfUse = { navController.navigate(NavRoutes.SETTINGS_TERMS) },
          onFinished = {
            navController.navigate(NavRoutes.TRANSLATE) {
              popUpTo(NavRoutes.ONBOARDING) { inclusive = true }
            }
          }
        )
      }

      composable(NavRoutes.TRANSLATE) {
        TranslateScreen(
          viewModel = viewModel,
          onOpenSettings = { navigateToTab(MainTab.SETTINGS) },
          onOpenLanguages = { navigateToTab(MainTab.LANGUAGES) }
        )
      }

      composable(NavRoutes.HISTORY) {
        HistoryScreen(
          viewModel = viewModel,
          onOpenDetail = { id -> navController.navigate(NavRoutes.historyDetail(id)) }
        )
      }

      composable(NavRoutes.FAVORITES) {
        FavoritesScreen(
          viewModel = viewModel,
          onOpenDetail = { id -> navController.navigate(NavRoutes.historyDetail(id)) }
        )
      }

      composable(NavRoutes.LANGUAGES) {
        LanguagesScreen(viewModel = viewModel)
      }

      composable(NavRoutes.SETTINGS) {
        SettingsScreen(
          viewModel = viewModel,
          onOpenTranslationSettings = { navController.navigate(NavRoutes.SETTINGS_TRANSLATION) },
          onOpenOfflineSettings = { navController.navigate(NavRoutes.SETTINGS_OFFLINE) },
          onOpenAppearanceSettings = { navController.navigate(NavRoutes.SETTINGS_APPEARANCE) },
          onOpenVoiceSettings = { navController.navigate(NavRoutes.SETTINGS_VOICE) },
          onOpenStorageSettings = { navController.navigate(NavRoutes.SETTINGS_STORAGE) },
          onOpenPrivacyPolicy = { navController.navigate(NavRoutes.SETTINGS_PRIVACY) },
          onOpenTermsOfUse = { navController.navigate(NavRoutes.SETTINGS_TERMS) },
          onOpenAbout = { navController.navigate(NavRoutes.SETTINGS_ABOUT) },
          onOpenLicenses = { navController.navigate(NavRoutes.SETTINGS_LICENSES) }
        )
      }

      composable(
        route = NavRoutes.HISTORY_DETAIL,
        arguments = listOf(navArgument("entryId") { type = NavType.LongType })
      ) { entry ->
        val id = entry.arguments?.getLong("entryId") ?: -1L
        HistoryDetailScreen(
          entryId = id,
          viewModel = viewModel,
          onBack = { navController.popBackStack() },
          onOpenInTranslator = { navigateToTab(MainTab.TRANSLATE) }
        )
      }

      composable(NavRoutes.SETTINGS_TRANSLATION) {
        TranslationSettingsScreen(
          viewModel = viewModel,
          onBack = { navController.popBackStack() }
        )
      }

      composable(NavRoutes.SETTINGS_OFFLINE) {
        OfflineSettingsScreen(
          viewModel = viewModel,
          onBack = { navController.popBackStack() },
          onOpenLanguages = { navigateToTab(MainTab.LANGUAGES) }
        )
      }

      composable(NavRoutes.SETTINGS_APPEARANCE) {
        AppearanceSettingsScreen(
          viewModel = viewModel,
          onBack = { navController.popBackStack() }
        )
      }

      composable(NavRoutes.SETTINGS_VOICE) {
        VoiceSettingsScreen(
          viewModel = viewModel,
          onBack = { navController.popBackStack() }
        )
      }

      composable(NavRoutes.SETTINGS_STORAGE) {
        StorageSettingsScreen(
          viewModel = viewModel,
          onBack = { navController.popBackStack() },
          onOpenHistory = { navigateToTab(MainTab.HISTORY) },
          onOpenFavorites = { navigateToTab(MainTab.FAVORITES) }
        )
      }

      composable(NavRoutes.SETTINGS_PRIVACY) {
        PrivacyPolicyScreen(onBack = { navController.popBackStack() })
      }

      composable(NavRoutes.SETTINGS_TERMS) {
        TermsOfUseScreen(onBack = { navController.popBackStack() })
      }

      composable(NavRoutes.SETTINGS_ABOUT) {
        AboutScreen(
          onBack = { navController.popBackStack() },
          onOpenLicenses = { navController.navigate(NavRoutes.SETTINGS_LICENSES) },
          onOpenPrivacyPolicy = { navController.navigate(NavRoutes.SETTINGS_PRIVACY) }
        )
      }

      composable(NavRoutes.SETTINGS_LICENSES) {
        LicensesScreen(onBack = { navController.popBackStack() })
      }
    }

    // Floating iOS-inspired glassmorphism bottom navigation capsule
    if (showBottomBar) {
      GlassBottomNavBar(
        currentRoute = currentRoute,
        onTabSelected = navigateToTab,
        modifier = Modifier.align(Alignment.BottomCenter)
      )
    }

    // Floating toast notification pill
    AnimatedVisibility(
      visible = toastMessage != null,
      enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { -it },
      exit = fadeOut(tween(160)) + slideOutVertically(tween(180)) { -it },
      modifier = Modifier
        .align(Alignment.TopCenter)
        .statusBarsPadding()
        .padding(top = 12.dp, start = 24.dp, end = 24.dp)
    ) {
      toastMessage?.let { msg ->
        Box(
          modifier = Modifier
            .shadow(12.dp, CircleShape)
            .clip(CircleShape)
            .background(colors.surfaceHeader)
            .border(1.dp, colors.accent.copy(alpha = 0.5f), CircleShape)
            .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
          Text(
            text = msg,
            color = colors.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
          )
        }
      }
    }

    // TTS error dialog if needed
    ttsError?.let { msg ->
      SunLangoErrorDialog(
        title = "Speech playback",
        message = msg,
        onDismiss = { viewModel.clearTtsError() }
      )
    }
  }
}
