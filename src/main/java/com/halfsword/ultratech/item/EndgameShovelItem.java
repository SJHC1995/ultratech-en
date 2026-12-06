package com.halfsword.ultratech.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EndgameShovelItem extends ShovelItem {
    public EndgameShovelItem(Properties properties) {
        super(EndgameToolTiers.NIHILITY, 4.5F, -2.7F, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        EndgameEquipmentTooltipUtil.append(tooltip, "tooltip.ultratech.endgame_equipment.role.shovel", 5_480_000, 100, "tooltip.ultratech.endgame_equipment.special.tool");
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
