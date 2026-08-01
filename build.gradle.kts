import xyz.jpenilla.resourcefactory.bukkit.BukkitPluginYaml

plugins {
    `java-library`
    id("com.gradleup.shadow") version "9.0.0-rc3"
    id("xyz.jpenilla.resource-factory-bukkit-convention") version "1.3.0"
}

group = "dev.ricardorm"
version = "1.0.0"

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

repositories {
    mavenLocal()
    mavenCentral()
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.1-R0.1-SNAPSHOT")
    implementation("org.mongodb:mongodb-driver-sync:5.9.1")
}

tasks {
    compileJava {
        options.release = 21
        options.encoding = Charsets.UTF_8.name()
    }
    javadoc {
        options.encoding = Charsets.UTF_8.name()
    }
    shadowJar {
        archiveFileName.set("${project.name}-${version}.jar")
        exclude("META-INF/native-image/**")
    }
}

bukkitPluginYaml {
    main = "dev.ricardorm.synchronizer.Synchronizer"
    load = BukkitPluginYaml.PluginLoadOrder.STARTUP
    author = "ricardorm"
    apiVersion = "1.21.1"
    commands {
        register("synchronizer") {
            description = "Synchronizer command"
            usage = "/synchronizer"
            aliases = listOf("sync")
        }
    }
}