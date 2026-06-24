plugins {
    alias(libs.plugins.pantry.android.library)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.example.pantry.core.designsystem"
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.bundles.compose.ui)
    debugImplementation(libs.compose.ui.tooling)
}
