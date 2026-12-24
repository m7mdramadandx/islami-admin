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
        // Private package: needs gpr.user / gpr.key (a token with read:packages) in ~/.gradle/gradle.properties
        maven {
            url = uri("https://maven.pkg.github.com/m7mdramadandx/islami-common")
            credentials {
                username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
                password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
            }
            content { includeGroup("com.islami") }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "islami-kmp"

// Shared Kotlin Multiplatform module
include(":shared")

// Platform-specific modules
include(":web")

// Shared Islami library (common-core, common-ui, common-firebase). With the repo checked out next to this one,
// com.islami:common-* builds from that source; otherwise it comes from GitHub Packages.
if (file("../islami-common").exists()) {
    includeBuild("../islami-common")
}
