plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

import java.util.Properties

group = "com.ryangr0"
version = "0.1.0-SNAPSHOT"

// IDE tooling workaround: the Compose Desktop 'dev' (hot-reload) compilation and the
// desktopMain Java compilation produce NO-SOURCE when no dedicated sources exist, so
// Gradle never creates their output directories. The IDE references these paths in its
// project model and reports "couldn't resolve dependency" when they're absent.
layout.buildDirectory.dir("classes/java/desktopMain").get().asFile.mkdirs()
layout.buildDirectory.dir("classes/kotlin/desktop/dev").get().asFile.mkdirs()

val desktopMainClass = "com.ryangr0.fintechstarter.client.MainKt"

val hasAndroidSdk = providers.environmentVariable("ANDROID_HOME").isPresent ||
    providers.environmentVariable("ANDROID_SDK_ROOT").isPresent ||
    rootProject.file("local.properties").let { localProperties ->
        if (!localProperties.exists()) {
            false
        } else {
            Properties().apply {
                localProperties.inputStream().use(::load)
            }.getProperty("sdk.dir")?.isNotBlank() == true
        }
    }

kotlin {
    androidTarget()
    jvm("desktop")
    jvmToolchain(17)

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.uiToolingPreview)
                implementation(libs.jetbrains.lifecycle.viewmodel.compose)
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.content.negotiation)
                implementation(libs.ktor.serialization.kotlinx.json)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.ktor.client.mock)
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        val androidMain by getting {
            dependencies {
                implementation(libs.androidx.activity.compose)
                implementation(libs.androidx.core.ktx)
                implementation(libs.ktor.client.okhttp)
                implementation(libs.kotlinx.coroutines.android)
            }
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.ktor.client.cio)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.slf4j.simple)
            }
        }
        val desktopTest by getting {
            dependencies {
                implementation(libs.slf4j.simple)
            }
        }
    }
}

android {
    namespace = "com.ryangr0.fintechstarter.client"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ryangr0.fintechstarter.client"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = project.version.toString()
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

if (!hasAndroidSdk) {
    tasks.configureEach {
        if (name == "test" || name == "allTests" || name.endsWith("UnitTest") || name.endsWith("AndroidTest")) {
            enabled = false
        }
    }
}

compose.desktop {
    application {
        mainClass = desktopMainClass
        nativeDistributions {
            packageName = "kotlin-fintech-starter-client"
            packageVersion = project.version.toString()
        }
    }
}
