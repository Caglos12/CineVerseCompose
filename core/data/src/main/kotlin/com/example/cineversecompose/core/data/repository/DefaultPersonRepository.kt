package com.example.cineversecompose.core.data.repository

import com.example.cineversecompose.core.common.dispatchers.IoDispatcher
import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.getOrNull
import com.example.cineversecompose.core.data.cache.ResponseCache
import com.example.cineversecompose.core.data.mapper.toModel
import com.example.cineversecompose.core.domain.repository.PersonRepository
import com.example.cineversecompose.core.model.PersonDetail
import com.example.cineversecompose.core.network.TmdbNetworkDataSource
import com.example.cineversecompose.core.network.locale.LocaleProvider
import com.example.cineversecompose.core.network.model.PersonDetailDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Network-first con respaldo en Room (igual que el detalle de películas/series). */
internal class DefaultPersonRepository @Inject constructor(
    private val network: TmdbNetworkDataSource,
    private val responseCache: ResponseCache,
    private val localeProvider: LocaleProvider,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PersonRepository {

    override suspend fun getPersonDetail(id: Int): AppResult<PersonDetail, DataError.Network> =
        withContext(ioDispatcher) {
            val cacheKey = ResponseCache.personKey(id)

            when (val remote = network.person(id, language = null, includeCredits = true)) {
                is AppResult.Success -> {
                    // Muchas biografías no están traducidas: fallback a inglés.
                    val dto = remote.data.withBiographyFallback(id)
                    responseCache.put(cacheKey, PersonDetailDto.serializer(), dto)
                    AppResult.Success(dto.toModel(dto.biography.orEmpty()))
                }

                is AppResult.Error -> {
                    val cached = responseCache.get(cacheKey, PersonDetailDto.serializer())
                    if (cached == null) {
                        remote
                    } else {
                        AppResult.Success(cached.toModel(cached.biography.orEmpty()).copy(fromCache = true))
                    }
                }
            }
        }

    private suspend fun PersonDetailDto.withBiographyFallback(id: Int): PersonDetailDto {
        if (!biography.isNullOrBlank() || localeProvider.language() == "en") return this
        val english = network.person(id, language = "en-US", includeCredits = false).getOrNull()?.biography
        return if (english.isNullOrBlank()) this else copy(biography = english)
    }
}
