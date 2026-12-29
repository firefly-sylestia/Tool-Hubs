plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "com.sylestia.toolhubs.fireflypresence"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.sylestia.toolhubs.fireflypresence"
        minSdk = 26
        targetSdk = 37
        versionCode = 3
        versionName = "0.2.1"
        missingDimensionStrategy("auth", "auth")
        val spotifyClientId = providers.gradleProperty("spotifyClientId").orElse("").get()
        buildConfigField("String", "SPOTIFY_CLIENT_ID", "\"$spotifyClientId\"")
    }
    buildFeatures { compose = true; buildConfig = true; aidl = true }
    val releaseKeystorePath = System.getenv("RELEASE_KEYSTORE_PATH")
    val hasReleaseKeystore = !releaseKeystorePath.isNullOrBlank()
    signingConfigs {
        getByName("debug")
        create("release") {
            if (hasReleaseKeystore) {
                storeFile = rootProject.file(releaseKeystorePath!!)
                storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
            }
        }
        create("debugRelease") {
            storeFile = rootProject.file(".ci/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
    buildTypes {
        getByName("release") {
            signingConfig = if (hasReleaseKeystore) signingConfigs.getByName("release") else signingConfigs.getByName("debugRelease")
            isMinifyEnabled = false
        }
    }
}
dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(project(":core:common"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation("com.spotify:spotify-app-remote-release:0.8.0@aar")
    implementation("com.spotify.android:auth:5.0.0")
    implementation("androidx.browser:browser:1.9.0")
    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)
    implementation(libs.gson)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
