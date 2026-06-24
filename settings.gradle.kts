pluginManagement {
    includeBuild("build-logic")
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

rootProject.name = "pantry-tracker"

include(":app")

// Core modules
include(":core:domain")
include(":core:common")
include(":core:database")
include(":core:network")
include(":core:data")
include(":core:notifications")
include(":core:designsystem")

// Feature modules
include(":feature:pantrylist")
include(":feature:additem")
include(":feature:expiry")
include(":feature:recipes")
include(":feature:shoppinglist")
