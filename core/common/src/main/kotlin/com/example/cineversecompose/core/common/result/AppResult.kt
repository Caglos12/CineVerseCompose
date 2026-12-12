package com.example.cineversecompose.core.common.result

sealed interface AppResult<out D, out E : AppError> {
    data class Success<out D>(val data: D) : AppResult<D, Nothing>
    data class Error<out E : AppError>(val error: E) : AppResult<Nothing, E>
}

inline fun <D, E : AppError, R> AppResult<D, E>.map(transform: (D) -> R): AppResult<R, E> =
    when (this) {
        is AppResult.Success -> AppResult.Success(transform(data))
        is AppResult.Error -> this
    }

inline fun <D, E : AppError> AppResult<D, E>.onSuccess(action: (D) -> Unit): AppResult<D, E> {
    if (this is AppResult.Success) action(data)
    return this
}

inline fun <D, E : AppError> AppResult<D, E>.onError(action: (E) -> Unit): AppResult<D, E> {
    if (this is AppResult.Error) action(error)
    return this
}

inline fun <D, E : AppError, R> AppResult<D, E>.fold(
    onSuccess: (D) -> R,
    onError: (E) -> R,
): R = when (this) {
    is AppResult.Success -> onSuccess(data)
    is AppResult.Error -> onError(error)
}

fun <D, E : AppError> AppResult<D, E>.getOrNull(): D? = (this as? AppResult.Success)?.data

fun <D, E : AppError> AppResult<D, E>.asEmptyResult(): AppResult<Unit, E> = map { }
