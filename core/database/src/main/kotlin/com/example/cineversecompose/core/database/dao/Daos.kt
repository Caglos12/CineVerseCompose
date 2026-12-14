package com.example.cineversecompose.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.cineversecompose.core.database.entity.FavoriteEntity
import com.example.cineversecompose.core.database.entity.MediaListItemEntity
import com.example.cineversecompose.core.database.entity.RemoteKeyEntity
import com.example.cineversecompose.core.database.entity.ResponseCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaListDao {

    @Query("SELECT * FROM media_list_items WHERE category = :category ORDER BY position ASC")
    fun pagingSource(category: String): PagingSource<Int, MediaListItemEntity>

    /** IGNORE: si TMDB repite un título en otra página, se conserva la primera posición. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<MediaListItemEntity>)

    @Query("DELETE FROM media_list_items WHERE category = :category")
    suspend fun clearCategory(category: String)

    @Query("SELECT MAX(position) FROM media_list_items WHERE category = :category")
    suspend fun maxPosition(category: String): Int?
}

@Dao
interface RemoteKeyDao {

    @Upsert
    suspend fun upsert(key: RemoteKeyEntity)

    @Query("SELECT * FROM remote_keys WHERE category = :category")
    suspend fun get(category: String): RemoteKeyEntity?
}

@Dao
interface ResponseCacheDao {

    @Upsert
    suspend fun upsert(entry: ResponseCacheEntity)

    @Query("SELECT * FROM response_cache WHERE cacheKey = :cacheKey")
    suspend fun get(cacheKey: String): ResponseCacheEntity?

    @Query("DELETE FROM response_cache WHERE updatedAt < :threshold")
    suspend fun deleteOlderThan(threshold: Long)
}

/**
 * Favoritos: fuente única de verdad en Room. La lista y el detalle de favoritos
 * se leen SOLO de aquí (funcionan sin conexión).
 */
@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT mediaId FROM favorites WHERE mediaType = :mediaType")
    fun observeIds(mediaType: String): Flow<List<Int>>

    @Query("SELECT * FROM favorites WHERE mediaId = :mediaId AND mediaType = :mediaType")
    fun observe(mediaId: Int, mediaType: String): Flow<FavoriteEntity?>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE mediaId = :mediaId AND mediaType = :mediaType)")
    suspend fun exists(mediaId: Int, mediaType: String): Boolean

    @Upsert
    suspend fun upsert(entity: FavoriteEntity)

    /** Sólo actualiza si aún existe (evita "resucitar" un favorito borrado durante el sync). */
    @Update
    suspend fun update(entity: FavoriteEntity): Int

    @Query("DELETE FROM favorites WHERE mediaId = :mediaId AND mediaType = :mediaType")
    suspend fun delete(mediaId: Int, mediaType: String)

    @Query("SELECT * FROM favorites WHERE syncState = 'PENDING'")
    suspend fun getPending(): List<FavoriteEntity>

    @Query("SELECT * FROM favorites")
    suspend fun getAll(): List<FavoriteEntity>
}
