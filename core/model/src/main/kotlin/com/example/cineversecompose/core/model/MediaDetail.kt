package com.example.cineversecompose.core.model

data class MediaDetail(
    val id: Int,
    val type: MediaType,
    val title: String,
    val tagline: String?,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val releaseYear: String?,
    val runtimeMinutes: Int?,
    val genres: List<String>,
    val directors: List<String>,
    val writers: List<String>,
    val cast: List<CastMember>,
    val keywords: List<String>,
    val trailerKey: String?,
    val watchProviders: WatchProviders,
    val reviews: List<Review>,
    val fromCache: Boolean = false,
)

data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profilePath: String?,
)

data class Review(
    val id: String,
    val author: String,
    val content: String,
    val rating: Double?,
    val createdAt: String?,
)

data class WatchProviders(
    val region: String,
    val link: String?,
    val streaming: List<WatchProvider>,
    val rent: List<WatchProvider>,
    val buy: List<WatchProvider>,
) {
    val isEmpty: Boolean get() = streaming.isEmpty() && rent.isEmpty() && buy.isEmpty()

    companion object {
        fun empty(region: String) = WatchProviders(region, null, emptyList(), emptyList(), emptyList())
    }
}

data class WatchProvider(
    val id: Int,
    val name: String,
    val logoPath: String?,
)

fun MediaDetail.toMediaItem() = MediaItem(
    id = id,
    type = type,
    title = title,
    posterPath = posterPath,
    overview = overview,
    voteAverage = voteAverage,
    releaseYear = releaseYear,
)
