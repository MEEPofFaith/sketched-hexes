import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
	id("fabric-loom")
	`maven-publish`
	id("org.jetbrains.kotlin.jvm") version "2.3.20"
}

repositories {
	mavenCentral()
	maven("https://maven.blamejared.com")
	maven("https://maven.shedaniel.me/")
	maven("https://maven.terraformersmc.com/releases/")
	maven("https://maven.ladysnake.org/releases")
	maven("https://maven.hexxy.media/")
}

loom {
	splitEnvironmentSourceSets()

	mods {
		register("sketched-hexes") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}
}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
    mappings(loom.officialMojangMappings())
	modImplementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

	// Fabric API. This is technically optional, but you probably want it anyway.
	modImplementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
    modImplementation("net.fabricmc:fabric-language-kotlin:${providers.gradleProperty("fabric_kotlin_version").get()}")

	// Hex casting
	modImplementation ("at.petra-k.hexcasting:hexcasting-fabric-${properties["minecraft_version"]}:${properties["hexcasting_version"]}") {
		exclude( "phosphor")
		exclude("lithium")
		exclude("emi")
	}
	modImplementation("dev.onyxstudios.cardinal-components-api:cardinal-components-base:${properties["cca_version"]}")
	modImplementation("dev.onyxstudios.cardinal-components-api:cardinal-components-entity:${properties["cca_version"]}")
	modImplementation("dev.onyxstudios.cardinal-components-api:cardinal-components-item:${properties["cca_version"]}")
	modImplementation("dev.onyxstudios.cardinal-components-api:cardinal-components-block:${properties["cca_version"]}")
	modImplementation("at.petra-k.paucal:paucal-fabric-${properties["minecraft_version"]}:${properties["paucal_version"]}")
	modImplementation("vazkii.patchouli:Patchouli:1.20.1-84.1-FABRIC")
	modImplementation("com.samsthenerd.inline:inline-fabric:${properties["minecraft_version"]}-${properties["inline_version"]}")
	modApi("me.shedaniel.cloth:cloth-config-fabric:11.1.136")
	modLocalRuntime("io.github.tropheusj:serialization-hooks:0.4.99999")
}

tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 17
}

kotlin {
	compilerOptions {
		jvmTarget = JvmTarget.JVM_17
	}
}

java {
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_17
	targetCompatibility = JavaVersion.VERSION_17
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}
