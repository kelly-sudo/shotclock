plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "pl.shotclock.budzik"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "pl.shotclock.budzik"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.0.6"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // R8 zmniejsza i optymalizuje kod. Wersja release działa wyraźnie płynniej niż debug,
            // dlatego płynność sprawdzamy zawsze na release (Build Variants → release).
            optimization {
                enable = true
            }
            // Podpis kluczem debug z Android Studio: release można od razu zainstalować na telefonie testowym.
            // Do sklepu Google Play potrzebny byłby własny klucz, ale ten projekt tam nie trafia.
            signingConfig = signingConfigs.getByName("debug")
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
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    // CameraX: podgląd z kamery, analiza klatek i zdjęcie (camera-view daje gotowy PreviewView i kontroler).
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    // LiteRT: uruchamia model rozpoznawania przedmiotów (model.tflite z assets) lokalnie na telefonie.
    implementation(libs.litert)
    // Ustawienia aplikacji (dźwięk, wibracje, tryb testowy, próg pewności) zapisane w pliku w telefonie.
    implementation(libs.androidx.datastore.preferences)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}