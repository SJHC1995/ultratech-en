package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.StrainEnergyStorage;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class KineticOutputShaftBlockEntity extends BlockEntity {
    private static final int CAPACITY_MILLI_SU = 128_000;
    private static final int MAX_TRANSFER_MILLI_SU = 128_000;

    private final StrainEnergyStorage strain = new StrainEnergyStorage(CAPACITY_MILLI_SU, MAX_TRANSFER_MILLI_SU, MAX_TRANSFER_MILLI_SU);
    private LazyOptional<com.halfsword.ultratech.api.strain.IStrainEnergyStorage> lazyStrain = LazyOptional.empty();
    private int lastInputMilliSu;
    private int lastOutputMilliSu;

    public KineticOutputShaftBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KINETIC_OUTPUT_SHAFT.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, KineticOutputShaftBlockEntity shaft) {
        shaft.lastInputMilliSu = shaft.strain.getStrainStored();
        shaft.pushStrain(level, pos);
        setChanged(level, pos, state);
    }

    private void pushStrain(Level level, BlockPos pos) {
        int movedTotal = 0;
        for (Direction direction : Direction.values()) {
            if (strain.getStrainStored() <= 0) {
                break;
            }
            BlockEntity target = level.getBlockEntity(pos.relative(direction));
            if (target == null || isRealtimePowerSource(target)) {
                continue;
            }
            int offered = Math.min(MAX_TRANSFER_MILLI_SU - movedTotal, strain.getStrainStored());
            if (offered <= 0) {
                break;
            }
            int moved = target.getCapability(CapabilityStrainEnergy.STRAIN, direction.getOpposite())
                    .map(storage -> storage.canReceive() ? storage.receiveStrain(offered, false) : 0)
                    .orElse(0);
            if (moved > 0) {
                strain.extractInternal(moved);
                movedTotal += moved;
            }
        }
        lastOutputMilliSu = movedTotal;
    }

    public int lastInputMilliSu() {
        return lastInputMilliSu;
    }

    public int lastOutputMilliSu() {
        return lastOutputMilliSu;
    }

    public static boolean isRealtimePowerSource(BlockEntity blockEntity) {
        return blockEntity instanceof AnimalMillBlockEntity
                || blockEntity instanceof WaterWheelBlockEntity
                || blockEntity instanceof WindmillTowerBlockEntity
                || blockEntity instanceof SteamTurbineBlockEntity;
    }

    public static boolean isValidPipeConnectionTarget(BlockEntity blockEntity) {
        return blockEntity instanceof KineticOutputShaftBlockEntity
                || blockEntity instanceof StrainEnergyPipeBlockEntity
                || blockEntity instanceof BasicKineticBufferBlockEntity
                || blockEntity instanceof AdvancedKineticBufferBlockEntity
                || blockEntity instanceof MechanicalGearboxBlockEntity
                || blockEntity instanceof ConduitBundleBlockEntity;
    }

    public static boolean isValidRealtimePushTarget(BlockEntity blockEntity) {
        if (blockEntity instanceof KineticOutputShaftBlockEntity || blockEntity instanceof BasicKineticBufferBlockEntity) {
            return true;
        }
        return blockEntity instanceof AdvancedKineticBufferBlockEntity
                || blockEntity instanceof MechanicalGearboxBlockEntity;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyStrain = LazyOptional.of(() -> strain);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyStrain.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == CapabilityStrainEnergy.STRAIN) {
            return lazyStrain.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("strain", strain.getStrainStored());
        tag.putInt("last_input_milli_su", lastInputMilliSu);
        tag.putInt("last_output_milli_su", lastOutputMilliSu);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        strain.setStrain(tag.getInt("strain"));
        lastInputMilliSu = tag.getInt("last_input_milli_su");
        lastOutputMilliSu = tag.getInt("last_output_milli_su");
    }
}
