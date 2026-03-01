plugins {
    `java-library`
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

dependencies {
    implementation(project(":kingscloud-core"))
    compileOnly("net.md-5:bungeecord-api:1.21-R0.4")
}

tasks.processResources {
    filesMatching("bungee.yml") {
        expand(mapOf("version" to project.version.toString()))
    }
}

tasks.shadowJar {
    archiveClassifier.set("")
    mergeServiceFiles()
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
