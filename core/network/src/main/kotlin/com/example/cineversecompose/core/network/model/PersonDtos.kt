package com.example.cineversecompose.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** /person/{id}?append_to_response=combined_credits */
@Serializable
data class PersonDetailDto(
    val id: Int,
    val name: String = "",
    val biography: String? = null,
    @SerialName("known_for_department") val knownForDepartment: String? = null,
    val birthday: String? = null,
    val deathday: String? = null,
    @SerialName("place_of_birth") val placeOfBirth: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
    @SerialName("combined_credits") val combinedCredits: CombinedCreditsDto? = null,
)

@Serializable
data class CombinedCreditsDto(
    val cast: List<PersonCreditDto> = emptyList(),
    val crew: List<PersonCreditDto> = emptyList(),
)

/** Mismo DTO para cast (character) y crew (job). */
@Serializable
data class PersonCreditDto(
    val id: Int,
    @SerialName("media_type") val mediaType: String = "movie",
    val title: String? = null,
    val name: String? = null,
    val character: String? = null,
    val job: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    @SerialName("vote_count") val voteCount: Int = 0,
)
