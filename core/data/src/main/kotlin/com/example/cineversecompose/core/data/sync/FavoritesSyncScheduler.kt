package com.example.cineversecompose.core.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tareas diferibles/garantizadas con WorkManager:
 *  - requestSync(): al marcar un favorito desde la cuadrícula, completa sus datos en cuanto haya red.
 *  - schedulePeriodicSync(): refresca la info de todos los favoritos cada 12 h.
 *
 * WorkManager se obtiene de forma perezosa para no depender del orden de inyección en Application.
 */
@Singleton
class FavoritesSyncScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val workManager: WorkManager get() = WorkManager.getInstance(context)

    private val networkConstraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun requestSync() {
        val request = OneTimeWorkRequestBuilder<SyncFavoritesWorker>()
            .setConstraints(networkConstraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .setInputData(workDataOf(SyncFavoritesWorker.KEY_ONLY_PENDING to true))
            .build()

        // APPEND_OR_REPLACE: si hay un sync corriendo, éste se encadena y procesa lo nuevo.
        workManager.enqueueUniqueWork(ONE_TIME_WORK, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }

    fun schedulePeriodicSync() {
        val request = PeriodicWorkRequestBuilder<SyncFavoritesWorker>(12, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.UNMETERED)
                    .setRequiresBatteryNotLow(true)
                    .build(),
            )
            .setInputData(workDataOf(SyncFavoritesWorker.KEY_ONLY_PENDING to false))
            .build()

        workManager.enqueueUniquePeriodicWork(PERIODIC_WORK, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    private companion object {
        const val ONE_TIME_WORK = "favorites-sync"
        const val PERIODIC_WORK = "favorites-periodic-sync"
    }
}
