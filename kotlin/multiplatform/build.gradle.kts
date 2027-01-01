// The plugins of the modules, loaded once (their versions are in settings.gradle.kts)
plugins {
    kotlin("multiplatform") apply false
    id("org.jetbrains.compose") apply false
    id("org.jetbrains.kotlin.plugin.compose") apply false
    id("com.android.application") apply false
    id("com.android.kotlin.multiplatform.library") apply false
}
