package com.example.cineversecompose.core.data.mapper

import com.example.cineversecompose.core.database.entity.FavoriteEntity
import com.example.cineversecompose.core.database.entity.FavoriteSyncState
import com.example.cineversecompose.core.model.FavoriteMedia
import com.example.cineversecompose.core.model.MediaDetail
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.model.MediaType

internal fun FavoriteEntity.toModel() = FavoriteMedia(
    id = mediaId,
    type = MediaType.valueOf(mediaType),
    title = title,
    posterPath = posterPath,
    overview = overview,
    voteAverage = voteAverage,
    directors = directors,
    writers = writers,
    keywords = keywords,
    isSynced = syncState == FavoriteSyncState.SYNCED,
    addedAt = addedAt,
)

internal fun FavoriteMedia.toEntity() = FavoriteEntity(
    mediaId = id,
    mediaType = type.name,
    title = title,
    posterPath = posterPath,
    overview = overview,
    voteAverage = voteAverage,
    directors = directors,
    writers = writers,
    keywords = keywords,
    syncState = if (isSynced) FavoriteSyncState.SYNCED else FavoriteSyncState.PENDING,
    addedAt = addedAt,
)

/** Si ya tenemos el detalle (pantalla de detalle) el favorito queda sincronizado al instante. */
internal fun MediaItem.toFavoriteEntity(detail: MediaDetail?, now: Long) = FavoriteEntity(
    mediaId = id,
    mediaType = type.name,
    title = detail?.title ?: title,
    posterPath = detail?.posterPath ?: posterPath,
    overview = detail?.overview ?: overview,
    voteAverage = detail?.voteAverage ?: voteAverage,
    directors = detail?.directors.orEmpty(),
    writers = detail?.writers.orEmpty(),
    keywords = detail?.keywords.orEmpty(),
    syncState = if (detail != null) FavoriteSyncState.SYNCED else FavoriteSyncState.PENDING,
    addedAt = now,
)

internal fun FavoriteEntity.withDetail(detail: MediaDetail) = copy(
    title = detail.title,
    posterPath = detail.posterPath ?: posterPath,
    overview = detail.overview.ifBlank { overview },
    voteAverage = detail.voteAverage,
    directors = detail.directors,
    writers = detail.writers,
    keywords = detail.keywords,
    syncState = FavoriteSyncState.SYNCED,
)
