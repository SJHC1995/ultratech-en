package com.halfsword.ultratech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public record TooltipParameter(
        String labelKey,
        Object value,
        String unit,
        ChatFormatting style
) {
    public Component toComponent() {
        if (unit == null || unit.isBlank()) {
            return Component.translatable("tooltip.ultratech.global_parameter_no_unit", Component.translatable(labelKey), value).withStyle(style);
        }
        return Component.translatable("tooltip.ultratech.global_parameter", Component.translatable(labelKey), value, unit).withStyle(style);
    }
}
