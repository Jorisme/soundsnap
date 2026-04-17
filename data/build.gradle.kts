import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.soundsnap.data"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests {
            // Sprint 5 item 5.2 — ModelDownloader uses android.util.Log,
            // which normally throws in host JVM tests. Default-value stubs
            // make the Log calls no-op instead.
            isReturnDefaultValues = true
        }
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":core:common"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // FR-006 audio playback — Media3 ExoPlayer.
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.common)
    implementation(libs.androidx.media3.datasource)

    // Sprint 5 item 5.1 — TFLite embedder scaffolding (FR-004 real model).
    // Raw Interpreter is enough for distiluse-base-multilingual-cased-v2 inference.
    // Support lib 0.4.4 dropped in 5.2 bump to tflite 2.17 — its transitive
    // tensorflow-lite-api:2.13 collides with tflite 2.17's bundled litert-api.
    // Zero-copy mapping is owned by TFLiteTextEmbedder.loadAsset/loadFile.
    implementation(libs.tensorflow.lite)

    // Sprint 5 item 5.2 — ModelDownloader for first-launch TFLite download.
    implementation(libs.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    // Provide a real org.json on the host JVM for unit-test parsing.
    testImplementation("org.json:json:20240303")
    // Sprint 5 item 5.2 — MockWebServer for ModelDownloader tests.
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.mockk)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
