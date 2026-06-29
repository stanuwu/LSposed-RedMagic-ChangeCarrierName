plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.stanuwu.carriernamechanger"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.stanuwu.carriernamechanger"
        minSdk = 34
        targetSdk = 37
        versionCode = 9
        versionName = "1.8"
    }

    buildTypes {
        release {
            // Legacy LSPosed 1.9.2 callbacks must not be rewritten by R8.
            isMinifyEnabled = false
            isShrinkResources = false
            // Installable test release. Replace with a private release keystore for publishing.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    compileOnly(libs.xposed)
}
