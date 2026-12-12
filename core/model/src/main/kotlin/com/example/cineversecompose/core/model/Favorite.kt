package com.example.cineversecompose.core.model

data class FavoriteMedia(
    val id: Int,
    val type: MediaType,
    val title: String,
    val posterPath: String?,
    val overview: String,
    val voteAverage: Double,
    val directors: List<String>,
    val writers: List<String>,
    val keywords: List<String>,
    val isSynced: Boolean,
    val addedAt: Long,
)

fun FavoriteMedia.toMediaItem() = MediaItem(
    id = id,
    type = type,
    title = title,
    posterPath = posterPath,
    overview = overview,
    voteAverage = voteAverage,
    releaseYear = null,
)
