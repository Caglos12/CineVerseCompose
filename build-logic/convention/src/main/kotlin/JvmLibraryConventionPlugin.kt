import com.example.cineversecompose.buildlogic.configureKotlinJvm
import com.example.cineversecompose.buildlogic.lib
import com.example.cineversecompose.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Módulos Kotlin puros (model, domain, common): sin dependencias de Android. */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.jvm")
            configureKotlinJvm()

            dependencies {
                "testImplementation"(libs.lib("junit"))
            }
        }
    }
}
