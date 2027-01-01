plugins {
    kotlin("multiplatform")
}

kotlin {
    js {
        compilerOptions {
            freeCompilerArgs.add("-Xes-long-as-bigint")
        }
        browser {
            commonWebpackConfig {
                outputFileName = "treemap-kotlin-mui.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        val jsMain = getByName("jsMain") {
            dependencies {
                val coroutinesVersion = project.property("coroutinesVersion") as String
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")

                val kotlinWrappersVersion = project.property("kotlinWrappersVersion") as String
                implementation(project.dependencies.platform("org.jetbrains.kotlin-wrappers:kotlin-wrappers-bom:${kotlinWrappersVersion}"))
                implementation("org.jetbrains.kotlin-wrappers:kotlin-react")
                implementation("org.jetbrains.kotlin-wrappers:kotlin-react-dom")
                implementation("org.jetbrains.kotlin-wrappers:kotlin-mui-material")
                implementation("org.jetbrains.kotlin-wrappers:kotlin-mui-icons-material")
                implementation("org.jetbrains.kotlin-wrappers:kotlin-emotion-react")
                npm("@emotion/styled", "11.14.1")

                val macrofocusVersion = project.property("macrofocusVersion") as String
                implementation("org.macrofocus:macrofocus-common:$macrofocusVersion")
                implementation("org.molap:molap:$macrofocusVersion")
                implementation("org.mkui:mkui:$macrofocusVersion")
                implementation("com.treemap:treemap:$macrofocusVersion")
            }
        }
    }
}

repositories {
    // The libraries of Macrofocus (TreeMap, High-D, TrendDisplay, CartoPlot and their dependencies)
    maven("https://maven.macrofocus.com/releases")
    mavenCentral()
    google()
}
