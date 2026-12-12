import androidx.room.gradle.RoomExtension
import com.example.cineversecompose.buildlogic.lib
import com.example.cineversecompose.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidRoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("androidx.room")
            pluginManager.apply("com.google.devtools.ksp")

            extensions.configure<RoomExtension> {
                // Exporta el esquema para versionarlo y escribir migraciones.
                schemaDirectory("$projectDir/schemas")
            }

            dependencies {
                "api"(libs.lib("androidx-room-runtime"))
                "api"(libs.lib("androidx-room-ktx"))
                "api"(libs.lib("androidx-room-paging"))
                "ksp"(libs.lib("androidx-room-compiler"))
            }
        }
    }
}
