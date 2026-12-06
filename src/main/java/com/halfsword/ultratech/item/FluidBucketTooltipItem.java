package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.IndustrialFluid;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class FluidBucketTooltipItem extends BucketItem {
    private final IndustrialFluid fluidInfo;

    public FluidBucketTooltipItem(Supplier<? extends Fluid> fluid, Properties properties, IndustrialFluid fluidInfo) {
        super(fluid, properties);
        this.fluidInfo = fluidInfo;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        FluidSystemTooltipUtil.appendFluid(tooltip, fluidInfo);
    }
}
