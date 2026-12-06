package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.energy.CapabilityBigEnergy;
import com.halfsword.ultratech.api.energy.IBigEnergyStorage;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;

public class CreativeEnergyCoreBlockEntity extends BlockEntity {
    public static final BigInteger PER_SIDE_OUTPUT = new BigInteger("2100000000000000000000000");
    public static final int FORGE_PER_SIDE_OUTPUT = Integer.MAX_VALUE;
    private static final BigInteger CREATIVE_RESERVE = BigInteger.TEN.pow(100);
    private final InfiniteEnergyStorage energyStorage = new InfiniteEnergyStorage();
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private LazyOptional<IBigEnergyStorage> lazyBigEnergy = LazyOptional.empty();
    private BigInteger lastOutputPerTick = BigInteger.ZERO;

    public CreativeEnergyCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CREATIVE_ENERGY_CORE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CreativeEnergyCoreBlockEntity core) {
        BigInteger moved = BigInteger.ZERO;
        for (Direction direction : Direction.values()) {
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor == null) {
                continue;
            }
            BigInteger bigMoved = neighbor.getCapability(CapabilityBigEnergy.BIG_ENERGY, direction.getOpposite())
                    .map(storage -> storage.receiveEnergy(PER_SIDE_OUTPUT, false))
                    .orElse(BigInteger.ZERO);
            if (bigMoved.signum() > 0) {
                moved = moved.add(bigMoved);
                continue;
            }
            int forgeMoved = neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite())
                    .map(storage -> storage.receiveEnergy(FORGE_PER_SIDE_OUTPUT, false))
                    .orElse(0);
            moved = moved.add(BigInteger.valueOf(forgeMoved));
        }
        core.lastOutputPerTick = moved;
        setChanged(level, pos, state);
    }

    public BigInteger lastOutputPerTick() {
        return lastOutputPerTick;
    }

    public static String formatFe(long value) {
        return formatFe(BigInteger.valueOf(value));
    }

    public static String formatFe(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return "0";
        }
        BigInteger thousand = BigInteger.valueOf(1000L);
        String[] suffixes = {"", "K", "M", "B", "T", "P", "E", "Z", "Y", "R", "Q"};
        int group = 0;
        BigInteger divisor = BigInteger.ONE;
        while (value.compareTo(divisor.multiply(thousand)) >= 0 && group < suffixes.length - 1) {
            divisor = divisor.multiply(thousand);
            group++;
        }
        if (group == 0) {
            return value.toString();
        }
        BigInteger tenths = value.multiply(BigInteger.TEN).divide(divisor);
        BigInteger whole = tenths.divide(BigInteger.TEN);
        BigInteger decimal = tenths.remainder(BigInteger.TEN);
        if (decimal.signum() == 0 || whole.compareTo(BigInteger.valueOf(100L)) >= 0) {
            return whole + suffixes[group];
        }
        return whole + "." + decimal + suffixes[group];
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyEnergy = LazyOptional.of(() -> energyStorage);
        lazyBigEnergy = LazyOptional.of(() -> energyStorage);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
        lazyBigEnergy.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            return lazyEnergy.cast();
        }
        if (capability == CapabilityBigEnergy.BIG_ENERGY) {
            return lazyBigEnergy.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("last_output_per_tick_big", lastOutputPerTick.toString());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("last_output_per_tick_big", net.minecraft.nbt.Tag.TAG_STRING)) {
            lastOutputPerTick = parseBigInteger(tag.getString("last_output_per_tick_big"));
        } else {
            lastOutputPerTick = BigInteger.valueOf(tag.getLong("last_output_per_tick"));
        }
    }

    private static BigInteger parseBigInteger(String value) {
        try {
            return new BigInteger(value == null || value.isBlank() ? "0" : value);
        } catch (NumberFormatException ignored) {
            return BigInteger.ZERO;
        }
    }

    private static class InfiniteEnergyStorage implements IEnergyStorage, IBigEnergyStorage {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            return 0;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return Math.max(0, maxExtract);
        }

        @Override
        public int getEnergyStored() {
            return Integer.MAX_VALUE;
        }

        @Override
        public int getMaxEnergyStored() {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public boolean canReceive() {
            return false;
        }

        @Override
        public BigInteger receiveEnergy(BigInteger maxReceive, boolean simulate) {
            return BigInteger.ZERO;
        }

        @Override
        public BigInteger extractEnergy(BigInteger maxExtract, boolean simulate) {
            return maxExtract == null || maxExtract.signum() <= 0 ? BigInteger.ZERO : maxExtract;
        }

        @Override
        public BigInteger getEnergyStoredBig() {
            return CREATIVE_RESERVE;
        }

        @Override
        public BigInteger getMaxEnergyStoredBig() {
            return CREATIVE_RESERVE;
        }

        @Override
        public boolean canExtractBig() {
            return true;
        }

        @Override
        public boolean canReceiveBig() {
            return false;
        }
    }
}
