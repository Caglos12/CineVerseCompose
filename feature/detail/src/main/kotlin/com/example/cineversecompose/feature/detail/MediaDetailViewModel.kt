package com.example.cineversecompose.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.fold
import com.example.cineversecompose.core.common.result.onError
import com.example.cineversecompose.core.common.result.onSuccess
import com.example.cineversecompose.core.domain.connectivity.NetworkMonitor
import com.example.cineversecompose.core.domain.usecase.GetMediaDetailUseCase
import com.example.cineversecompose.core.domain.usecase.ObserveFavoriteUseCase
import com.example.cineversecompose.core.domain.usecase.ToggleFavoriteUseCase
import com.example.cineversecompose.core.model.MediaDetail
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.model.toMediaItem
import com.example.cineversecompose.feature.detail.navigation.MediaDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Estado persistente: el error a pantalla completa (con Reintentar) vive aquí. */
sealed interface MediaDetailUiState {
    data object Loading : MediaDetailUiState
    data class Success(val detail: MediaDetail) : MediaDetailUiState
    data class Error(val error: DataError) : MediaDetailUiState
}

/** Eventos de un solo uso (Snackbar). */
sealed interface MediaDetailEvent {
    data class FavoriteChanged(val added: Boolean) : MediaDetailEvent
    data class FavoriteFailed(val error: DataError) : MediaDetailEvent
}

/** Datos disponibles desde la ruta (antes de cargar): permiten la transición compartida inmediata. */
data class DetailHeaderArgs(
    val id: Int,
    val type: MediaType,
    val title: String,
    val posterPath: String?,
)

@HiltViewModel
class MediaDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMediaDetail: GetMediaDetailUseCase,
    observeFavorite: ObserveFavoriteUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<MediaDetailRoute>()

    val header = DetailHeaderArgs(
        id = route.id,
        type = if (route.isTvShow) MediaType.TV else MediaType.MOVIE,
        title = route.title,
        posterPath = route.posterPath,
    )

    private val _uiState = MutableStateFlow<MediaDetailUiState>(MediaDetailUiState.Loading)
    val uiState: StateFlow<MediaDetailUiState> = _uiState.asStateFlow()

    val isFavorite: StateFlow<Boolean> = observeFavorite(header.type, header.id)
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /** Sin conexión el tráiler no se intenta cargar. */
    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    private val _events = Channel<MediaDetailEvent>(Channel.BUFFERED)
    val events: Flow<MediaDetailEvent> = _events.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        load()
        // Al volver la conexión: si hubo error se reintenta; si se mostraba la caché, se refresca en silencio.
        viewModelScope.launch {
            networkMonitor.isOnline
                .distinctUntilChanged()
                .drop(1)
                .filter { online -> online }
                .collect {
                    when (val state = _uiState.value) {
                        is MediaDetailUiState.Error -> load()
                        is MediaDetailUiState.Success -> if (state.detail.fromCache) load(showLoading = false)
                        MediaDetailUiState.Loading -> Unit
                    }
                }
        }
    }

    fun retry() = load()

    /** showLoading = false: refresco silencioso; si falla, se conserva lo que ya se mostraba. */
    private fun load(showLoading: Boolean = true) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (showLoading) _uiState.value = MediaDetailUiState.Loading
            val result = getMediaDetail(header.type, header.id)
            _uiState.update { current ->
                result.fold(
                    onSuccess = { detail -> MediaDetailUiState.Success(detail) },
                    onError = { error ->
                        if (!showLoading && current is MediaDetailUiState.Success) current else MediaDetailUiState.Error(error)
                    },
                )
            }
        }
    }

    fun onToggleFavorite() {
        val detail = (uiState.value as? MediaDetailUiState.Success)?.detail ?: return
        viewModelScope.launch {
            toggleFavorite(detail.toMediaItem(), detail)
                .onSuccess { added -> _events.send(MediaDetailEvent.FavoriteChanged(added)) }
                .onError { error -> _events.send(MediaDetailEvent.FavoriteFailed(error)) }
        }
    }
}
