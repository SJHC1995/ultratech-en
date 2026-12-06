package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.FluidPipeMaterial;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FluidPipeTooltipItem extends Item {
    private final FluidPipeMaterial material;

    public FluidPipeTooltipItem(Properties properties, FluidPipeMaterial material) {
        super(properties);
        this.material = material;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        FluidSystemTooltipUtil.appendPipe(tooltip, material);
    }
}
