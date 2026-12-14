package com.example.cineversecompose.core.domain.usecase

import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.domain.repository.FavoritesRepository
import com.example.cineversecompose.core.model.FavoriteMedia
import com.example.cineversecompose.core.model.MediaDetail
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.model.MediaType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFavoritesUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    operator fun invoke(): Flow<List<FavoriteMedia>> = repository.observeFavorites()
}

class ObserveFavoriteIdsUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    operator fun invoke(type: MediaType): Flow<Set<Int>> = repository.observeFavoriteIds(type)
}

class ObserveFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    operator fun invoke(type: MediaType, id: Int): Flow<FavoriteMedia?> =
        repository.observeFavorite(type, id)
}

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    suspend operator fun invoke(
        item: MediaItem,
        detail: MediaDetail? = null,
    ): AppResult<Boolean, DataError.Local> = repository.toggleFavorite(item, detail)
}

class RestoreFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    suspend operator fun invoke(favorite: FavoriteMedia): AppResult<Unit, DataError.Local> =
        repository.restoreFavorite(favorite)
}
