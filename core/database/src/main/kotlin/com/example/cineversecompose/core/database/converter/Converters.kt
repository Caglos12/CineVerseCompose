package com.example.cineversecompose.core.database.converter

import androidx.room.TypeConverter
import com.example.cineversecompose.core.database.entity.FavoriteSyncState
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

internal class Converters {

    private val stringListSerializer = ListSerializer(String.serializer())

    @TypeConverter
    fun fromStringList(value: List<String>): String =
        Json.encodeToString(stringListSerializer, value)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        runCatching { Json.decodeFromString(stringListSerializer, value) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromSyncState(value: FavoriteSyncState): String = value.name

    @TypeConverter
    fun toSyncState(value: String): FavoriteSyncState =
        FavoriteSyncState.entries.firstOrNull { it.name == value } ?: FavoriteSyncState.PENDING
}
