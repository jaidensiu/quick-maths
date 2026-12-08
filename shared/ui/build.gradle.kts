import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.jaidensiu.quickmaths.shared.ui"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = 26
        compilerOptions {
            jvmTarget = JvmTarget.JVM_21
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
    }

    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "QuickMathsKit"
            // ML Kit's SwiftPM package uses -all_load. Keep the Skiko archives out of the app's link step.
            isStatic = false
            export(project(":shared:core"))
            binaryOption("bundleId", "com.jaidensiu.quickmaths.QuickMathsKit")
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":shared:common"))
            api(project(":shared:core"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.resources)
            implementation(libs.compose.icons)
            implementation(libs.compose.navigation)
            implementation(libs.compose.nav.event)
            implementation(libs.compose.lifecycle.runtime)
            implementation(libs.compose.lifecycle.viewmodel)
            implementation(libs.kotlinx.serialization.json)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.ink.authoring)
            implementation(libs.androidx.ink.brush)
            implementation(libs.androidx.input.motionprediction)
            implementation(libs.compose.preview)
        }
    }
}

compose.resources {
    packageOfResClass = "com.jaidensiu.quickmaths.resources"
}
