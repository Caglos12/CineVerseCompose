package com.example.cineversecompose.core.data.cache

import com.example.cineversecompose.core.common.result.getOrNull
import com.example.cineversecompose.core.data.util.safeDbCall
import com.example.cineversecompose.core.database.dao.ResponseCacheDao
import com.example.cineversecompose.core.database.entity.ResponseCacheEntity
import com.example.cineversecompose.core.model.MediaType
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Guarda en Room (como JSON) la última respuesta de detalle/persona para poder
 * mostrarla sin conexión. Cualquier fallo de caché se ignora: nunca debe romper la pantalla.
 */
@Singleton
internal class ResponseCache @Inject constructor(
    private val dao: ResponseCacheDao,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    suspend fun <T> put(key: String, serializer: KSerializer<T>, value: T) {
        safeDbCall {
            val now = System.currentTimeMillis()
            dao.upsert(ResponseCacheEntity(cacheKey = key, json = json.encodeToString(serializer, value), updatedAt = now))
            // Limpieza simple para que la caché no crezca sin límite.
            dao.deleteOlderThan(now - MAX_AGE_MS)
        }
    }

    suspend fun <T> get(key: String, serializer: KSerializer<T>): T? =
        safeDbCall {
            dao.get(key)?.let { entry -> json.decodeFromString(serializer, entry.json) }
        }.getOrNull()

    companion object {
        private val MAX_AGE_MS = TimeUnit.DAYS.toMillis(30)

        fun detailKey(type: MediaType, id: Int) = "detail:${type.name}:$id"
        fun reviewsKey(type: MediaType, id: Int) = "reviews:${type.name}:$id"
        fun personKey(id: Int) = "person:$id"
    }
}
