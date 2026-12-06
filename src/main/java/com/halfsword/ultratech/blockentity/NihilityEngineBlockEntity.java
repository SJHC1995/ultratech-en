package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class NihilityEngineBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int INPUT_FE = 5_000;
    private static final int ALLOY_LIFETIME = 900;
    private int alloyTicks;
    private int nihilityLevel;

    public NihilityEngineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NIHILITY_ENGINE.get(), pos, state, machine("nihility_engine"), 0, stack -> false, 1, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(EndgameMachineItemAccess.alloyIngot("nihility_alloy"));
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (alloyTicks <= 0 && itemHandler().getStackInSlot(0).is(EndgameMachineItemAccess.alloyIngot("nihility_alloy"))) {
            itemHandler().extractItem(0, 1, false);
            alloyTicks = ALLOY_LIFETIME;
        }
        boolean powered = alloyTicks > 0 && consumeExternalEnergy(level, pos, INPUT_FE);
        if (!powered) {
            nihilityLevel = Math.max(0, nihilityLevel - 2);
            return ElectricTickResult.stopped(nihilityLevel, nihilityLevel, 0);
        }
        alloyTicks--;
        nihilityLevel = Math.min(100, nihilityLevel + 2);
        int stability = Math.max(0, 100 - nihilityLevel / 4);
        return new ElectricTickResult(true, scaledEndgameOutput(260_000, nihilityLevel / 20),
                nihilityLevel, stability, 1);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("nihility_engine_alloy_ticks", alloyTicks);
        tag.putInt("nihility_engine_level", nihilityLevel);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        alloyTicks = Math.max(0, Math.min(ALLOY_LIFETIME, tag.getInt("nihility_engine_alloy_ticks")));
        nihilityLevel = Math.max(0, Math.min(100, tag.getInt("nihility_engine_level")));
    }
}
