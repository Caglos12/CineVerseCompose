package com.example.cineversecompose.feature.tvshows.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.ui.transition.sharedComposable
import com.example.cineversecompose.feature.tvshows.TvShowsScreen
import kotlinx.serialization.Serializable

@Serializable
data object TvShowsRoute

fun NavController.navigateToTvShows(navOptions: NavOptions? = null) = navigate(TvShowsRoute, navOptions)

fun NavGraphBuilder.tvShowsScreen(onMediaClick: (MediaItem) -> Unit) {
    sharedComposable<TvShowsRoute> {
        TvShowsScreen(onMediaClick = onMediaClick)
    }
}
