package com.example.cineversecompose.core.data.mapper

import com.example.cineversecompose.core.model.CastMember
import com.example.cineversecompose.core.model.MediaDetail
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.model.Review
import com.example.cineversecompose.core.model.WatchProvider
import com.example.cineversecompose.core.model.WatchProviders
import com.example.cineversecompose.core.network.model.CastDto
import com.example.cineversecompose.core.network.model.CrewDto
import com.example.cineversecompose.core.network.model.KeywordsDto
import com.example.cineversecompose.core.network.model.MovieDetailDto
import com.example.cineversecompose.core.network.model.ProviderDto
import com.example.cineversecompose.core.network.model.ReviewDto
import com.example.cineversecompose.core.network.model.TvDetailDto
import com.example.cineversecompose.core.network.model.VideoDto
import com.example.cineversecompose.core.network.model.WatchProvidersResponseDto

private const val MAX_CAST = 20
private const val MAX_WRITERS = 4

internal fun MovieDetailDto.toModel(region: String) = MediaDetail(
    id = id,
    type = MediaType.MOVIE,
    title = title,
    tagline = tagline?.takeIf { it.isNotBlank() },
    overview = overview.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    voteCount = voteCount,
    releaseYear = releaseDate.toYear(),
    runtimeMinutes = runtime?.takeIf { it > 0 },
    genres = genres.map { it.name },
    directors = credits?.crew.orEmpty()
        .filter { it.job == "Director" }
        .map { it.name }
        .distinct(),
    writers = credits?.crew.orEmpty().writers(),
    cast = credits?.cast.orEmpty().toCastMembers(),
    keywords = keywords.allNames(),
    trailerKey = videos?.results.orEmpty().bestTrailerKey(),
    watchProviders = watchProviders.forRegion(region),
    reviews = emptyList(),
)

internal fun TvDetailDto.toModel(region: String) = MediaDetail(
    id = id,
    type = MediaType.TV,
    title = name,
    tagline = tagline?.takeIf { it.isNotBlank() },
    overview = overview.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    voteCount = voteCount,
    releaseYear = firstAirDate.toYear(),
    runtimeMinutes = episodeRunTime.firstOrNull()?.takeIf { it > 0 },
    genres = genres.map { it.name },
    // En series el equivalente a "director" son los creadores.
    directors = createdBy.map { it.name }.distinct(),
    writers = credits?.crew.orEmpty().writers(),
    cast = credits?.cast.orEmpty().toCastMembers(),
    keywords = keywords.allNames(),
    trailerKey = videos?.results.orEmpty().bestTrailerKey(),
    watchProviders = watchProviders.forRegion(region),
    reviews = emptyList(),
)

internal fun ReviewDto.toModel() = Review(
    id = id,
    author = author,
    content = content.trim(),
    rating = authorDetails?.rating,
    createdAt = createdAt?.take(10),
)

private fun List<CrewDto>.writers(): List<String> =
    filter { it.department == "Writing" }
        .map { it.name }
        .distinct()
        .take(MAX_WRITERS)

private fun List<CastDto>.toCastMembers(): List<CastMember> =
    sortedBy { it.order }
        .distinctBy { it.id } // un actor con dos personajes aparecería dos veces (keys duplicadas en LazyRow)
        .take(MAX_CAST)
        .map { CastMember(id = it.id, name = it.name, character = it.character.orEmpty(), profilePath = it.profilePath) }

/** Películas usan `keywords`, series `results`: unimos ambos. */
private fun KeywordsDto?.allNames(): List<String> =
    if (this == null) emptyList() else (keywords + results).map { it.name }.distinct()

private fun List<VideoDto>.bestTrailerKey(): String? {
    val youtube = filter { it.site.equals("YouTube", ignoreCase = true) && it.key.isNotBlank() }
    return (
        youtube.firstOrNull { it.type == "Trailer" && it.official }
            ?: youtube.firstOrNull { it.type == "Trailer" }
            ?: youtube.firstOrNull { it.type == "Teaser" }
            ?: youtube.firstOrNull()
        )?.key
}

private fun WatchProvidersResponseDto?.forRegion(region: String): WatchProviders {
    val country = this?.results?.get(region) ?: return WatchProviders.empty(region)
    return WatchProviders(
        region = region,
        link = country.link,
        streaming = (country.flatrate + country.free + country.ads).toProviders(),
        rent = country.rent.toProviders(),
        buy = country.buy.toProviders(),
    )
}

private fun List<ProviderDto>.toProviders(): List<WatchProvider> =
    distinctBy { it.id }
        .sortedBy { it.displayPriority }
        .map { WatchProvider(id = it.id, name = it.name, logoPath = it.logoPath) }
