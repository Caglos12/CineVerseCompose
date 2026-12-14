package com.example.cineversecompose.core.data.mapper

import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.model.PersonCredit
import com.example.cineversecompose.core.model.PersonDetail
import com.example.cineversecompose.core.network.model.PersonCreditDto
import com.example.cineversecompose.core.network.model.PersonDetailDto

private const val MAX_KNOWN_FOR = 12

internal fun PersonDetailDto.toModel(biography: String): PersonDetail {
    val castCredits = combinedCredits?.cast.orEmpty().mapNotNull { it.toCredit(isActing = true) }
    val crewCredits = combinedCredits?.crew.orEmpty().mapNotNull { it.toCredit(isActing = false) }

    // Para actores mostramos sus interpretaciones; para directores/guionistas, su trabajo en crew.
    val isActor = knownForDepartment == null || knownForDepartment == "Acting"
    val mainCredits = if (isActor && castCredits.isNotEmpty()) castCredits else crewCredits.ifEmpty { castCredits }

    return PersonDetail(
        id = id,
        name = name,
        biography = biography.trim(),
        knownForDepartment = knownForDepartment,
        birthday = birthday,
        deathday = deathday,
        placeOfBirth = placeOfBirth,
        profilePath = profilePath,
        knownFor = mainCredits
            .filter { it.posterPath != null }
            .distinctBy { it.mediaType to it.mediaId }
            .sortedByDescending { it.voteCount }
            .take(MAX_KNOWN_FOR),
        credits = mainCredits
            .distinctBy { Triple(it.mediaType, it.mediaId, it.role) }
            // Sin año (próximos estrenos) primero, luego del más reciente al más antiguo.
            .sortedByDescending { it.year ?: "9999" },
    )
}

private fun PersonCreditDto.toCredit(isActing: Boolean): PersonCredit? {
    val type = when (mediaType) {
        "movie" -> MediaType.MOVIE
        "tv" -> MediaType.TV
        else -> return null
    }
    val displayTitle = title ?: name ?: return null
    return PersonCredit(
        mediaId = id,
        mediaType = type,
        title = displayTitle,
        role = (if (isActing) character else job).orEmpty(),
        isActingRole = isActing,
        posterPath = posterPath,
        year = (releaseDate ?: firstAirDate).toYear(),
        voteCount = voteCount,
    )
}
