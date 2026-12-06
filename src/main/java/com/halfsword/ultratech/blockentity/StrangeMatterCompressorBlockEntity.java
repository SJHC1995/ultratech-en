package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class StrangeMatterCompressorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int INPUT_FE = 2_000;
    private static final int CYCLE_TICKS = 1_200;
    private int activeTicks;
    private int pressureGpa;

    public StrangeMatterCompressorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STRANGE_MATTER_COMPRESSOR.get(), pos, state, machine("strange_matter_compressor"),
                0, stack -> false, 1, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(EndgameMachineItemAccess.precision("compressed_state_alloy"));
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (activeTicks <= 0 && itemHandler().getStackInSlot(0).is(EndgameMachineItemAccess.precision("compressed_state_alloy"))) {
            itemHandler().extractItem(0, 1, false);
            activeTicks = CYCLE_TICKS;
        }
        boolean powered = activeTicks > 0 && consumeExternalEnergy(level, pos, INPUT_FE);
        if (!powered) {
            pressureGpa = Math.max(0, pressureGpa - 2);
            return ElectricTickResult.stopped(pressureGpa, pressureGpa * 8 / 10, activeTicks > 0 ? 1 : 0);
        }
        activeTicks--;
        pressureGpa = Math.min(160, pressureGpa + 1);
        int degree = Math.min(100, pressureGpa * 100 / 140);
        int output = scaledEndgameOutput(30_000, pressureGpa > 100 ? 1 : 0);
        return new ElectricTickResult(true, output, pressureGpa, degree, pressureGpa > 100 ? 1 : 0);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("strange_active_ticks", activeTicks);
        tag.putInt("strange_pressure_gpa", pressureGpa);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        activeTicks = Math.max(0, Math.min(CYCLE_TICKS, tag.getInt("strange_active_ticks")));
        pressureGpa = Math.max(0, Math.min(160, tag.getInt("strange_pressure_gpa")));
    }
}
