package com.example.cineversecompose.core.data.repository

import com.example.cineversecompose.core.common.dispatchers.ApplicationScope
import com.example.cineversecompose.core.common.dispatchers.IoDispatcher
import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.map
import com.example.cineversecompose.core.data.mapper.toEntity
import com.example.cineversecompose.core.data.mapper.toFavoriteEntity
import com.example.cineversecompose.core.data.mapper.toModel
import com.example.cineversecompose.core.data.sync.EnrichResult
import com.example.cineversecompose.core.data.sync.FavoritesSyncScheduler
import com.example.cineversecompose.core.data.sync.FavoritesSynchronizer
import com.example.cineversecompose.core.data.util.safeDbCall
import com.example.cineversecompose.core.database.dao.FavoriteDao
import com.example.cineversecompose.core.database.entity.FavoriteEntity
import com.example.cineversecompose.core.database.entity.FavoriteSyncState
import com.example.cineversecompose.core.domain.repository.FavoritesRepository
import com.example.cineversecompose.core.model.FavoriteMedia
import com.example.cineversecompose.core.model.MediaDetail
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.model.MediaType
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Favoritos 100% en Room:
 *  1. Al marcar, se inserta al instante en la tabla `favorites` (funciona sin red).
 *  2. Si se marcó desde un póster (sin detalle), se intenta completar director/guion/keywords
 *     en segundo plano con el scope de la app.
 *  3. Si ese intento falla (sin red), WorkManager lo reintenta cuando haya conexión.
 * La lista y el detalle de favoritos se leen SOLO de Room.
 */
internal class OfflineFirstFavoritesRepository @Inject constructor(
    private val favoriteDao: FavoriteDao,
    private val synchronizer: FavoritesSynchronizer,
    private val syncScheduler: FavoritesSyncScheduler,
    @ApplicationScope private val applicationScope: CoroutineScope,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<FavoriteMedia>> =
        favoriteDao.observeAll().map { entities -> entities.map { it.toModel() } }

    override fun observeFavoriteIds(type: MediaType): Flow<Set<Int>> =
        favoriteDao.observeIds(type.name).map { it.toSet() }

    override fun observeFavorite(type: MediaType, id: Int): Flow<FavoriteMedia?> =
        favoriteDao.observe(id, type.name).map { it?.toModel() }

    override suspend fun toggleFavorite(
        item: MediaItem,
        detail: MediaDetail?,
    ): AppResult<Boolean, DataError.Local> = withContext(ioDispatcher) {
        safeDbCall {
            if (favoriteDao.exists(item.id, item.type.name)) {
                favoriteDao.delete(item.id, item.type.name)
                null
            } else {
                item.toFavoriteEntity(detail, now = System.currentTimeMillis())
                    .also { favoriteDao.upsert(it) }
            }
        }.map { saved ->
            if (saved != null && saved.syncState == FavoriteSyncState.PENDING) completeInBackground(saved)
            saved != null
        }
    }

    override suspend fun restoreFavorite(favorite: FavoriteMedia): AppResult<Unit, DataError.Local> =
        withContext(ioDispatcher) {
            val entity = favorite.toEntity()
            safeDbCall { favoriteDao.upsert(entity) }.map {
                if (entity.syncState == FavoriteSyncState.PENDING) completeInBackground(entity)
            }
        }

    /** No bloquea la UI: el corazón ya se pintó con el registro recién insertado. */
    private fun completeInBackground(entity: FavoriteEntity) {
        applicationScope.launch {
            if (synchronizer.enrich(entity) != EnrichResult.ENRICHED) {
                syncScheduler.requestSync()
            }
        }
    }
}
