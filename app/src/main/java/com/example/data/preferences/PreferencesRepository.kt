package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.FontSizeScale
import com.example.data.model.ThemeMode
import com.example.data.model.TranslationMode
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.sunLangoDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "sunlango_preferences"
)

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val APP_LANGUAGE = stringPreferencesKey("app_language")
    val DEFAULT_SOURCE_LANG = stringPreferencesKey("default_source_lang")
    val DEFAULT_TARGET_LANG = stringPreferencesKey("default_target_lang")
    val TRANSLATION_MODE = stringPreferencesKey("translation_mode")
    val AUTO_DETECT_LANGUAGE = booleanPreferencesKey("auto_detect_language")
    val AUTO_SAVE_HISTORY = booleanPreferencesKey("auto_save_history")
    val REQUIRE_WIFI_FOR_MODELS = booleanPreferencesKey("require_wifi_for_models")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val DYNAMIC_COLORS = booleanPreferencesKey("dynamic_colors")
    val FONT_SIZE_SCALE = stringPreferencesKey("font_size_scale")
    val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
    val TTS_SPEED = floatPreferencesKey("tts_speed")
    val TTS_PITCH = floatPreferencesKey("tts_pitch")
    val TTS_VOICE_NAME = stringPreferencesKey("tts_voice_name")
    val SPEECH_LANGUAGE = stringPreferencesKey("speech_language")
  }

  val preferencesFlow: Flow<UserPreferences> = context.sunLangoDataStore.data
    .catch { exception ->
      if (exception is IOException) {
        emit(androidx.datastore.preferences.core.emptyPreferences())
      } else {
        throw exception
      }
    }
    .map { prefs ->
      UserPreferences(
        onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
        appLanguage = prefs[Keys.APP_LANGUAGE] ?: "en",
        defaultSourceLang = prefs[Keys.DEFAULT_SOURCE_LANG] ?: "auto",
        defaultTargetLang = prefs[Keys.DEFAULT_TARGET_LANG] ?: "es",
        translationMode = prefs[Keys.TRANSLATION_MODE]
          ?.let { runCatching { TranslationMode.valueOf(it) }.getOrNull() }
          ?: TranslationMode.AUTOMATIC,
        autoDetectLanguage = prefs[Keys.AUTO_DETECT_LANGUAGE] ?: true,
        autoSaveHistory = prefs[Keys.AUTO_SAVE_HISTORY] ?: true,
        requireWifiForModels = prefs[Keys.REQUIRE_WIFI_FOR_MODELS] ?: false,
        themeMode = prefs[Keys.THEME_MODE]
          ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
          ?: ThemeMode.DARK,
        dynamicColors = prefs[Keys.DYNAMIC_COLORS] ?: false,
        fontSizeScale = prefs[Keys.FONT_SIZE_SCALE]
          ?.let { runCatching { FontSizeScale.valueOf(it) }.getOrNull() }
          ?: FontSizeScale.NORMAL,
        animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
        ttsSpeed = (prefs[Keys.TTS_SPEED] ?: 1.0f).coerceIn(0.5f, 2.0f),
        ttsPitch = (prefs[Keys.TTS_PITCH] ?: 1.0f).coerceIn(0.5f, 2.0f),
        ttsVoiceName = prefs[Keys.TTS_VOICE_NAME] ?: "",
        speechLanguage = prefs[Keys.SPEECH_LANGUAGE] ?: "auto"
      )
    }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.sunLangoDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
  }

  suspend fun updateAppLanguage(code: String) {
    context.sunLangoDataStore.edit { it[Keys.APP_LANGUAGE] = code }
  }

  suspend fun updateDefaultSourceLang(code: String) {
    context.sunLangoDataStore.edit { it[Keys.DEFAULT_SOURCE_LANG] = code }
  }

  suspend fun updateDefaultTargetLang(code: String) {
    context.sunLangoDataStore.edit { it[Keys.DEFAULT_TARGET_LANG] = code }
  }

  suspend fun updateTranslationMode(mode: TranslationMode) {
    context.sunLangoDataStore.edit { it[Keys.TRANSLATION_MODE] = mode.name }
  }

  suspend fun updateAutoDetectLanguage(enabled: Boolean) {
    context.sunLangoDataStore.edit { it[Keys.AUTO_DETECT_LANGUAGE] = enabled }
  }

  suspend fun updateAutoSaveHistory(enabled: Boolean) {
    context.sunLangoDataStore.edit { it[Keys.AUTO_SAVE_HISTORY] = enabled }
  }

  suspend fun updateRequireWifiForModels(enabled: Boolean) {
    context.sunLangoDataStore.edit { it[Keys.REQUIRE_WIFI_FOR_MODELS] = enabled }
  }

  suspend fun updateThemeMode(mode: ThemeMode) {
    context.sunLangoDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun updateDynamicColors(enabled: Boolean) {
    context.sunLangoDataStore.edit { it[Keys.DYNAMIC_COLORS] = enabled }
  }

  suspend fun updateFontSizeScale(scale: FontSizeScale) {
    context.sunLangoDataStore.edit { it[Keys.FONT_SIZE_SCALE] = scale.name }
  }

  suspend fun updateAnimationsEnabled(enabled: Boolean) {
    context.sunLangoDataStore.edit { it[Keys.ANIMATIONS_ENABLED] = enabled }
  }

  suspend fun updateTtsSpeed(speed: Float) {
    context.sunLangoDataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.5f, 2.0f) }
  }

  suspend fun updateTtsPitch(pitch: Float) {
    context.sunLangoDataStore.edit { it[Keys.TTS_PITCH] = pitch.coerceIn(0.5f, 2.0f) }
  }

  suspend fun updateTtsVoiceName(voiceName: String) {
    context.sunLangoDataStore.edit { it[Keys.TTS_VOICE_NAME] = voiceName }
  }

  suspend fun updateSpeechLanguage(code: String) {
    context.sunLangoDataStore.edit { it[Keys.SPEECH_LANGUAGE] = code }
  }

  suspend fun resetPreferences(keepOnboardingComplete: Boolean = false) {
    context.sunLangoDataStore.edit { prefs ->
      val wasOnboarded = prefs[Keys.ONBOARDING_COMPLETED] ?: false
      prefs.clear()
      if (keepOnboardingComplete) {
        prefs[Keys.ONBOARDING_COMPLETED] = wasOnboarded
      }
    }
  }
}
