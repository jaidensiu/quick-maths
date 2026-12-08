import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
}

kotlin {
    android {
        namespace = "com.jaidensiu.quickmaths.shared.core"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = 26
        compilerOptions {
            jvmTarget = JvmTarget.JVM_21
        }
    }

    for (target in listOf(iosArm64(), iosSimulatorArm64())) {
        val sdk = if (target.name == "iosArm64") "iphoneos" else "iphonesimulator"
        val audioBuildDir = layout.buildDirectory.dir("native-audio/$sdk")
        val audioLibrary = audioBuildDir.map { it.file("libquickmaths_audio.a") }
        val audioBuildScript = rootProject.file("scripts/build-ios-audio.sh")
        val buildNativeAudio = tasks.register<Exec>(
            "build${target.name.replaceFirstChar {
                it.uppercaseChar()
            }}Audio",
        ) {
            enabled = providers.systemProperty("os.name").get().startsWith("Mac")
            inputs.dir(rootProject.file("core"))
            inputs.file(audioBuildScript)
            inputs.property(
                "developerDir",
                providers.environmentVariable("DEVELOPER_DIR").orElse(""),
            )
            outputs.file(audioLibrary)
            commandLine("/bin/sh", audioBuildScript, sdk, audioBuildDir.get().asFile)
        }
        // Bundle the archive with the bindings so all Kotlin/Native consumers link the same core.
        val interop = target.compilations.getByName("main").cinterops.create("quickmathsAudio") {
            definitionFile.set(project.file("src/nativeInterop/cinterop/quickmathsAudio.def"))
            includeDirs(rootProject.file("core/include"))
            extraOpts("-libraryPath", audioBuildDir.get().asFile.absolutePath)
        }
        tasks.named(interop.interopProcessingTaskName) {
            dependsOn(buildNativeAudio)
            inputs.file(audioLibrary)
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
        }
    }
}
