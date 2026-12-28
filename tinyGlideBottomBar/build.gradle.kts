import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.mavenPublish)
    signing
}

kotlin {
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation {}

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }
    
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    
    jvm("desktop")
    
    iosArm64()
    iosSimulatorArm64()
    
    sourceSets {
        commonMain.dependencies {
            // Public transition functions return Compose animation types.
            api(libs.compose.animation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.resources)
            api(project(":coreBottomBar"))
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:${libs.versions.kotlinx.coroutines.get()}")
        }
        val desktopTest by getting {
            dependencies {
                implementation("org.jetbrains.compose.ui:ui-test-junit4:${libs.versions.compose.plugin.get()}")
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

android {
    namespace = "org.mejdi14.tinyGlide"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

if ((project.findProperty("RELEASE_SIGNING_ENABLED")?.toString() ?: "false").toBoolean()) {
    signing {
        useGpgCmd()
        // Vanniktech 0.35.0 signs all publications when RELEASE_SIGNING_ENABLED is true.
    }
}

mavenPublishing {
    // 0.35.0 uses Central Portal; stage for manual release in the Portal.
    publishToMavenCentral(automaticRelease = false)

    coordinates(
        artifactId = "cmp-bottombar-tinyGlide",
    )

    pom {
        name.set("CMP Bottom Bar - TinyGlide")
        description.set("TinyGlide library for the CMP Bottom Bar multi-platform library.")
        url.set("https://github.com/mejdi14/CMP-Bottom-Bar")

        licenses {
            license {
                name.set("Apache-2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        scm {
            url.set("https://github.com/mejdi14/CMP-Bottom-Bar")
            connection.set("scm:git:git://github.com/mejdi14/CMP-Bottom-Bar.git")
            developerConnection.set("scm:git:ssh://git@github.com/mejdi14/CMP-Bottom-Bar.git")
        }
        developers {
            developer {
                id.set("mejdi14")
                name.set("mejdi hafiene")
                url.set("https://github.com/mejdi14/")
                email.set("mejdihafiane@gmail.com")
            }
        }
    }
}
