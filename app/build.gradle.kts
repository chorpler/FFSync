import org.jetbrains.kotlin.gradle.dsl.JvmTarget
//import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
//import org.jetbrains.kotlin.gradle.dsl.KotlinJvmOptions
//import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
//import org.jetbrains.kotlin.gradle.ksp.KspExtension
//import org.jetbrains.kotlin.gradle.ksp.*

plugins {
//    alias(libs.plugins.android.application)
    id("com.android.application")
    kotlin("android")
    id("com.google.devtools.ksp") version "2.3.7"
//    alias(libs.plugins.kotlin.android)
//    alias(com.google.devtools.ksp)
//     id "com.google.devtools.ksp"
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget("17")
    }

}

android {
    namespace = "us.serif.ffsync"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "us.serif.ffsync"
        minSdk = 28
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
//    kotlinOptions {
//        jvmTarget = "11"
//    }
    buildFeatures {
        viewBinding = true
    }
}
//dependencies {
// def roomVersion = "2.4.0" // Check for the latest version
// implementation "androidx.room:room-runtime:$roomVersion"
// kapt "androidx.room:room-compiler:$roomVersion"
// implementation "androidx.room:room-ktx:$roomVersion"
// implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.5.2" // Add Coroutine dependency
//}

dependencies {
    implementation(libs.androidx.work.gcm)
    implementation(libs.androidx.work.multiprocess)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.work.runtime.ktx)
    //    implementation("androidx.room:room-runtime:$room_version")
    // If this project uses any Kotlin source, use Kotlin Symbol Processing (KSP)
    // See Add the KSP plugin to your project
//    ksp("androidx.room:room-compiler:$room_version")
    ksp("androidx.room:room-compiler:2.8.4")
    implementation("androidx.room:room-runtime:2.8.4")
    implementation("com.squareup.okhttp3:okhttp:5.3.2")
//    implementation(libs.okhttp)
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("io.coil-kt.coil3:coil-compose:3.4.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.4.0")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}



