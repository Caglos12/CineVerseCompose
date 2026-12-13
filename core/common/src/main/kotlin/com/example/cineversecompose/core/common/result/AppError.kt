package com.example.cineversecompose.core.common.result

sealed interface AppError

sealed interface DataError : AppError {

    sealed interface Network : DataError {
        data object NoInternet : Network

        data object Unauthorized : Network

        data class RateLimited(val retryAfterSeconds: Long?) : Network

        data class ServerError(val code: Int) : Network

        data class Unknown(val message: String?) : Network
    }

    sealed interface Local : DataError {
        data object DiskFull : Local
        data class Unknown(val message: String?) : Local
    }
}

class DataErrorException(val error: DataError) : RuntimeException(error.toString())
