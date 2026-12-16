plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "com.marathi.vedcalendar"
    compileSdk = 37
    ndkVersion = "30.0.16248370"

    // Auto-increment versionCode & versionName dynamically via Jenkins BUILD_NUMBER
    val jenkinsBuildNumber = System.getenv("BUILD_NUMBER")?.toIntOrNull()
    val computedVersionCode = if (jenkinsBuildNumber != null) {
        9 + jenkinsBuildNumber
    } else {
        15
    }
    val computedVersionName = if (jenkinsBuildNumber != null) {
        val totalMinor = 8 + (jenkinsBuildNumber - 1)
        val major = 5 + (totalMinor / 10)
        val minor = totalMinor % 10
        "$major.$minor"
    } else {
        "5.8"
    }

    defaultConfig {
        applicationId = "com.marathi.vedcalendar"
        minSdk = 24
        targetSdk = 36
        versionCode = computedVersionCode
        versionName = computedVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val projectKeystore = file("${rootDir}/keystore/veddindarshika.jks")
            val desktopKeystore = file("C:/Users/chede appliances/Desktop/veddindarshika")
            storeFile = if (projectKeystore.exists()) projectKeystore else desktopKeystore
            storePassword = "veddindarshika"
            keyAlias = "veddindarshika"
            keyPassword = "veddindarshika"
        }
    }

    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "ADMOB_BANNER_ID", "\"ca-app-pub-3940256099942544/6300978111\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"ca-app-pub-3940256099942544/1033173712\"")
            buildConfigField("String", "ADMOB_NATIVE_ID", "\"ca-app-pub-3940256099942544/2247696110\"")
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"ca-app-pub-3940256099942544/5224354917\"")
            buildConfigField("Boolean", "IS_TEST_ADS", "true")
            buildConfigField("Boolean", "USE_LOCAL_TEST_SERVER", "false")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            ndk {
                debugSymbolLevel = "FULL"
            }
            optimization {
                enable = true
            }
            proguardFiles("proguard-rules.pro")
            manifestPlaceholders["admobAppId"] = "ca-app-pub-1544747082437260~8206827802"
            buildConfigField("String", "ADMOB_BANNER_ID", "\"ca-app-pub-1544747082437260/4357328113\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"ca-app-pub-1544747082437260/4277437069\"")
            buildConfigField("String", "ADMOB_NATIVE_ID", "\"ca-app-pub-1544747082437260/9945242857\"")
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"ca-app-pub-1544747082437260/4698203888\"")
            buildConfigField("Boolean", "IS_TEST_ADS", "false")
            buildConfigField("Boolean", "USE_LOCAL_TEST_SERVER", "false")
        }
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    bundle {
        language {
            enableSplit = false
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.play.app.update)
    implementation(libs.gson)
    implementation(libs.play.services.ads)
    implementation(libs.ads.mediation.facebook)
    implementation(libs.ads.mediation.inmobi)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.zxing.core)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}