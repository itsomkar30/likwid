plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.github.itsomkar30.liquidglass"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        // The glass shader needs API 33, but every widget falls back to a plain
        // translucent surface below that, so the SDK itself supports older devices.
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

kotlin {
    // Only intentional API is public; everything else must be marked `internal`.
    explicitApi()
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.foundation)
}
