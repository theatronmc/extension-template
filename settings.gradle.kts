// pluginManagement is evaluated before the rest of this file, so it resolves the URL itself.
pluginManagement {
    repositories {
        exclusiveContent {
            forRepository {
                maven {
                    name = "Theatron"
                    url = providers.gradleProperty("theatronSdkRepositoryUrl")
                        .map { uri(it) }
                        .orElse(providers.gradleProperty("theatronStagingRepository").map { file(it).toURI() })
                        .get()
                }
            }
            filter { includeGroupByRegex("com\\.apeyron\\.theatron(?:\\..*)?") }
        }
        gradlePluginPortal()
        mavenCentral()
    }
    plugins {
        id("org.jetbrains.kotlin.jvm") version providers.gradleProperty("kotlinVersion").get()
        id("com.apeyron.theatron.extension") version providers.gradleProperty("theatronVersion").get()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

val sdkRepository = providers.gradleProperty("theatronSdkRepositoryUrl")
    .map { uri(it) }
    .orElse(providers.gradleProperty("theatronStagingRepository").map { file(it).toURI() })
    .get()
if (sdkRepository.scheme == "file") {
    val stagingRepository = file(sdkRepository)
    require(stagingRepository.resolve("com/apeyron/theatron").isDirectory) {
        "No Theatron SDK found in $stagingRepository. Run `./gradlew publishSdkToStaging` in apps/plugin, " +
            "or point -PtheatronStagingRepository at the staging repository."
    }
}

dependencyResolutionManagement {
    // With repositories declared here the Theatron plugin adds none, so PaperMC is listed below.
    repositoriesMode = RepositoriesMode.PREFER_SETTINGS
    repositories {
        exclusiveContent {
            forRepository { maven(sdkRepository) { name = "Theatron" } }
            filter { includeGroupByRegex("com\\.apeyron\\.theatron(?:\\..*)?") }
        }
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/") { name = "PaperMC" }
    }
}

rootProject.name = "theatron-extension-template"

include("basic")
include("luckperms")
