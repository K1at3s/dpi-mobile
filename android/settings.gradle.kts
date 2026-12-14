pluginManagement {
    repositories {
        google()
        // Google's Maven Central mirror first: repo.maven.apache.org
        // intermittently rate-limits (HTTP 429) GitHub Actions runners.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
        mavenCentral()
    }
}

rootProject.name = "dpi-mobile-android"
include(":app")
