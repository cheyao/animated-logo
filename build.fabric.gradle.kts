plugins {
	id("mod-platform")
	id("fabric-loom")
}

platform {
	loader = "fabric"
	dependencies {
		required("minecraft") {
			versionRange = ">=${prop("deps.minecraft")}"
		}
		required(if (hasProperty("deps.fabric-api-modid")) prop("deps.fabric-api-modid") else "fabric-api") {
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
	mappings(
		loom.layered {
			officialMojangMappings()
			if (hasProperty("deps.parchment")) parchment("org.parchmentmc.data:parchment-${prop("deps.parchment")}@zip")
		})
	modImplementation(libs.fabric.loader)
	implementation(libs.moulberry.mixinconstraints)
	include(libs.moulberry.mixinconstraints)
	modImplementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric-api")}")
	modCompileOnly("com.terraformersmc:modmenu:${prop("deps.modmenu")}") {
		exclude(group = "net.fabricmc", module = "fabric-loader")
	}
	modCompileOnly("maven.modrinth:cloth-config:${prop("deps.cloth-config")}")
	modLocalRuntime("maven.modrinth:cloth-config:${prop("deps.cloth-config")}")
	modLocalRuntime("com.terraformersmc:modmenu:${prop("deps.modmenu")}") {
		exclude(group = "net.fabricmc", module = "fabric-loader")
	}
}

stonecutter {
}
