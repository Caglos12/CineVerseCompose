package com.example.cineversecompose.feature.favorites.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.onError
import com.example.cineversecompose.core.domain.usecase.ObserveFavoriteUseCase
import com.example.cineversecompose.core.domain.usecase.ToggleFavoriteUseCase
import com.example.cineversecompose.core.model.FavoriteMedia
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.model.toMediaItem
import com.example.cineversecompose.feature.favorites.navigation.FavoriteDetailRoute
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

sealed interface FavoriteDetailUiState {
    data object Loading : FavoriteDetailUiState
    data class Content(val favorite: FavoriteMedia) : FavoriteDetailUiState
    data object Removed : FavoriteDetailUiState
}

data class FavoriteHeaderArgs(
    val id: Int,
    val type: MediaType,
    val title: String,
    val posterPath: String?,
)

/**
 * Detalle "ligero" de favoritos: lee SOLO de Room (funciona sin conexión).
 * Muestra título, portada, sinopsis, director, escritor, calificación y palabras clave.
 */
@HiltViewModel
class FavoriteDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeFavorite: ObserveFavoriteUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<FavoriteDetailRoute>()

    val header = FavoriteHeaderArgs(
        id = route.id,
        type = if (route.isTvShow) MediaType.TV else MediaType.MOVIE,
        title = route.title,
        posterPath = route.posterPath,
    )

    val uiState: StateFlow<FavoriteDetailUiState> = observeFavorite(header.type, header.id)
        .map { favorite ->
            if (favorite == null) FavoriteDetailUiState.Removed else FavoriteDetailUiState.Content(favorite)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoriteDetailUiState.Loading)

    private val _errors = Channel<DataError>(Channel.BUFFERED)
    val errors: Flow<DataError> = _errors.receiveAsFlow()

    fun onRemove() {
        val favorite = (uiState.value as? FavoriteDetailUiState.Content)?.favorite ?: return
        viewModelScope.launch {
            toggleFavorite(favorite.toMediaItem()).onError { error -> _errors.send(error) }
        }
    }
}
