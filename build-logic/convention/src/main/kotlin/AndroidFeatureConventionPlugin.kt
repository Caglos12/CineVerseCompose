import com.example.cineversecompose.buildlogic.lib
import com.example.cineversecompose.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Plantilla para todos los módulos :feature:*
 * library + compose + hilt + serialization (rutas type-safe) y dependencias comunes.
 * Las features NO dependen entre sí: la navegación se conecta en :app.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("cineverse.android.library")
            pluginManager.apply("cineverse.android.compose")
            pluginManager.apply("cineverse.hilt")
            pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

            dependencies {
                "implementation"(project(":core:ui"))
                "implementation"(project(":core:designsystem"))
                "implementation"(project(":core:domain"))
                "implementation"(project(":core:model"))
                "implementation"(project(":core:common"))

                "implementation"(libs.lib("androidx-hilt-lifecycle-viewmodel-compose"))
                "implementation"(libs.lib("androidx-lifecycle-runtime-compose"))
                "implementation"(libs.lib("androidx-lifecycle-viewmodel-compose"))
                "implementation"(libs.lib("androidx-navigation-compose"))
                "implementation"(libs.lib("kotlinx-serialization-json"))
            }
        }
    }
}
