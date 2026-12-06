package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.RelayStationTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RelaySignalStationItem extends Item {
    private final RelayStationTier tier;

    public RelaySignalStationItem(Properties properties, RelayStationTier tier) {
        super(properties);
        this.tier = tier;
    }

    public RelayStationTier tier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.relay_signal_station.tier",
                Component.translatable("tooltip.ultratech.relay_tier." + tier.level()), tier.level()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.relay_signal_station.speed", tier.speedKmPerSecond()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ultratech.relay_signal_station.coverage", tier.coverageRadiusTenThousandKm()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ultratech.relay_signal_station.earth_orbit").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.ultratech.relay_signal_station.planet_orbit").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(tier.corrosionResistant()
                ? "tooltip.ultratech.relay_signal_station.venus_ready"
                : "tooltip.ultratech.relay_signal_station.venus_locked").withStyle(tier.corrosionResistant() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
    }
}
