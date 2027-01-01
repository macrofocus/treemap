plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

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
        applicationId = "com.treemap.demo.multiplatform"
        minSdk = 32
        targetSdk = 36
        versionCode = 1
        versionName = project.property("macrofocusVersion") as String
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
    // The shared application (composeApp, next to this module)
    implementation(project("${project.parent!!.path.trimEnd(':')}:composeApp"))
    implementation("androidx.activity:activity-compose:1.13.0")
}
