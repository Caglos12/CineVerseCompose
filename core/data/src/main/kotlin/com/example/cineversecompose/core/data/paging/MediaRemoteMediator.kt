package com.example.cineversecompose.core.data.paging

import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataErrorException
import com.example.cineversecompose.core.data.cache.MediaListCache
import com.example.cineversecompose.core.database.entity.MediaListItemEntity
import com.example.cineversecompose.core.model.MediaCategory

/**
 * Patrón offline-first: la UI siempre lee de Room y este mediador descarga páginas
 * de TMDB cuando hace falta. Si la caché es reciente (< 1 h) no se refresca al abrir.
 */
internal class MediaRemoteMediator(
    private val category: MediaCategory,
    private val cache: MediaListCache,
) : RemoteMediator<Int, MediaListItemEntity>() {

    override suspend fun initialize(): InitializeAction =
        if (cache.isFresh(category)) {
            InitializeAction.SKIP_INITIAL_REFRESH
        } else {
            InitializeAction.LAUNCH_INITIAL_REFRESH
        }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, MediaListItemEntity>,
    ): MediatorResult {
        val result = when (loadType) {
            LoadType.REFRESH -> cache.refresh(category)
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> cache.append(category)
        }
        return when (result) {
            is AppResult.Success -> MediatorResult.Success(endOfPaginationReached = result.data)
            is AppResult.Error -> MediatorResult.Error(DataErrorException(result.error))
        }
    }
}
