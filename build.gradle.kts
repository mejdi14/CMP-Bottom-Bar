import org.gradle.api.publish.PublishingExtension

plugins {
    // Keep shared plugins on the root classpath so subprojects load each plugin once.
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.jetbrainsCompose) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.mavenPublish) apply false
}

val libraryGroup = "io.github.mejdi14"
val libraryVersion = providers.gradleProperty("VERSION_NAME").getOrElse("0.5.0-SNAPSHOT")

group = libraryGroup
version = libraryVersion

subprojects {
    // The demo app keeps its generated resource package independent of Maven coordinates.
    if (name.endsWith("BottomBar")) {
        group = libraryGroup
    }
    version = libraryVersion
}

// Keep release validation isolated from the developer's ~/.m2 repository.
val distributedLibraries = setOf("coreBottomBar", "basicBottomBar", "tinyGlideBottomBar", "aztopiaBottomBar")
val validateCentralRelease by tasks.registering(Exec::class) {
    group = "publishing"
    description = "Rejects non-release versions and missing signing/Portal credentials before uploading."
    commandLine("python3", rootProject.file("scripts/release_version.py"), "--version", libraryVersion)
    doFirst {
        require(providers.gradleProperty("RELEASE_SIGNING_ENABLED").orNull == "true") {
            "Central publishing requires -PRELEASE_SIGNING_ENABLED=true and a secret-backed GPG key."
        }
        require(providers.gradleProperty("signAllPublications").orNull != "false") {
            "Central publishing cannot disable publication signing."
        }
        for (property in listOf("mavenCentralUsername", "mavenCentralPassword")) {
            require(!providers.gradleProperty(property).orNull.isNullOrBlank()) {
                "Central publishing requires the $property Portal token property."
            }
        }
    }
}

subprojects {
    if (name in distributedLibraries) {
        pluginManager.withPlugin("com.vanniktech.maven.publish") {
            extensions.configure<PublishingExtension> {
                repositories.maven {
                    name = "ReleaseValidation"
                    url = rootProject.layout.buildDirectory.dir("release-validation-repo").get().asFile.toURI()
                }
            }
            // prepare registers the deployment with the plugin's upload service. Guard it as
            // well as publish tasks, including direct invocation outside the workflow.
            tasks.matching {
                it.name == "prepareMavenCentralPublishing" ||
                    it.name.endsWith("ToMavenCentralRepository")
            }.configureEach {
                dependsOn(validateCentralRelease)
            }
        }
    }
}
