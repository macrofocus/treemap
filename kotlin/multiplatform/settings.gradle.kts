pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }

    val kotlinVersion = providers.gradleProperty("kotlinVersion").get()
    val composeVersion = providers.gradleProperty("composeVersion").get()
    val androidGradlePluginVersion = providers.gradleProperty("androidGradlePluginVersion").get()

    plugins {
        kotlin("multiplatform") version kotlinVersion
        id("org.jetbrains.compose") version composeVersion
        id("org.jetbrains.kotlin.plugin.compose") version kotlinVersion
        id("com.android.application") version androidGradlePluginVersion
        id("com.android.kotlin.multiplatform.library") version androidGradlePluginVersion
    }
}

rootProject.name = "treemap-kotlin-multiplatform"

// The application shared by the desktop, the browser and Android, and the Android application around it
include(":composeApp")
include(":androidApp")
