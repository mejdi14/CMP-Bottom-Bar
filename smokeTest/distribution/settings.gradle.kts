pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") { from(files("../../gradle/libs.versions.toml")) }
    }
    repositories {
        // Never silently resolve this group's artifacts from Central or a project.
        exclusiveContent {
            forRepository {
                maven {
                    url = uri(providers.gradleProperty("releaseRepository").get())
                    metadataSources { gradleMetadata(); mavenPom() }
                }
            }
            filter { includeGroup("io.github.mejdi14") }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "published-artifact-smoke"
include(":core", ":basic", ":tinyGlide", ":aztopia")
