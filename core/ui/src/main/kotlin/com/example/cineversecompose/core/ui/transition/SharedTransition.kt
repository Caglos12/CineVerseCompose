package com.example.cineversecompose.core.ui.transition

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.cineversecompose.core.model.MediaType

/**
 * Los scopes de Shared Element se propagan con CompositionLocals para que cada
 * feature (en su propio módulo) pueda usarlos sin depender de :app.
 */
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** Keys compartidas entre pantallas (lista ↔ detalle, reparto ↔ persona). */
object SharedElementKeys {
    fun poster(type: MediaType, id: Int): String = "poster-${type.name}-$id"
    fun personPhoto(id: Int): String = "person-$id"
}

/** Aplica `sharedElement` si hay scopes disponibles (en previews no los hay y no rompe). */
@Composable
fun Modifier.sharedElementIfAvailable(key: Any): Modifier {
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalNavAnimatedVisibilityScope.current ?: return this
    return with(sharedScope) {
        this@sharedElementIfAvailable.sharedElement(
            rememberSharedContentState(key),
            visibilityScope,
        )
    }
}

/**
 * `composable<T>` type-safe que además publica su AnimatedVisibilityScope
 * para las transiciones de elementos compartidos.
 */
inline fun <reified T : Any> NavGraphBuilder.sharedComposable(
    noinline content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable<T> { backStackEntry ->
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
            content(backStackEntry)
        }
    }
}
