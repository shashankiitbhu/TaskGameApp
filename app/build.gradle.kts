plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id ("dagger.hilt.android.plugin")
}

android {
    namespace = "com.copsiitbhu.quidgametasks_android"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.copsiitbhu.quidgametasks_android"
        minSdk = 31
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        // MUST be compatible with your Compose BOM (2023.10.01) and Kotlin Plugin (1.9.21)
        kotlinCompilerExtensionVersion = "1.5.4"
    }
}

dependencies {
    // Standard Android Dependencies
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")

// Compose - Use BOM to ensure compatibility
    implementation("androidx.activity:activity-compose:1.8.2") // Upgraded
    implementation(platform("androidx.compose:compose-bom:2023.10.01")) // New BOM line
// The following Compose dependencies no longer need an explicit version number
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")

// Navigation
    implementation("androidx.navigation:navigation-compose:2.7.5") // Upgraded

// Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

// Hilt
    implementation("com.google.dagger:hilt-android:2.48")
    kapt("com.google.dagger:hilt-android-compiler:2.48")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0") // Upgraded

// WorkManager
    implementation("androidx.work:work-runtime-ktx:2.8.1")

// Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0") // Upgraded

// Testing - keep current versions if they are working
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
// Removed redundant testing dependencies for clarity
}
