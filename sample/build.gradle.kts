import dev.detekt.gradle.Detekt

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.detekt)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "dev.thomas_kiljanczyk.onboard.sample"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    defaultConfig {
        applicationId = "dev.thomas_kiljanczyk.onboard.sample"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            // ReadmeMediaTest holds every GIF frame in memory until it encodes the file.
            all { it.maxHeapSize = "2g" }
        }
        managedDevices {
            localDevices {
                create("pixel6Api34") {
                    device = "Pixel 6"
                    apiLevel = 34
                    systemImageSource = "aosp-atd"
                    // GMD picks a 32-bit image when one exists, and those do not boot headless on CI.
                    require64Bit = true
                    testedAbi = "x86_64"
                }
            }
        }
    }
}

tasks.withType<Test>().configureEach {
    // Robolectric's Conscrypt loads a native library.
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

roborazzi {
    outputDir.set(file("src/test/screenshots"))
}

detekt {
    parallel.set(true)
    buildUponDefaultConfig.set(true)
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    basePath.set(rootProject.layout.projectDirectory)
}

tasks.withType<Detekt>().configureEach {
    jvmTarget.set("17")
    autoCorrect.set(providers.gradleProperty("detektAutoCorrect").map(String::toBoolean).orElse(false))
}

dependencies {
    implementation(project(":onboard-tour"))
    implementation(project(":onboard-intro"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4.accessibility)

    detektPlugins(libs.detekt.formatting)
    detektPlugins(libs.detekt.composeRules)
    detektPlugins(project(":config:detekt-rules"))
}
