package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.PressureLevel;
import com.halfsword.ultratech.content.SealMaterial;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SealTooltipItem extends Item {
    private final SealMaterial material;
    private final PressureLevel pressureLevel;

    public SealTooltipItem(Properties properties, SealMaterial material, PressureLevel pressureLevel) {
        super(properties);
        this.material = material;
        this.pressureLevel = pressureLevel;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        MechanicalPartTooltipUtil.appendSeal(tooltip, material, pressureLevel);
    }
}
