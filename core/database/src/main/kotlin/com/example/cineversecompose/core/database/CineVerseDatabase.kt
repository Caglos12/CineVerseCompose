package com.example.cineversecompose.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.cineversecompose.core.database.converter.Converters
import com.example.cineversecompose.core.database.dao.FavoriteDao
import com.example.cineversecompose.core.database.dao.MediaListDao
import com.example.cineversecompose.core.database.dao.RemoteKeyDao
import com.example.cineversecompose.core.database.dao.ResponseCacheDao
import com.example.cineversecompose.core.database.entity.FavoriteEntity
import com.example.cineversecompose.core.database.entity.MediaListItemEntity
import com.example.cineversecompose.core.database.entity.RemoteKeyEntity
import com.example.cineversecompose.core.database.entity.ResponseCacheEntity

/**
 * Base de datos local:
 *  - favorites: favoritos del usuario (fuente única de verdad).
 *  - media_list_items + remote_keys: caché paginada de los catálogos.
 *  - response_cache: detalle de películas/series/personas para modo sin conexión.
 *
 * Al cambiar el esquema sube `version` y agrega una Migration: NO uses
 * fallbackToDestructiveMigration o se perderían los favoritos.
 */
@Database(
    entities = [
        FavoriteEntity::class,
        MediaListItemEntity::class,
        RemoteKeyEntity::class,
        ResponseCacheEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class CineVerseDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun mediaListDao(): MediaListDao
    abstract fun remoteKeyDao(): RemoteKeyDao
    abstract fun responseCacheDao(): ResponseCacheDao
}
