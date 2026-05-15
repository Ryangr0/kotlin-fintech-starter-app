pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "kotlin-fintech-starter"

val includeDesktopClient = gradle.startParameter.projectProperties["includeDesktopClient"] != "false"

if (includeDesktopClient) {
    include(":desktop-client")
    project(":desktop-client").projectDir = file("apps/desktop-client")
}
