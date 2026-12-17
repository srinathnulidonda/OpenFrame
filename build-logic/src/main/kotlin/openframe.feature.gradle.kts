// build-logic/src/main/kotlin/openframe.feature.gradle.kts
import com.android.build.api.dsl.LibraryExtension

plugins {
    id("openframe.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

private val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

private fun library(alias: String) = catalog.findLibrary(alias).get()

extensions.configure<LibraryExtension> {
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    add("implementation", platform(library("androidx-compose-bom")))
    add("implementation", library("androidx-compose-ui"))
    add("implementation", library("androidx-compose-foundation"))
    add("implementation", library("androidx-compose-material3"))
    add("implementation", library("androidx-core-ktx"))
    add("implementation", library("androidx-activity-compose"))
    add("implementation", library("androidx-lifecycle-runtime-compose"))
    add("implementation", library("androidx-navigation-compose"))
    add("implementation", library("androidx-hilt-navigation-compose"))
    add("implementation", library("kotlinx-coroutines-android"))
    add("implementation", library("kotlinx-serialization-json"))
    add("implementation", library("hilt-android"))
    add("ksp", library("hilt-compiler"))

    add("testImplementation", library("junit"))
    add("testImplementation", library("kotlinx-coroutines-test"))
    add("testImplementation", library("turbine"))
}