plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

/**
 * Purrsi Lite — the rebuilt, single-source architecture.
 *
 * This module is deliberately *separate* from `:app`. `:app` is the 2.1.5 Compose build: 60k lines, 13 skins, a
 * 7k-line overlay island, and a dependency graph that needs ~2 GB of JVM heap to compile. It keeps shipping while
 * this module grows, and it is deleted only when this one has replaced it screen by screen.
 *
 * Everything below is the "lightest correct Android" stack that still builds on a two-core machine:
 *   • Views + Material 3, no Compose, no databinding (viewBinding only, which is codegen with no runtime cost)
 *   • no JSON library (org.json is in the platform), no image loader, no DI framework, no Retrofit
 *   • one HTTP client (OkHttp) because the voice/chat path is WebSocket, which the platform cannot do well
 *   • R8 + resource shrinking with a real rule set from the first release, not added later
 */
android {
    namespace = "com.purrsi.lite"
    compileSdk = 36

    defaultConfig {
        // 2.1.5 shipped as app.purrsi / versionCode 34. The rebuild keeps the same id and starts above it, so an
        // install upgrades in place instead of sitting beside the old app under a second icon.
        applicationId = "app.purrsi"
        minSdk = 26
        targetSdk = 36
        versionCode = 35
        versionName = "3.0.0-lite.1"
        resourceConfigurations += listOf("fa", "en")
        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        debug {
            // A debug suffix is right for development, but it also means a debug build cannot upgrade a release
            // install — which is exactly what "test the upgrade path" needs. Flip this with -PdexQa=true style
            // properties if that test is ever required.
            applicationIdSuffix = ".debug"
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // No ABI splits in the lite build: it has no native libraries at all. That is the point.
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // The whole runtime surface. Every entry here has to earn its place; the comment says why.
    implementation("androidx.core:core-ktx:1.18.0")                 // KTX + edge-to-edge helpers
    implementation("androidx.appcompat:appcompat:1.7.1")            // AppCompatActivity base
    implementation("com.google.android.material:material:1.13.0")   // Material 3 widgets + themes
    implementation("androidx.constraintlayout:constraintlayout:2.2.1") // flat hierarchies without nested LinearLayouts
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4")  // viewModelScope
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")    // repeatOnLifecycle
    implementation("androidx.activity:activity-ktx:1.11.0")         // viewModels(), onBackPressedDispatcher
    implementation("androidx.fragment:fragment-ktx:1.8.9")          // fragments + by viewModels()
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("androidx.recyclerview:recyclerview:1.4.0")      // the chat list; flat, no Compose
    implementation("com.squareup.okhttp3:okhttp:4.12.0")            // WebSocket voice path only

    // Tests. JVM-only, no Robolectric, so `./gradlew :purrsi-lite:testDebugUnitTest` stays under a minute.
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
}
