plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.jetbrains.compose)
}

kotlin {
    js {
        browser()
    }

    sourceSets {
        commonMain.dependencies {
            // These also bring in coroutines, serialization, Compose, Material icons, Ktor, Firestore and Storage
            implementation(libs.islami.common.core)
            implementation(libs.islami.common.ui)
            implementation(libs.islami.common.firebase)

            implementation(libs.koin.core)
            implementation(libs.koin.compose)

            implementation(libs.gitlive.firebase.auth)
            implementation(libs.gitlive.firebase.functions)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.koin.test)
        }
    }
}
