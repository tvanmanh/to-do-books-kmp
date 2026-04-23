plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(compose.runtime)
            api(compose.foundation)
            api(compose.material3)
            api(compose.ui)
            api(compose.animation)
            implementation(libs.androidx.lifecycle.viewmodel.mpp)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.koin.compose.mpp)
            implementation(libs.koin.compose.viewmodel)
            implementation(project(":domain"))
            api(project(":shared"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        // Explicitly link commonTest to androidUnitTest and add junit
        val androidUnitTest by getting {
            dependsOn(commonTest.get())
            dependencies {
                implementation(libs.junit4)
            }
        }
    }
}

android {
    namespace = "com.books.presentation.sell"
    compileSdk = 35
    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
