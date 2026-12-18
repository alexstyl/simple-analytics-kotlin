plugins {
    id("com.android.kotlin.multiplatform.library") version "9.2.0"
    id("com.composables.kpm") version "0.6.0"

    kotlin("multiplatform") version "2.4.0"
}

kotlin {
    jvmToolchain(17)
    jvm()
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs { browser { testTask { useKarma { useChromeHeadless() } } } }
    android {
        namespace = "com.alexstyl.simpleanalytics"
        compileSdk = 37
        minSdk = 21
        withHostTest { isIncludeAndroidResources = true }
        compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11) }
    }

    compilerOptions { optIn.add("kotlin.concurrent.atomics.ExperimentalAtomicApi") }

    sourceSets {
        androidMain.dependencies { implementation("androidx.startup:startup-runtime:1.2.0") }
        getByName("androidHostTest").dependencies {
            implementation(kotlin("test"))
            implementation("org.robolectric:robolectric:4.16")
        }
        getByName("wasmJsTest").dependencies {
            implementation(kotlin("test"))
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
        }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation("org.junit.jupiter:junit-jupiter:5.14.4")
            runtimeOnly("org.junit.platform:junit-platform-launcher")
        }
    }
}

tasks.named<Test>("jvmTest") { useJUnitPlatform() }
