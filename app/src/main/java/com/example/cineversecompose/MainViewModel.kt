package com.example.cineversecompose

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineversecompose.core.domain.connectivity.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Estado global de la Activity.
 * - isOffline: alimenta el aviso "sin conexión" de toda la app.
 * En la Fase 9 se agrega isInitializing para el splash.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    /**
     * WhileSubscribed(5_000): deja de escuchar la red 5 s después de que la UI se va a segundo plano,
     * pero sobrevive a una rotación (que dura menos) sin volver a suscribirse.
     */
    val isOffline: StateFlow<Boolean> = networkMonitor.isOnline
        .map { online -> !online }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
}