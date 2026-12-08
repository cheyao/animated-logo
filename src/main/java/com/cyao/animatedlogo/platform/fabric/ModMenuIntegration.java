package com.cyao.animatedlogo.platform.fabric;

//? fabric {
import com.cyao.animatedlogo.config.ConfigScreens;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		// Returns null without Cloth Config, which makes Mod Menu hide the config button
		return ConfigScreens::create;
	}
}
//?}
