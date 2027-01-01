import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

val macrofocusVersion = project.property("macrofocusVersion") as String
val composeVersion = project.property("composeVersion") as String
val composeMaterial3Version = project.property("composeMaterial3Version") as String

repositories {
    // The libraries of Macrofocus (TreeMap, High-D, TrendDisplay, CartoPlot and their dependencies)
    maven("https://maven.macrofocus.com/releases")
    mavenCentral()
    google()
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "treemap-kotlin-wasm.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        wasmJsMain.dependencies {
            implementation("org.jetbrains.compose.runtime:runtime:$composeVersion")
            implementation("org.jetbrains.compose.foundation:foundation:$composeVersion")
            implementation("org.jetbrains.compose.material3:material3:$composeMaterial3Version")

            // TreeMap, and the libraries its API uses: molap (data frames), mkui (user interface) and common
            implementation("com.treemap:treemap:$macrofocusVersion")
            implementation("org.molap:molap:$macrofocusVersion")
            implementation("org.mkui:mkui:$macrofocusVersion")
            implementation("org.macrofocus:macrofocus-common:$macrofocusVersion")
        }
    }
}

// Safari 27.2 passes wrong floating-point arguments to WebAssembly functions that JavaScript calls as a proper tail call,
// which Skia's glue code does for every function: the page then stays blank in Safari. Its calls are rewritten so that
// they are no longer tail calls (see also the requestAnimationFrame of index.html).
tasks.matching { it.name.startsWith("wasmJs") && it.name.endsWith("ExecutableCompileSync") }.configureEach {
    doLast {
        val wrapper = Regex("""\(\.\.\.a\) => \((\w+) = loadedWasm\._\["\1"]\)\(\.\.\.a\)""")
        outputs.files.asFileTree.matching { include("**/skiko.mjs") }.forEach { file ->
            file.writeText(wrapper.replace(file.readText()) { m ->
                val name = m.groupValues[1]
                "(...a) => { try { return ($name = loadedWasm._[\"$name\"])(...a); } finally {} }"
            })
        }
    }
}
