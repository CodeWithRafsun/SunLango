package com.example.data.history

import com.example.data.db.TranslationDao
import com.example.data.db.TranslationEntity
import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: TranslationDao) {
  val allTranslations: Flow<List<TranslationEntity>> = dao.observeAll()
  val favorites: Flow<List<TranslationEntity>> = dao.observeFavorites()
  val historyCount: Flow<Int> = dao.observeHistoryCount()
  val favoriteCount: Flow<Int> = dao.observeFavoriteCount()

  fun observeById(id: Long): Flow<TranslationEntity?> = dao.observeById(id)

  suspend fun save(entity: TranslationEntity): Long = dao.insert(entity)

  suspend fun setFavorite(id: Long, isFavorite: Boolean) = dao.setFavorite(id, isFavorite)

  suspend fun deleteById(id: Long) = dao.deleteById(id)

  suspend fun deleteByIds(ids: List<Long>) {
    if (ids.isNotEmpty()) dao.deleteByIds(ids)
  }

  suspend fun clearAll() = dao.clearAll()

  suspend fun clearNonFavorites() = dao.clearNonFavorites()
}
