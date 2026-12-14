package com.example.cineversecompose.core.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.onError
import com.example.cineversecompose.core.domain.connectivity.NetworkMonitor
import com.example.cineversecompose.core.domain.usecase.GetCategoryMediaUseCase
import com.example.cineversecompose.core.domain.usecase.ObserveFavoriteIdsUseCase
import com.example.cineversecompose.core.domain.usecase.SearchMediaUseCase
import com.example.cineversecompose.core.domain.usecase.ToggleFavoriteUseCase
import com.example.cineversecompose.core.model.MediaCategory
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.model.MediaType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Evento de un solo uso: se consume una vez (Snackbar) y no sobrevive en el estado. */
sealed interface CatalogEvent {
    data class FavoriteFailed(val error: DataError) : CatalogEvent
}

private sealed interface CatalogSource {
    data class Category(val category: MediaCategory) : CatalogSource
    data class Search(val query: String) : CatalogSource
}

/**
 * Lógica compartida de Películas y Series: filtros, búsqueda con debounce,
 * paginación y favoritos. Cada feature sólo hereda indicando su [MediaType].
 */
abstract class CatalogViewModel(
    private val mediaType: MediaType,
    getCategoryMedia: GetCategoryMediaUseCase,
    searchMedia: SearchMediaUseCase,
    observeFavoriteIds: ObserveFavoriteIdsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    val categories: List<MediaCategory> = MediaCategory.forType(mediaType)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedCategory = MutableStateFlow(categories.first())
    val selectedCategory: StateFlow<MediaCategory> = _selectedCategory.asStateFlow()

    val favoriteIds: StateFlow<Set<Int>> = observeFavoriteIds(mediaType)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    /** Al volver la conexión, la pantalla reintenta automáticamente lo que falló. */
    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    private val _events = Channel<CatalogEvent>(Channel.BUFFERED)
    val events: Flow<CatalogEvent> = _events.receiveAsFlow()

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val items: Flow<PagingData<MediaItem>> = combine(
        _query
            .debounce { text -> if (text.isBlank()) 0L else SEARCH_DEBOUNCE_MS }
            .map { it.trim() }
            .distinctUntilChanged(),
        _selectedCategory,
    ) { text, category ->
        if (text.length >= MIN_QUERY_LENGTH) CatalogSource.Search(text) else CatalogSource.Category(category)
    }
        // Cambiar de filtro mientras se busca no relanza la búsqueda.
        .distinctUntilChanged()
        .flatMapLatest { source ->
            when (source) {
                is CatalogSource.Search -> searchMedia(mediaType, source.query)
                is CatalogSource.Category -> getCategoryMedia(source.category)
            }
        }
        .cachedIn(viewModelScope)

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun onCategorySelected(category: MediaCategory) {
        _selectedCategory.value = category
    }

    fun onToggleFavorite(item: MediaItem) {
        viewModelScope.launch {
            toggleFavorite(item).onError { error ->
                _events.send(CatalogEvent.FavoriteFailed(error))
            }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
        const val MIN_QUERY_LENGTH = 2
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
