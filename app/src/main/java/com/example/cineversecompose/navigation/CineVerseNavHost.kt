package com.example.cineversecompose.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.example.cineversecompose.feature.detail.navigation.mediaDetailScreen
import com.example.cineversecompose.feature.detail.navigation.navigateToMediaDetail
import com.example.cineversecompose.feature.movies.navigation.MoviesRoute
import com.example.cineversecompose.feature.movies.navigation.moviesScreen
import com.example.cineversecompose.feature.person.navigation.navigateToPerson
import com.example.cineversecompose.feature.person.navigation.personScreen

/**
 * Grafo de navegación type-safe. Aquí (y sólo aquí) se conectan las features entre sí:
 * detail no conoce a person ni person conoce a detail; app los une con callbacks.
 */
@Composable
fun CineVerseNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = MoviesRoute,
        modifier = modifier,
        // Fades cortos: el movimiento lo ponen los elementos compartidos.
        enterTransition = { fadeIn(tween(TRANSITION_MS)) },
        exitTransition = { fadeOut(tween(TRANSITION_MS)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_MS)) },
        popExitTransition = { fadeOut(tween(TRANSITION_MS)) },
    ) {
        moviesScreen(
            onMediaClick = { item ->
                navController.navigateToMediaDetail(item.id, item.type, item.title, item.posterPath)
            },
        )
        mediaDetailScreen(
            onBack = { navController.popBackStack() },
            onPersonClick = { member ->
                navController.navigateToPerson(member.id, member.name, member.profilePath)
            },
        )
        personScreen(
            onBack = { navController.popBackStack() },
            onCreditClick = { credit ->
                navController.navigateToMediaDetail(credit.mediaId, credit.mediaType, credit.title, credit.posterPath)
            },
        )
    }
}

private const val TRANSITION_MS = 350