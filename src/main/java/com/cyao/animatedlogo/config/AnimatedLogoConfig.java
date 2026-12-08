package com.cyao.animatedlogo.config;

import com.cyao.animatedlogo.AnimatedLogo;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Settings of the mod, stored in {@code config/animatedlogo.properties}.
 * <p>
 * This doesn't depend on any config library so the loading screen can read it on every loader,
 * Cloth Config is only needed for the in-game settings screen.
 */
public final class AnimatedLogoConfig {
	public static final int MIN_VOLUME = 0;
	public static final int MAX_VOLUME = 100;
	public static final int DEFAULT_VOLUME = 100;

	public static final int MIN_SPEED = 25;
	public static final int MAX_SPEED = 400;
	public static final int DEFAULT_SPEED = 100;

	private static final String VOLUME_KEY = "volume";
	private static final String SPEED_KEY = "animation_speed";

	private static AnimatedLogoConfig instance;

	/** Volume of the loading sound in percent, on top of the game's own volume settings. */
	private volatile int volume = DEFAULT_VOLUME;
	/** Speed of the animation in percent. */
	private volatile int animationSpeed = DEFAULT_SPEED;

	private AnimatedLogoConfig() {
	}

	public static synchronized AnimatedLogoConfig get() {
		if (instance == null) {
			instance = new AnimatedLogoConfig();
			instance.load();
		}
		return instance;
	}

	public int getVolume() {
		return volume;
	}

	public void setVolume(int volume) {
		this.volume = clamp(volume, MIN_VOLUME, MAX_VOLUME);
	}

	public int getAnimationSpeed() {
		return animationSpeed;
	}

	public void setAnimationSpeed(int animationSpeed) {
		this.animationSpeed = clamp(animationSpeed, MIN_SPEED, MAX_SPEED);
	}

	public float volumeMultiplier() {
		return volume / 100.0F;
	}

	public float speedMultiplier() {
		return animationSpeed / 100.0F;
	}

	private static Path path() {
		return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve(AnimatedLogo.MOD_ID + ".properties");
	}

	private void load() {
		final Path path = path();
		if (!Files.exists(path)) {
			save();
			return;
		}

		final Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			properties.load(reader);
		} catch (IOException | IllegalArgumentException e) {
			AnimatedLogo.LOGGER.warn("Failed to read {}, using the default settings", path, e);
			return;
		}

		setVolume(parse(properties, VOLUME_KEY, DEFAULT_VOLUME));
		setAnimationSpeed(parse(properties, SPEED_KEY, DEFAULT_SPEED));
	}

	public synchronized void save() {
		final Path path = path();
		final Properties properties = new Properties();
		properties.setProperty(VOLUME_KEY, Integer.toString(volume));
		properties.setProperty(SPEED_KEY, Integer.toString(animationSpeed));

		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
				properties.store(writer, AnimatedLogo.MOD_ID + " settings\n"
						+ VOLUME_KEY + ": " + MIN_VOLUME + "-" + MAX_VOLUME + " (percent of the game volume)\n"
						+ SPEED_KEY + ": " + MIN_SPEED + "-" + MAX_SPEED + " (percent)");
			}
		} catch (IOException e) {
			AnimatedLogo.LOGGER.warn("Failed to save {}", path, e);
		}
	}

	private static int parse(Properties properties, String key, int fallback) {
		final String value = properties.getProperty(key);
		if (value == null) {
			return fallback;
		}
		try {
			return Integer.parseInt(value.trim());
		} catch (NumberFormatException e) {
			AnimatedLogo.LOGGER.warn("Invalid value '{}' for {} in the config, using {}", value, key, fallback);
			return fallback;
		}
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
