package com.example.cineversecompose.feature.favorites.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cineversecompose.core.designsystem.component.CircleIconButton
import com.example.cineversecompose.core.designsystem.component.SectionTitle
import com.example.cineversecompose.core.designsystem.component.ShimmerLine
import com.example.cineversecompose.core.designsystem.theme.RatingGold
import com.example.cineversecompose.core.model.FavoriteMedia
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.ui.component.CreditLine
import com.example.cineversecompose.core.ui.component.FavoriteToggleButton
import com.example.cineversecompose.core.ui.component.KeywordsFlow
import com.example.cineversecompose.core.ui.component.directorsLabel
import com.example.cineversecompose.core.ui.event.ObserveAsEvents
import com.example.cineversecompose.core.ui.image.PosterImage
import com.example.cineversecompose.core.ui.text.asString
import com.example.cineversecompose.core.ui.text.asUiText
import com.example.cineversecompose.core.ui.transition.SharedElementKeys
import com.example.cineversecompose.core.ui.transition.sharedElementIfAvailable
import com.example.cineversecompose.feature.favorites.R
import com.example.cineversecompose.core.ui.R as UiR

@Composable
internal fun FavoriteDetailScreen(
    onBack: () -> Unit,
    viewModel: FavoriteDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    ObserveAsEvents(viewModel.errors) { error ->
        snackbarHostState.showSnackbar(error.asUiText().asString(context))
    }

    // Si el favorito se eliminó (desde aquí o desde otra pantalla), regresamos.
    LaunchedEffect(uiState) {
        if (uiState is FavoriteDetailUiState.Removed) onBack()
    }

    val header = viewModel.header
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = navigationBarInset + 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            FavoriteHeader(
                header = header,
                favorite = (uiState as? FavoriteDetailUiState.Content)?.favorite,
            )
            AnimatedContent(
                targetState = uiState,
                contentKey = { it::class },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "favorite-detail",
            ) { state ->
                when (state) {
                    is FavoriteDetailUiState.Content -> FavoriteSections(state.favorite)
                    FavoriteDetailUiState.Loading, FavoriteDetailUiState.Removed -> Spacer(Modifier.height(1.dp))
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(UiR.string.action_back),
                onClick = onBack,
            )
            if (uiState is FavoriteDetailUiState.Content) {
                FavoriteToggleButton(isFavorite = true, onToggle = viewModel::onRemove, size = 40.dp)
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
        )
    }
}

@Composable
private fun FavoriteHeader(
    header: FavoriteHeaderArgs,
    favorite: FavoriteMedia?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f), Color.Transparent),
                ),
            )
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 64.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        PosterImage(
            path = header.posterPath ?: favorite?.posterPath,
            contentDescription = header.title,
            modifier = Modifier
                .width(140.dp)
                .aspectRatio(2f / 3f)
                .sharedElementIfAvailable(SharedElementKeys.poster(header.type, header.id)),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = favorite?.title ?: header.title,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(if (header.type == MediaType.TV) UiR.string.type_tv else UiR.string.type_movie),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun FavoriteSections(favorite: FavoriteMedia) {
    val pendingSync = !favorite.isSynced &&
        favorite.directors.isEmpty() && favorite.writers.isEmpty() && favorite.keywords.isEmpty()

    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // Calificación
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(stringResource(UiR.string.label_rating))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = RatingGold, modifier = Modifier.size(32.dp))
                Text(
                    text = String.format(LocalLocale.current.platformLocale, " %.1f", favorite.voteAverage),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = " / 10",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Sinopsis
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(stringResource(UiR.string.label_synopsis))
            Text(
                text = favorite.overview.ifBlank { stringResource(UiR.string.label_no_synopsis) },
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        if (pendingSync) {
            // WorkManager aún no completa director/escritor/palabras clave (p. ej. sin red).
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.favorites_syncing_detail),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ShimmerLine(widthFraction = 0.5f)
                ShimmerLine(widthFraction = 0.7f)
                ShimmerLine(widthFraction = 0.4f)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CreditLine(
                    label = directorsLabel(favorite.type),
                    names = favorite.directors,
                    modifier = Modifier.weight(1f),
                )
                CreditLine(
                    label = stringResource(UiR.string.label_writers),
                    names = favorite.writers,
                    modifier = Modifier.weight(1f),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle(stringResource(UiR.string.label_keywords))
                KeywordsFlow(favorite.keywords)
            }
        }
    }
}
