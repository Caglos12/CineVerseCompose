package com.example.cineversecompose.ui

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.cineversecompose.core.ui.transition.LocalSharedTransitionScope
import com.example.cineversecompose.navigation.CineVerseNavHost

/**
 * Raíz de la UI.
 * - Surface: fija el fondo y el color de contenido (onBackground). Sin él, un Text sin color
 *   explícito se dibuja negro aunque el tema sea oscuro.
 * - SharedTransitionLayout: scope de elementos compartidos, publicado con un CompositionLocal
 *   para que cualquier feature lo use sin depender de :app.
 */
@Composable
fun CineVerseApp() {
    val navController = rememberNavController()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        SharedTransitionLayout(Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                CineVerseNavHost(
                    navController = navController,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}