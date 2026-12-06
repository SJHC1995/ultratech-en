package com.halfsword.ultratech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SpaceComputeStationAssemblyPackageItem extends Item {
    private final int tier;

    public SpaceComputeStationAssemblyPackageItem(Properties properties, int tier) {
        super(properties);
        this.tier = Math.max(1, Math.min(7, tier));
    }

    public int tier() {
        return tier;
    }

    public static String itemName(int tier) {
        return "tier" + Math.max(1, Math.min(7, tier)) + "_space_compute_station_assembly_package";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.space_compute_station_assembly_package.role").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.space_compute_station_assembly_package.tier", tier).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ultratech.space_compute_station_assembly_package.consume").withStyle(ChatFormatting.GOLD));
    }
}
