package com.example.cineversecompose

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import com.example.cineversecompose.core.data.sync.FavoritesSyncScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class CineVerseApplication : Application(), Configuration.Provider, SingletonImageLoader.Factory {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var favoritesSyncScheduler: FavoritesSyncScheduler

    /** WorkManager con HiltWorkerFactory, para que los Workers puedan recibir dependencias inyectadas. */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(if (BuildConfig.DEBUG) Log.DEBUG else Log.ERROR)
            .build()

    override fun onCreate() {
        super.onCreate()
        favoritesSyncScheduler.schedulePeriodicSync()
    }

    /**
     * Coil 3: ImageLoader global (caché en memoria y disco) con crossfade.
     * Usa su propio cliente HTTP, así que el token de TMDB nunca viaja al CDN de imágenes.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .crossfade(true)
            .build()
}