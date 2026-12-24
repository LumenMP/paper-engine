subprojects {
    apply(plugin = "java-library")

    repositories {
        mavenCentral()
        mavenLocal()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://jitpack.io")
    }

    configure<JavaPluginExtension> {
        toolchain.languageVersion = JavaLanguageVersion.of(25)
    }

    dependencies {
        "compileOnly"("io.papermc.paper:paper-api:26.3.build.277-stable")
    }

    tasks.withType<JavaCompile> {
        options.compilerArgs.add("-parameters")
    }
}
