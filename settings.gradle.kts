pluginManagement {
    repositories {
        maven {
            url = java.net.URI("file:///media/storage/MvnRepo")
        }
        /* The other repos
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()*/
    }
}
dependencyResolutionManagement {
    //repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven {
            url = java.net.URI("file:///media/storage/MvnRepo")
        }
        /* Other repos
        google()
        mavenCentral()*/
    }
}

rootProject.name = "Notik"
include(":app")
