// build-logic/src/main/kotlin/openframe.library.gradle.kts
import com.android.build.api.dsl.LibraryExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

private val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

private fun sdkLevel(name: String): Int = catalog.findVersion(name).get().requiredVersion.toInt()

extensions.configure<LibraryExtension> {
    compileSdk = sdkLevel("compileSdk")

    defaultConfig {
        minSdk = sdkLevel("minSdk")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

extensions.configure<KotlinAndroidProjectExtension> {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}