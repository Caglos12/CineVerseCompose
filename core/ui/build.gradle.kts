plugins {
    alias(libs.plugins.cineverse.android.library)
    alias(libs.plugins.cineverse.android.compose)
}

android {
    namespace = "com.example.cineversecompose.core.ui"
}

dependencies {
    api(projects.core.designsystem)
    api(projects.core.model)
    api(projects.core.common)
    // CatalogViewModel (base compartida de Películas/Series) recibe casos de uso.
    api(projects.core.domain)

    api(libs.androidx.paging.compose)
    api(libs.androidx.lifecycle.viewmodel.compose)
    api(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Coil 3: carga de imágenes con caché en memoria/disco.
    api(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Reproductor de tráileres de YouTube.
    implementation(libs.youtube.player.core)
}
