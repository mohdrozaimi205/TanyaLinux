plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.abangmie.tanyalinux"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.abangmie.tanyalinux"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        // APK baca link Worker dari config.json web app — tukar link di satu tempat sahaja
        buildConfigField("String", "CONFIG_URL", "\"https://mohdrozaimi205.github.io/TanyaLinux/config.json\"")
        buildConfigField("String", "WEB_URL", "\"https://mohdrozaimi205.github.io/TanyaLinux/\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    debugImplementation(libs.androidx.ui.tooling)
}
