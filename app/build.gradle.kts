import org.gradle.kotlin.dsl.implementation

plugins {
    alias(libs.plugins.android.application)
    id ("com.google.gms.google-services")
}

android {
    namespace = "com.example.plantpulse"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.plantpulse"
        minSdk = 26
        targetSdk = 36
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:34.0.0"))

    // Authentication
    implementation ("com.google.firebase:firebase-auth")

    // Cloud Firestore
    implementation ("com.google.firebase:firebase-firestore")

    // Firebase Storage
    implementation ("com.google.firebase:firebase-storage")

    // Notifications
    implementation ("com.google.firebase:firebase-messaging")

    implementation("com.github.bumptech.glide:glide:4.16.0")
}