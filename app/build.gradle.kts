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
        versionCode = 1
        versionName = "0.1.0"
    }
}
