package com.example.cineversecompose.sandbox

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.designsystem.theme.CineVerseTheme

/** Pantalla con estado: obtiene el ViewModel de Hilt y observa su estado. */
@Composable
fun TmdbSandboxScreen(
    viewModel: TmdbSandboxViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TmdbSandboxContent(uiState = uiState, onRetry = viewModel::loadPopularMovies)
}

/** Pantalla sin estado: sólo dibuja. Por eso se puede previsualizar sin red ni Hilt. */
@Composable
private fun TmdbSandboxContent(
    uiState: TmdbSandboxUiState,
    onRetry: () -> Unit,
) {
    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            when (uiState) {
                TmdbSandboxUiState.Loading -> CircularProgressIndicator()

                is TmdbSandboxUiState.Error -> Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = uiState.error.toMessage(),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Button(onClick = onRetry) { Text("Reintentar") }
                }

                is TmdbSandboxUiState.Success -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text(
                            text = "Populares en TMDB",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    itemsIndexed(uiState.titles) { index, title ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "${index + 1}. $title",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Cada error tipado tiene su mensaje. En la Fase 3 esto se mueve a core:ui con strings traducibles. */
private fun DataError.Network.toMessage(): String = when (this) {
    DataError.Network.NoInternet -> "Sin conexión a internet."
    DataError.Network.Unauthorized -> "Token de TMDB inválido o ausente. Revisa local.properties."
    is DataError.Network.RateLimited -> "Demasiadas peticiones. Intenta de nuevo en ${retryAfterSeconds ?: "unos"} segundos."
    is DataError.Network.ServerError -> "TMDB respondió con un error ($code)."
    is DataError.Network.Unknown -> "Error inesperado: ${message ?: "desconocido"}"
}

@Preview(showBackground = true, name = "Éxito")
@Composable
private fun SuccessPreview() {
    CineVerseTheme {
        TmdbSandboxContent(
            uiState = TmdbSandboxUiState.Success(listOf("Dune: Parte Dos", "Intensa-Mente 2", "Deadpool & Wolverine")),
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun ErrorPreview() {
    CineVerseTheme {
        TmdbSandboxContent(
            uiState = TmdbSandboxUiState.Error(DataError.Network.Unauthorized),
            onRetry = {},
        )
    }
}