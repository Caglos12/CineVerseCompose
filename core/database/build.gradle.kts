plugins {
    alias(libs.plugins.cineverse.android.library)
    alias(libs.plugins.cineverse.android.room)
    alias(libs.plugins.cineverse.hilt)
}

android {
    namespace = "com.example.cineversecompose.core.database"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    api(libs.kotlinx.coroutines.core)
}
