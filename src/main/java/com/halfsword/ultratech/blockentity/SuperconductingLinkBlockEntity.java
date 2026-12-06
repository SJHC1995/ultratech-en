package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.SuperconductingLinkBlock;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.superconducting.SuperconductingLinkKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SuperconductingLinkBlockEntity extends BlockEntity {
    public static final int MAX_FIELD = 200_000;
    private final SuperconductingLinkKind kind;
    private final FluidTank cryogenicTank = new FluidTank(16_000, stack ->
            stack.getFluid().isSame(com.halfsword.ultratech.registry.ModFluids.FLUID_SETS.get("liquid_nitrogen").source.get())
                    || stack.getFluid().isSame(com.halfsword.ultratech.registry.ModFluids.FLUID_SETS.get("liquid_helium").source.get()));
    private final ManagedEnergyStorage busbarEnergy = new ManagedEnergyStorage(4_000_000, 131_072, 131_072);
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();
    private int magneticField;

    public SuperconductingLinkBlockEntity(BlockPos pos, BlockState state, SuperconductingLinkKind kind) {
        super(ModBlockEntities.SUPERCONDUCTING_LINK.get(), pos, state);
        this.kind = kind;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SuperconductingLinkBlockEntity link) {
        link.transfer();
    }

    public static int injectField(Level level, BlockPos origin, int amount) {
        SuperconductingLinkBlockEntity conduit = nearestConductor(level, origin, 8);
        if (conduit == null) {
            return 0;
        }
        int accepted = Math.min(amount, MAX_FIELD - conduit.magneticField);
        if (accepted > 0) {
            conduit.magneticField += accepted;
            conduit.markUpdated();
        }
        return accepted;
    }

    public static int drawField(Level level, BlockPos origin, int amount) {
        SuperconductingLinkBlockEntity conduit = nearestConductor(level, origin, 8);
        if (conduit == null) {
            return 0;
        }
        int extracted = Math.min(amount, conduit.magneticField);
        if (extracted > 0) {
            conduit.magneticField -= extracted;
            conduit.markUpdated();
        }
        return extracted;
    }

    public static int fieldNear(Level level, BlockPos origin) {
        SuperconductingLinkBlockEntity conduit = nearestConductor(level, origin, 8);
        return conduit == null ? 0 : conduit.magneticField;
    }

    @Nullable
    private static SuperconductingLinkBlockEntity nearestConductor(Level level, BlockPos origin, int radius) {
        SuperconductingLinkBlockEntity nearest = null;
        int distance = Integer.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -radius, -radius),
                origin.offset(radius, radius, radius))) {
            if (!(level.getBlockEntity(pos) instanceof SuperconductingLinkBlockEntity link)
                    || link.kind != SuperconductingLinkKind.MAGNETIC_FIELD_CONDUCTOR) {
                continue;
            }
            int candidate = pos.distManhattan(origin);
            if (candidate < distance) {
                nearest = link;
                distance = candidate;
            }
        }
        return nearest;
    }

    private void transfer() {
        if (level == null || level.isClientSide) {
            return;
        }
        if (kind == SuperconductingLinkKind.MAGNETIC_FIELD_CONDUCTOR) {
            equalizeField();
            return;
        }
        for (Direction direction : Direction.values()) {
            BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(direction));
            if (neighbor == null) {
                continue;
            }
            if (kind == SuperconductingLinkKind.CRYOGENIC_PIPE) {
                neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite())
                        .ifPresent(this::transferFluid);
            } else {
                neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite())
                        .ifPresent(this::transferEnergy);
            }
        }
    }

    private void equalizeField() {
        if (level == null || magneticField <= 1) {
            return;
        }
        for (Direction direction : Direction.values()) {
            if (level.getBlockEntity(worldPosition.relative(direction)) instanceof SuperconductingLinkBlockEntity neighbor
                    && neighbor.kind == SuperconductingLinkKind.MAGNETIC_FIELD_CONDUCTOR
                    && neighbor.magneticField + 4 < magneticField) {
                int moved = Math.min(128, (magneticField - neighbor.magneticField) / 2);
                magneticField -= moved;
                neighbor.magneticField += moved;
                neighbor.markUpdated();
                markUpdated();
            }
        }
    }

    private void transferFluid(IFluidHandler destination) {
        FluidStack simulated = cryogenicTank.drain(1_000, IFluidHandler.FluidAction.SIMULATE);
        if (!simulated.isEmpty() && destination.fill(simulated, IFluidHandler.FluidAction.SIMULATE) > 0) {
            FluidStack drained = cryogenicTank.drain(simulated, IFluidHandler.FluidAction.EXECUTE);
            destination.fill(drained, IFluidHandler.FluidAction.EXECUTE);
            markUpdated();
        }
    }

    private void transferEnergy(IEnergyStorage destination) {
        int accepted = destination.receiveEnergy(32_768, true);
        if (accepted > 0) {
            destination.receiveEnergy(busbarEnergy.extractEnergy(accepted, false), false);
            markUpdated();
        }
    }

    public int magneticField() {
        return magneticField;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        fluidCapability = LazyOptional.of(() -> cryogenicTank);
        energyCapability = LazyOptional.of(() -> busbarEnergy);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCapability.invalidate();
        energyCapability.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER && kind == SuperconductingLinkKind.CRYOGENIC_PIPE) {
            return fluidCapability.cast();
        }
        if (capability == ForgeCapabilities.ENERGY && kind == SuperconductingLinkKind.SUPERCONDUCTING_BUSBAR) {
            return energyCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("magnetic_field", magneticField);
        tag.put("cryogenic_tank", cryogenicTank.writeToNBT(new CompoundTag()));
        tag.putInt("busbar_energy", busbarEnergy.getEnergyStored());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        magneticField = tag.getInt("magnetic_field");
        cryogenicTank.readFromNBT(tag.getCompound("cryogenic_tank"));
        busbarEnergy.setEnergy(tag.getInt("busbar_energy"));
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
