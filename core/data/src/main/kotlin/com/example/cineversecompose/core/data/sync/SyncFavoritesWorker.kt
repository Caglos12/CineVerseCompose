package com.example.cineversecompose.core.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
internal class SyncFavoritesWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val synchronizer: FavoritesSynchronizer,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val onlyPending = inputData.getBoolean(KEY_ONLY_PENDING, true)
        return when (synchronizer.sync(onlyPending)) {
            SyncOutcome.SUCCESS -> Result.success()
            SyncOutcome.RETRY -> if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
            SyncOutcome.FAILURE -> Result.failure()
        }
    }

    companion object {
        const val KEY_ONLY_PENDING = "only_pending"
        private const val MAX_ATTEMPTS = 5
    }
}
