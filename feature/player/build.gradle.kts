// feature/player/build.gradle.kts

plugins {
    id("openframe.feature")
}

android {
    namespace = "app.openframe.feature.player"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(project(":core:playback"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
}