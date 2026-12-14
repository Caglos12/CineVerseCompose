package com.example.cineversecompose.core.domain.repository

import androidx.paging.PagingData
import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.model.MediaCategory
import com.example.cineversecompose.core.model.MediaDetail
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.model.MediaType
import kotlinx.coroutines.flow.Flow

interface MediaRepository {

    /** Lista paginada con caché offline (Room + RemoteMediator). */
    fun categoryStream(category: MediaCategory): Flow<PagingData<MediaItem>>

    /** Búsqueda paginada (sólo red, no se cachea). */
    fun searchStream(type: MediaType, query: String): Flow<PagingData<MediaItem>>

    suspend fun getMediaDetail(
        type: MediaType,
        id: Int,
        includeReviews: Boolean = true,
    ): AppResult<MediaDetail, DataError.Network>

    /** Pre-carga la primera página de una categoría si la caché está vencida. */
    suspend fun warmUp(category: MediaCategory): AppResult<Unit, DataError.Network>
}
