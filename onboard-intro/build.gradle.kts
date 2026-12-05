import dev.detekt.gradle.Detekt
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.detekt)
    alias(libs.plugins.dokka)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.metalava)
}

android {
    namespace = "dev.thomas_kiljanczyk.onboard.intro"
    resourcePrefix = "onboard_intro_"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    defaultConfig {
        minSdk = 24
        // Defaults to compileSdk with its minor level. Compose 1.13 already requires 37.
        aarMetadata {
            minCompileSdk = 37
        }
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
        }
    }
}

kotlin {
    explicitApi()
    // The lowest stdlib for API version 2.3. A Kotlin 2.2 compiler still reads 2.3 metadata.
    coreLibrariesVersion = "2.3.0"
    compilerOptions {
        apiVersion.set(KotlinVersion.KOTLIN_2_3)
        languageVersion.set(KotlinVersion.KOTLIN_2_3)
    }
}

dokka {
    moduleName.set("onboard-intro")
    dokkaSourceSets.configureEach {
        includes.from("Module.md")
    }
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
    api(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.google.truth)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    detektPlugins(libs.detekt.formatting)
    detektPlugins(libs.detekt.composeRules)
    detektPlugins(project(":config:detekt-rules"))
}
