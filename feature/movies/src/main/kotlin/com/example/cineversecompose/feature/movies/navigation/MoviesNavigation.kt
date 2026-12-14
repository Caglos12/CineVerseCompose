package com.example.cineversecompose.feature.movies.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.ui.transition.sharedComposable
import com.example.cineversecompose.feature.movies.MoviesScreen
import kotlinx.serialization.Serializable

/** Ruta type-safe (Navigation Compose + kotlinx.serialization). */
@Serializable
data object MoviesRoute

fun NavController.navigateToMovies(navOptions: NavOptions? = null) = navigate(MoviesRoute, navOptions)

fun NavGraphBuilder.moviesScreen(onMediaClick: (MediaItem) -> Unit) {
    sharedComposable<MoviesRoute> {
        MoviesScreen(onMediaClick = onMediaClick)
    }
}
