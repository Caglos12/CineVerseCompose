package com.example.cineversecompose.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** /movie/{id}?append_to_response=credits,videos,keywords,watch/providers */
@Serializable
data class MovieDetailDto(
    val id: Int,
    val title: String = "",
    val tagline: String? = null,
    val overview: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Int = 0,
    @SerialName("release_date") val releaseDate: String? = null,
    val runtime: Int? = null,
    val genres: List<GenreDto> = emptyList(),
    val credits: CreditsDto? = null,
    val videos: VideosDto? = null,
    val keywords: KeywordsDto? = null,
    @SerialName("watch/providers") val watchProviders: WatchProvidersResponseDto? = null,
)

/** /tv/{id}?append_to_response=credits,videos,keywords,watch/providers */
@Serializable
data class TvDetailDto(
    val id: Int,
    val name: String = "",
    val tagline: String? = null,
    val overview: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Int = 0,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    @SerialName("episode_run_time") val episodeRunTime: List<Int> = emptyList(),
    val genres: List<GenreDto> = emptyList(),
    @SerialName("created_by") val createdBy: List<CreatorDto> = emptyList(),
    val credits: CreditsDto? = null,
    val videos: VideosDto? = null,
    val keywords: KeywordsDto? = null,
    @SerialName("watch/providers") val watchProviders: WatchProvidersResponseDto? = null,
)

@Serializable
data class GenreDto(val id: Int, val name: String = "")

@Serializable
data class CreatorDto(val id: Int, val name: String = "")

@Serializable
data class CreditsDto(
    val cast: List<CastDto> = emptyList(),
    val crew: List<CrewDto> = emptyList(),
)

@Serializable
data class CastDto(
    val id: Int,
    val name: String = "",
    val character: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
    val order: Int = Int.MAX_VALUE,
)

@Serializable
data class CrewDto(
    val id: Int,
    val name: String = "",
    val job: String? = null,
    val department: String? = null,
)

@Serializable
data class VideosDto(val results: List<VideoDto> = emptyList())

@Serializable
data class VideoDto(
    val key: String = "",
    val site: String = "",
    val type: String = "",
    val official: Boolean = false,
)

/** Películas devuelven `keywords`, series devuelven `results`. */
@Serializable
data class KeywordsDto(
    val keywords: List<KeywordDto> = emptyList(),
    val results: List<KeywordDto> = emptyList(),
)

@Serializable
data class KeywordDto(val id: Int, val name: String = "")

@Serializable
data class WatchProvidersResponseDto(
    val results: Map<String, CountryProvidersDto> = emptyMap(),
)

@Serializable
data class CountryProvidersDto(
    val link: String? = null,
    val flatrate: List<ProviderDto> = emptyList(),
    val free: List<ProviderDto> = emptyList(),
    val ads: List<ProviderDto> = emptyList(),
    val rent: List<ProviderDto> = emptyList(),
    val buy: List<ProviderDto> = emptyList(),
)

@Serializable
data class ProviderDto(
    @SerialName("provider_id") val id: Int,
    @SerialName("provider_name") val name: String = "",
    @SerialName("logo_path") val logoPath: String? = null,
    @SerialName("display_priority") val displayPriority: Int = Int.MAX_VALUE,
)
