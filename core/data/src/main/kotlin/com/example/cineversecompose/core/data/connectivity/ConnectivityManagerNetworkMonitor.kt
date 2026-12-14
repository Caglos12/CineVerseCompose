package com.example.cineversecompose.core.data.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.cineversecompose.core.common.dispatchers.ApplicationScope
import com.example.cineversecompose.core.domain.connectivity.NetworkMonitor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.shareIn
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Conectividad con ConnectivityManager.NetworkCallback.
 * Se comparte (shareIn) para registrar un solo callback aunque haya varios observadores.
 * Ante cualquier error de la plataforma asumimos "en línea": la app nunca se bloquea
 * por el monitor; si de verdad no hay red, safeApiCall devuelve NoInternet.
 */
@Singleton
internal class ConnectivityManagerNetworkMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    @ApplicationScope applicationScope: CoroutineScope,
) : NetworkMonitor {

    override val isOnline: Flow<Boolean> = callbackFlow {
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
        if (connectivityManager == null) {
            trySend(true)
            awaitClose()
            return@callbackFlow
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            private val networks = mutableSetOf<Network>()

            override fun onAvailable(network: Network) {
                networks += network
                trySend(true)
            }

            override fun onLost(network: Network) {
                networks -= network
                trySend(networks.isNotEmpty())
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        // Algunos OEM lanzan SecurityException/RuntimeException al registrar: no debe crashear.
        val registered = runCatching { connectivityManager.registerNetworkCallback(request, callback) }.isSuccess
        trySend(connectivityManager.isCurrentlyConnected())

        awaitClose {
            if (registered) runCatching { connectivityManager.unregisterNetworkCallback(callback) }
        }
    }
        .conflate()
        .distinctUntilChanged()
        .shareIn(applicationScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    private fun ConnectivityManager.isCurrentlyConnected(): Boolean = runCatching {
        activeNetwork
            ?.let(::getNetworkCapabilities)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }.getOrDefault(true)
}
