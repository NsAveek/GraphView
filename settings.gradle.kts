rootProject.name = "GraphViewProject"

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":graphview")
include(":sample:shared")
include(":sample:android")
include(":sample:desktop")
