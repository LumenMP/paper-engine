plugins {
    `java-library`
    `maven-publish`
}

dependencies {
    api("dev.lumenmp.java-client:java-client:0.0.1") {
        exclude(group = "org.slf4j")
    }
    api("com.github.kuraiwtf:actionbar-api:0.0.9")
    api("dev.kurai.i18n4j:i18n4j:0.0.6")
    api("io.github.revxrsal:lamp.common:4.0.1")
    api("io.github.revxrsal:lamp.bukkit:4.0.1")
    api("xyz.xenondevs.invui:invui:2.5.2")
}

publishing {
    publications {
        create<MavenPublication>("api") {
            from(components["java"])
            groupId = project.group.toString() + ".paper"
            artifactId = "paper-api"
        }
    }
}
