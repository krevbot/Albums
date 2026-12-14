pluginManagement {
    repositories {
        google()
        // Google-hosted Maven Central mirror provides a second upstream for Central artifacts.
        // Keep Maven Central as fallback for artifacts not yet mirrored.
        maven {
            url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
            content {
                excludeGroupByRegex("com\\.android.*")
                excludeGroupByRegex("com\\.google\\.android.*")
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
        // Prefer the Google-hosted Central mirror to reduce exposure to Maven Central 429s.
        maven {
            url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
        }
        mavenCentral()
        maven { url = uri("https://mudita.jfrog.io/artifactory/mmd-release") }
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "CalmMusic"
include(":app")
