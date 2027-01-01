pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }

    val kotlinVersion = providers.gradleProperty("kotlinVersion").get()

    plugins {
        kotlin("multiplatform") version kotlinVersion
    }
}

rootProject.name = "treemap-kotlin-react"
