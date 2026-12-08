package com.cyao.animatedlogo.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Settings screen built with Cloth Config, only load this through {@link ConfigScreens}.
 */
final class ClothConfigScreen {
	private ClothConfigScreen() {
	}

	static Screen create(Screen parent) {
		final AnimatedLogoConfig config = AnimatedLogoConfig.get();

		final ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(Component.translatable("animatedlogo.config.title"))
				.setSavingRunnable(config::save);
		final ConfigEntryBuilder entries = builder.entryBuilder();
		final ConfigCategory general = builder.getOrCreateCategory(Component.translatable("animatedlogo.config.category.general"));

		general.addEntry(entries.startIntSlider(Component.translatable("animatedlogo.config.volume"),
						config.getVolume(), AnimatedLogoConfig.MIN_VOLUME, AnimatedLogoConfig.MAX_VOLUME)
				.setDefaultValue(AnimatedLogoConfig.DEFAULT_VOLUME)
				.setTextGetter(value -> Component.literal(value + "%"))
				.setTooltip(Component.translatable("animatedlogo.config.volume.tooltip"))
				.setSaveConsumer(config::setVolume)
				.build());

		general.addEntry(entries.startIntSlider(Component.translatable("animatedlogo.config.animation_speed"),
						config.getAnimationSpeed(), AnimatedLogoConfig.MIN_SPEED, AnimatedLogoConfig.MAX_SPEED)
				.setDefaultValue(AnimatedLogoConfig.DEFAULT_SPEED)
				.setTextGetter(value -> Component.literal(value + "%"))
				.setTooltip(Component.translatable("animatedlogo.config.animation_speed.tooltip"))
				.setSaveConsumer(config::setAnimationSpeed)
				.build());

		return builder.build();
	}
}
