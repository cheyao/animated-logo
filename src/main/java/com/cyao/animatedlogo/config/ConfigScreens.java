package com.cyao.animatedlogo.config;

import net.minecraft.client.gui.screens.Screen;

/**
 * Entry point for the settings screen, safe to call when Cloth Config isn't installed.
 */
public final class ConfigScreens {
	private static final boolean CLOTH_CONFIG_LOADED = isClassPresent("me.shedaniel.clothconfig2.api.ConfigBuilder");

	private ConfigScreens() {
	}

	public static boolean isAvailable() {
		return CLOTH_CONFIG_LOADED;
	}

	/**
	 * @return the settings screen, or {@code null} if Cloth Config isn't installed
	 */
	public static Screen create(Screen parent) {
		// ClothConfigScreen is only loaded here, so a missing Cloth Config never causes a NoClassDefFoundError
		return CLOTH_CONFIG_LOADED ? ClothConfigScreen.create(parent) : null;
	}

	private static boolean isClassPresent(String name) {
		try {
			Class.forName(name, false, ConfigScreens.class.getClassLoader());
			return true;
		} catch (ClassNotFoundException | LinkageError e) {
			return false;
		}
	}
}
