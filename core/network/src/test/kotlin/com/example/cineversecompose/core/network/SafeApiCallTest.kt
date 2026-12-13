package com.example.cineversecompose.core.network

import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class SafeApiCallTest {

    @Test
    fun exito_devuelve_success() = runTest {
        val result = safeApiCall { 42 }
        assertEquals(AppResult.Success(42), result)
    }

    @Test
    fun ioException_se_mapea_a_NoInternet() = runTest {
        val result = safeApiCall<Unit> { throw IOException("sin red") }
        assertEquals(AppResult.Error(DataError.Network.NoInternet), result)
    }

    @Test
    fun http401_se_mapea_a_Unauthorized() = runTest {
        val result = safeApiCall<Unit> { throw httpException(401) }
        assertEquals(AppResult.Error(DataError.Network.Unauthorized), result)
    }

    @Test
    fun http429_se_mapea_a_RateLimited_con_RetryAfter() = runTest {
        val result = safeApiCall<Unit> { throw httpException(429, retryAfter = "10") }
        assertEquals(AppResult.Error(DataError.Network.RateLimited(10)), result)
    }

    @Test
    fun http503_se_mapea_a_ServerError() = runTest {
        val result = safeApiCall<Unit> { throw httpException(503) }
        assertEquals(AppResult.Error(DataError.Network.ServerError(503)), result)
    }

    @Test
    fun serializacion_invalida_se_mapea_a_Unknown() = runTest {
        val result = safeApiCall<Unit> { throw SerializationException("json roto") }
        assertTrue((result as AppResult.Error).error is DataError.Network.Unknown)
    }

    @Test
    fun cancellation_se_relanza_y_no_se_convierte_en_error() = runTest {
        val thrown = runCatching {
            safeApiCall<Unit> { throw CancellationException("cancelado") }
        }.exceptionOrNull()
        assertTrue(thrown is CancellationException)
    }

    private fun httpException(code: Int, retryAfter: String? = null): HttpException {
        val raw = okhttp3.Response.Builder()
            .code(code)
            .message("HTTP $code")
            .protocol(Protocol.HTTP_1_1)
            .request(Request.Builder().url("https://api.themoviedb.org/3/").build())
            .apply { if (retryAfter != null) header("Retry-After", retryAfter) }
            .build()
        return HttpException(Response.error<Unit>("".toResponseBody(null), raw))
    }
}
