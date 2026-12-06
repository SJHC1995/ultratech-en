package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.IStrainEnergyStorage;
import com.halfsword.ultratech.block.AdvancedKineticBufferBlock;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.menu.AdvancedKineticBufferMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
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
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class AdvancedKineticBufferBlockEntity extends BlockEntity implements MenuProvider {
    public static final int MODE_DISABLED = 0;
    public static final int MODE_INPUT = 1;
    public static final int MODE_OUTPUT = 2;
    public static final int MODE_BOTH = 3;
    private static final int DATA_COUNT = 11;

    private final BufferEndpoint[] endpoints = new BufferEndpoint[Direction.values().length];
    private final Map<Direction, LazyOptional<IStrainEnergyStorage>> sideCaps = new EnumMap<>(Direction.class);
    private final int[] sideModes = new int[Direction.values().length];
    private int storedMilliSu;
    private int inputMilliSu;
    private int outputMilliSu;
    private int inputMask;
    private int outputMask;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> storedMilliSu / 1000;
                case 1 -> capacityMilliSu() / 1000;
                case 2 -> inputMilliSu;
                case 3 -> outputMilliSu;
                case 4, 5, 6, 7, 8, 9 -> sideModes[index - 4];
                case 10 -> isFull() ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index >= 4 && index <= 9) {
                sideModes[index - 4] = clampMode(value);
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public AdvancedKineticBufferBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ADVANCED_KINETIC_BUFFER.get(), pos, state);
        for (Direction direction : Direction.values()) {
            sideModes[direction.ordinal()] = MODE_BOTH;
            endpoints[direction.ordinal()] = new BufferEndpoint(direction);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AdvancedKineticBufferBlockEntity buffer) {
        buffer.tickServer(level, pos, state);
    }

    private void tickServer(Level level, BlockPos pos, BlockState state) {
        inputMilliSu = 0;
        outputMilliSu = 0;
        inputMask = 0;
        outputMask = 0;
        pushOutput(level, pos);
        boolean charging = inputMilliSu > 0 || storedMilliSu > 0 && outputMilliSu == 0 && !isFull();
        boolean discharging = outputMilliSu > 0;
        if (state.hasProperty(AdvancedKineticBufferBlock.CHARGING)) {
            BlockState newState = state.setValue(AdvancedKineticBufferBlock.CHARGING, charging)
                    .setValue(AdvancedKineticBufferBlock.DISCHARGING, discharging);
            if (newState != state) {
                level.setBlock(pos, newState, 3);
            }
        }
        setChanged(level, pos, state);
    }

    private void pushOutput(Level level, BlockPos pos) {
        int remaining = Math.min(storedMilliSu, UltraTechConfig.ADVANCED_KINETIC_BUFFER_MAX_OUTPUT_SU.get() * 1000);
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) break;
            if (!canSideOutput(direction)) continue;
            BlockEntity target = level.getBlockEntity(pos.relative(direction));
            if (target == null) continue;
            int offered = remaining;
            int moved = target.getCapability(CapabilityStrainEnergy.STRAIN, direction.getOpposite())
                    .map(storage -> storage.canReceive() ? storage.receiveStrain(offered, false) : 0)
                    .orElse(0);
            if (moved > 0) {
                storedMilliSu -= moved;
                outputMilliSu += moved;
                outputMask |= 1 << direction.ordinal();
                remaining -= moved;
            }
        }
    }

    public void handleMenuButton(int buttonId) {
        if (buttonId >= 0 && buttonId < 6) {
            cycleSideMode(Direction.values()[buttonId]);
        }
    }

    private void cycleSideMode(Direction direction) {
        sideModes[direction.ordinal()] = switch (sideModes[direction.ordinal()]) {
            case MODE_BOTH -> MODE_INPUT;
            case MODE_INPUT -> MODE_OUTPUT;
            case MODE_OUTPUT -> MODE_DISABLED;
            default -> MODE_BOTH;
        };
        setChanged();
    }

    private boolean canSideInput(Direction side) {
        int mode = sideModes[side.ordinal()];
        return mode == MODE_INPUT || mode == MODE_BOTH;
    }

    private boolean canSideOutput(Direction side) {
        int mode = sideModes[side.ordinal()];
        return mode == MODE_OUTPUT || mode == MODE_BOTH;
    }

    private static int clampMode(int value) {
        return Math.max(MODE_DISABLED, Math.min(MODE_BOTH, value));
    }

    private int capacityMilliSu() {
        return UltraTechConfig.ADVANCED_KINETIC_BUFFER_CAPACITY_SU.get() * 1000;
    }

    private boolean isFull() {
        return storedMilliSu >= capacityMilliSu();
    }

    public ContainerData getBufferData() {
        return data;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.advanced_kinetic_buffer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AdvancedKineticBufferMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        for (Direction direction : Direction.values()) {
            sideCaps.put(direction, LazyOptional.of(() -> endpoints[direction.ordinal()]));
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        sideCaps.values().forEach(LazyOptional::invalidate);
        sideCaps.clear();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == CapabilityStrainEnergy.STRAIN) {
            Direction actualSide = side == null ? Direction.NORTH : side;
            return sideCaps.computeIfAbsent(actualSide, direction -> LazyOptional.of(() -> endpoints[direction.ordinal()])).cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("stored_milli_su", storedMilliSu);
        tag.putIntArray("side_modes", sideModes);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        storedMilliSu = Math.max(0, Math.min(capacityMilliSu(), tag.getInt("stored_milli_su")));
        if (tag.contains("side_modes")) {
            int[] modes = tag.getIntArray("side_modes");
            for (int i = 0; i < Math.min(sideModes.length, modes.length); i++) {
                sideModes[i] = clampMode(modes[i]);
            }
        }
    }

    private class BufferEndpoint implements IStrainEnergyStorage {
        private final Direction side;

        private BufferEndpoint(Direction side) {
            this.side = side;
        }

        @Override
        public int receiveStrain(int maxReceive, boolean simulate) {
            if (!canSideInput(side) || maxReceive <= 0) {
                return 0;
            }
            int accepted = Math.min(Math.max(0, capacityMilliSu() - storedMilliSu), maxReceive);
            if (!simulate && accepted > 0) {
                storedMilliSu += accepted;
                inputMilliSu += accepted;
                inputMask |= 1 << side.ordinal();
            }
            return accepted;
        }

        @Override
        public int extractStrain(int maxExtract, boolean simulate) {
            if (!canSideOutput(side) || maxExtract <= 0) {
                return 0;
            }
            int extracted = Math.min(storedMilliSu, Math.min(maxExtract, UltraTechConfig.ADVANCED_KINETIC_BUFFER_MAX_OUTPUT_SU.get() * 1000));
            if (!simulate && extracted > 0) {
                storedMilliSu -= extracted;
                outputMilliSu += extracted;
                outputMask |= 1 << side.ordinal();
            }
            return extracted;
        }

        @Override
        public int getStrainStored() {
            return storedMilliSu;
        }

        @Override
        public int getMaxStrainStored() {
            return capacityMilliSu();
        }

        @Override
        public boolean canReceive() {
            return canSideInput(side);
        }

        @Override
        public boolean canExtract() {
            return canSideOutput(side);
        }
    }
}
