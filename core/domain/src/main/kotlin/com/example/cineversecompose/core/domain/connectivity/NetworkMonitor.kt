package com.example.cineversecompose.core.domain.connectivity

import kotlinx.coroutines.flow.Flow

/**
 * Estado de conectividad observable. La UI lo usa para:
 *  - mostrar el aviso "Sin conexión",
 *  - reintentar automáticamente cuando vuelve la red.
 */
interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}
