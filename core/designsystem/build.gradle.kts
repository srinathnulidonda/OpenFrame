// core/designsystem/build.gradle.kts
plugins {
    id("openframe.library")
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "app.openframe.core.designsystem"
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
}