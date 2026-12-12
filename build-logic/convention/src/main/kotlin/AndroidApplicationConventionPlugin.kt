import com.android.build.api.dsl.ApplicationExtension
import com.example.cineversecompose.buildlogic.AppConfig
import com.example.cineversecompose.buildlogic.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                defaultConfig.targetSdk = AppConfig.TARGET_SDK
            }
        }
    }
}
