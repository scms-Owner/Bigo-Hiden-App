package com.example.data.repository

import com.example.data.local.FavoriteRoomEntity
import com.example.data.local.ObserverDao
import com.example.data.local.PreferencesRepository
import com.example.data.local.SearchHistoryEntity
import com.example.data.model.AppLanguage
import com.example.data.model.InputKind
import com.example.data.model.LookupStatus
import com.example.data.model.NetworkStatus
import com.example.data.model.ParsedBigoInput
import com.example.data.model.PublicRoomSnapshot
import com.example.data.network.BigoPublicResolver
import com.example.data.network.NetworkMonitor
import kotlinx.coroutines.flow.Flow

class ObserverRepository(
    private val dao: ObserverDao,
    private val resolver: BigoPublicResolver,
    private val networkMonitor: NetworkMonitor,
    private val preferences: PreferencesRepository,
) {
    val historyFlow: Flow<List<SearchHistoryEntity>> = dao.observeHistory()
    val favoritesFlow: Flow<List<FavoriteRoomEntity>> = dao.observeFavorites()
    val networkStatusFlow: Flow<NetworkStatus> = networkMonitor.statusFlow
    val languageFlow: Flow<AppLanguage> = preferences.languageFlow

    fun isFavoriteFlow(roomKey: String): Flow<Boolean> = dao.observeIsFavorite(roomKey)

    fun currentNetworkStatus(): NetworkStatus = networkMonitor.currentStatus()

    suspend fun setLanguage(language: AppLanguage) = preferences.setLanguage(language)

    suspend fun lookupAndSave(parsed: ParsedBigoInput): PublicRoomSnapshot {
        val network = networkMonitor.currentStatus()
        if (!network.isConnected) {
            return PublicRoomSnapshot(
                roomKey = parsed.primaryKey,
                queryText = parsed.rawInput,
                inputKind = parsed.kind,
                bigoId = parsed.bigoId,
                roomId = parsed.roomId,
                inviteCode = parsed.inviteCode ?: parsed.shortLinkCode,
                inviteUrl = parsed.normalizedUrl,
                lookupStatus = LookupStatus.OFFLINE,
                errorDetail = "no_internet",
            )
        }

        val snapshot = resolver.resolvePublicRoom(parsed)
        if (parsed.isValid) {
            dao.upsertHistory(
                SearchHistoryEntity(
                    roomKey = snapshot.roomKey,
                    queryText = snapshot.queryText,
                    inputKind = snapshot.inputKind.name,
                    bigoId = snapshot.bigoId,
                    roomId = snapshot.roomId,
                    inviteCode = snapshot.inviteCode,
                    inviteUrl = snapshot.inviteUrl,
                    resolvedUrl = snapshot.resolvedUrl,
                    publicTitle = snapshot.publicTitle,
                    publicDescription = snapshot.publicDescription,
                    previewImageUrl = snapshot.previewImageUrl,
                    httpStatusCode = snapshot.httpStatusCode,
                    lookupStatus = snapshot.lookupStatus.name,
                    checkedAtMillis = snapshot.checkedAtMillis,
                ),
            )
        }
        return snapshot
    }

    suspend fun toggleFavorite(snapshot: PublicRoomSnapshot, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.deleteFavorite(snapshot.roomKey)
        } else {
            dao.upsertFavorite(
                FavoriteRoomEntity(
                    roomKey = snapshot.roomKey,
                    bigoId = snapshot.bigoId,
                    roomId = snapshot.roomId,
                    inviteCode = snapshot.inviteCode,
                    inviteUrl = snapshot.inviteUrl,
                    resolvedUrl = snapshot.resolvedUrl,
                    label = snapshot.displayTitle ?: snapshot.displayIdentifier,
                    publicTitle = snapshot.publicTitle,
                    previewImageUrl = snapshot.previewImageUrl,
                    addedAtMillis = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun removeFavorite(roomKey: String) = dao.deleteFavorite(roomKey)

    suspend fun deleteHistoryItem(roomKey: String) = dao.deleteHistoryItem(roomKey)

    suspend fun clearHistory() = dao.clearHistory()

    fun historyEntityToSnapshot(entity: SearchHistoryEntity): PublicRoomSnapshot = PublicRoomSnapshot(
        roomKey = entity.roomKey,
        queryText = entity.queryText,
        inputKind = runCatching { InputKind.valueOf(entity.inputKind) }.getOrDefault(InputKind.BIGO_ID),
        bigoId = entity.bigoId,
        roomId = entity.roomId,
        inviteCode = entity.inviteCode,
        inviteUrl = entity.inviteUrl,
        resolvedUrl = entity.resolvedUrl,
        publicTitle = entity.publicTitle,
        publicDescription = entity.publicDescription,
        previewImageUrl = entity.previewImageUrl,
        httpStatusCode = entity.httpStatusCode,
        lookupStatus = runCatching { LookupStatus.valueOf(entity.lookupStatus) }
            .getOrDefault(LookupStatus.RESTRICTED_OR_REDIRECT_ONLY),
        checkedAtMillis = entity.checkedAtMillis,
    )

    fun favoriteEntityToSnapshot(entity: FavoriteRoomEntity): PublicRoomSnapshot = PublicRoomSnapshot(
        roomKey = entity.roomKey,
        queryText = entity.bigoId ?: entity.inviteUrl ?: entity.roomId ?: entity.label,
        inputKind = when {
            !entity.roomId.isNullOrBlank() && entity.bigoId.isNullOrBlank() -> InputKind.ROOM_ID
            entity.bigoId?.any { !it.isDigit() } == true -> InputKind.CUSTOM_BIGO_ID
            else -> InputKind.BIGO_ID
        },
        bigoId = entity.bigoId,
        roomId = entity.roomId,
        inviteCode = entity.inviteCode,
        inviteUrl = entity.inviteUrl,
        resolvedUrl = entity.resolvedUrl,
        publicTitle = entity.publicTitle ?: entity.label,
        previewImageUrl = entity.previewImageUrl,
        lookupStatus = LookupStatus.RESTRICTED_OR_REDIRECT_ONLY,
        checkedAtMillis = entity.addedAtMillis,
    )
}
