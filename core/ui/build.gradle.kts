// core/ui/build.gradle.kts
plugins {
    id("openframe.library")
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "app.openframe.core.ui"
}
dependencies {
    api(project(":core:model"))
    api(libs.coil.compose)
    implementation(project(":core:designsystem"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
}