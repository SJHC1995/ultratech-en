package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.PneumaticPipeSpec;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PneumaticPipeBlockEntity extends BlockEntity implements SideModeBlockEntity {
    private final PneumaticPipeSpec spec;
    private final FluidTank tank;
    private final int[] sideModes = new int[Direction.values().length];
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.empty();
    private int lastTransfer;

    public PneumaticPipeBlockEntity(BlockPos pos, BlockState state, PneumaticPipeSpec spec) {
        super(ModBlockEntities.PNEUMATIC_PIPE.get(), pos, state);
        this.spec = spec;
        this.tank = new FluidTank(spec.capacity(), PneumaticPipeBlockEntity::isCompressedAir) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
        for (Direction direction : Direction.values()) {
            sideModes[direction.ordinal()] = MODE_BOTH;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PneumaticPipeBlockEntity pipe) {
        pipe.transfer(level);
    }

    public int lastTransfer() {
        return lastTransfer;
    }

    private void transfer(Level level) {
        int moved = pull(level, spec.transferRate());
        moved += push(level, Math.max(0, spec.transferRate() - moved));
        lastTransfer = moved;
        if (moved > 0) {
            setChanged(level, worldPosition, getBlockState());
        }
    }

    private int pull(Level level, int budget) {
        int moved = 0;
        for (Direction direction : Direction.values()) {
            if (moved >= budget || !canSideInput(direction) || tank.getSpace() <= 0) {
                continue;
            }
            BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(direction));
            IFluidHandler source = neighbor == null ? null
                    : neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
            if (source == null) {
                continue;
            }
            FluidStack offered = source.drain(budget - moved, IFluidHandler.FluidAction.SIMULATE);
            if (!isCompressedAir(offered)) {
                continue;
            }
            int accepted = tank.fill(offered, IFluidHandler.FluidAction.SIMULATE);
            if (accepted > 0) {
                moved += tank.fill(source.drain(accepted, IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE);
            }
        }
        return moved;
    }

    private int push(Level level, int budget) {
        int moved = 0;
        for (Direction direction : Direction.values()) {
            if (moved >= budget || !canSideOutput(direction) || tank.getFluid().isEmpty()) {
                continue;
            }
            BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(direction));
            IFluidHandler target = neighbor == null ? null
                    : neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
            if (target == null) {
                continue;
            }
            FluidStack offered = tank.drain(budget - moved, IFluidHandler.FluidAction.SIMULATE);
            int accepted = target.fill(offered, IFluidHandler.FluidAction.SIMULATE);
            if (accepted > 0) {
                FluidStack sent = tank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                moved += target.fill(sent, IFluidHandler.FluidAction.EXECUTE);
            }
        }
        return moved;
    }

    private static boolean isCompressedAir(FluidStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation key = ForgeRegistries.FLUIDS.getKey(stack.getFluid());
        return key != null && key.getNamespace().equals("ultratech")
                && (key.getPath().equals("compressed_air") || key.getPath().startsWith("pneumatic_"));
    }

    @Override
    public int getSideMode(Direction direction) {
        return sideModes[direction.ordinal()];
    }

    @Override
    public void setSideMode(Direction direction, int mode) {
        sideModes[direction.ordinal()] = SideModeBlockEntity.clampMode(mode);
        setChanged();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        fluidCapability = LazyOptional.of(() -> tank);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCapability.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        return capability == ForgeCapabilities.FLUID_HANDLER ? fluidCapability.cast() : super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("fluid", tank.writeToNBT(new CompoundTag()));
        tag.putIntArray("side_modes", sideModes);
        tag.putInt("last_transfer", lastTransfer);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag.getCompound("fluid"));
        int[] stored = tag.getIntArray("side_modes");
        for (int index = 0; index < Math.min(stored.length, sideModes.length); index++) {
            sideModes[index] = SideModeBlockEntity.clampMode(stored[index]);
        }
        lastTransfer = tag.getInt("last_transfer");
    }
}
