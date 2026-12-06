package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.ProbeTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PlanetaryProbeItem extends Item {
    private final ProbeTier tier;

    public PlanetaryProbeItem(Properties properties) {
        this(properties, ProbeTier.byLevel(1));
    }

    public PlanetaryProbeItem(Properties properties, ProbeTier tier) {
        super(properties);
        this.tier = tier;
    }

    public ProbeTier tier() {
        return tier;
    }

    public int durability() {
        return tier.durability();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.planetary_probe.role").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.planetary_probe.tier",
                Component.translatable("tooltip.ultratech.probe_tier." + tier.level()), tier.level()).withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.ultratech.planetary_probe.speed", tier.speedKmPerSecond()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ultratech.planetary_probe.durability", tier.durability()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(tier.corrosionResistant()
                ? "tooltip.ultratech.planetary_probe.venus_ready"
                : "tooltip.ultratech.planetary_probe.venus_locked").withStyle(tier.corrosionResistant() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.ultratech.planetary_probe.targets").withStyle(ChatFormatting.GRAY));
        TechTooltip.texture32(tooltip);
    }
}
