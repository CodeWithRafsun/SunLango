package com.example.data.translation

import com.example.data.model.SupportedLanguages
import com.example.data.model.TranslationEngine
import com.example.data.model.TranslationResult
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Real Google ML Kit on-device translation & language identification client.
 * Never auto-downloads models silently during translation — requires explicit user download
 * in the Offline Language Manager or Onboarding.
 */
class MlKitTranslatorService(
  private val modelManager: MlKitModelManager
) {
  suspend fun identifyLanguage(text: String): String? = withContext(Dispatchers.IO) {
    val trimmed = text.trim()
    if (trimmed.length < 2) return@withContext null
    runCatching {
      val identifier = LanguageIdentification.getClient()
      try {
        suspendCancellableCoroutine<String> { cont ->
          identifier.identifyLanguage(trimmed)
            .addOnSuccessListener { code -> cont.resume(code) }
            .addOnFailureListener { e -> cont.resumeWithException(e) }
        }.takeIf { it != "und" && it.isNotBlank() }
      } finally {
        identifier.close()
      }
    }.getOrNull()
  }

  suspend fun translateOffline(
    text: String,
    sourceLang: String,
    targetLang: String
  ): Result<TranslationResult> = withContext(Dispatchers.IO) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) {
      return@withContext Result.failure(IllegalArgumentException("Enter text to translate."))
    }

    runCatching {
      val resolvedSource = if (sourceLang == "auto") {
        identifyLanguage(trimmed)
          ?: throw IllegalStateException(
            "Could not detect language offline. Select a source language manually."
          )
      } else {
        sourceLang
      }

      val sourceInfo = SupportedLanguages.findByCode(resolvedSource)
      val targetInfo = SupportedLanguages.findByCode(targetLang)
      val sourceTag = sourceInfo.mlKitTag
        ?: throw IllegalStateException("${sourceInfo.name} is not supported for offline ML Kit translation.")
      val targetTag = targetInfo.mlKitTag
        ?: throw IllegalStateException("${targetInfo.name} is not supported for offline ML Kit translation.")

      if (resolvedSource == targetLang) {
        return@runCatching TranslationResult(
          sourceText = trimmed,
          translatedText = trimmed,
          sourceLangCode = resolvedSource,
          detectedLangCode = if (sourceLang == "auto") resolvedSource else null,
          targetLangCode = targetLang,
          engine = TranslationEngine.ML_KIT_OFFLINE
        )
      }

      val missingModels = mutableListOf<String>()
      if (!modelManager.verifyModelDownloaded(resolvedSource)) {
        missingModels.add(sourceInfo.name)
      }
      if (!modelManager.verifyModelDownloaded(targetLang)) {
        missingModels.add(targetInfo.name)
      }
      if (missingModels.isNotEmpty()) {
        throw IllegalStateException(
          "Offline model not downloaded for ${missingModels.joinToString(" & ")}. Download it in the Languages tab."
        )
      }

      val options = TranslatorOptions.Builder()
        .setSourceLanguage(sourceTag)
        .setTargetLanguage(targetTag)
        .build()
      val translator = Translation.getClient(options)
      try {
        val output = suspendCancellableCoroutine<String> { cont ->
          translator.translate(trimmed)
            .addOnSuccessListener { translated -> cont.resume(translated) }
            .addOnFailureListener { e -> cont.resumeWithException(e) }
        }
        TranslationResult(
          sourceText = trimmed,
          translatedText = output,
          sourceLangCode = resolvedSource,
          detectedLangCode = if (sourceLang == "auto") resolvedSource else null,
          targetLangCode = targetLang,
          engine = TranslationEngine.ML_KIT_OFFLINE
        )
      } finally {
        translator.close()
      }
    }
  }
}
