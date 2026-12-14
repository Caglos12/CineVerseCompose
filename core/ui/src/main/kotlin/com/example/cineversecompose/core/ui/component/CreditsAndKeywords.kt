package com.example.cineversecompose.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.cineversecompose.core.designsystem.component.TagChip
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.ui.R

/** "Dirección" en películas, "Creación" en series. */
@Composable
fun directorsLabel(type: MediaType): String = stringResource(
    if (type == MediaType.TV) R.string.label_creators else R.string.label_directors,
)

@Composable
fun CreditLine(
    label: String,
    names: List<String>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = names.joinToString(" · ").ifEmpty { stringResource(R.string.label_not_available) },
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
fun KeywordsFlow(
    keywords: List<String>,
    modifier: Modifier = Modifier,
) {
    if (keywords.isEmpty()) {
        Text(
            text = stringResource(R.string.label_no_keywords),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
    } else {
        FlowRow(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            keywords.forEach { TagChip(text = it) }
        }
    }
}
