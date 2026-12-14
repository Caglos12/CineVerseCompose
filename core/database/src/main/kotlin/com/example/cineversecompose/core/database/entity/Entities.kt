package com.example.cineversecompose.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Caché de listas paginadas (fuente única de verdad para Paging + RemoteMediator).
 * La PK (category, mediaId) evita duplicados: TMDB a veces repite títulos entre páginas.
 */
@Entity(
    tableName = "media_list_items",
    primaryKeys = ["category", "mediaId"],
    indices = [Index(value = ["category", "position"])],
)
data class MediaListItemEntity(
    val category: String,
    val mediaId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String?,
    val overview: String,
    val voteAverage: Double,
    val releaseDate: String?,
    val position: Int,
)

@Entity(tableName = "remote_keys")
data class RemoteKeyEntity(
    @PrimaryKey val category: String,
    val nextPage: Int?,
    val lastUpdated: Long,
)

/**
 * Caché offline de respuestas de detalle (película/serie/persona) como JSON.
 * Si se pierde la conexión, el repositorio devuelve la última versión guardada.
 */
@Entity(tableName = "response_cache")
data class ResponseCacheEntity(
    @PrimaryKey val cacheKey: String,
    val json: String,
    val updatedAt: Long,
)

enum class FavoriteSyncState { PENDING, SYNCED }

@Entity(
    tableName = "favorites",
    primaryKeys = ["mediaId", "mediaType"],
)
data class FavoriteEntity(
    val mediaId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String?,
    val overview: String,
    val voteAverage: Double,
    val directors: List<String>,
    val writers: List<String>,
    val keywords: List<String>,
    val syncState: FavoriteSyncState,
    val addedAt: Long,
)
