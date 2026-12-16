package com.example.cineversecompose.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cineversecompose.core.ui.transition.LocalSharedTransitionScope
import com.example.cineversecompose.navigation.CineVerseNavHost
import com.example.cineversecompose.navigation.TopLevelDestination
import com.example.cineversecompose.navigation.navigateToTopLevel
import com.example.cineversecompose.navigation.topLevelDestination

/**
 * Raíz de la UI.
 * - Scaffold: fondo y color de contenido del tema (sustituye al Surface de la fase anterior).
 * - Barra inferior TEMPORAL (Fase 6): sólo en las pestañas principales. En la Fase 8 se
 *   reemplaza por la navegación adaptativa con la barra "glass".
 * - SharedTransitionLayout: scope de elementos compartidos para todas las features.
 */
@Composable
fun CineVerseApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTopLevel = backStackEntry?.destination.topLevelDestination()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // Cada pantalla maneja sus propios insets (edge-to-edge); aquí sólo se reserva la barra.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AnimatedVisibility(
                visible = currentTopLevel != null,
                enter = slideInVertically { it },
                exit = slideOutVertically { it },
            ) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = destination == currentTopLevel,
                            onClick = { navController.navigateToTopLevel(destination) },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(stringResource(destination.labelRes)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        SharedTransitionLayout(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // La barra ya ocupa el inset inferior: las pantallas no deben reservarlo otra vez.
                .consumeWindowInsets(innerPadding),
        ) {
            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                CineVerseNavHost(
                    navController = navController,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}