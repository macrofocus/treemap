pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }

    val kotlinVersion = providers.gradleProperty("kotlinVersion").get()
    val androidGradlePluginVersion = providers.gradleProperty("androidGradlePluginVersion").get()

    plugins {
        id("com.android.application") version androidGradlePluginVersion
        id("org.jetbrains.kotlin.plugin.compose") version kotlinVersion
    }
}

rootProject.name = "treemap-kotlin-android"
