package com.example.cineversecompose.core.data.di

import com.example.cineversecompose.core.common.dispatchers.ApplicationScope
import com.example.cineversecompose.core.common.dispatchers.DefaultDispatcher
import com.example.cineversecompose.core.common.dispatchers.IoDispatcher
import com.example.cineversecompose.core.data.connectivity.ConnectivityManagerNetworkMonitor
import com.example.cineversecompose.core.data.repository.DefaultPersonRepository
import com.example.cineversecompose.core.data.repository.OfflineFirstFavoritesRepository
import com.example.cineversecompose.core.data.repository.OfflineFirstMediaRepository
import com.example.cineversecompose.core.domain.connectivity.NetworkMonitor
import com.example.cineversecompose.core.domain.repository.FavoritesRepository
import com.example.cineversecompose.core.domain.repository.MediaRepository
import com.example.cineversecompose.core.domain.repository.PersonRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindMediaRepository(impl: OfflineFirstMediaRepository): MediaRepository

    @Binds
    @Singleton
    abstract fun bindPersonRepository(impl: DefaultPersonRepository): PersonRepository

    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(impl: OfflineFirstFavoritesRepository): FavoritesRepository

    @Binds
    abstract fun bindNetworkMonitor(impl: ConnectivityManagerNetworkMonitor): NetworkMonitor
}

/** Dispatchers y scope de app inyectados: en tests se reemplazan con @TestInstallIn. */
@Module
@InstallIn(SingletonComponent::class)
object DispatchersModule {

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    /** SupervisorJob: el fallo de una tarea no cancela las demás. */
    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(
        @DefaultDispatcher dispatcher: CoroutineDispatcher,
    ): CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)
}
