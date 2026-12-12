package com.example.cineversecompose.core.network

import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.network.locale.LocaleProvider
import com.example.cineversecompose.core.network.model.MediaSummaryDto
import com.example.cineversecompose.core.network.model.MovieDetailDto
import com.example.cineversecompose.core.network.model.PagedResponseDto
import com.example.cineversecompose.core.network.model.PersonDetailDto
import com.example.cineversecompose.core.network.model.ReviewDto
import com.example.cineversecompose.core.network.model.TvDetailDto
import javax.inject.Inject

internal class RetrofitTmdbNetworkDataSource @Inject constructor(
    private val api: TmdbApi,
    private val localeProvider: LocaleProvider,
) : TmdbNetworkDataSource {

    override suspend fun mediaList(
        type: MediaType,
        listPath: String,
        page: Int,
    ): AppResult<PagedResponseDto<MediaSummaryDto>, DataError.Network> = safeApiCall {
        when (type) {
            MediaType.MOVIE -> api.movieList(
                list = listPath,
                page = page,
                region = localeProvider.region(),
            )

            MediaType.TV -> api.tvList(list = listPath, page = page)
        }
    }

    override suspend fun search(
        type: MediaType,
        query: String,
        page: Int,
    ): AppResult<PagedResponseDto<MediaSummaryDto>, DataError.Network> = safeApiCall {
        when (type) {
            MediaType.MOVIE -> api.searchMovies(query = query, page = page, includeAdult = false)
            MediaType.TV -> api.searchTv(query = query, page = page, includeAdult = false)
        }
    }

    override suspend fun movieDetail(id: Int): AppResult<MovieDetailDto, DataError.Network> =
        safeApiCall {
            api.movieDetail(
                id = id,
                appendToResponse = DETAIL_APPEND,
                includeVideoLanguage = videoLanguages(),
            )
        }

    override suspend fun tvDetail(id: Int): AppResult<TvDetailDto, DataError.Network> =
        safeApiCall {
            api.tvDetail(
                id = id,
                appendToResponse = DETAIL_APPEND,
                includeVideoLanguage = videoLanguages(),
            )
        }

    override suspend fun reviews(
        type: MediaType,
        id: Int,
        language: String?,
    ): AppResult<PagedResponseDto<ReviewDto>, DataError.Network> = safeApiCall {
        when (type) {
            MediaType.MOVIE -> api.movieReviews(id = id, language = language, page = 1)
            MediaType.TV -> api.tvReviews(id = id, language = language, page = 1)
        }
    }

    override suspend fun person(
        id: Int,
        language: String?,
        includeCredits: Boolean,
    ): AppResult<PersonDetailDto, DataError.Network> = safeApiCall {
        api.person(
            id = id,
            appendToResponse = if (includeCredits) "combined_credits" else null,
            language = language,
        )
    }

    private fun videoLanguages(): String = "${localeProvider.language()},en,null"

    private companion object {
        const val DETAIL_APPEND = "credits,videos,keywords,watch/providers"
    }
}
