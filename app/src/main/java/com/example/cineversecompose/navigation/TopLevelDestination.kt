package com.example.cineversecompose.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navOptions
import com.example.cineversecompose.R
import com.example.cineversecompose.core.designsystem.icon.CineIcons
import com.example.cineversecompose.feature.favorites.navigation.FavoritesRoute
import com.example.cineversecompose.feature.favorites.navigation.navigateToFavorites
import com.example.cineversecompose.feature.movies.navigation.MoviesRoute
import com.example.cineversecompose.feature.movies.navigation.navigateToMovies
import com.example.cineversecompose.feature.tvshows.navigation.TvShowsRoute
import com.example.cineversecompose.feature.tvshows.navigation.navigateToTvShows
import kotlin.reflect.KClass

/** Las 3 opciones del menú principal. */
enum class TopLevelDestination(
    val route: KClass<*>,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    MOVIES(MoviesRoute::class, R.string.nav_movies, CineIcons.Movie),
    TV_SHOWS(TvShowsRoute::class, R.string.nav_tv, CineIcons.Tv),
    FAVORITES(FavoritesRoute::class, R.string.nav_favorites, Icons.Filled.Favorite),
}

/** ¿En qué pestaña estamos? null = pantalla interna (detalle, actor…). */
fun NavDestination?.topLevelDestination(): TopLevelDestination? =
    TopLevelDestination.entries.firstOrNull { destination ->
        this?.hierarchy?.any { it.hasRoute(destination.route) } == true
    }

/** Cambio de pestaña conservando el estado de cada una (scroll, filtro, búsqueda). */
fun NavController.navigateToTopLevel(destination: TopLevelDestination) {
    val options = navOptions {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    when (destination) {
        TopLevelDestination.MOVIES -> navigateToMovies(options)
        TopLevelDestination.TV_SHOWS -> navigateToTvShows(options)
        TopLevelDestination.FAVORITES -> navigateToFavorites(options)
    }
}