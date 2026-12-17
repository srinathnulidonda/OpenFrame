// app/build.gradle.kts
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}
val appVersionName = "0.1.0"
fun versionCodeOf(version: String): Int {
    val parts = version.removePrefix("v").substringBefore('-').split('.').map(String::toInt)
    require(parts.size == 3 && parts[1] in 0..99 && parts[2] in 0..99) { "Unsupported version: $version" }
    return parts[0] * 10_000 + parts[1] * 100 + parts[2]
}
val releaseTag = providers.environmentVariable("GITHUB_REF_NAME").orNull
    ?.takeIf { Regex("""v\d+\.\d+\.\d+(-.+)?""").matches(it) }
val keystoreProps = Properties().apply {
    providers.fileContents(rootProject.layout.projectDirectory.file("keystore.properties"))
        .asText
        .orNull
        ?.let { load(it.reader()) }
}
fun signingValue(envName: String, propName: String): String? =
    providers.environmentVariable(envName).orNull?.takeIf { it.isNotBlank() }
        ?: keystoreProps.getProperty(propName)?.takeIf { it.isNotBlank() }
val signingStoreFile = signingValue("OPENFRAME_KEYSTORE_FILE", "storeFile")
val signingStorePassword = signingValue("OPENFRAME_KEYSTORE_PASSWORD", "storePassword")
val signingKeyAlias = signingValue("OPENFRAME_KEY_ALIAS", "keyAlias")
val signingKeyPassword = signingValue("OPENFRAME_KEY_PASSWORD", "keyPassword")
val canSignRelease = listOf(
    signingStoreFile,
    signingStorePassword,
    signingKeyAlias,
    signingKeyPassword,
).all { it != null }
android {
    namespace = "app.openframe"
    compileSdk = libs.versions.compileSdk.get().toInt()
    defaultConfig {
        applicationId = "com.sn.openframe"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = versionCodeOf(releaseTag ?: appVersionName)
        versionName = releaseTag?.removePrefix("v") ?: appVersionName
    }
    signingConfigs {
        if (canSignRelease) {
            create("release") {
                storeFile = rootProject.file(checkNotNull(signingStoreFile))
                storePassword = signingStorePassword
                keyAlias = signingKeyAlias
                keyPassword = signingKeyPassword
            }
        }
    }
    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}
kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:data"))
    implementation(project(":core:playback"))
    implementation(project(":core:ui"))
    implementation(project(":feature:home"))
    implementation(project(":feature:folders"))
    implementation(project(":feature:playlists"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:player"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.coil.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}