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
            implementation(libs.kotlinx.coroutines.core)
            api(compose.runtime)
            api(compose.foundation)
            api(compose.material3)
            api(compose.materialIconsExtended)
            api(compose.ui)
            api(compose.animation)
        }
        androidMain.dependencies {
            implementation(libs.androidx.work.runtime)
            implementation(libs.androidx.core.ktx)
        }
        commonTest.dependencies {
            implementation(libs.junit4)
        }
    }
}

android {
    namespace = "com.books.shared"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
}
