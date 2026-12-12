package com.example.cineversecompose.core.network.interceptor

import com.example.cineversecompose.core.network.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

internal class AuthInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != TMDB_API_HOST) return chain.proceed(request)

        val authenticated = request.newBuilder()
            .header("Authorization", "Bearer ${BuildConfig.TMDB_ACCESS_TOKEN}")
            .header("Accept", "application/json")
            .build()
        return chain.proceed(authenticated)
    }

    internal companion object {
        const val TMDB_API_HOST = "api.themoviedb.org"
    }
}
