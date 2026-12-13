package com.example.cineversecompose.core.network

import com.example.cineversecompose.core.network.model.MediaSummaryDto
import com.example.cineversecompose.core.network.model.MovieDetailDto
import com.example.cineversecompose.core.network.model.PagedResponseDto
import com.example.cineversecompose.core.network.model.PersonDetailDto
import com.example.cineversecompose.core.network.model.ReviewDto
import com.example.cineversecompose.core.network.model.TvDetailDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

internal interface TmdbApi {

    @GET("movie/{list}")
    suspend fun movieList(
        @Path("list") list: String,
        @Query("page") page: Int,
        @Query("region") region: String?,
    ): PagedResponseDto<MediaSummaryDto>

    @GET("tv/{list}")
    suspend fun tvList(
        @Path("list") list: String,
        @Query("page") page: Int,
    ): PagedResponseDto<MediaSummaryDto>

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("include_adult") includeAdult: Boolean,
    ): PagedResponseDto<MediaSummaryDto>

    @GET("search/tv")
    suspend fun searchTv(
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("include_adult") includeAdult: Boolean,
    ): PagedResponseDto<MediaSummaryDto>

    @GET("movie/{id}")
    suspend fun movieDetail(
        @Path("id") id: Int,
        @Query("append_to_response") appendToResponse: String,
        @Query("include_video_language") includeVideoLanguage: String,
    ): MovieDetailDto

    @GET("tv/{id}")
    suspend fun tvDetail(
        @Path("id") id: Int,
        @Query("append_to_response") appendToResponse: String,
        @Query("include_video_language") includeVideoLanguage: String,
    ): TvDetailDto

    @GET("movie/{id}/reviews")
    suspend fun movieReviews(
        @Path("id") id: Int,
        @Query("language") language: String?,
        @Query("page") page: Int,
    ): PagedResponseDto<ReviewDto>

    @GET("tv/{id}/reviews")
    suspend fun tvReviews(
        @Path("id") id: Int,
        @Query("language") language: String?,
        @Query("page") page: Int,
    ): PagedResponseDto<ReviewDto>

    @GET("person/{id}")
    suspend fun person(
        @Path("id") id: Int,
        @Query("append_to_response") appendToResponse: String?,
        @Query("language") language: String?,
    ): PersonDetailDto
}
