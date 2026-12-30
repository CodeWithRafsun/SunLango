package com.example.data.translation

import com.example.data.model.LanguageModelState
import com.example.data.model.ModelStatus
import com.example.data.model.SupportedLanguages
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateRemoteModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Manages real Google ML Kit on-device translation models via RemoteModelManager.
 * Tracks real installed state without faking downloaded models.
 */
class MlKitModelManager {
  private val remoteModelManager: RemoteModelManager by lazy { RemoteModelManager.getInstance() }
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val activeJobs = mutableMapOf<String, Job>()

  private val _modelStates = MutableStateFlow<List<LanguageModelState>>(
    SupportedLanguages.ALL.map { lang ->
      LanguageModelState(
        language = lang,
        status = if (lang.isOfflineSupported) ModelStatus.NOT_DOWNLOADED else ModelStatus.UNSUPPORTED
      )
    }
  )
  val modelStates: StateFlow<List<LanguageModelState>> = _modelStates.asStateFlow()

  private val _isRefreshing = MutableStateFlow(false)
  val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

  private val _lastError = MutableStateFlow<String?>(null)
  val lastError: StateFlow<String?> = _lastError.asStateFlow()

  fun clearError() {
    _lastError.value = null
  }

  suspend fun refreshInstalledModels() = withContext(Dispatchers.IO) {
    _isRefreshing.value = true
    runCatching {
      val downloadedTags = fetchDownloadedModelTags()
      _modelStates.update { current ->
        current.map { item ->
          when {
            !item.language.isOfflineSupported -> item.copy(status = ModelStatus.UNSUPPORTED, progress = 0f)
            item.status == ModelStatus.DOWNLOADING || item.status == ModelStatus.DELETING -> item
            item.language.mlKitTag in downloadedTags -> item.copy(
              status = ModelStatus.DOWNLOADED,
              progress = 1f,
              errorMessage = null
            )
            item.status == ModelStatus.FAILED -> item
            else -> item.copy(
              status = ModelStatus.NOT_DOWNLOADED,
              progress = 0f,
              errorMessage = null
            )
          }
        }
      }
    }.onFailure { err ->
      _lastError.value = "Unable to read installed ML Kit models: ${err.localizedMessage ?: "unknown error"}"
    }
    _isRefreshing.value = false
  }

  fun isModelDownloaded(langCode: String): Boolean {
    val state = _modelStates.value.firstOrNull { it.language.code == langCode }
    return state?.status == ModelStatus.DOWNLOADED
  }

  suspend fun verifyModelDownloaded(langCode: String): Boolean = withContext(Dispatchers.IO) {
    val lang = SupportedLanguages.findByCode(langCode)
    val tag = lang.mlKitTag ?: return@withContext false
    runCatching {
      val model = TranslateRemoteModel.Builder(tag).build()
      suspendCancellableCoroutine { cont ->
        remoteModelManager.isModelDownloaded(model)
          .addOnSuccessListener { downloaded -> cont.resume(downloaded) }
          .addOnFailureListener { cont.resume(false) }
      }
    }.getOrDefault(false)
  }

  fun downloadModel(langCode: String, requireWifi: Boolean = false) {
    val lang = SupportedLanguages.findByCode(langCode)
    val tag = lang.mlKitTag
    if (tag == null) {
      updateState(langCode) {
        it.copy(status = ModelStatus.UNSUPPORTED, errorMessage = "Offline model not supported for ${lang.name}.")
      }
      return
    }
    // Prevent duplicate downloads
    if (activeJobs[langCode]?.isActive == true) return
    val currentStatus = _modelStates.value.firstOrNull { it.language.code == langCode }?.status
    if (currentStatus == ModelStatus.DOWNLOADED || currentStatus == ModelStatus.DOWNLOADING) return

    updateState(langCode) {
      it.copy(status = ModelStatus.DOWNLOADING, progress = 0.08f, errorMessage = null)
    }

    val progressJob = scope.launch {
      // Smooth indeterminate-like progression indicator since ML Kit does not report byte percentages
      var p = 0.08f
      while (p < 0.88f) {
        delay(450L)
        p = (p + 0.07f).coerceAtMost(0.88f)
        updateState(langCode) { state ->
          if (state.status == ModelStatus.DOWNLOADING) state.copy(progress = p) else state
        }
      }
    }

    val job = scope.launch {
      try {
        val model = TranslateRemoteModel.Builder(tag).build()
        val conditionsBuilder = DownloadConditions.Builder()
        if (requireWifi) {
          conditionsBuilder.requireWifi()
        }
        val conditions = conditionsBuilder.build()

        suspendCancellableCoroutine { cont ->
          remoteModelManager.download(model, conditions)
            .addOnSuccessListener { cont.resume(Unit) }
            .addOnFailureListener { e -> cont.resumeWithException(e) }
        }
        progressJob.cancel()
        updateState(langCode) {
          it.copy(status = ModelStatus.DOWNLOADED, progress = 1f, errorMessage = null)
        }
      } catch (e: Exception) {
        progressJob.cancel()
        val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
          ?: "Download failed. Check your connection and try again."
        updateState(langCode) {
          it.copy(status = ModelStatus.FAILED, progress = 0f, errorMessage = msg)
        }
        _lastError.value = "${lang.name}: $msg"
      } finally {
        activeJobs.remove(langCode)
      }
    }
    activeJobs[langCode] = job
  }

  fun deleteModel(langCode: String) {
    val lang = SupportedLanguages.findByCode(langCode)
    val tag = lang.mlKitTag ?: return
    if (activeJobs[langCode]?.isActive == true) return

    updateState(langCode) {
      it.copy(status = ModelStatus.DELETING, progress = 0f, errorMessage = null)
    }

    val job = scope.launch {
      try {
        val model = TranslateRemoteModel.Builder(tag).build()
        suspendCancellableCoroutine { cont ->
          remoteModelManager.deleteDownloadedModel(model)
            .addOnSuccessListener { cont.resume(Unit) }
            .addOnFailureListener { e -> cont.resumeWithException(e) }
        }
        updateState(langCode) {
          it.copy(status = ModelStatus.NOT_DOWNLOADED, progress = 0f, errorMessage = null)
        }
      } catch (e: Exception) {
        val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
          ?: "Could not remove model."
        updateState(langCode) {
          it.copy(status = ModelStatus.FAILED, progress = 0f, errorMessage = msg)
        }
        _lastError.value = "${lang.name}: $msg"
      } finally {
        activeJobs.remove(langCode)
      }
    }
    activeJobs[langCode] = job
  }

  fun estimatedDownloadedSizeMb(): Int {
    return _modelStates.value
      .filter { it.status == ModelStatus.DOWNLOADED }
      .sumOf { it.language.approxSizeMb }
  }

  private suspend fun fetchDownloadedModelTags(): Set<String> =
    suspendCancellableCoroutine { cont ->
      remoteModelManager.getDownloadedModels(TranslateRemoteModel::class.java)
        .addOnSuccessListener { models ->
          cont.resume(models.map { it.language }.toSet())
        }
        .addOnFailureListener { e ->
          cont.resumeWithException(e)
        }
    }

  private fun updateState(langCode: String, transform: (LanguageModelState) -> LanguageModelState) {
    _modelStates.update { list ->
      list.map { if (it.language.code == langCode) transform(it) else it }
    }
  }
}
