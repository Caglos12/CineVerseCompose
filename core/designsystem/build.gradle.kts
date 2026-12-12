plugins {
    alias(libs.plugins.cineverse.android.library)
    alias(libs.plugins.cineverse.android.compose)
}

android {
    namespace = "com.example.cineversecompose.core.designsystem"
}

dependencies {
    // api(platform): exporta el BOM a quien dependa de designsystem,
    // así las dependencias de Compose sin versión siempre se resuelven.
    api(platform(libs.androidx.compose.bom))

    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.animation)
    api(libs.androidx.compose.material3)
    // Material3 ya no incluye íconos: se agrega sólo el set core.
    api(libs.androidx.compose.material.iconsCore)

    // Blur "glass" para la barra de navegación (Fase 9).
    api(libs.haze)
    // Animaciones Lottie para estados vacíos y de error (Fase 10).
    api(libs.lottie.compose)
}