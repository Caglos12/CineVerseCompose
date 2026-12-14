package com.example.cineversecompose.core.ui.image

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.example.cineversecompose.core.designsystem.component.shimmer
import com.example.cineversecompose.core.designsystem.icon.CineIcons

/** Póster con shimmer mientras carga y un ícono si no hay imagen (o no se pudo descargar). */
@Composable
fun PosterImage(
    path: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: String = TmdbImages.POSTER,
    shape: Shape = MaterialTheme.shapes.medium,
) {
    RemoteImage(
        url = TmdbImages.url(path, size),
        contentDescription = contentDescription,
        shape = shape,
        modifier = modifier,
        placeholder = {
            Icon(
                imageVector = CineIcons.Movie,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp),
            )
        },
    )
}

/** Foto circular de actores/actrices. */
@Composable
fun ProfileImage(
    path: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: String = TmdbImages.PROFILE,
) {
    RemoteImage(
        url = TmdbImages.url(path, size),
        contentDescription = contentDescription,
        shape = CircleShape,
        modifier = modifier,
        placeholder = {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp),
            )
        },
    )
}

private enum class ImageLoadState { LOADING, LOADED, FAILED }

/**
 * Sin conexión Coil sirve la imagen desde su caché de disco; si nunca se descargó,
 * se muestra el placeholder en lugar de un hueco vacío (y nunca un crash).
 */
@Composable
private fun RemoteImage(
    url: String?,
    contentDescription: String?,
    shape: Shape,
    modifier: Modifier,
    placeholder: @Composable () -> Unit,
) {
    var loadState by remember(url) {
        mutableStateOf(if (url == null) ImageLoadState.FAILED else ImageLoadState.LOADING)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onState = { state ->
                    loadState = when (state) {
                        is AsyncImagePainter.State.Success -> ImageLoadState.LOADED
                        is AsyncImagePainter.State.Error -> ImageLoadState.FAILED
                        else -> ImageLoadState.LOADING
                    }
                },
            )
        }
        when (loadState) {
            ImageLoadState.LOADING -> Box(Modifier.fillMaxSize().shimmer())
            ImageLoadState.FAILED -> placeholder()
            ImageLoadState.LOADED -> Unit
        }
    }
}
