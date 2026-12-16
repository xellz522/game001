plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.qimo.chunjie"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.qimo.chunjie"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
}
