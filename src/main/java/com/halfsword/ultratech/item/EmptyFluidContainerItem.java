package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.FluidContainerMaterial;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EmptyFluidContainerItem extends Item {
    private final FluidContainerMaterial material;

    public EmptyFluidContainerItem(Properties properties, FluidContainerMaterial material) {
        super(properties);
        this.material = material;
    }

    public FluidContainerMaterial material() {
        return material;
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable net.minecraft.nbt.CompoundTag nbt) {
        return new FluidContainerItemCapabilityProvider(stack, material);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.header(tooltip, "tooltip.ultratech.fluid_container.empty");
        TechTooltip.stage(tooltip, material.stage());
        TechTooltip.param(tooltip, TechTooltip.PRIMARY, "tooltip.ultratech.fluid_container_material", material.zhName());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.capacity", material.capacityMb(), "mB", TechTooltip.INFO));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.pressure", material.pressureRating(), "MPa", TechTooltip.SECONDARY));
        TechTooltip.info(tooltip, "tooltip.ultratech.fluid_container.interaction");
    }
}
