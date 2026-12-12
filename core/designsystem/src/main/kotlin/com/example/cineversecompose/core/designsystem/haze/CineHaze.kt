package com.example.cineversecompose.core.designsystem.haze

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

/** Estilo "vidrio esmerilado" compartido por la barra de navegación y la top bar del detalle. */
@Composable
fun cineGlassHazeStyle(): HazeStyle {
    val surface = MaterialTheme.colorScheme.surface
    return HazeStyle(
        backgroundColor = surface,
        tint = HazeTint(surface.copy(alpha = 0.62f)),
        blurRadius = 24.dp,
        noiseFactor = 0.06f,
    )
}
