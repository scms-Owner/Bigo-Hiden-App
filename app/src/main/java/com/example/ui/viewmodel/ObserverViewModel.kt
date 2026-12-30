package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.FavoriteRoomEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.model.AppLanguage
import com.example.data.model.NetworkStatus
import com.example.data.model.ParsedBigoInput
import com.example.data.model.PublicRoomSnapshot
import com.example.data.model.SearchMode
import com.example.data.parser.BigoInputParser
import com.example.data.repository.ObserverRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ObserverUiEvent {
    data object OpenObserverScreen : ObserverUiEvent
    data class ShowMessage(val messageKey: String) : ObserverUiEvent
}

data class ObserverUiState(
    val searchMode: SearchMode = SearchMode.BIGO_ID,
    val idInput: String = "",
    val parsedPreview: ParsedBigoInput? = null,
    val isSearching: Boolean = false,
    val isRefreshingObserver: Boolean = false,
    val validationErrorKey: String? = null,
    val currentSnapshot: PublicRoomSnapshot? = null,
    val libraryFilter: String = "",
    val isFullscreenStage: Boolean = false,
)

class ObserverViewModel(
    private val repository: ObserverRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ObserverUiState())
    val uiState: StateFlow<ObserverUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ObserverUiEvent>()
    val events: SharedFlow<ObserverUiEvent> = _events.asSharedFlow()

    val history: StateFlow<List<SearchHistoryEntity>> = repository.historyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteRoomEntity>> = repository.favoritesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val networkStatus: StateFlow<NetworkStatus> = repository.networkStatusFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.currentNetworkStatus())

    val language: StateFlow<AppLanguage> = repository.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.BN)

    fun setLanguage(newLanguage: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(newLanguage)
        }
    }

    fun toggleLanguage() {
        val next = if (language.value == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
        setLanguage(next)
    }

    fun setSearchMode(mode: SearchMode) {
        _uiState.update { state ->
            val preview = computePreview(state.idInput, mode)
            state.copy(
                searchMode = mode,
                parsedPreview = preview,
                validationErrorKey = null,
            )
        }
    }

    fun updateIdInput(value: String) {
        _uiState.update { state ->
            val preview = computePreview(value, state.searchMode)
            state.copy(
                idInput = value,
                parsedPreview = preview,
                validationErrorKey = null,
            )
        }
    }

    fun applySharedText(sharedText: String) {
        val parsed = BigoInputParser.parse(sharedText, mode = SearchMode.BIGO_ID)
        val extracted = parsed.bigoId ?: parsed.roomId ?: sharedText.trim()
        _uiState.update { state ->
            state.copy(
                searchMode = if (parsed.roomId != null && parsed.bigoId == null) SearchMode.ROOM_ID else SearchMode.BIGO_ID,
                idInput = extracted,
                parsedPreview = parsed.takeIf { it.isValid },
                validationErrorKey = null,
            )
        }
        viewModelScope.launch {
            _events.emit(ObserverUiEvent.ShowMessage("share_received"))
        }
    }

    fun clearInputs() {
        _uiState.update {
            it.copy(
                idInput = "",
                parsedPreview = null,
                validationErrorKey = null,
            )
        }
    }

    fun submitSearch(openObserverOnSuccess: Boolean = true) {
        val state = _uiState.value
        val parsed = BigoInputParser.parse(state.idInput, state.searchMode)
        if (!parsed.isValid) {
            _uiState.update {
                it.copy(
                    parsedPreview = null,
                    validationErrorKey = parsed.validationErrorKey ?: "invalid_id",
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSearching = true,
                    validationErrorKey = null,
                    parsedPreview = parsed,
                )
            }
            val snapshot = repository.lookupAndSave(parsed)
            _uiState.update {
                it.copy(
                    isSearching = false,
                    currentSnapshot = snapshot,
                    isFullscreenStage = false,
                )
            }
            if (openObserverOnSuccess) {
                _events.emit(ObserverUiEvent.OpenObserverScreen)
            }
        }
    }

    fun searchExactId(id: String, mode: SearchMode = SearchMode.BIGO_ID) {
        _uiState.update {
            it.copy(
                searchMode = mode,
                idInput = id,
                parsedPreview = computePreview(id, mode),
                validationErrorKey = null,
            )
        }
        submitSearch(openObserverOnSuccess = true)
    }

    fun openFromHistory(entity: SearchHistoryEntity) {
        val snapshot = repository.historyEntityToSnapshot(entity)
        _uiState.update {
            it.copy(
                currentSnapshot = snapshot,
                isFullscreenStage = false,
            )
        }
        viewModelScope.launch {
            _events.emit(ObserverUiEvent.OpenObserverScreen)
        }
    }

    fun openFromFavorite(entity: FavoriteRoomEntity) {
        val snapshot = repository.favoriteEntityToSnapshot(entity)
        _uiState.update {
            it.copy(
                currentSnapshot = snapshot,
                isFullscreenStage = false,
            )
        }
        viewModelScope.launch {
            _events.emit(ObserverUiEvent.OpenObserverScreen)
        }
    }

    fun openCurrentSnapshot() {
        if (_uiState.value.currentSnapshot != null) {
            viewModelScope.launch {
                _events.emit(ObserverUiEvent.OpenObserverScreen)
            }
        }
    }

    fun refreshCurrentObserver() {
        val current = _uiState.value.currentSnapshot ?: return
        val mode = if (current.roomId != null && current.bigoId == null) SearchMode.ROOM_ID else SearchMode.BIGO_ID
        val idToCheck = current.bigoId ?: current.roomId ?: current.queryText
        val parsed = BigoInputParser.parse(idToCheck, mode)
        if (!parsed.isValid) return

        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingObserver = true) }
            val refreshed = repository.lookupAndSave(parsed)
            _uiState.update {
                it.copy(
                    isRefreshingObserver = false,
                    currentSnapshot = refreshed,
                )
            }
        }
    }

    fun toggleFavorite(snapshot: PublicRoomSnapshot) {
        val currentlyFav = favorites.value.any { it.roomKey == snapshot.roomKey }
        viewModelScope.launch {
            repository.toggleFavorite(snapshot, currentlyFav)
        }
    }

    fun removeFavorite(roomKey: String) {
        viewModelScope.launch {
            repository.removeFavorite(roomKey)
        }
    }

    fun deleteHistoryItem(roomKey: String) {
        viewModelScope.launch {
            repository.deleteHistoryItem(roomKey)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun updateLibraryFilter(filter: String) {
        _uiState.update { it.copy(libraryFilter = filter) }
    }

    fun toggleFullscreenStage() {
        _uiState.update { it.copy(isFullscreenStage = !it.isFullscreenStage) }
    }

    private fun computePreview(id: String, mode: SearchMode): ParsedBigoInput? {
        if (id.isBlank()) return null
        return BigoInputParser.parse(id, mode).takeIf { it.isValid }
    }

    class Factory(private val repository: ObserverRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ObserverViewModel(repository) as T
        }
    }
}
