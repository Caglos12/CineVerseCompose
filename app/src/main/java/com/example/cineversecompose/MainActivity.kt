package com.example.cineversecompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cineversecompose.core.designsystem.theme.CineVerseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CineVerseTheme {
                ThemeShowcaseScreen()
            }
        }
    }
}

/** Pantalla temporal: sólo comprueba que el tema de :core:designsystem funciona. */
@Composable
fun ThemeShowcaseScreen() {
    var selected by remember { mutableStateOf("Populares") }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "CineVerse",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Fase 1: el tema viene de :core:designsystem",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Populares", "En cartelera", "Próximamente").forEach { label ->
                    FilterChip(
                        selected = selected == label,
                        onClick = { selected = label },
                        label = { Text(label) },
                    )
                }
            }

            Card {
                Text(
                    text = "Filtro seleccionado: $selected",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {}) { Text("Primario") }
                OutlinedButton(onClick = {}) { Text("Secundario") }
            }
        }
    }
}

@Preview(showBackground = true, name = "Oscuro")
@Composable
private fun ThemeShowcaseDarkPreview() {
    CineVerseTheme(darkTheme = true) { ThemeShowcaseScreen() }
}

@Preview(showBackground = true, name = "Claro")
@Composable
private fun ThemeShowcaseLightPreview() {
    CineVerseTheme(darkTheme = false) { ThemeShowcaseScreen() }
}