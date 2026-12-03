import org.jetbrains.kotlin.konan.properties.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21"
}

android {
    namespace = "com.pointchange.samplevideo"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }

    }

    defaultConfig {
        applicationId = "com.pointchange.samplevideo"
        minSdk = 28
//        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk {
            abiFilters.add("arm64-v8a")
        }
    }

    val properties = Properties()
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) {
        properties.load(FileInputStream(localFile))
    }
    signingConfigs {
        create("release") {
            val keyPath = properties.getProperty("KEY_PATH")
            storeFile = if (keyPath != null) file(keyPath) else null
            storePassword = properties.getProperty("KEY_PASSWORD")
            keyAlias = properties.getProperty("ALIAS_NAME")
            keyPassword = properties.getProperty("ALIAS_PASSWORD")
        }
    }

    buildTypes {
        release {
            optimization {
//                enable = false
                enable = true
                isDebuggable = false
            }

            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            optimization {
                enable = false
            }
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
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

//    implementation("org.videolan.android:libvlc-all:3.7.5")
    implementation(files("libs/libvlc-all-3.7.5.aar"))
    // Source: https://mvnrepository.com/artifact/org.videolan.android/libvlc-all
//    implementation("org.videolan.android:libvlc-all:3.7.8")


    val room_version = "2.8.5"
    implementation("androidx.room:room-runtime:${room_version}")
    ksp("androidx.room:room-compiler:$room_version")
    implementation("androidx.room:room-ktx:${room_version}")
    implementation("androidx.room:room-paging:${room_version}")
    implementation("androidx.paging:paging-compose:3.5.3")
    implementation("androidx.navigation3:navigation3-runtime:1.2.0")
    implementation("androidx.navigation3:navigation3-ui:1.2.0")
    // Source: https://mvnrepository.com/artifact/io.coil-kt.coil3/coil-compose
    implementation("io.coil-kt.coil3:coil-compose:3.6.3")
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    implementation("androidx.datastore:datastore:1.3.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    implementation(libs.reorderable)
    implementation(libs.androidx.compose.foundation.layout)
    implementation("androidx.compose.material3.adaptive:adaptive:1.3.0")
    implementation("androidx.compose.material3.adaptive:adaptive-layout:1.3.0")
    implementation("androidx.compose.material3.adaptive:adaptive-navigation3:1.3.0")
}