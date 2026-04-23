plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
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
            implementation(project(":data:network"))
            implementation(project(":data:database"))
            implementation(project(":data:repository"))
            implementation(project(":domain"))
            implementation(project(":shared"))
            implementation(project(":presentation:home"))
            implementation(project(":presentation:call"))
            implementation(project(":presentation:buy"))
            implementation(project(":presentation:sell"))
            implementation(project(":presentation:sync"))
            implementation(libs.koin.core)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.work.runtime)
        }
    }
}

android {
    namespace = "com.books.di"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
