package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "translations")
data class TranslationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val sourceText: String,
  val translatedText: String,
  val sourceLangCode: String,
  val targetLangCode: String,
  val engineId: String,
  val timestamp: Long = System.currentTimeMillis(),
  val isFavorite: Boolean = false
)
