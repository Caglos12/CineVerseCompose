package com.example.cineversecompose.core.designsystem.component

import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.cineversecompose.core.designsystem.R

@Composable
fun CineLottie(
    @RawRes resId: Int,
    modifier: Modifier = Modifier,
    iterations: Int = LottieConstants.IterateForever,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(resId))
    val progress by animateLottieCompositionAsState(composition = composition, iterations = iterations)
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier,
    )
}

/** Corazón latiendo: estado vacío de favoritos. */
@Composable
fun HeartPulseAnimation(modifier: Modifier = Modifier) {
    CineLottie(resId = R.raw.lottie_heart_pulse, modifier = modifier)
}

/** Rollo de película girando: errores y búsquedas sin resultados. */
@Composable
fun FilmReelAnimation(modifier: Modifier = Modifier) {
    CineLottie(resId = R.raw.lottie_film_reel, modifier = modifier)
}
