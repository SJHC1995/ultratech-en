package com.halfsword.ultratech.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WrenchItem extends Item {
    private final int stage;
    private final String materialKey;
    private final int repairPercent;
    private final int efficiency;

    public WrenchItem(Properties properties) {
        this(properties, 1, "tooltip.ultratech.wrench.material.iron", 10, 100, 128);
    }

    public WrenchItem(Properties properties, int stage, String materialKey, int repairPercent, int efficiency, int durability) {
        super(properties.durability(durability));
        this.stage = stage;
        this.materialKey = materialKey;
        this.repairPercent = repairPercent;
        this.efficiency = efficiency;
    }

    public int repairPercent() {
        return repairPercent;
    }

    public int efficiency() {
        return efficiency;
    }

    public static boolean isMaintenanceWrench(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof WrenchItem;
    }

    public static int repairPercent(ItemStack stack, int fallbackPercent) {
        return stack.getItem() instanceof WrenchItem wrench ? wrench.repairPercent() : fallbackPercent;
    }

    public static void damageOne(ItemStack stack, Player player, InteractionHand hand) {
        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, stage);
        TechTooltip.info(tooltip, "tooltip.ultratech.wrench.usage");
        TechTooltip.param(tooltip, TechTooltip.PRIMARY, "tooltip.ultratech.wrench.material", Component.translatable(materialKey));
        TechTooltip.parameter(tooltip, "tooltip.ultratech.wrench.repair", repairPercent, "%", TechTooltip.ENERGY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.wrench.efficiency", efficiency, "%", TechTooltip.SECONDARY);
    }
}
