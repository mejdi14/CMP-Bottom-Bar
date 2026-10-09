rootProject.name = "KMP-Bottom-Bar"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":composeApp")
include(":coreBottomBar")
include(":tinyGlideBottomBar")
include(":expandableBottomBar")
include(":aztopiaBottomBar")
include(":gooeyBottomBar")
include(":basicBottomBar")
include(":figmaBottomBar")
include(":galleryBottomBar")
include(":revealBottomBar")
include(":glassBottomBar")
include(":magnifyingBottomBar")
