package com.example.cineversecompose.core.network.di

import com.example.cineversecompose.core.network.BuildConfig
import com.example.cineversecompose.core.network.RetrofitTmdbNetworkDataSource
import com.example.cineversecompose.core.network.TmdbApi
import com.example.cineversecompose.core.network.TmdbNetworkDataSource
import com.example.cineversecompose.core.network.interceptor.AuthInterceptor
import com.example.cineversecompose.core.network.interceptor.LanguageInterceptor
import com.example.cineversecompose.core.network.locale.DeviceLocaleProvider
import com.example.cineversecompose.core.network.locale.LocaleProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
internal annotation class DebugInterceptor

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        languageInterceptor: LanguageInterceptor,
        @DebugInterceptor debugInterceptors: Set<@JvmSuppressWildcards Interceptor>,
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(languageInterceptor)
        .apply { debugInterceptors.forEach { addInterceptor(it) } }
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.TMDB_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideTmdbApi(retrofit: Retrofit): TmdbApi = retrofit.create(TmdbApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NetworkBindingsModule {

    @Binds
    abstract fun bindNetworkDataSource(impl: RetrofitTmdbNetworkDataSource): TmdbNetworkDataSource

    @Binds
    abstract fun bindLocaleProvider(impl: DeviceLocaleProvider): LocaleProvider

    @Multibinds
    @DebugInterceptor
    abstract fun debugInterceptors(): Set<Interceptor>
}
