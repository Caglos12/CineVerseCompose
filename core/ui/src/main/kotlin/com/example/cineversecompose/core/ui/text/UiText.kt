package com.example.cineversecompose.core.ui.text

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.DataErrorException
import com.example.cineversecompose.core.ui.R

/** Texto que puede venir de recursos o ser dinámico (útil para eventos de un solo uso). */
sealed interface UiText {
    data class Dynamic(val value: String) : UiText
    class Resource(@StringRes val id: Int, vararg val args: Any) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource -> stringResource(id, *args)
}

fun UiText.asString(context: Context): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource -> context.getString(id, *args)
}

/** Mapeo único de errores de dominio → mensajes para el usuario. */
fun DataError.asUiText(): UiText = when (this) {
    DataError.Network.NoInternet -> UiText.Resource(R.string.error_no_internet)
    DataError.Network.Unauthorized -> UiText.Resource(R.string.error_unauthorized)
    is DataError.Network.RateLimited -> retryAfterSeconds
        ?.let { UiText.Resource(R.string.error_rate_limited_seconds, it) }
        ?: UiText.Resource(R.string.error_rate_limited)
    is DataError.Network.ServerError -> UiText.Resource(R.string.error_server, code)
    is DataError.Network.Unknown -> UiText.Resource(R.string.error_unknown)
    DataError.Local.DiskFull -> UiText.Resource(R.string.error_disk_full)
    is DataError.Local.Unknown -> UiText.Resource(R.string.error_local)
}

/** Paging entrega Throwable: recuperamos el error tipado. */
fun Throwable.toDataError(): DataError =
    (this as? DataErrorException)?.error ?: DataError.Network.Unknown(message)
