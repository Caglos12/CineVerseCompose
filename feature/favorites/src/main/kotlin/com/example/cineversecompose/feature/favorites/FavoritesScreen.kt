package com.example.cineversecompose.feature.favorites

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cineversecompose.core.designsystem.component.HeartPulseAnimation
import com.example.cineversecompose.core.designsystem.component.LocalFloatingBarInset
import com.example.cineversecompose.core.designsystem.component.RatingBadge
import com.example.cineversecompose.core.model.FavoriteMedia
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.ui.component.FavoriteToggleButton
import com.example.cineversecompose.core.ui.event.ObserveAsEvents
import com.example.cineversecompose.core.ui.image.PosterImage
import com.example.cineversecompose.core.ui.state.EmptyState
import com.example.cineversecompose.core.ui.text.asString
import com.example.cineversecompose.core.ui.text.asUiText
import com.example.cineversecompose.core.ui.transition.SharedElementKeys
import com.example.cineversecompose.core.ui.transition.sharedElementIfAvailable
import com.example.cineversecompose.core.ui.R as UiR

@Composable
internal fun FavoritesScreen(
    onFavoriteClick: (FavoriteMedia) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    // LocalResources se invalida si cambia la configuración (idioma, tema...); LocalContext no.
    val resources = LocalResources.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is FavoritesEvent.Removed -> {
                val result = snackbarHostState.showSnackbar(
                    message = resources.getString(R.string.favorites_removed, event.favorite.title),
                    actionLabel = resources.getString(R.string.favorites_undo),
                    duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) viewModel.onUndo(event.favorite)
            }

            is FavoritesEvent.Failed ->
                snackbarHostState.showSnackbar(event.error.asUiText().asString(context))
        }
    }

    FavoritesContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onFavoriteClick = onFavoriteClick,
        onRemove = viewModel::onRemove,
    )
}

@Composable
private fun FavoritesContent(
    uiState: FavoritesUiState,
    snackbarHostState: SnackbarHostState,
    onFavoriteClick: (FavoriteMedia) -> Unit,
    onRemove: (FavoriteMedia) -> Unit,
) {
    val floatingBarInset = LocalFloatingBarInset.current

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState, Modifier.padding(bottom = floatingBarInset))
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val count = (uiState as? FavoritesUiState.Content)?.favorites?.size
            Text(
                text = if (count != null) stringResource(R.string.favorites_title_count, count) else stringResource(R.string.favorites_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            )

            AnimatedContent(
                targetState = uiState,
                contentKey = { it::class },
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
                label = "favorites-content",
            ) { state ->
                when (state) {
                    FavoritesUiState.Loading -> Box(Modifier.fillMaxSize())
                    FavoritesUiState.Empty -> EmptyState(
                        title = stringResource(R.string.favorites_empty_title),
                        message = stringResource(R.string.favorites_empty_message),
                        animation = { HeartPulseAnimation(Modifier.size(160.dp)) },
                        modifier = Modifier.padding(bottom = floatingBarInset),
                    )

                    is FavoritesUiState.Content -> FavoritesList(
                        favorites = state.favorites,
                        bottomPadding = floatingBarInset,
                        onFavoriteClick = onFavoriteClick,
                        onRemove = onRemove,
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoritesList(
    favorites: List<FavoriteMedia>,
    bottomPadding: Dp,
    onFavoriteClick: (FavoriteMedia) -> Unit,
    onRemove: (FavoriteMedia) -> Unit,
) {
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomPadding + navigationBarInset + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(favorites, key = { "${it.type.name}-${it.id}" }) { favorite ->
            FavoriteRow(
                favorite = favorite,
                onClick = { onFavoriteClick(favorite) },
                onRemove = { onRemove(favorite) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun FavoriteRow(
    favorite: FavoriteMedia,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PosterImage(
            path = favorite.posterPath,
            contentDescription = favorite.title,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .width(72.dp)
                .aspectRatio(2f / 3f)
                .sharedElementIfAvailable(SharedElementKeys.poster(favorite.type, favorite.id)),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = favorite.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(if (favorite.type == MediaType.TV) UiR.string.type_tv else UiR.string.type_movie),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            RatingBadge(rating = favorite.voteAverage)
            if (!favorite.isSynced) {
                Text(
                    text = stringResource(R.string.favorites_syncing),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        FavoriteToggleButton(isFavorite = true, onToggle = onRemove, size = 40.dp)
    }
}
