pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
    plugins {
        // Android Gradle Plugin
        id("com.android.application") version "8.2.0" apply false
        // Kotlin
        id("org.jetbrains.kotlin.android") version "1.8.22" apply false
        // KSP para Room
        id("com.google.devtools.ksp") version "1.8.22-1.0.11" apply false
        // Hilt
        id("dagger.hilt.android.plugin") version "2.46.1" apply false
        id("androidx.navigation.safeargs.kotlin") version "2.7.7" apply false
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "AppEntreno1"
include(":app")
