plugins {
    java
    id("com.gradleup.shadow") version "9.3.0"
}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

repositories {
    mavenCentral()
    mavenLocal()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    implementation("dev.lumenmp.java-client:java-client:0.0.1")
    compileOnly("io.papermc.paper:paper-api:26.3.build.277-stable")
}

tasks {
    build {
        dependsOn(shadowJar)
    }

    shadowJar {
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
