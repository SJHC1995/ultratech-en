package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.MagneticCoreMaterial;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MagneticCoreTooltipItem extends Item {
    private final MagneticCoreMaterial material;

    public MagneticCoreTooltipItem(Properties properties, MagneticCoreMaterial material) {
        super(properties);
        this.material = material;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ElectromagneticTooltipUtil.appendMagneticCore(tooltip, material);
    }
}
