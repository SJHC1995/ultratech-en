package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.FluidContainerMaterial;
import com.halfsword.ultratech.content.IndustrialFluid;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FluidContainerTooltipItem extends Item {
    private final IndustrialFluid fluid;
    private final FluidContainerMaterial material;

    public FluidContainerTooltipItem(Properties properties, IndustrialFluid fluid, FluidContainerMaterial material) {
        super(properties);
        this.fluid = fluid;
        this.material = material;
    }

    public IndustrialFluid fluid() {
        return fluid;
    }

    public FluidContainerMaterial material() {
        return material;
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable net.minecraft.nbt.CompoundTag nbt) {
        return new FluidContainerItemCapabilityProvider(stack, material, fluid);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        FluidSystemTooltipUtil.appendContainer(tooltip, fluid, material);
        TechTooltip.info(tooltip, "tooltip.ultratech.fluid_container.interaction");
    }
}
