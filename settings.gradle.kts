pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Quick Maths"
include(":app")
include(":baselineprofile")

if (providers.systemProperty("idea.sync.active").orNull == "true") {
    val hookInstall = providers.exec {
        workingDir(settingsDir)
        commandLine("sh", "scripts/install-git-hooks.sh")
        isIgnoreExitValue = true
    }
    if (hookInstall.result.get().exitValue != 0) {
        logger.warn("Could not install Git hooks: ${hookInstall.standardError.asText.get().trim()}")
    }
}
