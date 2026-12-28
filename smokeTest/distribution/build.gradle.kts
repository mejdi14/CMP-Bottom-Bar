import com.android.build.gradle.LibraryExtension
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.androidLibrary) apply false
}

val publishedVersion = providers.gradleProperty("releaseVersion").get()
subprojects {
    apply(plugin = "org.jetbrains.kotlin.multiplatform")
    apply(plugin = "org.jetbrains.kotlin.plugin.compose")
    apply(plugin = "com.android.library")

    extensions.configure<KotlinMultiplatformExtension> {
        jvm("desktop")
        androidTarget {
            compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
        }
        @OptIn(ExperimentalWasmDsl::class)
        wasmJs { browser() }
        iosArm64()
        iosSimulatorArm64()
        sourceSets.commonMain.dependencies {
            // Exactly one published artifact per consumer; no explicit core/Compose dependencies.
            implementation("io.github.mejdi14:cmp-bottombar-${project.name}:$publishedVersion")
        }
    }
    extensions.configure<LibraryExtension> {
        namespace = "smoke.${project.name.lowercase()}"
        compileSdk = 36
        defaultConfig { minSdk = 24 }
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_11
            targetCompatibility = JavaVersion.VERSION_11
        }
    }
}
