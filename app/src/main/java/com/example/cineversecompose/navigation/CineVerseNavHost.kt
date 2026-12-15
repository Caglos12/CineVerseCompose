package com.example.cineversecompose.navigation

import android.widget.Toast
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.example.cineversecompose.feature.detail.navigation.mediaDetailScreen
import com.example.cineversecompose.feature.detail.navigation.navigateToMediaDetail
import com.example.cineversecompose.feature.movies.navigation.MoviesRoute
import com.example.cineversecompose.feature.movies.navigation.moviesScreen

/**
 * Grafo de navegación type-safe. Aquí (y sólo aquí) se conectan las features entre sí,
 * por eso ninguna feature depende de otra.
 */
@Composable
fun CineVerseNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = MoviesRoute,
        modifier = modifier,
        // Fades cortos: el movimiento lo pone el póster compartido.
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
                // Fase 5: aquí se navegará al detalle del actor.
                Toast.makeText(context, member.name, Toast.LENGTH_SHORT).show()
            },
        )
    }
}

private const val TRANSITION_MS = 350