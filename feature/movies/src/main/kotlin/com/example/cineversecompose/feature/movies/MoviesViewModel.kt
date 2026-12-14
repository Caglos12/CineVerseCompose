package com.example.cineversecompose.feature.movies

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
class MoviesViewModel @Inject constructor(
    getCategoryMedia: GetCategoryMediaUseCase,
    searchMedia: SearchMediaUseCase,
    observeFavoriteIds: ObserveFavoriteIdsUseCase,
    toggleFavorite: ToggleFavoriteUseCase,
    networkMonitor: NetworkMonitor,
) : CatalogViewModel(
    mediaType = MediaType.MOVIE,
    getCategoryMedia = getCategoryMedia,
    searchMedia = searchMedia,
    observeFavoriteIds = observeFavoriteIds,
    toggleFavorite = toggleFavorite,
    networkMonitor = networkMonitor,
)
