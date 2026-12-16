package com.example.cineversecompose.feature.person

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cineversecompose.core.designsystem.component.CircleIconButton
import com.example.cineversecompose.core.designsystem.component.SectionTitle
import com.example.cineversecompose.core.designsystem.component.ShimmerBox
import com.example.cineversecompose.core.designsystem.component.ShimmerLine
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.model.PersonCredit
import com.example.cineversecompose.core.model.PersonDetail
import com.example.cineversecompose.core.ui.component.CachedDataNotice
import com.example.cineversecompose.core.ui.format.formatIsoDate
import com.example.cineversecompose.core.ui.image.PosterImage
import com.example.cineversecompose.core.ui.image.ProfileImage
import com.example.cineversecompose.core.ui.state.ErrorState
import com.example.cineversecompose.core.ui.transition.SharedElementKeys
import com.example.cineversecompose.core.ui.transition.sharedElementIfAvailable
import java.time.LocalDate
import java.time.Period
import com.example.cineversecompose.core.ui.R as UiR

@Composable
internal fun PersonScreen(
    onBack: () -> Unit,
    onCreditClick: (PersonCredit) -> Unit,
    viewModel: PersonViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PersonContent(
        header = viewModel.header,
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::retry,
        onCreditClick = onCreditClick,
    )
}

@Composable
private fun PersonContent(
    header: PersonHeaderArgs,
    uiState: PersonUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onCreditClick: (PersonCredit) -> Unit,
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = bottomInset + 32.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "header") {
                PersonHeader(header = header, person = (uiState as? PersonUiState.Success)?.person)
            }
            when (uiState) {
                PersonUiState.Loading -> item(key = "loading") { PersonSkeleton(Modifier.animateItem()) }
                is PersonUiState.Error -> item(key = "error") {
                    ErrorState(
                        error = uiState.error,
                        onRetry = onRetry,
                        modifier = Modifier
                            .height(420.dp)
                            .animateItem(),
                    )
                }

                is PersonUiState.Success -> personSections(uiState.person, onCreditClick)
            }
        }

        CircleIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(UiR.string.action_back),
            onClick = onBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(12.dp),
        )
    }
}

@Composable
private fun PersonHeader(
    header: PersonHeaderArgs,
    person: PersonDetail?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f), Color.Transparent),
                ),
            )
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 56.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProfileImage(
            path = header.profilePath ?: person?.profilePath,
            contentDescription = header.name,
            modifier = Modifier
                .size(160.dp)
                .sharedElementIfAvailable(SharedElementKeys.personPhoto(header.id)),
        )
        Text(
            text = person?.name ?: header.name,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        AnimatedVisibility(visible = person != null, enter = fadeIn() + expandVertically()) {
            if (person != null) PersonFacts(person)
        }
    }
}

@Composable
private fun PersonFacts(person: PersonDetail) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        person.knownForDepartment?.let { department ->
            Text(
                text = departmentLabel(department),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        val birthday = formatIsoDate(person.birthday)
        if (birthday != null) {
            val age = ageOf(person.birthday, person.deathday)
            Text(
                text = if (age != null && person.deathday == null) {
                    stringResource(R.string.person_born_with_age, birthday, age)
                } else {
                    stringResource(R.string.person_born, birthday)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val deathday = formatIsoDate(person.deathday)
        if (deathday != null) {
            Text(
                text = stringResource(R.string.person_died, deathday, ageOf(person.birthday, person.deathday) ?: 0),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        person.placeOfBirth?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun LazyListScope.personSections(
    person: PersonDetail,
    onCreditClick: (PersonCredit) -> Unit,
) {
    if (person.fromCache) {
        item(key = "cached") {
            CachedDataNotice(
                Modifier
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .animateItem(),
            )
        }
    }
    item(key = "biography") { BiographySection(person.biography, Modifier.animateItem()) }

    if (person.knownFor.isNotEmpty()) {
        item(key = "known_for") { KnownForSection(person.knownFor, onCreditClick, Modifier.animateItem()) }
    }

    if (person.credits.isNotEmpty()) {
        item(key = "credits_title") {
            SectionTitle(
                text = stringResource(R.string.person_filmography, person.credits.size),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .animateItem(),
            )
        }
        items(
            items = person.credits,
            key = { "${it.mediaType.name}-${it.mediaId}-${it.role}" },
        ) { credit ->
            CreditRow(credit = credit, onClick = { onCreditClick(credit) }, modifier = Modifier.animateItem())
        }
    }
}

@Composable
private fun BiographySection(biography: String, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionTitle(stringResource(R.string.person_biography))
        if (biography.isBlank()) {
            Text(
                text = stringResource(R.string.person_no_biography),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = biography,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = if (expanded) Int.MAX_VALUE else 6,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(if (expanded) R.string.person_read_less else R.string.person_read_more),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { expanded = !expanded },
            )
        }
    }
}

@Composable
private fun KnownForSection(
    credits: List<PersonCredit>,
    onCreditClick: (PersonCredit) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionTitle(
            text = stringResource(R.string.person_known_for),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(credits, key = { "${it.mediaType.name}-${it.mediaId}" }) { credit ->
                Column(
                    modifier = Modifier
                        .width(112.dp)
                        .clickable { onCreditClick(credit) },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PosterImage(
                        path = credit.posterPath,
                        contentDescription = credit.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 3f)
                            .sharedElementIfAvailable(SharedElementKeys.poster(credit.mediaType, credit.mediaId)),
                    )
                    Text(
                        text = credit.title,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (credit.role.isNotBlank()) {
                        Text(
                            text = roleLabel(credit),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/** Fila de filmografía: año, título, personaje interpretado y tipo. */
@Composable
private fun CreditRow(
    credit: PersonCredit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = credit.year ?: "—",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(44.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = credit.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (credit.role.isNotBlank()) {
                Text(
                    text = roleLabel(credit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = stringResource(if (credit.mediaType == MediaType.TV) UiR.string.type_tv else UiR.string.type_movie),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun PersonSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ShimmerLine(widthFraction = 0.3f, height = 20.dp)
        repeat(5) { ShimmerLine() }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) { ShimmerBox(Modifier.width(112.dp).aspectRatio(2f / 3f)) }
        }
        repeat(4) { ShimmerBox(Modifier.fillMaxWidth().height(48.dp), shape = CircleShape) }
    }
}

@Composable
private fun roleLabel(credit: PersonCredit): String =
    if (credit.isActingRole) stringResource(R.string.person_as_character, credit.role) else credit.role

@Composable
private fun departmentLabel(department: String): String = when (department) {
    "Acting" -> stringResource(R.string.person_department_acting)
    "Directing" -> stringResource(R.string.person_department_directing)
    "Writing" -> stringResource(R.string.person_department_writing)
    "Production" -> stringResource(R.string.person_department_production)
    else -> department
}

private fun ageOf(birthday: String?, deathday: String?): Int? {
    val birth = birthday?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return null
    val end = deathday?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: LocalDate.now()
    return Period.between(birth, end).years
}
