import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("net.fabricmc.fabric-loom-remap") version "1.17.21"
    id("org.jetbrains.kotlin.jvm") version "2.5.0"
    id("maven-publish")
}

val minecraftVersion = providers.gradleProperty("minecraft_version").get()
val loaderVersion = providers.gradleProperty("fabric_loader_version").get()
val fabricApiVersion = providers.gradleProperty("fabric_api_version").get()
val fabricKotlinVersion = providers.gradleProperty("fabric_kotlin_version").get()
val modVersion = providers.gradleProperty("mod_version").get()
val mavenGroup = providers.gradleProperty("maven_group").get()
val archivesBaseName = providers.gradleProperty("archives_base_name").get()
val javaVersionNum = providers.gradleProperty("java_version").get().toInt()

version = modVersion
group = mavenGroup

base {
    archivesName.set("$archivesBaseName-$minecraftVersion")
}

repositories {
    maven("https://maven.fabricmc.net/")
    mavenCentral()
}

loom {
    mods {
        register("frontix_optimize") {
            sourceSet(sourceSets["main"])
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(loom.officialMojangMappings())

    modImplementation("net.fabricmc:fabric-loader:$loaderVersion")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    modImplementation("net.fabricmc:fabric-language-kotlin:$fabricKotlinVersion")
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaVersionNum)
    targetCompatibility = JavaVersion.toVersion(javaVersionNum)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.fromTarget(javaVersionNum.toString()))
        freeCompilerArgs.addAll(
            "-jvm-default=enable",
            "-Xno-param-assertions",
            "-Xno-call-assertions"
        )
    }
}

tasks.processResources {
    inputs.property("version", modVersion)
    inputs.property("minecraft_version", minecraftVersion)
    inputs.property("loader_version", loaderVersion)
    inputs.property("fabric_kotlin_version", fabricKotlinVersion)

    filesMatching("fabric.mod.json") {
        expand(
            mapOf(
                "version" to modVersion,
                "minecraft_version" to minecraftVersion,
                "loader_version" to loaderVersion,
                "fabric_kotlin_version" to fabricKotlinVersion
            )
        )
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVersionNum)
}

tasks.jar {
    from("LICENSE") {
        rename { "${it}_${project.base.archivesName.get()}" }
    }
}
