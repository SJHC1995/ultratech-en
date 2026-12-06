package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class DegenerateMatterGeneratorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int INPUT_FE = 2_500;
    private static final int CYCLE_TICKS = 1_800;
    private int activeTicks;
    private int degeneracy;

    public DegenerateMatterGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEGENERATE_MATTER_GENERATOR.get(), pos, state, machine("degenerate_matter_generator"),
                0, stack -> false, 1, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(EndgameMachineItemAccess.precision("pure_dark_matter"));
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (activeTicks <= 0 && itemHandler().getStackInSlot(0).is(EndgameMachineItemAccess.precision("pure_dark_matter"))) {
            itemHandler().extractItem(0, 1, false);
            activeTicks = CYCLE_TICKS;
        }
        if (activeTicks <= 0 || !consumeExternalEnergy(level, pos, INPUT_FE)) {
            degeneracy = Math.max(0, degeneracy - 1);
            return ElectricTickResult.stopped(degeneracy, degeneracy * 90, activeTicks > 0 ? 1 : 0);
        }
        activeTicks--;
        degeneracy = Math.min(100, degeneracy + 1);
        int flux = degeneracy * 90;
        return new ElectricTickResult(true, scaledEndgameOutput(42_000, degeneracy / 25),
                degeneracy, flux, 1);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("degenerate_active_ticks", activeTicks);
        tag.putInt("degenerate_level", degeneracy);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        activeTicks = Math.max(0, Math.min(CYCLE_TICKS, tag.getInt("degenerate_active_ticks")));
        degeneracy = Math.max(0, Math.min(100, tag.getInt("degenerate_level")));
    }
}
