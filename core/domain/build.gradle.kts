plugins {
    alias(libs.plugins.cineverse.jvm.library)
    alias(libs.plugins.cineverse.hilt)
}

dependencies {
    api(projects.core.model)
    api(projects.core.common)
    // paging-common es Kotlin puro: permite exponer PagingData sin depender de Android.
    api(libs.androidx.paging.common)
    api(libs.kotlinx.coroutines.core)
    implementation(libs.javax.inject)
}
