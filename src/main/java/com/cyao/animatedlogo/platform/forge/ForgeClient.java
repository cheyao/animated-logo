package com.cyao.animatedlogo.platform.forge;

//? forge {

/*import com.cyao.animatedlogo.config.ConfigScreens;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

// Client only, only call this from ForgeEntrypoint when running on the client
final class ForgeClient {
	private ForgeClient() {
	}

	static void registerConfigScreen() {
		if (ConfigScreens.isAvailable()) {
			ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
					() -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> ConfigScreens.create(parent)));
		}
	}
}
*///?}
