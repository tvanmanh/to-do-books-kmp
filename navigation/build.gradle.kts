plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    androidTarget()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(compose.runtime)
            api(compose.foundation)
            api(compose.material3)
            api(compose.ui)
            api(compose.animation)
            api(libs.compose.navigation.mpp)
            api(project(":presentation:home"))
            api(project(":presentation:call"))
            api(project(":presentation:buy"))
            api(project(":presentation:sell"))
            api(project(":presentation:sync"))
            api(project(":shared"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
    }
}

android {
    namespace = "com.books.navigation"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }
}
