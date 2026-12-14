package com.example.cineversecompose.core.data.sync

import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.data.mapper.withDetail
import com.example.cineversecompose.core.database.dao.FavoriteDao
import com.example.cineversecompose.core.database.entity.FavoriteEntity
import com.example.cineversecompose.core.domain.repository.MediaRepository
import com.example.cineversecompose.core.model.MediaType
import javax.inject.Inject

internal enum class SyncOutcome { SUCCESS, RETRY, FAILURE }

internal enum class EnrichResult { ENRICHED, RETRY, FATAL }

/**
 * Completa/actualiza en Room los datos de un favorito (director, guion, palabras clave,
 * calificación). Lo usan:
 *  - el repositorio, justo después de guardar el favorito (intento inmediato),
 *  - SyncFavoritesWorker, cuando el intento inmediato falló (sin red) o en el refresco periódico.
 *
 * Punto de extensión: con login de TMDB (session_id) aquí también podrías subir
 * los favoritos a la cuenta con POST /account/{account_id}/favorite.
 */
internal class FavoritesSynchronizer @Inject constructor(
    private val favoriteDao: FavoriteDao,
    private val mediaRepository: MediaRepository,
) {

    suspend fun sync(onlyPending: Boolean): SyncOutcome {
        val targets = if (onlyPending) favoriteDao.getPending() else favoriteDao.getAll()
        var shouldRetry = false
        for (favorite in targets) {
            when (enrich(favorite)) {
                EnrichResult.ENRICHED -> Unit
                EnrichResult.RETRY -> shouldRetry = true
                EnrichResult.FATAL -> return SyncOutcome.FAILURE
            }
        }
        return if (shouldRetry) SyncOutcome.RETRY else SyncOutcome.SUCCESS
    }

    suspend fun enrich(favorite: FavoriteEntity): EnrichResult {
        val type = MediaType.valueOf(favorite.mediaType)
        return when (val result = mediaRepository.getMediaDetail(type, favorite.mediaId, includeReviews = false)) {
            is AppResult.Success -> {
                // update() y no upsert(): si el usuario lo quitó mientras tanto, no se vuelve a crear.
                favoriteDao.update(favorite.withDetail(result.data))
                // Si vino de la caché offline, se reintenta después para tener datos frescos.
                if (result.data.fromCache) EnrichResult.RETRY else EnrichResult.ENRICHED
            }

            is AppResult.Error -> when (result.error) {
                DataError.Network.Unauthorized -> EnrichResult.FATAL
                else -> EnrichResult.RETRY
            }
        }
    }
}
