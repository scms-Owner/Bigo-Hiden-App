package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val roomKey: String,
    val queryText: String,
    val inputKind: String,
    val bigoId: String?,
    val roomId: String?,
    val inviteCode: String?,
    val inviteUrl: String?,
    val resolvedUrl: String?,
    val publicTitle: String?,
    val publicDescription: String?,
    val previewImageUrl: String?,
    val httpStatusCode: Int?,
    val lookupStatus: String,
    val checkedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "favorite_rooms")
data class FavoriteRoomEntity(
    @PrimaryKey val roomKey: String,
    val bigoId: String?,
    val roomId: String?,
    val inviteCode: String?,
    val inviteUrl: String?,
    val resolvedUrl: String?,
    val label: String,
    val publicTitle: String?,
    val previewImageUrl: String?,
    val addedAtMillis: Long = System.currentTimeMillis(),
)
