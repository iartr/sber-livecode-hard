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

rootProject.name = "SystemDesignInterview"

include(":app")
include(":core:common")
include(":core:network")
include(":core:database")
include(":core:security")
include(":core:ui")
include(":feature:auth")
include(":feature:accounts")
include(":feature:transactions")
include(":feature:transfers")
