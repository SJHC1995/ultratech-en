package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class SingularityGeneratorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int INPUT_FE = 3_500;
    private static final int SHARD_LIFETIME = 12_000;
    private int shardTicks;
    private int spinPercent;

    public SingularityGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SINGULARITY_GENERATOR.get(), pos, state, machine("singularity_generator"),
                0, stack -> false, 2, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return switch (slot) {
            case 0 -> stack.is(EndgameMachineItemAccess.chemicalCrystal("singularity_shard"));
            case 1 -> stack.is(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("superconducting_magnet").get());
            default -> false;
        };
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        boolean stabilized = itemHandler().getStackInSlot(1)
                .is(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("superconducting_magnet").get());
        if (shardTicks <= 0 && stabilized
                && itemHandler().getStackInSlot(0).is(EndgameMachineItemAccess.chemicalCrystal("singularity_shard"))) {
            itemHandler().extractItem(0, 1, false);
            shardTicks = SHARD_LIFETIME;
        }
        boolean deepBedrock = pos.getY() < 10;
        boolean powered = shardTicks > 0 && stabilized && deepBedrock && consumeExternalEnergy(level, pos, INPUT_FE);
        if (!powered) {
            spinPercent = Math.max(0, spinPercent - 2);
            return ElectricTickResult.stopped(150 + spinPercent * 8, spinPercent, deepBedrock ? 1 : 0);
        }
        shardTicks--;
        spinPercent = Math.min(100, spinPercent + 1);
        int horizonTemperature = 150 + spinPercent * 8;
        return new ElectricTickResult(true, scaledEndgameOutput(110_000, spinPercent / 20),
                horizonTemperature, spinPercent, 1);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("singularity_shard_ticks", shardTicks);
        tag.putInt("singularity_spin_percent", spinPercent);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        shardTicks = Math.max(0, Math.min(SHARD_LIFETIME, tag.getInt("singularity_shard_ticks")));
        spinPercent = Math.max(0, Math.min(100, tag.getInt("singularity_spin_percent")));
    }
}
