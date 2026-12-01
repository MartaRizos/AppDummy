plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // build.gradle.kts — plugins (nivel de proyecto)
    alias(libs.plugins.kotlin.serialization)
    // Room y KSP2
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "es.martaortiz.appdummy"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "es.martaortiz.appdummy"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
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

    room {
        schemaDirectory("$projectDir/schemas")
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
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
    // Material Icons Extended
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    // Coil para la carga de imágenes
    implementation("io.coil-kt.coil3:coil-compose:3.5.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.5.0")
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    // ViewModel y Lifecycle
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    // Corrutinas
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    // Testing
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")


    // Navigation Compose (API tipada disponible desde 2.8.0)
    implementation("androidx.navigation:navigation-compose:2.9.8")

    // Kotlin Serialization — imprescindible para las rutas @Serializable
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Gson para TypeConverters
    implementation(libs.gson)

    // Retrofit para peticiones HTTP
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // OkHttp para configurar el cliente HTTP
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
}