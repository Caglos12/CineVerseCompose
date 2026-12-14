package com.example.cineversecompose.core.ui.image

/**
 * URLs del CDN de imágenes de TMDB. Este host NO recibe el token
 * (AuthInterceptor sólo lo agrega a api.themoviedb.org y Coil usa su propio cliente).
 */
object TmdbImages {
    private const val BASE_URL = "https://image.tmdb.org/t/p/"

    /** Mismo tamaño en lista y detalle: la caché en memoria de Coil evita un "parpadeo" en la transición. */
    const val POSTER = "w342"
    const val BACKDROP = "w780"
    const val PROFILE = "w185"
    const val LOGO = "w92"

    fun url(path: String?, size: String): String? = path?.let { "$BASE_URL$size$it" }
}
