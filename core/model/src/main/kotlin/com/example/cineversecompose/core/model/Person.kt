package com.example.cineversecompose.core.model

data class PersonDetail(
    val id: Int,
    val name: String,
    val biography: String,
    val knownForDepartment: String?,
    val birthday: String?,
    val deathday: String?,
    val placeOfBirth: String?,
    val profilePath: String?,
    val knownFor: List<PersonCredit>,
    val credits: List<PersonCredit>,
    val fromCache: Boolean = false,
)

data class PersonCredit(
    val mediaId: Int,
    val mediaType: MediaType,
    val title: String,
    val role: String,
    val isActingRole: Boolean,
    val posterPath: String?,
    val year: String?,
    val voteCount: Int,
)
