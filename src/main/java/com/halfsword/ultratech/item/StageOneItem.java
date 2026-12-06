package com.halfsword.ultratech.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StageOneItem extends Item {
    private final String roleKey;
    private final String statKey;
    private final Object statValue;
    private final String statUnit;

    public StageOneItem(Properties properties, String roleKey, String statKey, Object statValue, String statUnit) {
        super(properties);
        this.roleKey = roleKey;
        this.statKey = statKey;
        this.statValue = statValue;
        this.statUnit = statUnit;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, 1);
        TechTooltip.info(tooltip, roleKey);
        TechTooltip.parameter(tooltip, statKey, statValue, statUnit, TechTooltip.PRIMARY);
        TechTooltip.texture16(tooltip);
    }
}
