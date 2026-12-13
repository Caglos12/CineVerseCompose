import java.util.Properties

plugins {
    alias(libs.plugins.cineverse.android.library)
    alias(libs.plugins.cineverse.hilt)
    alias(libs.plugins.kotlin.serialization)
}

/**
 * El token se lee de local.properties (no versionado) o de una variable de entorno (CI).
 * Sólo este módulo conoce el token: ningún otro módulo tiene acceso a su BuildConfig.
 */
val tmdbAccessToken: String = run {
    val properties = Properties()
    val localFile = rootProject.file("local.properties")
    if (localFile.isFile) localFile.inputStream().use(properties::load)
    properties.getProperty("TMDB_ACCESS_TOKEN")
        ?: providers.environmentVariable("TMDB_ACCESS_TOKEN").orNull
        ?: ""
}

if (tmdbAccessToken.isBlank()) {
    logger.warn("TMDB_ACCESS_TOKEN no está definido en local.properties: la app recibirá 401 (Unauthorized).")
}

android {
    namespace = "com.example.cineversecompose.core.network"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "TMDB_BASE_URL", "\"https://api.themoviedb.org/3/\"")
        buildConfigField("String", "TMDB_ACCESS_TOKEN", "\"$tmdbAccessToken\"")
    }
}

dependencies {
    api(projects.core.common)
    implementation(projects.core.model)

    api(libs.kotlinx.serialization.json)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlinxSerialization)
    implementation(libs.okhttp.core)

    // El interceptor de logging NO existe en release: sólo se compila en el source set debug.
    debugImplementation(libs.okhttp.logging)

    testImplementation(libs.kotlinx.coroutines.test)
}
