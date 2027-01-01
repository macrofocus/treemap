plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val macrofocusVersion = project.property("macrofocusVersion") as String
val composeVersion = project.property("composeVersion") as String
val composeMaterial3Version = project.property("composeMaterial3Version") as String

repositories {
    // The libraries of Macrofocus (TreeMap, High-D, TrendDisplay, CartoPlot and their dependencies)
    maven("https://maven.macrofocus.com/releases")
    google()
    mavenCentral()
}

android {
    namespace = "com.treemap.demo"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.treemap.demo"
        minSdk = 32
        targetSdk = 36
        versionCode = 1
        versionName = macrofocusVersion
    }

    // Android resources in the unit tests: the IDE's Compose Preview needs them (with unit tests for the release
    // variant too, android.onlyEnableUnitTestForTheTestedBuildType=false in gradle.properties)
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("org.jetbrains.compose.runtime:runtime:$composeVersion")
    implementation("org.jetbrains.compose.foundation:foundation:$composeVersion")
    implementation("org.jetbrains.compose.material3:material3:$composeMaterial3Version")

    // TreeMap, and the libraries its API uses: molap (data frames), mkui (user interface) and common
    implementation("com.treemap:treemap:$macrofocusVersion")
    implementation("org.molap:molap:$macrofocusVersion")
    implementation("org.mkui:mkui:$macrofocusVersion")
    implementation("org.macrofocus:macrofocus-common:$macrofocusVersion")
}
