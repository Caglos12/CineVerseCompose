package com.example.cineversecompose.core.data.cache

import androidx.room.withTransaction
import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.map
import com.example.cineversecompose.core.data.mapper.apiPath
import com.example.cineversecompose.core.data.mapper.nextPageOrNull
import com.example.cineversecompose.core.data.mapper.toEntities
import com.example.cineversecompose.core.database.CineVerseDatabase
import com.example.cineversecompose.core.database.dao.MediaListDao
import com.example.cineversecompose.core.database.dao.RemoteKeyDao
import com.example.cineversecompose.core.database.entity.RemoteKeyEntity
import com.example.cineversecompose.core.model.MediaCategory
import com.example.cineversecompose.core.network.TmdbNetworkDataSource
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lógica de refresh/append compartida entre el RemoteMediator y el warm-up del splash.
 * Devuelve `true` cuando ya no hay más páginas.
 */
@Singleton
internal class MediaListCache @Inject constructor(
    private val network: TmdbNetworkDataSource,
    private val database: CineVerseDatabase,
    private val mediaListDao: MediaListDao,
    private val remoteKeyDao: RemoteKeyDao,
) {

    suspend fun isFresh(category: MediaCategory): Boolean {
        val key = remoteKeyDao.get(category.name) ?: return false
        return System.currentTimeMillis() - key.lastUpdated < CACHE_TTL_MS
    }

    suspend fun refresh(category: MediaCategory): AppResult<Boolean, DataError.Network> =
        network.mediaList(category.mediaType, category.apiPath, page = 1).map { response ->
            val nextPage = response.nextPageOrNull()
            database.withTransaction {
                mediaListDao.clearCategory(category.name)
                mediaListDao.insertAll(response.results.toEntities(category, startPosition = 0))
                remoteKeyDao.upsert(
                    RemoteKeyEntity(
                        category = category.name,
                        nextPage = nextPage,
                        lastUpdated = System.currentTimeMillis(),
                    ),
                )
            }
            nextPage == null
        }

    suspend fun append(category: MediaCategory): AppResult<Boolean, DataError.Network> {
        val key = remoteKeyDao.get(category.name) ?: return AppResult.Success(true)
        val page = key.nextPage ?: return AppResult.Success(true)

        return network.mediaList(category.mediaType, category.apiPath, page).map { response ->
            val nextPage = response.nextPageOrNull()
            database.withTransaction {
                val start = (mediaListDao.maxPosition(category.name) ?: -1) + 1
                mediaListDao.insertAll(response.results.toEntities(category, startPosition = start))
                remoteKeyDao.upsert(key.copy(nextPage = nextPage))
            }
            nextPage == null
        }
    }

    private companion object {
        val CACHE_TTL_MS = TimeUnit.HOURS.toMillis(1)
    }
}
