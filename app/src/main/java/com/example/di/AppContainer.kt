package com.example.di

import android.content.Context
import com.example.data.db.SunLangoDatabase
import com.example.data.history.HistoryRepository
import com.example.data.preferences.PreferencesRepository
import com.example.data.speech.TtsManager
import com.example.data.translation.MlKitModelManager
import com.example.data.translation.MlKitTranslatorService
import com.example.data.translation.OnlineTranslatorService
import com.example.data.translation.TranslationRepository

class AppContainer(context: Context) {
  private val appContext = context.applicationContext
  private val database = SunLangoDatabase.getInstance(appContext)

  val preferencesRepository = PreferencesRepository(appContext)
  val historyRepository = HistoryRepository(database.translationDao())
  val modelManager = MlKitModelManager()
  private val onlineTranslatorService = OnlineTranslatorService()
  private val mlKitTranslatorService = MlKitTranslatorService(modelManager)
  val translationRepository = TranslationRepository(
    context = appContext,
    onlineService = onlineTranslatorService,
    offlineService = mlKitTranslatorService
  )
  val ttsManager = TtsManager(appContext)
}
