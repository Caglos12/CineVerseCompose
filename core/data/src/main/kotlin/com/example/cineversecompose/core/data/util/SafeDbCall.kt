package com.example.cineversecompose.core.data.util

import android.database.sqlite.SQLiteFullException
import com.example.cineversecompose.core.common.result.AppResult
import com.example.cineversecompose.core.common.result.DataError
import kotlin.coroutines.cancellation.CancellationException

/** Equivalente de `safeApiCall` para Room. */
internal suspend fun <T> safeDbCall(block: suspend () -> T): AppResult<T, DataError.Local> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: SQLiteFullException) {
        AppResult.Error(DataError.Local.DiskFull)
    } catch (e: Exception) {
        AppResult.Error(DataError.Local.Unknown(e.message))
    }
