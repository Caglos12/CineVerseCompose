package com.example.cineversecompose.core.ui.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.designsystem.component.LocalFloatingBarInset
import com.example.cineversecompose.core.designsystem.component.ShimmerBox
import com.example.cineversecompose.core.model.MediaCategory
import com.example.cineversecompose.core.model.MediaItem
import com.example.cineversecompose.core.ui.R
import com.example.cineversecompose.core.ui.component.MediaPosterCard
import com.example.cineversecompose.core.ui.event.ObserveAsEvents
import com.example.cineversecompose.core.ui.state.EmptyState
import com.example.cineversecompose.core.ui.state.ErrorState
import com.example.cineversecompose.core.ui.state.InlineErrorFooter
import com.example.cineversecompose.core.ui.state.PosterGridSkeleton
import com.example.cineversecompose.core.ui.text.asString
import com.example.cineversecompose.core.ui.text.asUiText
import com.example.cineversecompose.core.ui.text.toDataError

/** Pantalla con estado: conecta el [CatalogViewModel] con la UI sin estado. */
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    title: String,
    searchPlaceholder: String,
    onMediaClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val pagingItems = viewModel.items.collectAsLazyPagingItems()

    // Al recuperar la conexión se reintenta lo que falló (retry() no hace nada si no hubo error).
    LaunchedEffect(isOnline) {
        if (isOnline) pagingItems.retry()
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Eventos de un solo uso -> Snackbar (no forman parte del UiState persistente).
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is CatalogEvent.FavoriteFailed ->
                snackbarHostState.showSnackbar(event.error.asUiText().asString(context))
        }
    }

    CatalogContent(
        title = title,
        searchPlaceholder = searchPlaceholder,
        query = query,
        categories = viewModel.categories,
        selectedCategory = selectedCategory,
        pagingItems = pagingItems,
        favoriteIds = favoriteIds,
        isOnline = isOnline,
        snackbarHostState = snackbarHostState,
        onQueryChange = viewModel::onQueryChange,
        onCategorySelected = viewModel::onCategorySelected,
        onMediaClick = onMediaClick,
        onToggleFavorite = viewModel::onToggleFavorite,
        modifier = modifier,
    )
}

private sealed interface CatalogContentState {
    data object Loading : CatalogContentState
    data object Empty : CatalogContentState
    data object Content : CatalogContentState
    data class Error(val error: DataError) : CatalogContentState
}

@Composable
fun CatalogContent(
    title: String,
    searchPlaceholder: String,
    query: String,
    categories: List<MediaCategory>,
    selectedCategory: MediaCategory,
    pagingItems: LazyPagingItems<MediaItem>,
    favoriteIds: Set<Int>,
    isOnline: Boolean,
    snackbarHostState: SnackbarHostState,
    onQueryChange: (String) -> Unit,
    onCategorySelected: (MediaCategory) -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    onToggleFavorite: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val floatingBarInset = LocalFloatingBarInset.current
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val gridPadding = PaddingValues(
        start = 12.dp,
        end = 12.dp,
        top = 8.dp,
        bottom = floatingBarInset + navigationBarInset + 16.dp,
    )
    val gridState = rememberLazyGridState()

    // Al cambiar de filtro volvemos arriba (pero no al regresar del detalle).
    var lastCategory by rememberSaveable { mutableStateOf(selectedCategory) }
    LaunchedEffect(selectedCategory) {
        if (lastCategory != selectedCategory) {
            lastCategory = selectedCategory
            gridState.scrollToItem(0)
        }
    }

    // Si falla el refresh (p. ej. error 5xx) pero hay caché, avisamos con un Snackbar.
    // Sin conexión no hace falta: el aviso global "Sin conexión" ya lo indica.
    val mediatorRefresh = pagingItems.loadState.mediator?.refresh
    val cachedErrorMessage = (mediatorRefresh as? LoadState.Error)?.error?.toDataError()?.asUiText()?.asString()
    val offlineMessage = cachedErrorMessage?.let { stringResource(R.string.cached_content_warning, it) }
    LaunchedEffect(offlineMessage, isOnline) {
        if (offlineMessage != null && isOnline && pagingItems.itemCount > 0) {
            snackbarHostState.showSnackbar(offlineMessage)
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = floatingBarInset),
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            )
            CatalogSearchField(
                query = query,
                placeholder = searchPlaceholder,
                onQueryChange = onQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            AnimatedVisibility(
                visible = query.isBlank(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                CategoryChips(
                    categories = categories,
                    selected = selectedCategory,
                    onSelected = { category ->
                        // Tocar el filtro activo fuerza un refresh.
                        if (category == selectedCategory) pagingItems.refresh() else onCategorySelected(category)
                    },
                )
            }
            CatalogBody(
                query = query,
                pagingItems = pagingItems,
                favoriteIds = favoriteIds,
                gridState = gridState,
                contentPadding = gridPadding,
                onMediaClick = onMediaClick,
                onToggleFavorite = onToggleFavorite,
            )
        }
    }
}

@Composable
private fun CatalogBody(
    query: String,
    pagingItems: LazyPagingItems<MediaItem>,
    favoriteIds: Set<Int>,
    gridState: LazyGridState,
    contentPadding: PaddingValues,
    onMediaClick: (MediaItem) -> Unit,
    onToggleFavorite: (MediaItem) -> Unit,
) {
    val refresh = pagingItems.loadState.refresh
    val state = when {
        pagingItems.itemCount > 0 -> CatalogContentState.Content
        refresh is LoadState.Error -> CatalogContentState.Error(refresh.error.toDataError())
        refresh is LoadState.NotLoading && pagingItems.loadState.append.endOfPaginationReached ->
            CatalogContentState.Empty
        else -> CatalogContentState.Loading
    }

    AnimatedContent(
        targetState = state,
        contentKey = { it::class },
        transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
        label = "catalog-content",
    ) { contentState ->
        when (contentState) {
            CatalogContentState.Loading -> PosterGridSkeleton(contentPadding = contentPadding)
            is CatalogContentState.Error -> ErrorState(
                error = contentState.error,
                onRetry = pagingItems::retry,
            )
            CatalogContentState.Empty -> EmptyState(
                title = stringResource(R.string.empty_search_title),
                message = if (query.isNotBlank()) {
                    stringResource(R.string.empty_search_message, query.trim())
                } else {
                    stringResource(R.string.empty_list_message)
                },
            )
            CatalogContentState.Content -> PosterGrid(
                pagingItems = pagingItems,
                favoriteIds = favoriteIds,
                gridState = gridState,
                contentPadding = contentPadding,
                onMediaClick = onMediaClick,
                onToggleFavorite = onToggleFavorite,
            )
        }
    }
}

@Composable
private fun PosterGrid(
    pagingItems: LazyPagingItems<MediaItem>,
    favoriteIds: Set<Int>,
    gridState: LazyGridState,
    contentPadding: PaddingValues,
    onMediaClick: (MediaItem) -> Unit,
    onToggleFavorite: (MediaItem) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // 3 columnas en teléfono; en tablets/plegables se adapta al ancho.
        val columns = if (maxWidth < 600.dp) GridCells.Fixed(3) else GridCells.Adaptive(150.dp)

        LazyVerticalGrid(
            columns = columns,
            state = gridState,
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(
                count = pagingItems.itemCount,
                key = pagingItems.itemKey { "${it.type.name}-${it.id}" },
                contentType = pagingItems.itemContentType { "poster" },
            ) { index ->
                val item = pagingItems[index]
                if (item == null) {
                    ShimmerBox(Modifier.aspectRatio(2f / 3f))
                } else {
                    MediaPosterCard(
                        item = item,
                        isFavorite = item.id in favoriteIds,
                        onClick = { onMediaClick(item) },
                        onToggleFavorite = { onToggleFavorite(item) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }

            when (val append = pagingItems.loadState.append) {
                is LoadState.Loading -> items(count = 3, contentType = { "append-loading" }) {
                    ShimmerBox(Modifier.aspectRatio(2f / 3f))
                }

                is LoadState.Error -> item(span = { GridItemSpan(maxLineSpan) }, contentType = "append-error") {
                    InlineErrorFooter(error = append.error.toDataError(), onRetry = pagingItems::retry)
                }

                is LoadState.NotLoading -> Unit
            }
        }
    }
}

@Composable
private fun CatalogSearchField(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            AnimatedVisibility(visible = query.isNotEmpty(), enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.search_clear))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(50),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
}

@Composable
private fun CategoryChips(
    categories: List<MediaCategory>,
    selected: MediaCategory,
    onSelected: (MediaCategory) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(categories, key = { it.name }) { category ->
            val isSelected = category == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelected(category) },
                label = { Text(stringResource(category.labelRes())) },
                leadingIcon = {
                    AnimatedVisibility(visible = isSelected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 2.dp),
                        )
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}
