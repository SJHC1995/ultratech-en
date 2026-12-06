package com.halfsword.ultratech.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EndgameAxeItem extends AxeItem {
    public EndgameAxeItem(Properties properties) {
        super(EndgameToolTiers.NIHILITY, 12.0F, -2.8F, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        EndgameEquipmentTooltipUtil.append(tooltip, "tooltip.ultratech.endgame_equipment.role.axe", 5_500_000, 100, "tooltip.ultratech.endgame_equipment.special.tool");
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
