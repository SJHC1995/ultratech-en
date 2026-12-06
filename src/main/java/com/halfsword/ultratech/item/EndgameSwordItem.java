package com.halfsword.ultratech.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EndgameSwordItem extends SwordItem {
    public EndgameSwordItem(Properties properties) {
        super(EndgameToolTiers.NIHILITY, 9, -2.0F, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        EndgameEquipmentTooltipUtil.append(tooltip, "tooltip.ultratech.endgame_equipment.role.sword", 5_520_000, 100, "tooltip.ultratech.endgame_equipment.special.weapon");
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
