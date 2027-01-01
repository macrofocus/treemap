pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        google()
    }

    val kotlinVersion = providers.gradleProperty("kotlinVersion").get()
    val composeVersion = providers.gradleProperty("composeVersion").get()

    plugins {
        kotlin("multiplatform") version kotlinVersion
        id("org.jetbrains.compose") version composeVersion
        id("org.jetbrains.kotlin.plugin.compose") version kotlinVersion
    }
}

rootProject.name = "treemap-kotlin-wasm"
