plugins {
    alias(libs.plugins.pantry.kotlin.library)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.bundles.testing.unit)
}
