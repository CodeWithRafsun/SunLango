package com.example

import android.app.Application
import com.example.di.AppContainer

class SunLangoApplication : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }

  override fun onTerminate() {
    container.ttsManager.shutdown()
    super.onTerminate()
  }
}
