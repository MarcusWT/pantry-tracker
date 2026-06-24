plugins {
    alias(libs.plugins.pantry.android.application)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.pantry"
    defaultConfig {
        applicationId = "com.example.pantry"
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "com.example.pantry.app.HiltTestRunner"
    }
}

dependencies {
    // Core modules
    implementation(project(":core:domain"))
    implementation(project(":core:common"))
    implementation(project(":core:data"))
    implementation(project(":core:database"))
    implementation(project(":core:network"))
    implementation(project(":core:notifications"))
    implementation(project(":core:designsystem"))

    // Feature modules
    implementation(project(":feature:pantrylist"))
    implementation(project(":feature:additem"))
    implementation(project(":feature:expiry"))
    implementation(project(":feature:recipes"))
    implementation(project(":feature:shoppinglist"))

    // DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.work)
    ksp(libs.hilt.compiler)

    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.navigation.compose)

    // Core AndroidX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.compose.bom))
    implementation(libs.bundles.compose.ui)

    // WorkManager
    implementation(libs.androidx.work.runtime.ktx)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    androidTestImplementation(libs.bundles.testing.android)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.android.compiler)
}
