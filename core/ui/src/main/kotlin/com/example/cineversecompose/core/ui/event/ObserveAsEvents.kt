package com.example.cineversecompose.core.ui.event

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Consume eventos de un solo uso (Channel expuesto como Flow) sólo mientras la
 * pantalla está en STARTED. `Main.immediate` evita perder eventos en cambios de configuración.
 */
@Composable
fun <T> ObserveAsEvents(
    events: Flow<T>,
    key: Any? = null,
    onEvent: suspend (T) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner.lifecycle, key, events) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                events.collect { onEvent(it) }
            }
        }
    }
}
