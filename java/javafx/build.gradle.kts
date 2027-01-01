plugins {
    id("org.openjfx.javafxplugin") version "0.1.0"
    application
}

tasks.compileJava {
    options.release.set(21)
}

repositories {
    maven { url = uri("https://maven.macrofocus.com/releases") }
    mavenCentral()

    // Jetpack Compose
    maven { url = uri("https://packages.jetbrains.team/maven/p/cmp/dev") }

    google()
}

javafx {
    val javaFxVersion = project.property("javaFxVersion") as String
    version = javaFxVersion
    modules("javafx.graphics", "javafx.controls")
}

// Picks the javafx variants of the libraries of Macrofocus, which also have those of Compose, Android and the browser
val frameworkAttribute = Attribute.of("mkui", String::class.java)
configurations.all {
    attributes.attribute(frameworkAttribute, "javafx")
}
dependencies {
    val macrofocusVersion = project.property("macrofocusVersion") as String
    implementation("org.macrofocus:macrofocus-common:$macrofocusVersion")
    implementation("org.molap:molap:$macrofocusVersion")
    implementation("org.mkui:mkui-javafx:$macrofocusVersion")
    implementation("com.treemap:treemap-javafx:$macrofocusVersion")
}

application {
    mainClass.set("Demo")
}

// Compose, which the libraries use, comes as two jars named runtime-desktop, of which that of JetBrains is empty: the
// distribution takes the other
distributions.main {
    contents {
        exclude { "org.jetbrains.compose.runtime" in it.file.path }
    }
}
