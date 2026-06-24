plugins {
    alias(libs.plugins.pantry.android.library)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.pantry.core.data"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:common"))
    implementation(project(":core:database"))
    implementation(project(":core:network"))

    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)

    // Room — needed directly to use Room.databaseBuilder and reference RoomDatabase supertypes
    implementation(libs.bundles.room)

    // Serialization — needed directly for Json { } and @Serializable in SmartRecipeSuggestionGateway
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.datetime)

    testImplementation(libs.bundles.testing.unit)
    testImplementation(libs.hilt.android.testing)
    kspTest(libs.hilt.android.compiler)
}
