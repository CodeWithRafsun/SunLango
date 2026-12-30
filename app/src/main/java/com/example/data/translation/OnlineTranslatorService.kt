package com.example.data.translation

import com.example.data.model.TranslationEngine
import com.example.data.model.TranslationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Online translation client using a Googletrans-compatible unofficial HTTP interface.
 * Never logs translation text or user input.
 */
class OnlineTranslatorService(
  private val client: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(12, TimeUnit.SECONDS)
    .readTimeout(15, TimeUnit.SECONDS)
    .build()
) {
  suspend fun translate(
    text: String,
    sourceLang: String,
    targetLang: String
  ): Result<TranslationResult> = withContext(Dispatchers.IO) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) {
      return@withContext Result.failure(IllegalArgumentException("Enter text to translate."))
    }

    runCatching {
      val url = "https://translate.googleapis.com/translate_a/single".toHttpUrl().newBuilder()
        .addQueryParameter("client", "gtx")
        .addQueryParameter("sl", if (sourceLang.isBlank()) "auto" else sourceLang)
        .addQueryParameter("tl", targetLang)
        .addQueryParameter("dt", "t")
        .addQueryParameter("q", trimmed)
        .build()

      val request = Request.Builder()
        .url(url)
        .header("Accept", "application/json")
        .get()
        .build()

      client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
          throw IOException("Online translation service returned HTTP ${response.code}.")
        }
        val body = response.body?.string()
          ?: throw IOException("Empty response from online translation service.")

        val root = JSONArray(body)
        val segments = root.optJSONArray(0)
          ?: throw IOException("Unexpected response format from translation service.")

        val translatedBuilder = StringBuilder()
        for (i in 0 until segments.length()) {
          val segment = segments.optJSONArray(i)
          val chunk = segment?.optString(0).orEmpty()
          translatedBuilder.append(chunk)
        }

        val detected = root.optString(2).takeIf { it.isNotBlank() && it != "null" }
        val finalSource = if (sourceLang == "auto") detected ?: "auto" else sourceLang
        val translatedText = translatedBuilder.toString().trim()

        if (translatedText.isEmpty()) {
          throw IOException("Translation returned empty text.")
        }

        TranslationResult(
          sourceText = trimmed,
          translatedText = translatedText,
          sourceLangCode = finalSource,
          detectedLangCode = detected,
          targetLangCode = targetLang,
          engine = TranslationEngine.GOOGLETRANS_ONLINE
        )
      }
    }
  }
}
