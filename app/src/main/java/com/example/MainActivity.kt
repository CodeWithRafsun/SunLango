package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SunLangoApp
import com.example.ui.SunLangoViewModel
import com.example.ui.theme.SunLangoTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val appContainer = (application as SunLangoApplication).container

    setContent {
      val vm: SunLangoViewModel = viewModel(factory = SunLangoViewModel.Factory(appContainer))
      val prefs by vm.preferences.collectAsStateWithLifecycle()

      SunLangoTheme(
        themeMode = prefs.themeMode,
        dynamicColor = prefs.dynamicColors,
        fontSizeScale = prefs.fontSizeScale,
        animationsEnabled = prefs.animationsEnabled
      ) {
        SunLangoApp(viewModel = vm)
      }
    }
  }
}
