package com.suiyun.desat;

import com.suiyun.desat.mixin.GameRendererAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DesatClient implements ClientModInitializer {
	public static final String MOD_ID = "desat";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final String[] PRESETS = {"movie", "overcast", "horror", "pvp"};
	private static DesatConfig config;
	private static KeyMapping toggleKey;
	private static KeyMapping cycleKey;
	private static Identifier lastApplied;

	@Override
	public void onInitializeClient() {
		config = DesatConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.desat.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F6, category));
		cycleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.desat.cycle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F7, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.consumeClick()) {
				toggle(client);
			}
			while (cycleKey.consumeClick()) {
				cyclePreset(client);
			}
			apply(client);
		});

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save());

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> registerCommands(dispatcher));
	}

	private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		LiteralArgumentBuilder<FabricClientCommandSource> root = ClientCommandManager.literal("desat");

		root.then(ClientCommandManager.literal("on").executes(ctx -> {
			setEnabled(true);
			feedback(ctx.getSource().getClient(), "Desat ON");
			return 1;
		}));

		root.then(ClientCommandManager.literal("off").executes(ctx -> {
			setEnabled(false);
			feedback(ctx.getSource().getClient(), "Desat OFF");
			return 1;
		}));

		root.then(ClientCommandManager.literal("status").executes(ctx -> {
			Minecraft client = ctx.getSource().getClient();
			String dim = client.level == null ? "overworld" : client.level.dimension().identifier().getPath();
			int effective = config.effectiveStrength(dim);
			feedback(client, "Desat " + (config.enabled ? "ON" : "OFF")
					+ " | base " + config.strength + "%"
					+ " | " + dim + " " + effective + "%"
					+ " | effect " + client.gameRenderer.currentPostEffect());
			return 1;
		}));

		root.then(ClientCommandManager.literal("strength")
				.then(ClientCommandManager.argument("value", IntegerArgumentType.integer(0, 100))
						.executes(ctx -> {
							int value = IntegerArgumentType.getInteger(ctx, "value");
							setStrength(value);
							feedback(ctx.getSource().getClient(), "Desat strength " + config.strength + "%");
							return 1;
						})));

		root.then(ClientCommandManager.literal("preset")
				.then(ClientCommandManager.argument("name", StringArgumentType.word())
						.executes(ctx -> {
							String name = StringArgumentType.getString(ctx, "name");
							if (!setPreset(name)) {
								feedback(ctx.getSource().getClient(), "Unknown preset: " + name);
								return 0;
							}
							feedback(ctx.getSource().getClient(), "Desat preset " + name + " (" + config.strength + "%)");
							return 1;
						})));

		dispatcher.register(root);
	}

	private static void toggle(Minecraft client) {
		setEnabled(!config.enabled);
		feedback(client, "Desat " + (config.enabled ? "ON" : "OFF") + " · " + config.strength + "%");
	}

	private static void cyclePreset(Minecraft client) {
		int index = 0;
		for (int i = 0; i < PRESETS.length; i++) {
			if (presetStrength(PRESETS[i]) == config.strength) {
				index = (i + 1) % PRESETS.length;
				break;
			}
		}
		config.enabled = true;
		config.strength = presetStrength(PRESETS[index]);
		config.save();
		feedback(client, "Desat preset " + PRESETS[index] + " (" + config.strength + "%)");
	}

	private static boolean setPreset(String name) {
		for (String preset : PRESETS) {
			if (preset.equalsIgnoreCase(name)) {
				config.enabled = true;
				config.strength = presetStrength(preset);
				config.save();
				return true;
			}
		}
		return false;
	}

	private static int presetStrength(String name) {
		return switch (name) {
			case "movie" -> 35;
			case "overcast" -> 55;
			case "horror" -> 75;
			case "pvp" -> 20;
			default -> 55;
		};
	}

	private static void setEnabled(boolean value) {
		config.enabled = value;
		config.save();
	}

	private static void setStrength(int value) {
		config.strength = Math.max(0, Math.min(100, value));
		config.enabled = true;
		config.save();
		applyNow(Minecraft.getInstance());
	}

	public static void apply(Minecraft client) {
		if (client.level == null || client.gameRenderer == null) {
			lastApplied = null;
			return;
		}

		if (!config.enabled) {
			if (lastApplied != null) {
				((GameRendererAccessor) client.gameRenderer).desat$clearPostEffect();
				lastApplied = null;
			}
			return;
		}

		String dimension = client.level.dimension().identifier().getPath();
		int effective = config.effectiveStrength(dimension);
		Identifier wanted = Identifier.fromNamespaceAndPath(MOD_ID, "desat_" + effective);
		Identifier current = client.gameRenderer.currentPostEffect();
		if (!wanted.equals(current)) {
			try {
				((GameRendererAccessor) client.gameRenderer).desat$setPostEffect(wanted);
				lastApplied = wanted;
			} catch (RuntimeException e) {
				LOGGER.error("Failed to apply post effect {}", wanted, e);
				config.enabled = false;
				config.save();
				client.gui.setOverlayMessage(Component.literal("Desat: effect failed, disabled"), false);
			}
		}
	}

	private static void applyNow(Minecraft client) {
		lastApplied = null;
		apply(client);
	}

	public static DesatConfig config() {
		return config;
	}

	public static void onConfigChanged() {
		config.save();
		lastApplied = null;
		apply(Minecraft.getInstance());
	}

	private static void feedback(Minecraft client, String text) {
		client.gui.setOverlayMessage(Component.literal(text), false);
		LOGGER.info(text);
	}
}
