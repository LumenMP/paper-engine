plugins {
    `java-library`
    id("com.gradleup.shadow") version "9.3.0"
}

dependencies {
    implementation(project(":api"))

    implementation("dev.kurai.i18n4j:extra-adventure:0.0.6")
    implementation("dev.kurai.i18n4j:extra-crowdin:0.0.6")

    implementation("com.github.crowdin:crowdin-api-client-java:1.36.0")

    implementation("io.github.revxrsal:lamp.brigadier:4.0.1")

    implementation("net.megavex:scoreboard-library-api:2.8.4")
    runtimeOnly("net.megavex:scoreboard-library-implementation:2.8.4")
}

tasks {
    build {
        dependsOn(shadowJar)
    }

    shadowJar {
        archiveBaseName = rootProject.name
        archiveClassifier = ""
    }

    processResources {
        val version = project.version.toString()
        inputs.property("version", version)
        filesMatching("plugin.yml") {
            expand("version" to version)
        }
    }
}
