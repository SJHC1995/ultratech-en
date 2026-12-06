package com.halfsword.ultratech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class TechTooltip {
    public static final ChatFormatting TITLE = ChatFormatting.AQUA;
    public static final ChatFormatting TIER = ChatFormatting.LIGHT_PURPLE;
    public static final ChatFormatting PRIMARY = ChatFormatting.GREEN;
    public static final ChatFormatting SECONDARY = ChatFormatting.GOLD;
    public static final ChatFormatting ENERGY = ChatFormatting.RED;
    public static final ChatFormatting INFO = ChatFormatting.GRAY;
    public static final ChatFormatting MUTED = ChatFormatting.DARK_GRAY;
    public static final ChatFormatting SPECIAL = ChatFormatting.DARK_PURPLE;

    private TechTooltip() {
    }

    public static void header(List<Component> tooltip, String translationKey, Object... args) {
        line(tooltip, TITLE, translationKey, args);
    }

    public static void category(List<Component> tooltip, String translationKey, Object... args) {
        line(tooltip, TITLE, translationKey, args);
    }

    public static void stage(List<Component> tooltip, int stage) {
        line(tooltip, TIER, "tooltip.ultratech.global_stage", stage, Component.translatable(TechLevel.forStage(stage).translationKey()));
    }

    public static void stageText(List<Component> tooltip, String stageText) {
        line(tooltip, TIER, "tooltip.ultratech.global_stage_text", stageText);
    }

    public static void stageRange(List<Component> tooltip, String stageRange) {
        line(tooltip, TIER, "tooltip.ultratech.global_stage_range", stageRange);
    }

    public static void tier(List<Component> tooltip, String tierName, int stage) {
        line(tooltip, TIER, "tooltip.ultratech.global_tier", tierName, stage, Component.translatable(TechLevel.forStage(stage).translationKey()));
    }

    public static void parameter(List<Component> tooltip, TooltipParameter parameter) {
        tooltip.add(parameter.toComponent());
    }

    public static void parameter(List<Component> tooltip, String labelKey, Object value, String unit, ChatFormatting style) {
        parameter(tooltip, new TooltipParameter(labelKey, value, unit, style));
    }

    public static void param(List<Component> tooltip, ChatFormatting style, String translationKey, Object... args) {
        line(tooltip, style, translationKey, args);
    }

    public static void info(List<Component> tooltip, String translationKey, Object... args) {
        line(tooltip, INFO, translationKey, args);
    }

    public static void note(List<Component> tooltip, String translationKey, Object... args) {
        line(tooltip, MUTED, translationKey, args);
    }

    public static void texture32(List<Component> tooltip) {
        note(tooltip, "tooltip.ultratech.global_texture_32");
    }

    public static void texture16(List<Component> tooltip) {
        note(tooltip, "tooltip.ultratech.global_texture_16");
    }

    public static void line(List<Component> tooltip, ChatFormatting style, String translationKey, Object... args) {
        tooltip.add(Component.translatable(translationKey, args).withStyle(style));
    }
}
