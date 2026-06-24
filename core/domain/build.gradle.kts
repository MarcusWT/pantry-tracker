plugins {
    alias(libs.plugins.pantry.kotlin.library)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.datetime)

    testImplementation(libs.bundles.testing.unit)
}
