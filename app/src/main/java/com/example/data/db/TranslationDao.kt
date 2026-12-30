package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TranslationDao {
  @Query("SELECT * FROM translations ORDER BY timestamp DESC")
  fun observeAll(): Flow<List<TranslationEntity>>

  @Query("SELECT * FROM translations WHERE isFavorite = 1 ORDER BY timestamp DESC")
  fun observeFavorites(): Flow<List<TranslationEntity>>

  @Query("SELECT * FROM translations WHERE id = :id LIMIT 1")
  fun observeById(id: Long): Flow<TranslationEntity?>

  @Query("SELECT COUNT(*) FROM translations")
  fun observeHistoryCount(): Flow<Int>

  @Query("SELECT COUNT(*) FROM translations WHERE isFavorite = 1")
  fun observeFavoriteCount(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: TranslationEntity): Long

  @Query("UPDATE translations SET isFavorite = :isFavorite WHERE id = :id")
  suspend fun setFavorite(id: Long, isFavorite: Boolean)

  @Query("DELETE FROM translations WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM translations WHERE id IN (:ids)")
  suspend fun deleteByIds(ids: List<Long>)

  @Query("DELETE FROM translations")
  suspend fun clearAll()

  @Query("DELETE FROM translations WHERE isFavorite = 0")
  suspend fun clearNonFavorites()
}
