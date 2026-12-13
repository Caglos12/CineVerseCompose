package com.example.cineversecompose.core.network

import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.network.model.MediaSummaryDto
import com.example.cineversecompose.core.network.model.MovieDetailDto
import com.example.cineversecompose.core.network.model.PagedResponseDto
import com.example.cineversecompose.core.network.model.PersonDetailDto
import com.example.cineversecompose.core.network.model.ReviewDto
import com.example.cineversecompose.core.network.model.TvDetailDto

interface TmdbNetworkDataSource {

    suspend fun mediaList(
        type: MediaType,
        listPath: String,
        page: Int,
    ): AppResult<PagedResponseDto<MediaSummaryDto>, DataError.Network>

    suspend fun search(
        type: MediaType,
        query: String,
        page: Int,
    ): AppResult<PagedResponseDto<MediaSummaryDto>, DataError.Network>

    suspend fun movieDetail(id: Int): AppResult<MovieDetailDto, DataError.Network>

    suspend fun tvDetail(id: Int): AppResult<TvDetailDto, DataError.Network>

    suspend fun reviews(
        type: MediaType,
        id: Int,
        language: String?,
    ): AppResult<PagedResponseDto<ReviewDto>, DataError.Network>

    suspend fun person(
        id: Int,
        language: String?,
        includeCredits: Boolean,
    ): AppResult<PersonDetailDto, DataError.Network>
}
