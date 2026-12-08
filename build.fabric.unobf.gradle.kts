plugins {
	id("mod-platform")
	id("net.fabricmc.fabric-loom")
}

platform {
	loader = "fabric"
	dependencies {
		required("minecraft") {
			versionRange = ">=${prop("deps.minecraft")}" +
				(if (hasProperty("deps.minecraft-below")) " <${prop("deps.minecraft-below")}" else "")
		}
		required("fabric-api") {
			slug("fabric-api")
			versionRange = ">=${prop("deps.fabric-api")}"
		}
		required("fabricloader") {
			versionRange = ">=${libs.fabric.loader.get().version}"
		}
		optional("modmenu") {
			slug("modmenu")
		}
		optional("cloth-config") {
			slug("cloth-config")
		}
	}
}

loom {
	runs.named("client") {
		client()
		ideConfigGenerated(true)
		runDir = "run/"
		environment = "client"
		programArgs("--username=Dev")
		configName = "Fabric Client"
	}
}

fabricApi {
}

repositories {
	mavenCentral()
	strictMaven("https://maven.terraformersmc.com/", "com.terraformersmc") { name = "TerraformersMC" }
	strictMaven("https://api.modrinth.com/maven", "maven.modrinth") { name = "Modrinth" }
}

dependencies {
	minecraft("com.mojang:minecraft:${prop("deps.minecraft")}")
	implementation(libs.fabric.loader)
	implementation(libs.moulberry.mixinconstraints)
	include(libs.moulberry.mixinconstraints)
	implementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric-api")}")
	compileOnly("com.terraformersmc:modmenu:${prop("deps.modmenu")}")
	compileOnly("maven.modrinth:cloth-config:${prop("deps.cloth-config")}")
	localRuntime("maven.modrinth:cloth-config:${prop("deps.cloth-config")}")
	localRuntime("com.terraformersmc:modmenu:${prop("deps.modmenu")}")
}

stonecutter {
}
