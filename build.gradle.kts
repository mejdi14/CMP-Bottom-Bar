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

val distributedLibraries = setOf("coreBottomBar", "basicBottomBar", "tinyGlideBottomBar", "aztopiaBottomBar")
val ownerStaging = gradle.startParameter.taskNames == listOf(":stageCentralRelease") &&
    gradle.startParameter.excludedTaskNames.isEmpty()

val validateCentralRelease by tasks.registering(Exec::class) {
    group = "publishing"
    description = "Checks the release version, signing configuration and Portal token properties."
    commandLine("python3", rootProject.file("scripts/release_version.py"), "--version=$libraryVersion")
    doFirst {
        require(ownerStaging) { "Run :stageCentralRelease alone, without task exclusions." }
        require(System.getProperty("os.name").startsWith("Mac")) { "All iOS publications require macOS." }
        // Vanniktech 0.35.0 reads signAllPublications first, even for an empty or malformed value.
        require(providers.gradleProperty("RELEASE_SIGNING_ENABLED").orNull == "true" &&
            providers.gradleProperty("signAllPublications").getOrElse("true") == "true") {
            "Central staging requires RELEASE_SIGNING_ENABLED=true and signing must remain enabled."
        }
        for (property in listOf("mavenCentralAutomaticPublishing", "SONATYPE_AUTOMATIC_RELEASE")) {
            require(providers.gradleProperty(property).getOrElse("false") == "false") {
                "Automatic release is disabled. Remove $property and release manually in Central Portal."
            }
        }
        for (property in listOf("mavenCentralUsername", "mavenCentralPassword")) {
            require(!providers.gradleProperty(property).orNull.isNullOrBlank()) {
                "Central staging requires the $property Portal token property."
            }
        }
    }
}

tasks.register("stageCentralRelease") {
    group = "publishing"
    description = "Stages all four signed libraries for manual release in Central Portal."
    dependsOn(distributedLibraries.map { ":$it:publishToMavenCentral" })
}

// Finish signing every target before the first prepare task can register an upload.
val signCentralPublications by tasks.registering {
    val publications = listOf("KotlinMultiplatform", "AndroidRelease", "Desktop", "WasmJs", "IosArm64", "IosSimulatorArm64")
    dependsOn(distributedLibraries.flatMap { module ->
        publications.map { publication -> ":$module:sign${publication}Publication" }
    })
}

subprojects {
    val distributed = name in distributedLibraries
    pluginManager.withPlugin("com.vanniktech.maven.publish") {
        if (distributed) {
            val run = providers.gradleProperty("releaseValidationRun").getOrElse("local")
            require(run.matches(Regex("local|run\\.[A-Za-z0-9]+"))) { "Invalid validation directory name." }
            extensions.configure<PublishingExtension> {
                repositories.maven {
                    name = "ReleaseValidation"
                    url = rootProject.layout.buildDirectory.dir("release-validation-repo/$run").get().asFile.toURI()
                }
            }
            if (ownerStaging) {
                tasks.withType<org.gradle.plugins.signing.Sign>().configureEach {
                    dependsOn(validateCentralRelease)
                    outputs.upToDateWhen { false }
                }
            }
        }

        // Guard direct invocations too. Global plugin properties can add Central tasks
        // even to experimental projects, and excluding validation must never enable them.
        tasks.configureEach {
            when {
                name == "enableAutomaticMavenCentralPublishing" || name == "publishAndReleaseToMavenCentral" ||
                    name == "dropMavenCentralDeployment" -> doFirst {
                    error("Manage deployments manually in Central Portal.")
                }
                name == "prepareMavenCentralPublishing" || name.endsWith("ToMavenCentralRepository") ||
                    name == "publishToMavenCentral" -> {
                    if (distributed && ownerStaging) {
                        dependsOn(validateCentralRelease, signCentralPublications)
                    } else {
                        doFirst { error("Central publishing is restricted to :stageCentralRelease alone without exclusions.") }
                    }
                }
            }
        }
    }
}
