plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.maven.publish)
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

mavenPublishing {
    publishToMavenCentral(com.vanniktech.maven.publish.SonatypeHost.CENTRAL_PORTAL)
    signAllPublications()

    coordinates("io.github.itsomkar30", "liquidglass", "1.0.0")

    pom {
        name.set("LiquidGlass")
        description.set("A pure Jetpack Compose library that brings Apple-style liquid glass effects to Android with real-time AGSL shaders.")
        inceptionYear.set("2026")
        url.set("https://github.com/itsomkar30/likwid")

        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }

        developers {
            developer {
                id.set("itsomkar30")
                name.set("Omkar P")
                url.set("https://github.com/itsomkar30")
            }
        }

        scm {
            url.set("https://github.com/itsomkar30")
            connection.set("scm:git:git://github.com/itsomkar30/likwid.git")
            developerConnection.set("scm:git:ssh://git@github.com/itsomkar30/likwid.git")
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.foundation)
}
