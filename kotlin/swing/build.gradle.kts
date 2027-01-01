plugins {
    kotlin("jvm")
    application
}

tasks.compileJava {
    options.release.set(21)
}
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile>().configureEach {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
}

repositories {
    maven { url = uri("https://maven.macrofocus.com/releases") }
    mavenCentral()

    maven("https://packages.jetbrains.team/maven/p/cmp/dev")

    google()
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

val frameworkAttribute = Attribute.of("mkui", String::class.java)
configurations.all {
    afterEvaluate {
        attributes.attribute(frameworkAttribute, "swing")
    }
}

dependencies {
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
