package com.example.cineversecompose.feature.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cineversecompose.core.designsystem.component.CircleIconButton
import com.example.cineversecompose.core.designsystem.haze.cineGlassHazeStyle
import com.example.cineversecompose.core.model.CastMember
import com.example.cineversecompose.core.ui.component.FavoriteToggleButton
import com.example.cineversecompose.core.ui.event.ObserveAsEvents
import com.example.cineversecompose.core.ui.state.ErrorState
import com.example.cineversecompose.core.ui.text.asString
import com.example.cineversecompose.core.ui.text.asUiText
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import com.example.cineversecompose.core.ui.R as UiR

@Composable
internal fun MediaDetailScreen(
    onBack: () -> Unit,
    onPersonClick: (CastMember) -> Unit,
    viewModel: MediaDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    // LocalResources se invalida si cambia la configuración (idioma, tema...); LocalContext no.
    val resources = LocalResources.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is MediaDetailEvent.FavoriteChanged -> snackbarHostState.showSnackbar(
                resources.getString(
                    if (event.added) R.string.detail_favorite_added else R.string.detail_favorite_removed,
                ),
            )

            is MediaDetailEvent.FavoriteFailed ->
                snackbarHostState.showSnackbar(event.error.asUiText().asString(context))
        }
    }

    MediaDetailContent(
        header = viewModel.header,
        uiState = uiState,
        isFavorite = isFavorite,
        isOnline = isOnline,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onToggleFavorite = viewModel::onToggleFavorite,
        onRetry = viewModel::retry,
        onPersonClick = onPersonClick,
    )
}

@Composable
private fun MediaDetailContent(
    header: DetailHeaderArgs,
    uiState: MediaDetailUiState,
    isFavorite: Boolean,
    isOnline: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRetry: () -> Unit,
    onPersonClick: (CastMember) -> Unit,
) {
    val hazeState = rememberHazeState()
    val listState = rememberLazyListState()
    val showTopBarTitle by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = bottomInset + 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState),
        ) {
            item(key = "header") {
                DetailHeader(
                    header = header,
                    detail = (uiState as? MediaDetailUiState.Success)?.detail,
                )
            }
            when (uiState) {
                MediaDetailUiState.Loading -> item(key = "loading") {
                    DetailSkeleton(Modifier.animateItem())
                }

                is MediaDetailUiState.Error -> item(key = "error") {
                    ErrorState(
                        error = uiState.error,
                        onRetry = onRetry,
                        modifier = Modifier
                            .height(420.dp)
                            .animateItem(),
                    )
                }

                is MediaDetailUiState.Success -> detailSections(
                    detail = uiState.detail,
                    isOnline = isOnline,
                    onPersonClick = onPersonClick,
                )
            }
        }

        DetailTopBar(
            title = header.title,
            showTitle = showTopBarTitle,
            isFavorite = isFavorite,
            showFavorite = uiState is MediaDetailUiState.Success,
            hazeState = hazeState,
            onBack = onBack,
            onToggleFavorite = onToggleFavorite,
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
        )
    }
}

/** Top bar transparente que se vuelve "glass" (Haze) al hacer scroll. */
@Composable
private fun DetailTopBar(
    title: String,
    showTitle: Boolean,
    isFavorite: Boolean,
    showFavorite: Boolean,
    hazeState: HazeState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val glass = if (showTitle) Modifier.hazeEffect(state = hazeState, style = cineGlassHazeStyle()) else Modifier

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(glass)
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 12.dp),
    ) {
        CircleIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(UiR.string.action_back),
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        AnimatedVisibility(
            visible = showTitle,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 56.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AnimatedVisibility(
            visible = showFavorite,
            enter = scaleIn() + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            FavoriteToggleButton(
                isFavorite = isFavorite,
                onToggle = onToggleFavorite,
                size = 40.dp,
            )
        }
    }
}
