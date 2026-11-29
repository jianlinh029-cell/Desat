package com.suiyun.desat;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class DesatConfigScreen {
	private DesatConfigScreen() {
	}

	public static Screen create(Screen parent) {
		DesatConfig cfg = DesatClient.config();

		ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(Component.literal("Desat · 低饱和调色"))
				.setSavingRunnable(DesatClient::onConfigChanged);

		ConfigEntryBuilder entry = builder.entryBuilder();

		ConfigCategory general = builder.getOrCreateCategory(Component.literal("全局"));
		general.addEntry(entry.startBooleanToggle(Component.literal("启用去饱和"), cfg.enabled)
				.setDefaultValue(true)
				.setTooltip(Component.literal("也可以按 F6 快速开关。"))
				.setSaveConsumer(value -> cfg.enabled = value)
				.build());
		general.addEntry(entry.startIntSlider(Component.literal("基础强度"), cfg.strength, 0, 100)
				.setDefaultValue(55)
				.setTextGetter(value -> Component.literal(value + "%"))
				.setTooltip(Component.literal("0% 为原版颜色，100% 为完全按亮度去饱和；矿石等高饱和像素会被保护。"))
				.setSaveConsumer(value -> cfg.strength = value)
				.build());

		ConfigCategory dimensions = builder.getOrCreateCategory(Component.literal("维度倍率"));
		dimensions.addEntry(entry.startFloatField(Component.literal("主世界倍率"), cfg.overworldMultiplier)
				.setDefaultValue(1.0F)
				.setMin(0.0F)
				.setMax(1.5F)
				.setTooltip(Component.literal("最终强度 = 基础强度 × 倍率。默认 1.0。"))
				.setSaveConsumer(value -> cfg.overworldMultiplier = value)
				.build());
		dimensions.addEntry(entry.startFloatField(Component.literal("下界倍率"), cfg.netherMultiplier)
				.setDefaultValue(0.8F)
				.setMin(0.0F)
				.setMax(1.5F)
				.setTooltip(Component.literal("下界默认略低，避免岩浆与下界合金信息被抽走。"))
				.setSaveConsumer(value -> cfg.netherMultiplier = value)
				.build());
		dimensions.addEntry(entry.startFloatField(Component.literal("末地倍率"), cfg.endMultiplier)
				.setDefaultValue(0.7F)
				.setMin(0.0F)
				.setMax(1.5F)
				.setTooltip(Component.literal("末地默认更低，保留末影人、紫珀与传送门的辨识度。"))
				.setSaveConsumer(value -> cfg.endMultiplier = value)
				.build());

		ConfigCategory about = builder.getOrCreateCategory(Component.literal("关于"));
		about.addEntry(entry.startTextDescription(Component.literal(
				"Desat 0.1.0 · 客户端低饱和后处理\n"
						+ "F6 开关，F7 循环预设。\n"
						+ "命令：/desat on | off | status | strength <0-100> | preset <movie|overcast|horror|pvp>\n"
						+ "关键色保护会保留矿石、红石、队伍色等高饱和信息；HUD 不受影响。"))
				.build());

		return builder.build();
	}
}
