package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class LaserFusionChamberBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int INPUT_FE = 3_000;
    private static final int TARGET_CYCLE_TICKS = 600;
    private static final int BASE_OUTPUT_FE = 18_000;
    private int targetTicks;

    public LaserFusionChamberBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LASER_FUSION_CHAMBER.get(), pos, state, machine("laser_fusion_chamber"), 0,
                stack -> false, 1, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(EndgameMachineItemAccess.precision("molecular_precision_structure"));
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (targetTicks <= 0 && itemHandler().getStackInSlot(0).is(EndgameMachineItemAccess.precision("molecular_precision_structure"))) {
            itemHandler().extractItem(0, 1, false);
            targetTicks = TARGET_CYCLE_TICKS;
        }
        if (targetTicks <= 0 || !consumeExternalEnergy(level, pos, INPUT_FE)) {
            return ElectricTickResult.stopped(0, availableTargetCount(), 0);
        }

        int phase = TARGET_CYCLE_TICKS - targetTicks;
        targetTicks--;
        if (phase < 30) {
            return new ElectricTickResult(true, scaledEndgameOutput(BASE_OUTPUT_FE, 20),
                    1_200, availableTargetCount(), 2);
        }
        if (phase < 90) {
            return new ElectricTickResult(true, BASE_OUTPUT_FE / 2,
                    250, availableTargetCount(), 1);
        }
        return new ElectricTickResult(true, BASE_OUTPUT_FE,
                600, availableTargetCount(), 0);
    }

    private int availableTargetCount() {
        return itemHandler().getStackInSlot(0).getCount() + (targetTicks > 0 ? 1 : 0);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("laser_target_ticks", targetTicks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        targetTicks = Math.max(0, Math.min(TARGET_CYCLE_TICKS, tag.getInt("laser_target_ticks")));
    }
}
