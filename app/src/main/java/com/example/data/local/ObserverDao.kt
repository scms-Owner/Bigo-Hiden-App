package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ObserverDao {
    @Query("SELECT * FROM search_history ORDER BY checkedAtMillis DESC")
    fun observeHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entity: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE roomKey = :roomKey")
    suspend fun deleteHistoryItem(roomKey: String)

    @Query("DELETE FROM search_history")
    suspend fun clearHistory()

    @Query("SELECT * FROM favorite_rooms ORDER BY addedAtMillis DESC")
    fun observeFavorites(): Flow<List<FavoriteRoomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(entity: FavoriteRoomEntity)

    @Query("DELETE FROM favorite_rooms WHERE roomKey = :roomKey")
    suspend fun deleteFavorite(roomKey: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_rooms WHERE roomKey = :roomKey)")
    fun observeIsFavorite(roomKey: String): Flow<Boolean>
}
