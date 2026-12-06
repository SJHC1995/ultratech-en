package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.FluidTankTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FluidTankBlockItem extends BlockItem {
    private final FluidTankTier tier;

    public FluidTankBlockItem(Block block, Item.Properties properties, FluidTankTier tier) {
        super(block, properties);
        this.tier = tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, tier.stage());
        TechTooltip.info(tooltip, "tooltip.ultratech.fluid_tank.role");
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.capacity", tier.capacityMb(), "mB", TechTooltip.PRIMARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.transfer_rate", tier.transferRateMb(), "mB/t", TechTooltip.ENERGY);
    }
}
