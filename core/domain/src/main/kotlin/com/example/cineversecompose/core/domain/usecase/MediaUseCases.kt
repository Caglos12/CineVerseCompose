package com.example.cineversecompose.core.domain.usecase

import androidx.paging.PagingData
import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.domain.repository.MediaRepository
import com.example.cineversecompose.core.domain.repository.PersonRepository
import com.example.cineversecompose.core.model.MediaCategory
import com.example.cineversecompose.core.model.MediaDetail
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.model.PersonDetail
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoryMediaUseCase @Inject constructor(
    private val repository: MediaRepository,
) {
    operator fun invoke(category: MediaCategory): Flow<PagingData<MediaItem>> =
        repository.categoryStream(category)
}

class SearchMediaUseCase @Inject constructor(
    private val repository: MediaRepository,
) {
    operator fun invoke(type: MediaType, query: String): Flow<PagingData<MediaItem>> =
        repository.searchStream(type, query.trim())
}

class GetMediaDetailUseCase @Inject constructor(
    private val repository: MediaRepository,
) {
    suspend operator fun invoke(type: MediaType, id: Int): AppResult<MediaDetail, DataError.Network> =
        repository.getMediaDetail(type, id)
}

class WarmUpCatalogUseCase @Inject constructor(
    private val repository: MediaRepository,
) {
    suspend operator fun invoke(category: MediaCategory): AppResult<Unit, DataError.Network> =
        repository.warmUp(category)
}

class GetPersonDetailUseCase @Inject constructor(
    private val repository: PersonRepository,
) {
    suspend operator fun invoke(id: Int): AppResult<PersonDetail, DataError.Network> =
        repository.getPersonDetail(id)
}
