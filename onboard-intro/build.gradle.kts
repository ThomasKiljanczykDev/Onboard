import dev.detekt.gradle.Detekt
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    // The multiplatform Android library plugin registers no lint task without it.
    alias(libs.plugins.android.lint)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.detekt)
    alias(libs.plugins.dokka)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.roborazzi)
}

kotlin {
    explicitApi()
    // The lowest stdlib for API version 2.3. A Kotlin 2.2 compiler still reads 2.3 metadata.
    coreLibrariesVersion = "2.3.0"
    compilerOptions {
        apiVersion.set(KotlinVersion.KOTLIN_2_3)
        languageVersion.set(KotlinVersion.KOTLIN_2_3)
    }
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()

    android {
        namespace = "dev.thomas_kiljanczyk.onboard.intro"
        compileSdk {
            version = release(37) { minorApiLevel = 2 }
        }
        minSdk = 24
        aarMetadata {
            // Defaults to compileSdk with its minor level. Compose 1.13 already requires 37.
            minCompileSdk = 37
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            // Compiled on JDK 25; keeps desktop code off post-17 JDK APIs.
            freeCompilerArgs.add("-Xjdk-release=17")
        }
    }
    iosArm64()
    iosSimulatorArm64()

    // Compose UI tests run on the Skiko platforms; on Android they need Robolectric, so they stay in androidHostTest.
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("skiko") {
                withJvm()
                group("ios")
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.jetbrains.compose.ui)
            implementation(libs.jetbrains.compose.foundation)
            implementation(libs.jetbrains.compose.material3)
            implementation(libs.jetbrains.compose.resources)
            implementation(libs.jetbrains.navigationevent.compose)
            implementation(libs.jetbrains.compose.ui.tooling.preview)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        getByName("skikoTest").dependencies {
            implementation(libs.jetbrains.compose.ui.test)
        }
        androidMain.dependencies {
            // Activity 1.12+ provides the navigation event dispatcher that back handling needs.
            implementation(libs.androidx.activity.compose)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.junit)
            implementation(libs.google.truth)
            implementation(libs.robolectric)
            implementation(libs.roborazzi)
            implementation(libs.roborazzi.compose)
            implementation(libs.androidx.test.core)
            implementation(libs.androidx.compose.ui.test.junit4)
            implementation(libs.androidx.compose.ui.test.manifest)
        }
    }
}

tasks.withType<Test>().configureEach {
    // Skiko and Conscrypt load native libraries.
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

compose.resources {
    packageOfResClass = "dev.thomas_kiljanczyk.onboard.intro.resources"
    publicResClass = false
}

dokka {
    moduleName.set("onboard-intro")
    dokkaSourceSets.configureEach {
        includes.from("Module.md")
    }
}

roborazzi {
    outputDir.set(file("src/androidHostTest/screenshots"))
}

detekt {
    source.setFrom(
        "src/commonMain/kotlin",
        "src/commonTest/kotlin",
        "src/skikoTest/kotlin",
        "src/androidHostTest/kotlin"
    )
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
    detektPlugins(libs.detekt.formatting)
    detektPlugins(libs.detekt.composeRules)
    detektPlugins(project(":config:detekt-rules"))
}
