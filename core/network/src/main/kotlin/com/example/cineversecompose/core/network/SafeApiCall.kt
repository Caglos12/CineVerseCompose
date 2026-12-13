package com.example.cineversecompose.core.network

import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> safeApiCall(call: suspend () -> T): AppResult<T, DataError.Network> =
    try {
        AppResult.Success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        AppResult.Error(e.toNetworkError())
    } catch (e: IOException) {
        AppResult.Error(DataError.Network.NoInternet)
    } catch (e: SerializationException) {
        AppResult.Error(DataError.Network.Unknown("Respuesta inesperada de TMDB: ${e.message}"))
    } catch (e: Exception) {
        AppResult.Error(DataError.Network.Unknown(e.message))
    }

internal fun HttpException.toNetworkError(): DataError.Network =
    when (val httpCode = code()) {
        401 -> DataError.Network.Unauthorized
        429 -> DataError.Network.RateLimited(
            retryAfterSeconds = response()?.headers()?.get("Retry-After")?.toLongOrNull(),
        )
        in 500..599 -> DataError.Network.ServerError(httpCode)
        else -> DataError.Network.Unknown("HTTP $httpCode")
    }
