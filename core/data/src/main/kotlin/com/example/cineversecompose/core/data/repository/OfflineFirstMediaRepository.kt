package com.example.cineversecompose.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.cineversecompose.core.common.dispatchers.IoDispatcher
import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.asEmptyResult
import com.example.cineversecompose.core.common.result.getOrNull
import com.example.cineversecompose.core.data.cache.MediaListCache
import com.example.cineversecompose.core.data.cache.ResponseCache
import com.example.cineversecompose.core.data.mapper.toModel
import com.example.cineversecompose.core.data.paging.MediaRemoteMediator
import com.example.cineversecompose.core.data.paging.SearchPagingSource
import com.example.cineversecompose.core.database.dao.MediaListDao
import com.example.cineversecompose.core.domain.repository.MediaRepository
import com.example.cineversecompose.core.model.MediaCategory
import com.example.cineversecompose.core.model.MediaDetail
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.network.TmdbNetworkDataSource
import com.example.cineversecompose.core.network.locale.LocaleProvider
import com.example.cineversecompose.core.network.model.MovieDetailDto
import com.example.cineversecompose.core.network.model.ReviewDto
import com.example.cineversecompose.core.network.model.TvDetailDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import javax.inject.Inject

/**
 * Estrategia offline:
 *  - Catálogos: Room es la fuente de verdad (RemoteMediator). Sin red se ve lo guardado.
 *  - Detalle: "network-first con respaldo en Room": si la red falla, se devuelve la
 *    última versión guardada (fromCache = true); si nunca se guardó, el error tipado.
 *  - Búsqueda: sólo red (no tiene sentido cachear todas las búsquedas).
 */
internal class OfflineFirstMediaRepository @Inject constructor(
    private val network: TmdbNetworkDataSource,
    private val listCache: MediaListCache,
    private val responseCache: ResponseCache,
    private val mediaListDao: MediaListDao,
    private val localeProvider: LocaleProvider,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MediaRepository {

    override fun categoryStream(category: MediaCategory): Flow<PagingData<MediaItem>> =
        Pager(
            config = PAGING_CONFIG,
            remoteMediator = MediaRemoteMediator(category, listCache),
            pagingSourceFactory = { mediaListDao.pagingSource(category.name) },
        ).flow.map { pagingData -> pagingData.map { entity -> entity.toModel() } }

    override fun searchStream(type: MediaType, query: String): Flow<PagingData<MediaItem>> =
        Pager(
            config = PAGING_CONFIG,
            pagingSourceFactory = { SearchPagingSource(network, type, query) },
        ).flow

    override suspend fun getMediaDetail(
        type: MediaType,
        id: Int,
        includeReviews: Boolean,
    ): AppResult<MediaDetail, DataError.Network> = withContext(ioDispatcher) {
        val region = localeProvider.region()
        when (type) {
            MediaType.MOVIE -> networkFirst(
                type = type,
                id = id,
                includeReviews = includeReviews,
                serializer = MovieDetailDto.serializer(),
                request = { network.movieDetail(id) },
                toModel = { dto -> dto.toModel(region) },
            )

            MediaType.TV -> networkFirst(
                type = type,
                id = id,
                includeReviews = includeReviews,
                serializer = TvDetailDto.serializer(),
                request = { network.tvDetail(id) },
                toModel = { dto -> dto.toModel(region) },
            )
        }
    }

    override suspend fun warmUp(category: MediaCategory): AppResult<Unit, DataError.Network> =
        withContext(ioDispatcher) {
            if (listCache.isFresh(category)) AppResult.Success(Unit) else listCache.refresh(category).asEmptyResult()
        }

    private suspend fun <D> networkFirst(
        type: MediaType,
        id: Int,
        includeReviews: Boolean,
        serializer: KSerializer<D>,
        request: suspend () -> AppResult<D, DataError.Network>,
        toModel: (D) -> MediaDetail,
    ): AppResult<MediaDetail, DataError.Network> = coroutineScope {
        // Detalle y reseñas en paralelo.
        val reviewsDeferred = async { if (includeReviews) fetchReviews(type, id) else null }

        when (val remote = request()) {
            is AppResult.Success -> {
                val reviews = reviewsDeferred.await()
                responseCache.put(ResponseCache.detailKey(type, id), serializer, remote.data)
                if (reviews != null) {
                    responseCache.put(ResponseCache.reviewsKey(type, id), REVIEWS_SERIALIZER, reviews)
                }
                AppResult.Success(
                    toModel(remote.data).copy(reviews = reviews.orEmpty().map { it.toModel() }),
                )
            }

            is AppResult.Error -> {
                reviewsDeferred.cancel()
                // Sin red / error del servidor: último detalle guardado, si existe.
                val cached = responseCache.get(ResponseCache.detailKey(type, id), serializer)
                if (cached == null) {
                    remote
                } else {
                    val cachedReviews = responseCache.get(ResponseCache.reviewsKey(type, id), REVIEWS_SERIALIZER)
                    AppResult.Success(
                        toModel(cached).copy(
                            reviews = cachedReviews.orEmpty().map { it.toModel() },
                            fromCache = true,
                        ),
                    )
                }
            }
        }
    }

    /**
     * Las reseñas en español suelen ser escasas: si no hay en el idioma del usuario,
     * se intenta en inglés. Devuelve null si la red falló (para no pisar la caché con vacío).
     */
    private suspend fun fetchReviews(type: MediaType, id: Int): List<ReviewDto>? {
        val localized = network.reviews(type, id, language = null).getOrNull()?.results ?: return null
        if (localized.isNotEmpty() || localeProvider.language() == "en") return localized
        return network.reviews(type, id, language = "en-US").getOrNull()?.results ?: localized
    }

    private companion object {
        val REVIEWS_SERIALIZER = ListSerializer(ReviewDto.serializer())

        val PAGING_CONFIG = PagingConfig(
            pageSize = 20,
            prefetchDistance = 12,
            initialLoadSize = 40,
            enablePlaceholders = false,
        )
    }
}
