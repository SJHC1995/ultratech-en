package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.menu.CeresMiningOutpostMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.world.UltraTechDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

public class CeresMiningOutpostBlockEntity extends BlockEntity implements MenuProvider {
    private static final int WATER_CAPACITY = 8_000;
    private static final int WATER_PER_TICK = 10;
    private final FluidTank tank = new FluidTank(WATER_CAPACITY, stack -> stack.getFluid() == Fluids.WATER);
    private LazyOptional<IFluidHandler> lazyFluid = LazyOptional.empty();
    private int status;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> tank.getFluidAmount();
                case 1 -> tank.getCapacity();
                case 2 -> status;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public CeresMiningOutpostBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CERES_MINING_OUTPOST.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CeresMiningOutpostBlockEntity outpost) {
        if (!level.dimension().equals(UltraTechDimensions.CERES)) {
            outpost.status = 2;
            return;
        }
        int filled = outpost.tank.fill(new FluidStack(Fluids.WATER, WATER_PER_TICK), IFluidHandler.FluidAction.EXECUTE);
        outpost.status = filled > 0 ? 1 : 3;
        setChanged(level, pos, state);
    }

    public ContainerData data() {
        return data;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyFluid = LazyOptional.of(() -> tank);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyFluid.invalidate();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return lazyFluid.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("tank", tank.writeToNBT(new CompoundTag()));
        tag.putInt("status", status);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag.getCompound("tank"));
        status = tag.getInt("status");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.ceres_mining_outpost");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CeresMiningOutpostMenu(containerId, playerInventory, this);
    }
}
