plugins {
    `kotlin-dsl`
}

group = "com.example.pantry.buildlogic"

dependencies {
    compileOnly("com.android.tools.build:gradle:8.13.2")
    compileOnly("org.jetbrains.kotlin:kotlin-gradle-plugin:2.1.0")
}

gradlePlugin {
    plugins {
        register("pantryAndroidApplication") {
            id = "pantry.android.application"
            implementationClass = "com.example.pantry.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("pantryAndroidLibrary") {
            id = "pantry.android.library"
            implementationClass = "com.example.pantry.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("pantryAndroidFeature") {
            id = "pantry.android.feature"
            implementationClass = "com.example.pantry.buildlogic.AndroidFeatureConventionPlugin"
        }
        register("pantryKotlinLibrary") {
            id = "pantry.kotlin.library"
            implementationClass = "com.example.pantry.buildlogic.KotlinLibraryConventionPlugin"
        }
    }
}
