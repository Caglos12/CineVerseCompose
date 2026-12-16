package com.example.cineversecompose.feature.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.onError
import com.example.cineversecompose.core.common.result.onSuccess
import com.example.cineversecompose.core.domain.usecase.ObserveFavoritesUseCase
import com.example.cineversecompose.core.domain.usecase.RestoreFavoriteUseCase
import com.example.cineversecompose.core.domain.usecase.ToggleFavoriteUseCase
import com.example.cineversecompose.core.model.FavoriteMedia
import com.example.cineversecompose.core.model.toMediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data object Empty : FavoritesUiState
    data class Content(val favorites: List<FavoriteMedia>) : FavoritesUiState
}

sealed interface FavoritesEvent {
    data class Removed(val favorite: FavoriteMedia) : FavoritesEvent
    data class Failed(val error: DataError) : FavoritesEvent
}

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val restoreFavorite: RestoreFavoriteUseCase,
) : ViewModel() {

    val uiState: StateFlow<FavoritesUiState> = observeFavorites()
        .map { favorites ->
            if (favorites.isEmpty()) FavoritesUiState.Empty else FavoritesUiState.Content(favorites)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState.Loading)

    private val _events = Channel<FavoritesEvent>(Channel.BUFFERED)
    val events: Flow<FavoritesEvent> = _events.receiveAsFlow()

    fun onRemove(favorite: FavoriteMedia) {
        viewModelScope.launch {
            toggleFavorite(favorite.toMediaItem())
                .onSuccess { _events.send(FavoritesEvent.Removed(favorite)) }
                .onError { error -> _events.send(FavoritesEvent.Failed(error)) }
        }
    }

    fun onUndo(favorite: FavoriteMedia) {
        viewModelScope.launch {
            restoreFavorite(favorite).onError { error -> _events.send(FavoritesEvent.Failed(error)) }
        }
    }
}
