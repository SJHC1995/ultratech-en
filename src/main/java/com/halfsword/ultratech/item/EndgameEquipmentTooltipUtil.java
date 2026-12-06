package com.halfsword.ultratech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class EndgameEquipmentTooltipUtil {
    private EndgameEquipmentTooltipUtil() {
    }

    public static void append(List<Component> tooltip, String roleKey, int energyDensity, int protection, String specialKey) {
        TechTooltip.stageRange(tooltip, "30");
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.energy_density", energyDensity, "FE/mm^3", TechTooltip.ENERGY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.hardness", 41, "", TechTooltip.SECONDARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.rarity", Component.translatable("endgame_rarity.ultratech.nihility"), "", TechTooltip.SPECIAL);
        TechTooltip.param(tooltip, TechTooltip.PRIMARY, roleKey);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.endgame_equipment.protection", protection, "%", TechTooltip.INFO);
        TechTooltip.param(tooltip, ChatFormatting.DARK_PURPLE, specialKey);
        TechTooltip.texture32(tooltip);
    }

    public static boolean hasNihilityArmorSet(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(net.minecraft.world.item.Items.AIR) ? false
                : entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).getItem() instanceof EndgameArmorItem
                && entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem() instanceof EndgameArmorItem
                && entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS).getItem() instanceof EndgameArmorItem
                && entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).getItem() instanceof EndgameArmorItem;
    }

    public static boolean isNihilityEquipment(ItemStack stack) {
        return stack.getItem() instanceof EndgameArmorItem
                || stack.getItem() instanceof EndgameSwordItem
                || stack.getItem() instanceof EndgamePickaxeItem
                || stack.getItem() instanceof EndgameAxeItem
                || stack.getItem() instanceof EndgameShovelItem
                || stack.getItem() instanceof EndgameHoeItem;
    }
}
