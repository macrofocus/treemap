plugins {
    kotlin("multiplatform")
}

val macrofocusVersion = project.property("macrofocusVersion") as String
val kotlinWrappersVersion = project.property("kotlinWrappersVersion") as String
val coroutinesVersion = project.property("coroutinesVersion") as String

repositories {
    // The libraries of Macrofocus (TreeMap, High-D, TrendDisplay, CartoPlot and their dependencies)
    maven("https://maven.macrofocus.com/releases")
    mavenCentral()
    google()
}

kotlin {
    js {
        compilerOptions {
            // As the libraries of Macrofocus: Long as a JavaScript BigInt
            freeCompilerArgs.add("-Xes-long-as-bigint")
        }
        browser {
            commonWebpackConfig {
                outputFileName = "treemap-kotlin-react.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        jsMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")

            // React, through the Kotlin wrappers
            implementation(project.dependencies.platform("org.jetbrains.kotlin-wrappers:kotlin-wrappers-bom:$kotlinWrappersVersion"))
            implementation("org.jetbrains.kotlin-wrappers:kotlin-react")
            implementation("org.jetbrains.kotlin-wrappers:kotlin-react-dom")

            // TreeMap, and the libraries its API uses: molap (data frames), mkui (user interface) and common
            implementation("com.treemap:treemap:$macrofocusVersion")
            implementation("org.molap:molap:$macrofocusVersion")
            implementation("org.mkui:mkui:$macrofocusVersion")
            implementation("org.macrofocus:macrofocus-common:$macrofocusVersion")
        }
    }
}
