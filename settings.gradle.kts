// settings.gradle.kts  ← 100% correct version for AGP 8.2.0 in 2025

pluginManagement {
    repositories {
        google()           // ← required for com.android.* plugins
        mavenCentral()     // ← required for most other plugins
        gradlePluginPortal()  // ← default, but good to be explicit
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "WareHousePicker"
include(":app")