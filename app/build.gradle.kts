plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Nomor versi naik otomatis: workflow GitHub Actions mengisi
// PLA_VERSION_CODE = 10000 + nomor run dan PLA_VERSION_NAME = 1.0.<nomor run>.
// Tanpa env dipakai nilai dasar 1 / "1.0".
val plaVersionCode = System.getenv("PLA_VERSION_CODE")?.toIntOrNull() ?: 1
val plaVersionName = System.getenv("PLA_VERSION_NAME")?.takeIf { it.isNotBlank() } ?: "1.0"

android {
    namespace = "com.pla.game"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.pla.game"
        minSdk = 24
        targetSdk = 34
        versionCode = plaVersionCode
        versionName = plaVersionName
    }

    signingConfigs {
        create("plaRelease") {
            val keystorePath = System.getenv("PLA_KEYSTORE_FILE")
            if (!keystorePath.isNullOrBlank()) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("PLA_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("PLA_KEY_ALIAS")
                keyPassword = System.getenv("PLA_KEY_PASSWORD") ?: System.getenv("PLA_KEYSTORE_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("plaRelease")
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { viewBinding = true }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.11.1")
}
