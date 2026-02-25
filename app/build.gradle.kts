// app/build.gradle.kts

plugins {
    // Android Application eklentisi için sürüm numarası ekleyin
    id("com.android.application") version "8.13.2"

    // Kotlin eklentisinin sürümünü en son 1.9.x kararlı sürümüne yükseltin
    id("org.jetbrains.kotlin.android") version "1.9.22"

    // KSP sürümünü Kotlin 1.9.22 ile uyumlu en son kararlı sürüme yükseltin
    id("com.google.devtools.ksp") version "1.9.22-1.0.17"

    // Navigation Safe Args eklentisi için sürüm numarası ekleyin
    id("androidx.navigation.safeargs.kotlin") version "2.7.7"



}

android {
    // Projenizin paket adı, doğru olduğundan emin olun
    namespace = "com.example.filmuygulamas"
    compileSdk = 36 // Android SDK 36 (veya en güncel stabil)

    defaultConfig {
        applicationId = "com.example.filmuygulamas"
        minSdk = 24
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true // View Binding'i etkinleştirin
    }
}

dependencies {

    implementation ("androidx.room:room-runtime:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation ("androidx.room:room-ktx:2.6.1")
    // Coil (Resim yükleme kütüphanesi)
    implementation("io.coil-kt:coil:2.5.0")

    // RecyclerView ve CardView
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")

    // AndroidX Temel Kütüphaneler (libs referansları kaldırıldı)
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.activity:activity-ktx:1.8.2")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Lifecycle ve Fragment KTX
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.fragment:fragment-ktx:1.6.2")

    // Navigation Component
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.7")

    // Retrofit (API istekleri için)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.9.0")

    // Moshi (JSON Serileştirme/Deserializasyon)
    implementation("com.squareup.moshi:moshi:1.15.0")
    // moshi-kotlin (reflection) KALDIRILDI - çok yavaş, kotlin-reflect jar'ını çekiyor
    // Yerine moshi-kotlin-codegen (KSP) kullanılıyor - derleme zamanında adapter üretir
    ksp("com.squareup.moshi:moshi-kotlin-codegen:1.15.0")

    // Kotlin Coroutines (Asenkron işlemler için)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Test Kütüphaneleri (libs referansları kaldırıldı)
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}