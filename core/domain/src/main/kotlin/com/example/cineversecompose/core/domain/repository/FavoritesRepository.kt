package com.example.cineversecompose.core.domain.repository

import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.model.FavoriteMedia
import com.example.cineversecompose.core.model.MediaDetail
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.model.MediaType
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {

    fun observeFavorites(): Flow<List<FavoriteMedia>>

    fun observeFavoriteIds(type: MediaType): Flow<Set<Int>>

    fun observeFavorite(type: MediaType, id: Int): Flow<FavoriteMedia?>

    /**
     * Agrega o quita un favorito. Devuelve `true` si quedó como favorito.
     * Si no se tiene el detalle completo, se encola una sincronización con WorkManager
     * para completar director, escritor y palabras clave.
     */
    suspend fun toggleFavorite(
        item: MediaItem,
        detail: MediaDetail? = null,
    ): AppResult<Boolean, DataError.Local>

    /** Usado por "Deshacer" tras eliminar un favorito. */
    suspend fun restoreFavorite(favorite: FavoriteMedia): AppResult<Unit, DataError.Local>
}
