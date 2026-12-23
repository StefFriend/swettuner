import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Release signing comes from environment variables (set by the GitHub workflow from repository
// secrets). Without them, release builds fall back to the debug key so local builds still work.
val releaseKeystore: String? = System.getenv("KEYSTORE_PATH")
// GitHub Actions run number → every CI build has a higher versionCode, so updates install cleanly.
val buildNumber: Int = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
// A GitHub release tagged v1.2.0 builds version "1.2.0"; any other build is a numbered dev build.
val releaseTag: String? = System.getenv("GITHUB_REF_NAME")?.takeIf { System.getenv("GITHUB_REF_TYPE") == "tag" }
val appVersion: String = releaseTag?.removePrefix("v") ?: "1.1-dev.$buildNumber"

android {
    namespace = "app.sweettuner"
    compileSdk = 36

    defaultConfig {
        // Permanent once published on Google Play: based on the infoamico.com domain.
        applicationId = "com.infoamico.sweettuner"
        minSdk = 26
        targetSdk = 36
        versionCode = buildNumber
        versionName = appVersion
    }

    signingConfigs {
        create("release") {
            if (releaseKeystore != null) {
                storeFile = file(releaseKeystore)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD") ?: System.getenv("KEYSTORE_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (releaseKeystore != null) signingConfigs.getByName("release")
            else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// No third-party dependencies: the app uses only the Android framework and the Kotlin stdlib.
