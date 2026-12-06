package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.FluidContainerMaterial;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FluidContainerItemCapabilityProvider implements ICapabilityProvider {
    private final ContainerFluidHandler handler;
    private final LazyOptional<IFluidHandlerItem> lazyHandler;

    public FluidContainerItemCapabilityProvider(ItemStack stack, FluidContainerMaterial material) {
        this.handler = new ContainerFluidHandler(stack, material, null);
        this.lazyHandler = LazyOptional.of(() -> handler);
    }

    public FluidContainerItemCapabilityProvider(ItemStack stack, FluidContainerMaterial material, IndustrialFluid fluid) {
        this.handler = new ContainerFluidHandler(stack, material, fluid);
        this.lazyHandler = LazyOptional.of(() -> handler);
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable net.minecraft.core.Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER_ITEM) {
            return lazyHandler.cast();
        }
        return LazyOptional.empty();
    }

    private static final class ContainerFluidHandler implements IFluidHandlerItem {
        private static final String TAG_FLUID_AMOUNT = "FluidAmount";
        private ItemStack container;
        private final FluidContainerMaterial material;
        private final IndustrialFluid fixedFluid;

        private ContainerFluidHandler(ItemStack container, FluidContainerMaterial material, @Nullable IndustrialFluid fixedFluid) {
            this.container = container;
            this.material = material;
            this.fixedFluid = fixedFluid;
        }

        @Override
        public @NotNull ItemStack getContainer() {
            return container;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int tank) {
            if (tank != 0 || fixedFluid == null) {
                return FluidStack.EMPTY;
            }
            int amount = getStoredAmount();
            if (amount <= 0) {
                return FluidStack.EMPTY;
            }
            return new FluidStack(fluidFor(fixedFluid), amount);
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? material.capacityMb() : 0;
        }

        @Override
        public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
            if (tank != 0 || stack.isEmpty()) {
                return false;
            }
            IndustrialFluid industrialFluid = industrialFluidFor(stack.getFluid());
            if (industrialFluid == null) {
                return false;
            }
            return fixedFluid == null || industrialFluid.id().equals(fixedFluid.id());
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return 0;
            }
            IndustrialFluid industrialFluid = industrialFluidFor(resource.getFluid());
            if (industrialFluid == null) {
                return 0;
            }
            if (fixedFluid != null && !industrialFluid.id().equals(fixedFluid.id())) {
                return 0;
            }
            int stored = fixedFluid == null ? 0 : getStoredAmount();
            int accepted = Math.min(material.capacityMb() - stored, resource.getAmount());
            if (accepted <= 0) {
                return 0;
            }
            if (action.execute()) {
                IndustrialFluid targetFluid = fixedFluid == null ? industrialFluid : fixedFluid;
                Item item = ModItems.FLUID_CONTAINER_ITEMS.get(material.id()).get(targetFluid.id()).get();
                if (container.getItem() != item) {
                    container = new ItemStack(item);
                }
                setStoredAmount(stored + accepted);
            }
            return accepted;
        }

        @Override
        public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || fixedFluid == null || !resource.getFluid().isSame(fluidFor(fixedFluid))) {
                return FluidStack.EMPTY;
            }
            return drain(resource.getAmount(), action);
        }

        @Override
        public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
            if (fixedFluid == null || maxDrain <= 0) {
                return FluidStack.EMPTY;
            }
            int drained = Math.min(maxDrain, getStoredAmount());
            if (drained <= 0) {
                return FluidStack.EMPTY;
            }
            FluidStack result = new FluidStack(fluidFor(fixedFluid), drained);
            if (action.execute()) {
                int remaining = getStoredAmount() - drained;
                if (remaining <= 0) {
                    container = new ItemStack(ModItems.EMPTY_FLUID_CONTAINER_ITEMS.get(material.id()).get());
                } else {
                    setStoredAmount(remaining);
                }
            }
            return result;
        }

        private int getStoredAmount() {
            if (fixedFluid == null) {
                return 0;
            }
            CompoundTag tag = container.getTag();
            if (tag != null && tag.contains(TAG_FLUID_AMOUNT)) {
                return Math.max(0, Math.min(material.capacityMb(), tag.getInt(TAG_FLUID_AMOUNT)));
            }
            return material.capacityMb();
        }

        private void setStoredAmount(int amount) {
            amount = Math.max(0, Math.min(material.capacityMb(), amount));
            if (amount <= 0) {
                container.removeTagKey(TAG_FLUID_AMOUNT);
                return;
            }
            if (amount == material.capacityMb()) {
                container.removeTagKey(TAG_FLUID_AMOUNT);
            } else {
                container.getOrCreateTag().putInt(TAG_FLUID_AMOUNT, amount);
            }
        }

        private static Fluid fluidFor(IndustrialFluid fluid) {
            return ModFluids.FLUID_SETS.get(fluid.id()).source.get();
        }

        private static @Nullable IndustrialFluid industrialFluidFor(Fluid fluid) {
            if (fluid.isSame(Fluids.WATER)) {
                return IndustrialFluid.FLUIDS.stream()
                        .filter(candidate -> candidate.id().equals("distilled_water"))
                        .findFirst()
                        .orElse(null);
            }
            for (IndustrialFluid candidate : IndustrialFluid.FLUIDS) {
                ModFluids.FluidSet set = ModFluids.FLUID_SETS.get(candidate.id());
                if (set != null && (fluid.isSame(set.source.get()) || fluid.isSame(set.flowing.get()))) {
                    return candidate;
                }
            }
            return null;
        }
    }
}
