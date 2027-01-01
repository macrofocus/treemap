plugins {
    scala
    application
}

tasks.compileJava {
    options.release.set(17)
}

// Gradle otherwise passes the version of the running JDK to -java-output-version, which Scala may not know yet
tasks.withType<ScalaCompile>().configureEach {
    targetCompatibility = "17"
    scalaCompileOptions.additionalParameters = listOf("-java-output-version", "17")
}

repositories {
    maven { url = uri("https://maven.macrofocus.com/releases") }
    mavenCentral()

    maven("https://packages.jetbrains.team/maven/p/cmp/dev")

    google()
}

val frameworkAttribute = Attribute.of("mkui", String::class.java)
configurations.all {
    attributes.attribute(frameworkAttribute, "swing")
}

dependencies {
    implementation("org.scala-lang:scala3-library_3:3.10.1")

    val macrofocusVersion = project.property("macrofocusVersion") as String
    implementation("org.macrofocus:macrofocus-common:$macrofocusVersion")
    implementation("org.molap:molap:$macrofocusVersion")
    implementation("org.mkui:mkui-swing:$macrofocusVersion")
    implementation("com.treemap:treemap-swing:$macrofocusVersion")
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
