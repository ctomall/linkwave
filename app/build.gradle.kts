import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// OTA 仓库配置：可在 local.properties / CI 环境变量覆盖，避免写死在源码里
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun cfg(key: String, default: String): String =
    (project.findProperty(key) as? String)
        ?: localProps.getProperty(key)
        ?: System.getenv(key)
        ?: default

android {
    namespace = "im.linkwave.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "im.linkwave.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 10
        versionName = "1.9.0"

        // GitHub OTA
        buildConfigField("String", "OTA_OWNER", "\"${cfg("OTA_OWNER", "ctomall")}\"")
        buildConfigField("String", "OTA_REPO", "\"${cfg("OTA_REPO", "linkwave")}\"")
        buildConfigField("String", "OTA_CHANNEL", "\"${cfg("OTA_CHANNEL", "release")}\"")

        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }

    signingConfigs {
        create("release") {
            val storePath = cfg("LINKWAVE_KEYSTORE", "")
            if (storePath.isNotEmpty() && file(storePath).exists()) {
                storeFile = file(storePath)
                storePassword = cfg("LINKWAVE_STORE_PASSWORD", "")
                keyAlias = cfg("LINKWAVE_KEY_ALIAS", "linkwave")
                keyPassword = cfg("LINKWAVE_KEY_PASSWORD", "")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            val rel = signingConfigs.getByName("release")
            signingConfig = if (rel.storeFile != null) rel else signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        jniLibs.useLegacyPackaging = false
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.google.zxing:core:3.5.3")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
