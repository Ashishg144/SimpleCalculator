
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.ashish.calculator"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ashish.calculator"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    // Configure Java to use JVM 17
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Configure Kotlin to use JVM 17
    kotlinOptions {
        jvmTarget = "17"
    }
}
