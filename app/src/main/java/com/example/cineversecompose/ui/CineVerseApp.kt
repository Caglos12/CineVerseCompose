package com.example.cineversecompose.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cineversecompose.core.designsystem.component.FloatingBarDefaults
import com.example.cineversecompose.core.designsystem.component.GlassNavigationBar
import com.example.cineversecompose.core.designsystem.component.GlassNavigationItem
import com.example.cineversecompose.core.designsystem.component.LocalFloatingBarInset
import com.example.cineversecompose.core.ui.component.OfflineBanner
import com.example.cineversecompose.core.ui.transition.LocalSharedTransitionScope
import com.example.cineversecompose.navigation.CineVerseNavHost
import com.example.cineversecompose.navigation.TopLevelDestination
import com.example.cineversecompose.navigation.navigateToTopLevel
import com.example.cineversecompose.navigation.topLevelDestination
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Navegación adaptativa:
 *  - Teléfono (ventana compacta): barra flotante "glass" propia con Haze (contenido detrás, con blur).
 *  - Tablet/plegable/escritorio: NavigationSuiteScaffold muestra NavigationRail o Drawer de Material 3.
 * Sin conexión se muestra un aviso arriba; la app sigue funcionando con lo guardado en Room.
 */
@Composable
fun CineVerseApp(
    isOffline: Boolean,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTopLevel = backStackEntry?.destination.topLevelDestination()

    // Material 3 calcula qué navegación toca según el tamaño de la ventana.
    val suiteType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())
    val useFloatingBar = suiteType == NavigationSuiteType.NavigationBar
    // La barra flotante sólo se ve en las 3 pantallas principales (no en detalles).
    val showFloatingBar = useFloatingBar && currentTopLevel != null
    val hazeState = rememberHazeState()

    NavigationSuiteScaffold(
        // En teléfono se oculta la barra de Material (None) y se usa la nuestra flotante.
        layoutType = if (useFloatingBar) NavigationSuiteType.None else suiteType,
        containerColor = MaterialTheme.colorScheme.background,
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { destination ->
                item(
                    selected = destination == currentTopLevel,
                    onClick = { navController.navigateToTopLevel(destination) },
                    icon = { Icon(destination.icon, contentDescription = null) },
                    label = { Text(stringResource(destination.labelRes)) },
                )
            }
        },
    ) {
        CompositionLocalProvider(
            LocalFloatingBarInset provides if (showFloatingBar) FloatingBarDefaults.ContentInset else 0.dp,
        ) {
            Column(Modifier.fillMaxSize()) {
                // Aquí SÍ se usa ColumnScope.AnimatedVisibility: es hijo directo del Column.
                AnimatedVisibility(
                    visible = isOffline,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    OfflineBanner()
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        // El aviso ya ocupa la barra de estado: las pantallas no deben reservarla otra vez.
                        .consumeWindowInsets(if (isOffline) WindowInsets.statusBars else WindowInsets(0, 0, 0, 0)),
                ) {
                    SharedTransitionLayout(Modifier.fillMaxSize()) {
                        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                            CineVerseNavHost(
                                navController = navController,
                                // Fuente del blur: todo lo que pasa por detrás de la barra.
                                modifier = Modifier
                                    .fillMaxSize()
                                    .hazeSource(hazeState),
                            )
                        }
                    }

                    FloatingNavigationBar(
                        visible = showFloatingBar,
                        currentTopLevel = currentTopLevel,
                        hazeState = hazeState,
                        onNavigate = navController::navigateToTopLevel,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}

/**
 * Barra flotante en su propia función: aquí no hay ColumnScope "heredado" del Column de arriba,
 * así que AnimatedVisibility se resuelve a la versión normal (sin scope).
 */
@Composable
private fun FloatingNavigationBar(
    visible: Boolean,
    currentTopLevel: TopLevelDestination?,
    hazeState: HazeState,
    onNavigate: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
    ) {
        GlassNavigationBar(hazeState = hazeState) {
            TopLevelDestination.entries.forEach { destination ->
                GlassNavigationItem(
                    selected = destination == currentTopLevel,
                    onClick = { onNavigate(destination) },
                    icon = destination.icon,
                    label = stringResource(destination.labelRes),
                )
            }
        }
    }
}