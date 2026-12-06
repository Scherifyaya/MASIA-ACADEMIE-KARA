plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.masia.academiekara"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.masia.academiekara"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "1.1.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file(
                System.getenv("MASIA_KEYSTORE_FILE") ?: "keystore/masia-release.jks"
            )
            storePassword = System.getenv("MASIA_STORE_PASSWORD") ?: ""
            keyAlias = "masia-release"
            keyPassword = System.getenv("MASIA_KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.media3:media3-exoplayer:1.7.1")
    implementation("androidx.media3:media3-ui:1.7.1")
}
