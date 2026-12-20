pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven { url = uri("https://jitpack.io") }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "islami-kmp"

// Shared Kotlin Multiplatform module
include(":shared")

// Platform-specific modules
include(":android")
include(":web")

// Shared Islami library (common-core, common-ui). Local source while developing; the
// com.islami:common-* dependencies resolve to these projects instead of GitHub Packages.
includeBuild("../islami-common")
