package com.example.data.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class TtsVoiceOption(
  val name: String,
  val displayLabel: String,
  val localeTag: String
)

class TtsManager(context: Context) {
  private var tts: TextToSpeech? = null
  private val _isReady = MutableStateFlow(false)
  val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  private val _availableVoices = MutableStateFlow<List<TtsVoiceOption>>(emptyList())
  val availableVoices: StateFlow<List<TtsVoiceOption>> = _availableVoices.asStateFlow()

  private val _error = MutableStateFlow<String?>(null)
  val error: StateFlow<String?> = _error.asStateFlow()

  init {
    tts = TextToSpeech(context.applicationContext) { status ->
      if (status == TextToSpeech.SUCCESS) {
        _isReady.value = true
        loadVoices()
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
          override fun onStart(utteranceId: String?) {
            _isSpeaking.value = true
          }

          override fun onDone(utteranceId: String?) {
            _isSpeaking.value = false
          }

          @Deprecated("Deprecated in Java")
          override fun onError(utteranceId: String?) {
            _isSpeaking.value = false
          }
        })
      } else {
        _error.value = "Text-to-speech is not available on this device."
      }
    }
  }

  private fun loadVoices() {
    val engine = tts ?: return
    val voices: Set<Voice> = runCatching { engine.voices.orEmpty() }.getOrDefault(emptySet())
    _availableVoices.value = voices
      .sortedBy { it.locale.displayName }
      .take(40)
      .map { v ->
        TtsVoiceOption(
          name = v.name,
          displayLabel = "${v.locale.displayName} (${if (v.isNetworkConnectionRequired) "Online" else "Device"})",
          localeTag = v.locale.toLanguageTag()
        )
      }
  }

  fun clearError() {
    _error.value = null
  }

  fun speak(
    text: String,
    languageCode: String,
    speed: Float = 1.0f,
    pitch: Float = 1.0f,
    preferredVoiceName: String = ""
  ) {
    val engine = tts
    if (engine == null || !_isReady.value) {
      _error.value = "Text-to-speech engine is not ready yet."
      return
    }
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return

    engine.setSpeechRate(speed.coerceIn(0.5f, 2.0f))
    engine.setPitch(pitch.coerceIn(0.5f, 2.0f))

    val targetLocale = if (languageCode == "auto" || languageCode.isBlank()) {
      Locale.getDefault()
    } else {
      Locale.forLanguageTag(languageCode)
    }

    if (preferredVoiceName.isNotBlank()) {
      val matchingVoice = runCatching {
        engine.voices?.firstOrNull { it.name == preferredVoiceName }
      }.getOrNull()
      if (matchingVoice != null) {
        engine.voice = matchingVoice
      } else {
        engine.language = targetLocale
      }
    } else {
      val langResult = engine.isLanguageAvailable(targetLocale)
      if (langResult >= TextToSpeech.LANG_AVAILABLE) {
        engine.language = targetLocale
      } else {
        engine.language = Locale.getDefault()
      }
    }

    engine.speak(trimmed, TextToSpeech.QUEUE_FLUSH, null, "sunlango_${System.currentTimeMillis()}")
  }

  fun stop() {
    tts?.stop()
    _isSpeaking.value = false
  }

  fun shutdown() {
    tts?.stop()
    tts?.shutdown()
    tts = null
  }
}
