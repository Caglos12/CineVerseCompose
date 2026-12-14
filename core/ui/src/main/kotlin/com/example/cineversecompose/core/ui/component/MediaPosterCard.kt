package com.example.cineversecompose.core.ui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.cineversecompose.core.designsystem.theme.FavoriteRed
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.ui.R
import com.example.cineversecompose.core.ui.image.PosterImage
import com.example.cineversecompose.core.ui.transition.SharedElementKeys
import com.example.cineversecompose.core.ui.transition.sharedElementIfAvailable

/** Celda de la cuadrícula: sólo el póster + botón de favorito en la esquina superior izquierda. */
@Composable
fun MediaPosterCard(
    item: MediaItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .aspectRatio(2f / 3f)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClickLabel = item.title, onClick = onClick),
    ) {
        PosterImage(
            path = item.posterPath,
            contentDescription = item.title,
            modifier = Modifier
                .fillMaxSize()
                .sharedElementIfAvailable(SharedElementKeys.poster(item.type, item.id)),
        )
        FavoriteToggleButton(
            isFavorite = isFavorite,
            onToggle = onToggleFavorite,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp),
        )
    }
}

/**
 * Corazón animado con APIs nativas: AnimatedContent para el cambio de ícono,
 * Animatable + spring para el "rebote" y animateColorAsState para el color.
 */
@Composable
fun FavoriteToggleButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    val scale = remember { Animatable(1f) }
    var lastValue by remember { mutableStateOf(isFavorite) }

    LaunchedEffect(isFavorite) {
        if (lastValue != isFavorite) {
            lastValue = isFavorite
            scale.snapTo(0.6f)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioHighBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }
    val tint by animateColorAsState(
        targetValue = if (isFavorite) FavoriteRed else Color.White,
        label = "favorite-tint",
    )
    val description = stringResource(if (isFavorite) R.string.favorite_remove else R.string.favorite_add)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClickLabel = description, role = Role.Button, onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = isFavorite,
            transitionSpec = { (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
            label = "favorite-icon",
        ) { favorite ->
            Icon(
                imageVector = if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = description,
                tint = tint,
                modifier = Modifier
                    .size(size * 0.58f)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                    },
            )
        }
    }
}
