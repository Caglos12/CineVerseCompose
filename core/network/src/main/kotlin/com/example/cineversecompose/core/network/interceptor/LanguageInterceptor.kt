package com.example.cineversecompose.core.network.interceptor

import com.example.cineversecompose.core.network.locale.LocaleProvider
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

internal class LanguageInterceptor @Inject constructor(
    private val localeProvider: LocaleProvider,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != AuthInterceptor.TMDB_API_HOST ||
            request.url.queryParameter(LANGUAGE_PARAM) != null
        ) {
            return chain.proceed(request)
        }

        val url = request.url.newBuilder()
            .addQueryParameter(LANGUAGE_PARAM, localeProvider.languageTag())
            .build()
        return chain.proceed(request.newBuilder().url(url).build())
    }

    private companion object {
        const val LANGUAGE_PARAM = "language"
    }
}
