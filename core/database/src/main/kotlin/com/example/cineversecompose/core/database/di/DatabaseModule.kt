package com.example.cineversecompose.core.database.di

import android.content.Context
import androidx.room.Room
import com.example.cineversecompose.core.database.CineVerseDatabase
import com.example.cineversecompose.core.database.dao.FavoriteDao
import com.example.cineversecompose.core.database.dao.MediaListDao
import com.example.cineversecompose.core.database.dao.RemoteKeyDao
import com.example.cineversecompose.core.database.dao.ResponseCacheDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CineVerseDatabase =
        Room.databaseBuilder(context, CineVerseDatabase::class.java, "cineverse.db").build()

    @Provides
    fun provideMediaListDao(database: CineVerseDatabase): MediaListDao = database.mediaListDao()

    @Provides
    fun provideRemoteKeyDao(database: CineVerseDatabase): RemoteKeyDao = database.remoteKeyDao()

    @Provides
    fun provideFavoriteDao(database: CineVerseDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun provideResponseCacheDao(database: CineVerseDatabase): ResponseCacheDao = database.responseCacheDao()
}
