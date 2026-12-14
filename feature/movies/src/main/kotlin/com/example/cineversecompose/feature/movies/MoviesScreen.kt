package com.example.cineversecompose.feature.movies

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.ui.catalog.CatalogScreen

@Composable
internal fun MoviesScreen(
    onMediaClick: (MediaItem) -> Unit,
    viewModel: MoviesViewModel = hiltViewModel(),
) {
    CatalogScreen(
        viewModel = viewModel,
        title = stringResource(R.string.movies_title),
        searchPlaceholder = stringResource(R.string.movies_search_hint),
        onMediaClick = onMediaClick,
    )
}
