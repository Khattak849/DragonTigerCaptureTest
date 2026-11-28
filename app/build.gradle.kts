plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.synergy.dragoncapture"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.synergy.dragoncapture"
        minSdk = 23
        targetSdk = 29
        versionCode = 3
        versionName = "0.3.0"
    }

    // Keep Java and Kotlin bytecode targets aligned for Gradle validation.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
