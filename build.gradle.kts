import com.apeyron.theatron.gradle.extension.TheatronExtension

plugins {
    kotlin("jvm") apply false
    id("com.apeyron.theatron.extension") apply false
}

val targets = providers.gradleProperty("theatronTargets").map { it.split(',') }

tasks.register("printTheatronTargets") {
    doLast { targets.get().forEach(::println) }
}

// Settings every extension module shares. A module's own build.gradle.kts adds what is specific to it.
subprojects {
    pluginManager.withPlugin("com.apeyron.theatron.extension") {
        extensions.configure<TheatronExtension> {
            namespace = "example"
            abi = providers.gradleProperty("theatronAbi").map(String::toInt)
            extension.targets(*targets.get().toTypedArray())
        }

        dependencies {
            "testImplementation"(platform("org.junit:junit-bom:5.12.2"))
            "testImplementation"("org.junit.jupiter:junit-jupiter")
            "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
        }

        tasks.withType<Test>().configureEach { useJUnitPlatform() }
    }
}
