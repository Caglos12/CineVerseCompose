package com.example.cineversecompose.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Color del corazón de favoritos (igual en tema claro y oscuro). */
val FavoriteRed = Color(0xFFFF4D6D)

/** Dorado de calificaciones. */
val RatingGold = Color(0xFFFFC94D)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFFFC94D),
    onPrimary = Color(0xFF2B1D00),
    primaryContainer = Color(0xFF4A3500),
    onPrimaryContainer = Color(0xFFFFE08F),
    secondary = Color(0xFF8EA8FF),
    onSecondary = Color(0xFF0A1A4A),
    secondaryContainer = Color(0xFF233366),
    onSecondaryContainer = Color(0xFFDCE1FF),
    tertiary = Color(0xFFFF8FA3),
    onTertiary = Color(0xFF4A0014),
    background = Color(0xFF0B0F1A),
    onBackground = Color(0xFFE6E8EF),
    surface = Color(0xFF0B0F1A),
    onSurface = Color(0xFFE6E8EF),
    surfaceVariant = Color(0xFF1F2535),
    onSurfaceVariant = Color(0xFFB9BFCE),
    surfaceDim = Color(0xFF0B0F1A),
    surfaceBright = Color(0xFF2E364A),
    surfaceContainerLowest = Color(0xFF070A12),
    surfaceContainerLow = Color(0xFF111626),
    surfaceContainer = Color(0xFF151B2B),
    surfaceContainerHigh = Color(0xFF1C2333),
    surfaceContainerHighest = Color(0xFF252D3F),
    outline = Color(0xFF4A5266),
    outlineVariant = Color(0xFF2C3345),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

internal val LightColors = lightColorScheme(
    primary = Color(0xFF8A5A00),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDDA6),
    onPrimaryContainer = Color(0xFF2B1D00),
    secondary = Color(0xFF3F5AA9),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE1FF),
    onSecondaryContainer = Color(0xFF0A1A4A),
    tertiary = Color(0xFFB3264B),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF8F8FC),
    onBackground = Color(0xFF1A1C22),
    surface = Color(0xFFF8F8FC),
    onSurface = Color(0xFF1A1C22),
    surfaceVariant = Color(0xFFE2E4EE),
    onSurfaceVariant = Color(0xFF454856),
    surfaceDim = Color(0xFFD9DAE2),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F2F8),
    surfaceContainer = Color(0xFFECEDF4),
    surfaceContainerHigh = Color(0xFFE6E7EE),
    surfaceContainerHighest = Color(0xFFE0E1E9),
    outline = Color(0xFF757887),
    outlineVariant = Color(0xFFC5C7D3),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
)
