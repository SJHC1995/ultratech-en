package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class CasimirExtractorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int INPUT_FE = 2_000;
    private static final int PLATE_LIFETIME = 6_000;
    private int plateTicks;
    private int vacuumLevel;

    public CasimirExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CASIMIR_EXTRACTOR.get(), pos, state, machine("casimir_extractor"),
                0, stack -> false, 1, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(EndgameMachineItemAccess.precision("nanoimprint_template"));
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (plateTicks <= 0 && itemHandler().getStackInSlot(0).is(EndgameMachineItemAccess.precision("nanoimprint_template"))) {
            itemHandler().extractItem(0, 1, false);
            plateTicks = PLATE_LIFETIME;
        }
        boolean powered = plateTicks > 0 && consumeExternalEnergy(level, pos, INPUT_FE);
        if (!powered) {
            vacuumLevel = Math.max(0, vacuumLevel - 1);
            return ElectricTickResult.stopped(vacuumLevel, plateTicks * 100 / PLATE_LIFETIME, plateTicks > 0 ? 1 : 0);
        }
        plateTicks--;
        vacuumLevel = Math.min(100, vacuumLevel + 1);
        return new ElectricTickResult(true, scaledEndgameOutput(76_000, vacuumLevel / 25),
                vacuumLevel, plateTicks * 100 / PLATE_LIFETIME, 1);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("casimir_plate_ticks", plateTicks);
        tag.putInt("casimir_vacuum_level", vacuumLevel);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        plateTicks = Math.max(0, Math.min(PLATE_LIFETIME, tag.getInt("casimir_plate_ticks")));
        vacuumLevel = Math.max(0, Math.min(100, tag.getInt("casimir_vacuum_level")));
    }
}
