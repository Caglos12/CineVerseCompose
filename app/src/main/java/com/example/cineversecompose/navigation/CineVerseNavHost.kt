package com.example.cineversecompose.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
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
    ) {
        moviesScreen(
            onMediaClick = { item ->
                // Fase 4: aquí se navegará al detalle.
                Toast.makeText(context, item.title, Toast.LENGTH_SHORT).show()
            },
        )
    }
}