package com.example.cineversecompose.feature.detail

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.cineversecompose.core.designsystem.component.RatingBadge
import com.example.cineversecompose.core.designsystem.component.SectionTitle
import com.example.cineversecompose.core.designsystem.component.ShimmerBox
import com.example.cineversecompose.core.designsystem.component.ShimmerLine
import com.example.cineversecompose.core.designsystem.component.TagChip
import com.example.cineversecompose.core.model.CastMember
import com.example.cineversecompose.core.model.MediaDetail
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.model.Review
import com.example.cineversecompose.core.model.WatchProvider
import com.example.cineversecompose.core.model.WatchProviders
import com.example.cineversecompose.core.ui.component.CachedDataNotice
import com.example.cineversecompose.core.ui.component.CreditLine
import com.example.cineversecompose.core.ui.component.KeywordsFlow
import com.example.cineversecompose.core.ui.component.directorsLabel
import com.example.cineversecompose.core.ui.format.formatIsoDate
import com.example.cineversecompose.core.ui.format.formatRuntime
import com.example.cineversecompose.core.ui.image.PosterImage
import com.example.cineversecompose.core.ui.image.ProfileImage
import com.example.cineversecompose.core.ui.image.TmdbImages
import com.example.cineversecompose.core.ui.transition.SharedElementKeys
import com.example.cineversecompose.core.ui.transition.sharedElementIfAvailable
import com.example.cineversecompose.core.ui.video.YouTubeTrailer
import com.example.cineversecompose.core.ui.R as UiR

private val BackdropHeight = 260.dp
private val HeaderHeight = 360.dp

// ---------- Encabezado ----------

@Composable
internal fun DetailHeader(
    header: DetailHeaderArgs,
    detail: MediaDetail?,
    modifier: Modifier = Modifier,
) {
    val background = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(HeaderHeight),
    ) {
        Crossfade(
            targetState = detail?.backdropPath,
            label = "backdrop",
            modifier = Modifier
                .fillMaxWidth()
                .height(BackdropHeight),
        ) { path ->
            if (path != null) {
                AsyncImage(
                    model = TmdbImages.url(path, TmdbImages.BACKDROP),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(BackdropHeight)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.6f to background.copy(alpha = 0.6f),
                        1f to background,
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            PosterImage(
                path = header.posterPath ?: detail?.posterPath,
                contentDescription = header.title,
                modifier = Modifier
                    .width(120.dp)
                    .aspectRatio(2f / 3f)
                    .sharedElementIfAvailable(SharedElementKeys.poster(header.type, header.id)),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = detail?.title ?: header.title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                AnimatedVisibility(visible = detail != null, enter = fadeIn() + expandVertically()) {
                    if (detail != null) MetaRow(detail)
                }
            }
        }
    }
}

@Composable
private fun MetaRow(detail: MediaDetail) {
    val typeLabel = stringResource(if (detail.type == MediaType.TV) UiR.string.type_tv else UiR.string.type_movie)
    val meta = listOfNotNull(
        typeLabel,
        detail.releaseYear,
        detail.runtimeMinutes?.let(::formatRuntime),
    ).joinToString(" · ")

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = meta,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RatingBadge(rating = detail.voteAverage, voteCount = detail.voteCount)
    }
}

// ---------- Secciones (LazyColumn) ----------

internal fun LazyListScope.detailSections(
    detail: MediaDetail,
    isOnline: Boolean,
    onPersonClick: (CastMember) -> Unit,
) {
    if (detail.fromCache) {
        item(key = "cached") {
            CachedDataNotice(
                Modifier
                    .padding(horizontal = 16.dp)
                    .animateItem(),
            )
        }
    }
    if (detail.genres.isNotEmpty()) {
        item(key = "genres") { GenresRow(detail.genres, Modifier.animateItem()) }
    }
    item(key = "overview") { OverviewSection(detail, Modifier.animateItem()) }
    item(key = "crew") { CrewSection(detail, Modifier.animateItem()) }
    item(key = "trailer") { TrailerSection(detail.trailerKey, isOnline, Modifier.animateItem()) }
    item(key = "providers") { WatchProvidersSection(detail.watchProviders, Modifier.animateItem()) }
    if (detail.cast.isNotEmpty()) {
        item(key = "cast") { CastSection(detail.cast, onPersonClick, Modifier.animateItem()) }
    }
    item(key = "keywords") { KeywordsSection(detail.keywords, Modifier.animateItem()) }
    item(key = "reviews") { ReviewsSection(detail.reviews, Modifier.animateItem()) }
}

@Composable
private fun GenresRow(genres: List<String>, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        genres.forEach { TagChip(text = it) }
    }
}

@Composable
private fun OverviewSection(detail: MediaDetail, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionTitle(stringResource(UiR.string.label_synopsis))
        detail.tagline?.let {
            Text(
                text = "“$it”",
                style = MaterialTheme.typography.bodyLarge,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = detail.overview.ifBlank { stringResource(UiR.string.label_no_synopsis) },
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun CrewSection(detail: MediaDetail, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CreditLine(
            label = directorsLabel(detail.type),
            names = detail.directors,
            modifier = Modifier.weight(1f),
        )
        CreditLine(
            label = stringResource(UiR.string.label_writers),
            names = detail.writers,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TrailerSection(trailerKey: String?, isOnline: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionTitle(stringResource(R.string.detail_trailer))
        if (trailerKey != null && isOnline) {
            YouTubeTrailer(videoKey = trailerKey)
        } else {
            Text(
                text = stringResource(if (trailerKey == null) R.string.detail_no_trailer else UiR.string.trailer_offline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WatchProvidersSection(providers: WatchProviders, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionTitle(stringResource(R.string.detail_where_to_watch))
        if (providers.isEmpty) {
            Text(
                text = stringResource(R.string.detail_no_providers, providers.region),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            ProviderGroup(R.string.detail_streaming, providers.streaming)
            ProviderGroup(R.string.detail_rent, providers.rent)
            ProviderGroup(R.string.detail_buy, providers.buy)
            Text(
                text = stringResource(R.string.detail_providers_attribution, providers.region),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            providers.link?.let { link ->
                // runCatching: si no hay navegador instalado, openUri lanza excepción.
                TextButton(onClick = { runCatching { uriHandler.openUri(link) } }) {
                    Text(stringResource(R.string.detail_see_options))
                }
            }
        }
    }
}

@Composable
private fun ProviderGroup(@StringRes label: Int, providers: List<WatchProvider>) {
    if (providers.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(providers, key = { it.id }) { provider -> ProviderLogo(provider) }
        }
    }
}

@Composable
private fun ProviderLogo(provider: WatchProvider) {
    Column(
        modifier = Modifier.width(68.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        AsyncImage(
            model = TmdbImages.url(provider.logoPath, TmdbImages.LOGO),
            contentDescription = provider.name,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        )
        Text(
            text = provider.name,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CastSection(
    cast: List<CastMember>,
    onPersonClick: (CastMember) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(
            text = stringResource(R.string.detail_cast),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(cast, key = { it.id }) { member ->
                CastCard(member = member, onClick = { onPersonClick(member) })
            }
        }
    }
}

@Composable
private fun CastCard(member: CastMember, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ProfileImage(
            path = member.profilePath,
            contentDescription = member.name,
            modifier = Modifier
                .size(88.dp)
                .sharedElementIfAvailable(SharedElementKeys.personPhoto(member.id)),
        )
        Text(
            text = member.name,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        if (member.character.isNotBlank()) {
            Text(
                text = member.character,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun KeywordsSection(keywords: List<String>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionTitle(stringResource(UiR.string.label_keywords))
        KeywordsFlow(keywords)
    }
}

@Composable
private fun ReviewsSection(reviews: List<Review>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionTitle(stringResource(R.string.detail_reviews))
        if (reviews.isEmpty()) {
            Text(
                text = stringResource(R.string.detail_no_reviews),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            reviews.forEach { review -> ReviewCard(review) }
        }
    }
}

@Composable
private fun ReviewCard(review: Review) {
    var expanded by rememberSaveable(review.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable { expanded = !expanded }
            .padding(16.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = review.author,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            review.rating?.let { RatingBadge(rating = it) }
        }
        formatIsoDate(review.createdAt)?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = review.content,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = if (expanded) Int.MAX_VALUE else 5,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(if (expanded) R.string.detail_read_less else R.string.detail_read_more),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

// ---------- Skeleton ----------

@Composable
internal fun DetailSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ShimmerLine(widthFraction = 0.35f, height = 20.dp)
        repeat(4) { ShimmerLine() }
        ShimmerLine(widthFraction = 0.6f)
        Spacer(Modifier.height(8.dp))
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            shape = MaterialTheme.shapes.large,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { ShimmerBox(Modifier.size(72.dp), shape = CircleShape) }
        }
    }
}
