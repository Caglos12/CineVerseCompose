package com.example.cineversecompose.core.model

enum class MediaType { MOVIE, TV }

enum class MediaCategory(val mediaType: MediaType) {
    MOVIE_POPULAR(MediaType.MOVIE),
    MOVIE_NOW_PLAYING(MediaType.MOVIE),
    MOVIE_UPCOMING(MediaType.MOVIE),
    MOVIE_TOP_RATED(MediaType.MOVIE),

    TV_POPULAR(MediaType.TV),
    TV_AIRING_TODAY(MediaType.TV),
    TV_ON_THE_AIR(MediaType.TV),
    TV_TOP_RATED(MediaType.TV),
    ;

    companion object {
        fun forType(type: MediaType): List<MediaCategory> = entries.filter { it.mediaType == type }
    }
}

data class MediaItem(
    val id: Int,
    val type: MediaType,
    val title: String,
    val posterPath: String?,
    val overview: String,
    val voteAverage: Double,
    val releaseYear: String?,
)
