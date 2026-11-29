package com.suiyun.desat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DesatConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("desat.json");

	public boolean enabled = true;
	public int strength = 55;
	public float overworldMultiplier = 1.0F;
	public float netherMultiplier = 0.8F;
	public float endMultiplier = 0.7F;

	public static DesatConfig load() {
		if (!Files.exists(PATH)) {
			return new DesatConfig();
		}
		try {
			String json = Files.readString(PATH);
			DesatConfig cfg = GSON.fromJson(json, DesatConfig.class);
			if (cfg == null) {
				return new DesatConfig();
			}
			cfg.strength = Math.max(0, Math.min(100, cfg.strength));
			cfg.overworldMultiplier = clampMultiplier(cfg.overworldMultiplier);
			cfg.netherMultiplier = clampMultiplier(cfg.netherMultiplier);
			cfg.endMultiplier = clampMultiplier(cfg.endMultiplier);
			return cfg;
		} catch (IOException | RuntimeException e) {
			DesatClient.LOGGER.warn("Failed to read config, using defaults", e);
			return new DesatConfig();
		}
	}

	private static float clampMultiplier(float value) {
		return Math.max(0.0F, Math.min(1.5F, value));
	}

	public int effectiveStrength(String dimensionPath) {
		float multiplier = switch (dimensionPath) {
			case "the_nether" -> netherMultiplier;
			case "the_end" -> endMultiplier;
			default -> overworldMultiplier;
		};
		return Math.max(0, Math.min(100, Math.round(strength * multiplier)));
	}

	public void save() {
		try {
			Files.createDirectories(PATH.getParent());
			Files.writeString(PATH, GSON.toJson(this));
		} catch (IOException e) {
			DesatClient.LOGGER.warn("Failed to save config", e);
		}
	}
}
