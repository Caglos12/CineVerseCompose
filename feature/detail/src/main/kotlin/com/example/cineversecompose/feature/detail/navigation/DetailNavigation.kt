package com.example.cineversecompose.feature.detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import com.example.cineversecompose.core.model.CastMember
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.ui.transition.sharedComposable
import com.example.cineversecompose.feature.detail.MediaDetailScreen
import kotlinx.serialization.Serializable

/**
 * Sólo tipos primitivos en la ruta (evita problemas de R8 con enums).
 * `title` y `posterPath` permiten pintar el póster compartido desde el primer frame.
 */
@Serializable
data class MediaDetailRoute(
    val id: Int,
    val isTvShow: Boolean,
    val title: String,
    val posterPath: String? = null,
)

fun NavController.navigateToMediaDetail(
    id: Int,
    type: MediaType,
    title: String,
    posterPath: String?,
) = navigate(
    MediaDetailRoute(
        id = id,
        isTvShow = type == MediaType.TV,
        title = title,
        posterPath = posterPath,
    ),
)

fun NavGraphBuilder.mediaDetailScreen(
    onBack: () -> Unit,
    onPersonClick: (CastMember) -> Unit,
) {
    sharedComposable<MediaDetailRoute> {
        MediaDetailScreen(onBack = onBack, onPersonClick = onPersonClick)
    }
}
