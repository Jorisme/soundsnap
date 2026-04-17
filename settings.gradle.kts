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

rootProject.name = "SoundSnap"

include(":app")
include(":core:common")
include(":core:ui")
include(":data")
include(":domain")
include(":feature:recording")
include(":feature:favorites")
include(":feature:settings")
include(":feature:onboarding")
include(":feature:search")
include(":feature:history")
