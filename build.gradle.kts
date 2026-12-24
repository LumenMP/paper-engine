plugins {
    java
    id("com.gradleup.shadow") version "9.3.0"
}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

repositories {
    mavenCentral()
    mavenLocal()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
}

dependencies {
    implementation("dev.lumenmp.java-client:java-client:0.0.1") {
        exclude(group = "org.slf4j")
    }
    compileOnly("io.papermc.paper:paper-api:26.3.build.277-stable")

    implementation("dev.kurai.i18n4j:i18n4j:0.0.6")
    implementation("dev.kurai.i18n4j:extra-adventure:0.0.6")
    implementation("dev.kurai.i18n4j:extra-crowdin:0.0.6")

    implementation("com.github.crowdin:crowdin-api-client-java:1.36.0")

    implementation("io.github.revxrsal:lamp.common:4.0.1")
    implementation("io.github.revxrsal:lamp.bukkit:4.0.1")
    implementation("io.github.revxrsal:lamp.brigadier:4.0.1")
}

tasks {
    build {
        dependsOn(shadowJar)
    }

    compileJava {
        options.compilerArgs.add("-parameters")
    }

    shadowJar {
        archiveClassifier = ""
        relocate("revxrsal.commands", "dev.lumenmp.paper.libs.lamp")
    }

    processResources {
        val version = project.version.toString()
        inputs.property("version", version)
        filesMatching("plugin.yml") {
            expand("version" to version)
        }
    }
}
