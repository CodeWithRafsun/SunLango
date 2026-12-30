package com.example.data.translation

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.model.TranslationMode
import com.example.data.model.TranslationResult

class TranslationRepository(
  private val context: Context,
  private val onlineService: OnlineTranslatorService,
  private val offlineService: MlKitTranslatorService
) {
  fun isNetworkAvailable(): Boolean {
    val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  suspend fun translate(
    text: String,
    sourceLang: String,
    targetLang: String,
    mode: TranslationMode,
    autoDetect: Boolean
  ): Result<TranslationResult> {
    val effectiveSource = if (sourceLang == "auto" && !autoDetect) "en" else sourceLang

    return when (mode) {
      TranslationMode.OFFLINE -> {
        offlineService.translateOffline(text, effectiveSource, targetLang)
      }

      TranslationMode.ONLINE -> {
        if (!isNetworkAvailable()) {
          Result.failure(
            IllegalStateException("No internet connection. Switch to Offline or Automatic mode to use downloaded ML Kit models.")
          )
        } else {
          onlineService.translate(text, effectiveSource, targetLang)
        }
      }

      TranslationMode.AUTOMATIC -> {
        if (isNetworkAvailable()) {
          val online = onlineService.translate(text, effectiveSource, targetLang)
          if (online.isSuccess) return online
          // Fall back to on-device ML Kit if online call fails
          val offlineFallback = offlineService.translateOffline(text, effectiveSource, targetLang)
          if (offlineFallback.isSuccess) return offlineFallback
          online
        } else {
          offlineService.translateOffline(text, effectiveSource, targetLang)
        }
      }
    }
  }
}
