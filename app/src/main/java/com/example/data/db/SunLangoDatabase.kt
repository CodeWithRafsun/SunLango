package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [TranslationEntity::class],
  version = 1,
  exportSchema = false
)
abstract class SunLangoDatabase : RoomDatabase() {
  abstract fun translationDao(): TranslationDao

  companion object {
    @Volatile
    private var instance: SunLangoDatabase? = null

    fun getInstance(context: Context): SunLangoDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          SunLangoDatabase::class.java,
          "sunlango_local.db"
        ).fallbackToDestructiveMigration(dropAllTables = false)
          .build()
          .also { instance = it }
      }
    }
  }
}
