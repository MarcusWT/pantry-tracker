plugins {
    alias(libs.plugins.pantry.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.example.pantry.core.network"
}

dependencies {
    implementation(project(":core:common"))

    implementation(libs.retrofit)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.bundles.testing.unit)
}
