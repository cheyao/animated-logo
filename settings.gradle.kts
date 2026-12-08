pluginManagement {
	repositories {
		mavenLocal()
		mavenCentral()
		gradlePluginPortal()
		maven("https://maven.fabricmc.net/") { name = "Fabric" }
		maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
		maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
		maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
		maven("https://maven.parchmentmc.org") { name = "ParchmentMC" }
		maven("https://maven.terraformersmc.com/") { name = "TerraformersMC" }
		exclusiveContent {
			forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
			filter { includeGroup("maven.modrinth") }
		}
	}
	includeBuild("build-logic")
}

plugins {
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
	id("dev.kikugie.stonecutter") version "0.9"
}

stonecutter {
	create(rootProject) {
		fun match(version: String, vararg loaders: String) =
			loaders.forEach {
				if (sc.eval(version, ">=26.1")) {
					version("$version-$it", version).buildscript = "build.$it.unobf.gradle.kts"
				} else {
					version("$version-$it", version).buildscript = "build.$it.gradle.kts"
				}
			}

		match("26.3", "fabric", "neoforge")
		match("26.1.2", "neoforge")
		match("26.1", "fabric", "neoforge")
		match("1.21.2", "fabric", "neoforge")
		match("1.21", "fabric", "neoforge")
		match("1.20.1", "forge")
		match("1.20", "fabric", "forge")
		match("1.19", "fabric", "forge")

		vcsVersion = "26.1-fabric"
	}
}
