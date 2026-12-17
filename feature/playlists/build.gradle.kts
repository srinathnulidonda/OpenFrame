// feature/playlists/build.gradle.kts
plugins {
    id("openframe.feature")
}
android {
    namespace = "app.openframe.feature.playlists"
}
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
}