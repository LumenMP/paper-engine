subprojects {
    apply(plugin = "java-library")

    repositories {
        mavenCentral()
        mavenLocal()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://jitpack.io")
        maven("https://repo.xenondevs.xyz/releases")
    }

    configure<JavaPluginExtension> {
        toolchain.languageVersion = JavaLanguageVersion.of(25)
    }

    dependencies {
        "compileOnly"("io.papermc.paper:paper-api:26.3.build.+")
    }

    tasks.withType<JavaCompile> {
        options.compilerArgs.add("-parameters")
    }
}
