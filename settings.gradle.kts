// settings.gradle.kts
pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "OpenFrame"
include(":app")
include(":feature:home")
include(":feature:folders")
include(":feature:playlists")
include(":feature:settings")
include(":feature:player")
include(":core:model")
include(":core:data")
include(":core:playback")
include(":core:designsystem")
include(":core:ui")
