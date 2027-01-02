pluginManagement {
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
        ivy {
            name = "SpotifyAndroidSdk"
            url = uri("https://github.com/spotify/android-sdk/releases/download/v0.8.0-appremote_v2.1.0-auth")
            patternLayout { artifact("[artifact]-[revision].[ext]") }
            metadataSources { artifact() }
        }
    }
}

rootProject.name = "Tool-Hubs"

include(":core:designsystem")
include(":core:ui")
include(":core:common")
include(":tools:chime")
include(":tools:network-switcher")
include(":tools:data-warden")
include(":tools:june")
include(":tools:firefly-presence")
include(":tools:widget-maker")
include(":tools:contacts")
include(":tools:fancy")
