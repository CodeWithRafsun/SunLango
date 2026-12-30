package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.TranslationEntity
import com.example.data.model.FontSizeScale
import com.example.data.model.LanguageModelState
import com.example.data.model.ModelStatus
import com.example.data.model.SupportedLanguages
import com.example.data.model.ThemeMode
import com.example.data.model.TranslationEngine
import com.example.data.model.TranslationMode
import com.example.data.model.UserPreferences
import com.example.data.speech.TtsVoiceOption
import com.example.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TranslateUiState(
  val sourceText: String = "",
  val translatedText: String = "",
  val sourceLang: String = "auto",
  val targetLang: String = "es",
  val detectedLangCode: String? = null,
  val lastEngine: TranslationEngine? = null,
  val isTranslating: Boolean = false,
  val lastSavedId: Long? = null,
  val isCurrentFavorite: Boolean = false,
  val errorMessage: String? = null,
  val mascotBlinkTrigger: Int = 0
)

class SunLangoViewModel(private val container: AppContainer) : ViewModel() {
  private val prefsRepo = container.preferencesRepository
  private val historyRepo = container.historyRepository
  private val modelManager = container.modelManager
  private val translationRepo = container.translationRepository
  private val ttsManager = container.ttsManager

  private val _preferencesLoaded = MutableStateFlow(false)
  val preferencesLoaded: StateFlow<Boolean> = _preferencesLoaded.asStateFlow()

  val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = UserPreferences()
    )

  val allHistory: StateFlow<List<TranslationEntity>> = historyRepo.allTranslations
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val favorites: StateFlow<List<TranslationEntity>> = historyRepo.favorites
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val historyCount: StateFlow<Int> = historyRepo.historyCount
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val favoriteCount: StateFlow<Int> = historyRepo.favoriteCount
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val modelStates: StateFlow<List<LanguageModelState>> = modelManager.modelStates
  val isRefreshingModels: StateFlow<Boolean> = modelManager.isRefreshing
  val modelError: StateFlow<String?> = modelManager.lastError

  val availableVoices: StateFlow<List<TtsVoiceOption>> = ttsManager.availableVoices
  val isSpeaking: StateFlow<Boolean> = ttsManager.isSpeaking
  val ttsError: StateFlow<String?> = ttsManager.error

  val downloadedLanguageCodes: StateFlow<Set<String>> = modelStates
    .combine(preferences) { models, _ ->
      models.filter { it.status == ModelStatus.DOWNLOADED }.map { it.language.code }.toSet()
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  private val _translateState = MutableStateFlow(TranslateUiState())
  val translateState: StateFlow<TranslateUiState> = _translateState.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  init {
    viewModelScope.launch {
      val initial = prefsRepo.preferencesFlow.first()
      _translateState.update {
        it.copy(
          sourceLang = initial.defaultSourceLang,
          targetLang = initial.defaultTargetLang
        )
      }
      _preferencesLoaded.value = true
      modelManager.refreshInstalledModels()
    }
  }

  fun showToast(message: String) {
    _toastMessage.value = message
  }

  fun consumeToast() {
    _toastMessage.value = null
  }

  fun clearModelError() = modelManager.clearError()
  fun clearTtsError() = ttsManager.clearError()
  fun clearTranslateError() {
    _translateState.update { it.copy(errorMessage = null) }
  }

  // --- Translation actions ---
  fun onSourceTextChange(text: String) {
    _translateState.update {
      it.copy(
        sourceText = text,
        errorMessage = null
      )
    }
  }

  fun clearSourceText() {
    _translateState.update {
      it.copy(
        sourceText = "",
        translatedText = "",
        detectedLangCode = null,
        lastEngine = null,
        lastSavedId = null,
        isCurrentFavorite = false,
        errorMessage = null
      )
    }
  }

  fun setSourceLang(code: String) {
    _translateState.update { it.copy(sourceLang = code, detectedLangCode = null, errorMessage = null) }
  }

  fun setTargetLang(code: String) {
    _translateState.update { it.copy(targetLang = code, errorMessage = null) }
  }

  fun swapLanguages() {
    val current = _translateState.value
    val newSource = current.targetLang
    val newTarget = when {
      current.sourceLang != "auto" -> current.sourceLang
      current.detectedLangCode != null && current.detectedLangCode != newSource -> current.detectedLangCode
      else -> if (newSource == "en") "es" else "en"
    }
    _translateState.update {
      it.copy(
        sourceLang = newSource,
        targetLang = newTarget,
        sourceText = if (it.translatedText.isNotBlank()) it.translatedText else it.sourceText,
        translatedText = if (it.translatedText.isNotBlank()) it.sourceText else "",
        detectedLangCode = null,
        mascotBlinkTrigger = it.mascotBlinkTrigger + 1
      )
    }
  }

  fun loadIntoTranslator(entry: TranslationEntity) {
    _translateState.update {
      it.copy(
        sourceText = entry.sourceText,
        translatedText = entry.translatedText,
        sourceLang = entry.sourceLangCode,
        targetLang = entry.targetLangCode,
        detectedLangCode = null,
        lastEngine = if (entry.engineId == TranslationEngine.ML_KIT_OFFLINE.id) {
          TranslationEngine.ML_KIT_OFFLINE
        } else {
          TranslationEngine.GOOGLETRANS_ONLINE
        },
        lastSavedId = entry.id,
        isCurrentFavorite = entry.isFavorite,
        errorMessage = null
      )
    }
  }

  fun translateCurrent() {
    val current = _translateState.value
    val text = current.sourceText.trim()
    if (text.isEmpty()) {
      _translateState.update { it.copy(errorMessage = "Enter some text to translate.") }
      return
    }
    val prefs = preferences.value
    _translateState.update {
      it.copy(
        isTranslating = true,
        errorMessage = null,
        mascotBlinkTrigger = it.mascotBlinkTrigger + 1
      )
    }

    viewModelScope.launch {
      val result = translationRepo.translate(
        text = text,
        sourceLang = current.sourceLang,
        targetLang = current.targetLang,
        mode = prefs.translationMode,
        autoDetect = prefs.autoDetectLanguage
      )

      result.onSuccess { translated ->
        var savedId: Long? = null
        if (prefs.autoSaveHistory) {
          savedId = historyRepo.save(
            TranslationEntity(
              sourceText = translated.sourceText,
              translatedText = translated.translatedText,
              sourceLangCode = translated.sourceLangCode,
              targetLangCode = translated.targetLangCode,
              engineId = translated.engine.id
            )
          )
        }
        _translateState.update {
          it.copy(
            translatedText = translated.translatedText,
            detectedLangCode = translated.detectedLangCode,
            lastEngine = translated.engine,
            isTranslating = false,
            lastSavedId = savedId,
            isCurrentFavorite = false,
            errorMessage = null
          )
        }
      }.onFailure { err ->
        _translateState.update {
          it.copy(
            isTranslating = false,
            errorMessage = err.localizedMessage ?: "Translation failed. Try again."
          )
        }
      }
    }
  }

  fun toggleCurrentFavorite() {
    val current = _translateState.value
    if (current.translatedText.isBlank()) return
    val newFav = !current.isCurrentFavorite
    viewModelScope.launch {
      val existingId = current.lastSavedId
      if (existingId != null) {
        historyRepo.setFavorite(existingId, newFav)
        _translateState.update { it.copy(isCurrentFavorite = newFav) }
      } else {
        // Save entry when user explicitly favorites a translation (even if auto-save history is off)
        val savedId = historyRepo.save(
          TranslationEntity(
            sourceText = current.sourceText.trim(),
            translatedText = current.translatedText.trim(),
            sourceLangCode = current.detectedLangCode ?: current.sourceLang.takeIf { it != "auto" } ?: "en",
            targetLangCode = current.targetLang,
            engineId = (current.lastEngine ?: TranslationEngine.GOOGLETRANS_ONLINE).id,
            isFavorite = true
          )
        )
        _translateState.update { it.copy(lastSavedId = savedId, isCurrentFavorite = true) }
      }
      showToast(if (newFav) "Added to favorites" else "Removed from favorites")
    }
  }

  // --- History & Favorites actions ---
  fun observeHistoryItem(id: Long) = historyRepo.observeById(id)

  fun toggleFavorite(entry: TranslationEntity) {
    viewModelScope.launch {
      val next = !entry.isFavorite
      historyRepo.setFavorite(entry.id, next)
      if (_translateState.value.lastSavedId == entry.id) {
        _translateState.update { it.copy(isCurrentFavorite = next) }
      }
      showToast(if (next) "Added to favorites" else "Removed from favorites")
    }
  }

  fun deleteHistoryItem(id: Long) {
    viewModelScope.launch {
      historyRepo.deleteById(id)
      if (_translateState.value.lastSavedId == id) {
        _translateState.update { it.copy(lastSavedId = null, isCurrentFavorite = false) }
      }
      showToast("Entry deleted")
    }
  }

  fun deleteHistoryItems(ids: List<Long>) {
    viewModelScope.launch {
      historyRepo.deleteByIds(ids)
      if (_translateState.value.lastSavedId in ids) {
        _translateState.update { it.copy(lastSavedId = null, isCurrentFavorite = false) }
      }
      showToast("Deleted ${ids.size} entr${if (ids.size == 1) "y" else "ies"}")
    }
  }

  fun clearAllHistory() {
    viewModelScope.launch {
      historyRepo.clearAll()
      _translateState.update { it.copy(lastSavedId = null, isCurrentFavorite = false) }
      showToast("All history cleared")
    }
  }

  fun clearNonFavoriteHistory() {
    viewModelScope.launch {
      historyRepo.clearNonFavorites()
      showToast("Cleared non-favorite history")
    }
  }

  // --- Offline ML Kit Model actions ---
  fun refreshModels() {
    viewModelScope.launch { modelManager.refreshInstalledModels() }
  }

  fun downloadModel(langCode: String) {
    modelManager.downloadModel(langCode, requireWifi = preferences.value.requireWifiForModels)
  }

  fun deleteModel(langCode: String) {
    modelManager.deleteModel(langCode)
    val name = SupportedLanguages.findByCode(langCode).name
    showToast("Removing $name offline model")
  }

  fun estimatedStorageMb(): Int = modelManager.estimatedDownloadedSizeMb()

  // --- TTS actions ---
  fun speakText(text: String, languageCode: String) {
    val prefs = preferences.value
    val effectiveLang = if (prefs.speechLanguage != "auto") prefs.speechLanguage else languageCode
    ttsManager.speak(
      text = text,
      languageCode = effectiveLang,
      speed = prefs.ttsSpeed,
      pitch = prefs.ttsPitch,
      preferredVoiceName = prefs.ttsVoiceName
    )
  }

  fun stopSpeaking() = ttsManager.stop()

  // --- Preferences actions ---
  fun completeOnboarding() {
    viewModelScope.launch { prefsRepo.setOnboardingCompleted(true) }
  }

  fun resetOnboarding() {
    viewModelScope.launch { prefsRepo.setOnboardingCompleted(false) }
  }

  fun setAppLanguage(code: String) {
    viewModelScope.launch { prefsRepo.updateAppLanguage(code) }
  }

  fun setDefaultSourceLang(code: String) {
    viewModelScope.launch {
      prefsRepo.updateDefaultSourceLang(code)
      _translateState.update { it.copy(sourceLang = code) }
    }
  }

  fun setDefaultTargetLang(code: String) {
    viewModelScope.launch {
      prefsRepo.updateDefaultTargetLang(code)
      _translateState.update { it.copy(targetLang = code) }
    }
  }

  fun setTranslationMode(mode: TranslationMode) {
    viewModelScope.launch { prefsRepo.updateTranslationMode(mode) }
  }

  fun setAutoDetectLanguage(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateAutoDetectLanguage(enabled) }
  }

  fun setAutoSaveHistory(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateAutoSaveHistory(enabled) }
  }

  fun setRequireWifiForModels(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateRequireWifiForModels(enabled) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepo.updateThemeMode(mode) }
  }

  fun setDynamicColors(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateDynamicColors(enabled) }
  }

  fun setFontSizeScale(scale: FontSizeScale) {
    viewModelScope.launch { prefsRepo.updateFontSizeScale(scale) }
  }

  fun setAnimationsEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.updateAnimationsEnabled(enabled) }
  }

  fun setTtsSpeed(speed: Float) {
    viewModelScope.launch { prefsRepo.updateTtsSpeed(speed) }
  }

  fun setTtsPitch(pitch: Float) {
    viewModelScope.launch { prefsRepo.updateTtsPitch(pitch) }
  }

  fun setTtsVoiceName(name: String) {
    viewModelScope.launch { prefsRepo.updateTtsVoiceName(name) }
  }

  fun setSpeechLanguage(code: String) {
    viewModelScope.launch { prefsRepo.updateSpeechLanguage(code) }
  }

  fun resetAllPreferences() {
    viewModelScope.launch {
      prefsRepo.resetPreferences(keepOnboardingComplete = true)
      _translateState.update { it.copy(sourceLang = "auto", targetLang = "es") }
      showToast("Preferences reset to defaults")
    }
  }

  class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return SunLangoViewModel(container) as T
    }
  }
}
