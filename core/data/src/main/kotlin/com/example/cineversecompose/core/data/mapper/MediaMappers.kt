package com.example.cineversecompose.core.data.mapper

import com.example.cineversecompose.core.database.entity.MediaListItemEntity
import com.example.cineversecompose.core.model.MediaCategory
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.network.model.MediaSummaryDto
import com.example.cineversecompose.core.network.model.PagedResponseDto

/** TMDB no permite pedir más allá de la página 500. */
private const val TMDB_MAX_PAGE = 500

internal val MediaCategory.apiPath: String
    get() = when (this) {
        MediaCategory.MOVIE_POPULAR, MediaCategory.TV_POPULAR -> "popular"
        MediaCategory.MOVIE_NOW_PLAYING -> "now_playing"
        MediaCategory.MOVIE_UPCOMING -> "upcoming"
        MediaCategory.MOVIE_TOP_RATED, MediaCategory.TV_TOP_RATED -> "top_rated"
        MediaCategory.TV_AIRING_TODAY -> "airing_today"
        MediaCategory.TV_ON_THE_AIR -> "on_the_air"
    }

internal fun PagedResponseDto<*>.nextPageOrNull(): Int? =
    if (page < totalPages && page < TMDB_MAX_PAGE) page + 1 else null

internal fun List<MediaSummaryDto>.toEntities(
    category: MediaCategory,
    startPosition: Int,
): List<MediaListItemEntity> = mapIndexed { index, dto ->
    MediaListItemEntity(
        category = category.name,
        mediaId = dto.id,
        mediaType = category.mediaType.name,
        title = dto.displayTitle(),
        posterPath = dto.posterPath,
        overview = dto.overview.orEmpty(),
        voteAverage = dto.voteAverage,
        releaseDate = dto.releaseDate ?: dto.firstAirDate,
        position = startPosition + index,
    )
}

internal fun MediaListItemEntity.toModel() = MediaItem(
    id = mediaId,
    type = MediaType.valueOf(mediaType),
    title = title,
    posterPath = posterPath,
    overview = overview,
    voteAverage = voteAverage,
    releaseYear = releaseDate.toYear(),
)

internal fun MediaSummaryDto.toModel(type: MediaType) = MediaItem(
    id = id,
    type = type,
    title = displayTitle(),
    posterPath = posterPath,
    overview = overview.orEmpty(),
    voteAverage = voteAverage,
    releaseYear = (releaseDate ?: firstAirDate).toYear(),
)

internal fun String?.toYear(): String? =
    this?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) }

private fun MediaSummaryDto.displayTitle(): String = title ?: name ?: ""
