package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.CreativeInfiniteFluidTankBlock;
import com.halfsword.ultratech.menu.CreativeInfiniteFluidTankMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CreativeInfiniteFluidTankBlockEntity extends BlockEntity implements MenuProvider {
    private final String fluidId;
    private final Fluid fluid;
    private final InfiniteHandler handler = new InfiniteHandler();
    private LazyOptional<IFluidHandler> cap = LazyOptional.of(() -> handler);

    public CreativeInfiniteFluidTankBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state,
                state.getBlock() instanceof CreativeInfiniteFluidTankBlock block ? block.fluidId() : "water",
                state.getBlock() instanceof CreativeInfiniteFluidTankBlock block ? block.sourceFluid() : Fluids.WATER);
    }

    public CreativeInfiniteFluidTankBlockEntity(BlockPos pos, BlockState state, String fluidId, Fluid fluid) {
        super(ModBlockEntities.CREATIVE_INFINITE_FLUID_TANK.get(), pos, state);
        this.fluidId = fluidId;
        this.fluid = fluid;
    }

    public String fluidId() { return fluidId; }
    public Fluid sourceFluid() { return fluid; }
    public FluidStack displayStack() { return new FluidStack(sourceFluid(), Integer.MAX_VALUE); }

    @Override public Component getDisplayName() { return Component.translatable("container.ultratech.creative_infinite_fluid_tank"); }
    @Nullable @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) { return new CreativeInfiniteFluidTankMenu(id, inv, this); }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable net.minecraft.core.Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) return cap.cast();
        return super.getCapability(capability, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); cap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); cap = LazyOptional.of(() -> handler); }

    private class InfiniteHandler implements IFluidHandler {
        @Override public int getTanks() { return 1; }
        @Override public @NotNull FluidStack getFluidInTank(int tank) { return displayStack(); }
        @Override public int getTankCapacity(int tank) { return Integer.MAX_VALUE; }
        @Override public boolean isFluidValid(int tank, @NotNull FluidStack stack) { return stack.isEmpty() || stack.getFluid().isSame(sourceFluid()); }
        @Override public int fill(FluidStack resource, FluidAction action) { return resource.getFluid().isSame(sourceFluid()) ? resource.getAmount() : 0; }
        @Override public @NotNull FluidStack drain(FluidStack resource, FluidAction action) { return resource.getFluid().isSame(sourceFluid()) ? new FluidStack(sourceFluid(), resource.getAmount()) : FluidStack.EMPTY; }
        @Override public @NotNull FluidStack drain(int maxDrain, FluidAction action) { return new FluidStack(sourceFluid(), Math.max(0, maxDrain)); }
    }
}
