import com.example.cineversecompose.buildlogic.lib
import com.example.cineversecompose.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Hilt con KSP. Soporta módulos JVM (hilt-core) y Android (hilt-android). */
class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.devtools.ksp")

            dependencies {
                "ksp"(libs.lib("hilt-compiler"))
                // Permite a Dagger leer metadata de la versión de Kotlin del proyecto.
                "ksp"(libs.lib("kotlin-metadata"))
                // El código que genera Hilt usa @CanIgnoreReturnValue: sólo se necesita al compilar.
                "compileOnly"(libs.lib("errorprone-annotations"))
            }

            pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
                dependencies {
                    "implementation"(libs.lib("hilt-core"))
                }
            }

            pluginManager.withPlugin("com.android.base") {
                pluginManager.apply("com.google.dagger.hilt.android")
                dependencies {
                    "implementation"(libs.lib("hilt-android"))
                }
            }
        }
    }
}