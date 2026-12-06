package com.halfsword.ultratech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AssemblyRobotClusterItem extends Item {
    private final int tier;

    public AssemblyRobotClusterItem(Properties properties, int tier) {
        super(properties);
        this.tier = Math.max(1, Math.min(7, tier));
    }

    public int tier() {
        return tier;
    }

    public static String itemName(int tier) {
        return "tier" + Math.max(1, Math.min(7, tier)) + "_multi_environment_assembly_robot_cluster";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.assembly_robot_cluster.role").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.assembly_robot_cluster.tier", tier).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(environmentKey()).withStyle(tier >= 5 ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.ultratech.assembly_robot_cluster.cluster").withStyle(ChatFormatting.GRAY));
    }

    private String environmentKey() {
        if (tier >= 5) {
            return "tooltip.ultratech.assembly_robot_cluster.environment.extreme";
        }
        if (tier >= 3) {
            return "tooltip.ultratech.assembly_robot_cluster.environment.deep";
        }
        return "tooltip.ultratech.assembly_robot_cluster.environment.basic";
    }
}
