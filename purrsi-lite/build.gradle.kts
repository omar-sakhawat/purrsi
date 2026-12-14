import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Same pattern as :app — the file is read once, at configuration time, and only when it exists.
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use { load(it) }
    }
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
        // Two install modes, chosen at build time because they cannot both be true:
        //
        //   default                      -> app.purrsi.lite : a SEPARATE application. Installs beside whatever
        //                                   is already on the phone, whatever key signed it. This is what a
        //                                   test build must be, because an APK signed with a different key can
        //                                   never *update* an installed app — Android refuses with
        //                                   INSTALL_FAILED_UPDATE_INCOMPATIBLE, which is exactly what happened.
        //   -PliteAppId=app.purrsi       -> the real upgrade path, for when the permanent keystore is present.
        val appId = (project.findProperty("liteAppId") as String?) ?: "app.purrsi.lite"
        val isUpgradeBuild = appId == "app.purrsi"

        applicationId = appId
        minSdk = 26
        targetSdk = 36
        // Purrsi Lite has its OWN version line, starting at 1: it is not a newer Purrsi, it is the
        // same app delivered with a different implementation. Version numbers do not talk across the
        // two builds — only behaviour does.
        versionCode = if (isUpgradeBuild) 35 else 1
        versionName = "1.0.0-lite.1"
        // One label per mode: the separate build says "Purrsi Lite" so it is tellable apart on the home screen;
        // the upgrade build must say "Purrsi" like the app it is replacing.
        manifestPlaceholders["appLabel"] = if (isUpgradeBuild) "Purrsi" else "Purrsi Lite"
        resourceConfigurations += listOf("fa", "en")
        vectorDrawables.useSupportLibrary = true
    }

    // 2.1.5 precedent (see :app): a release APK with no signingConfig is *unsigned*, i.e. not installable at all.
    // Signing with the debug key when no keystore.properties is present keeps every build installable on the
    // owner's phone, while CI refuses to publish without the permanent key. The warning is deliberate.
    val hasPermanentKey = rootProject.file("keystore.properties").exists()

    signingConfigs {
        if (hasPermanentKey) {
            create("permanent") {
                val props = keystoreProps
                storeFile = rootProject.file(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            // A .debug suffix lets a dev build sit beside a release install. It also means the debug build is a
            // *different application* and can never upgrade the shipped one — so it is behind a property, and the
            // default is off: `./gradlew assembleDebug` produces app.purrsi and upgrades in place.
            if ((project.findProperty("liteDevSuffix") as String?) == "true") {
                applicationIdSuffix = ".debug"
            }
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = if (hasPermanentKey) {
                signingConfigs.getByName("permanent")
            } else {
                logger.warn("[Purrsi Lite] keystore.properties missing -> RELEASE APK SIGNED WITH THE DEBUG KEY (installable, not publishable)")
                signingConfigs.getByName("debug")
            }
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
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("androidx.recyclerview:recyclerview:1.4.0")      // the chat list; flat, no Compose
    implementation("com.squareup.okhttp3:okhttp:4.12.0")            // the only network client (chat + voice)

    // Tests. JVM-only, no Robolectric, so `./gradlew :purrsi-lite:testDebugUnitTest` stays under a minute.
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")   // engine tests run against a real socket
    // android.jar's org.json is stubs; tests need a working implementation. Test-only — not in the APK.
    testImplementation("org.json:json:20240303")
}
