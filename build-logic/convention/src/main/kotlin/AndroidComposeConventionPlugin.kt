import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import com.example.cineversecompose.buildlogic.lib
import com.example.cineversecompose.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

/**
 * Habilita Compose en un módulo app o library.
 * Aplícalo DESPUÉS de cineverse.android.application / cineverse.android.library.
 */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            pluginManager.withPlugin("com.android.application") {
                enableCompose(extensions.getByType<ApplicationExtension>())
            }
            pluginManager.withPlugin("com.android.library") {
                enableCompose(extensions.getByType<LibraryExtension>())
            }

            dependencies {
                val bom = libs.lib("androidx-compose-bom")
                "implementation"(platform(bom))
                "androidTestImplementation"(platform(bom))
                "implementation"(libs.lib("androidx-compose-ui-tooling-preview"))
                "debugImplementation"(libs.lib("androidx-compose-ui-tooling"))
            }

            // Opt-in global de APIs que aún pueden estar marcadas como experimentales.
            // Si una API ya es estable, el compilador sólo muestra un warning (no rompe la build).
            tasks.withType<KotlinCompilationTask<*>>().configureEach {
                compilerOptions.freeCompilerArgs.addAll(
                    "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
                    "-opt-in=androidx.compose.foundation.layout.ExperimentalLayoutApi",
                )
            }
        }
    }

    private fun enableCompose(extension: CommonExtension) {
        extension.buildFeatures.compose = true
    }
}
