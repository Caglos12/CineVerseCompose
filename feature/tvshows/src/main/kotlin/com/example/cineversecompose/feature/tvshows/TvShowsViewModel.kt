package com.example.cineversecompose.feature.tvshows

import com.example.cineversecompose.core.domain.connectivity.NetworkMonitor
import com.example.cineversecompose.core.domain.usecase.GetCategoryMediaUseCase
import com.example.cineversecompose.core.domain.usecase.ObserveFavoriteIdsUseCase
import com.example.cineversecompose.core.domain.usecase.SearchMediaUseCase
import com.example.cineversecompose.core.domain.usecase.ToggleFavoriteUseCase
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.ui.catalog.CatalogViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TvShowsViewModel @Inject constructor(
    getCategoryMedia: GetCategoryMediaUseCase,
    searchMedia: SearchMediaUseCase,
    observeFavoriteIds: ObserveFavoriteIdsUseCase,
    toggleFavorite: ToggleFavoriteUseCase,
    networkMonitor: NetworkMonitor,
) : CatalogViewModel(
    mediaType = MediaType.TV,
    getCategoryMedia = getCategoryMedia,
    searchMedia = searchMedia,
    observeFavoriteIds = observeFavoriteIds,
    toggleFavorite = toggleFavorite,
    networkMonitor = networkMonitor,
)
