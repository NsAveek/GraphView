import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.maven.publish)
}

kotlin {
    explicitApi()

    androidLibrary {
        namespace = "io.github.nsaveek.graphview"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdk.minor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        withHostTestBuilder {}.configure {}
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.ui)
            api(libs.compose.animation.core)
            implementation(libs.compose.foundation)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmTest.dependencies {
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()
    coordinates(group.toString(), "graphview", version.toString())

    pom {
        name = "GraphView"
        description = "A simple, good-looking gradient line graph for Compose Multiplatform: Android, iOS and desktop."
        inceptionYear = "2020"
        url = "https://github.com/NsAveek/GraphView"
        licenses {
            license {
                name = "The Apache License, Version 2.0"
                url = "https://www.apache.org/licenses/LICENSE-2.0.txt"
                distribution = "repo"
            }
        }
        developers {
            developer {
                id = "NsAveek"
                name = "Nasrat Sharif Aveek"
                url = "https://github.com/NsAveek"
            }
        }
        scm {
            url = "https://github.com/NsAveek/GraphView"
            connection = "scm:git:https://github.com/NsAveek/GraphView.git"
            developerConnection = "scm:git:ssh://git@github.com/NsAveek/GraphView.git"
        }
    }
}
