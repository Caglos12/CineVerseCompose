package com.example.cineversecompose.feature.tvshows

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.ui.catalog.CatalogScreen

@Composable
internal fun TvShowsScreen(
    onMediaClick: (MediaItem) -> Unit,
    viewModel: TvShowsViewModel = hiltViewModel(),
) {
    CatalogScreen(
        viewModel = viewModel,
        title = stringResource(R.string.tv_title),
        searchPlaceholder = stringResource(R.string.tv_search_hint),
        onMediaClick = onMediaClick,
    )
}
