package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class VoidEnergySiphonBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int INPUT_FE = 2_000;
    private static final int CRYSTAL_LIFETIME = 600;
    private int crystalTicks;
    private int stability;

    public VoidEnergySiphonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VOID_ENERGY_SIPHON.get(), pos, state, machine("void_energy_siphon"),
                0, stack -> false, 1, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(EndgameMachineItemAccess.chemicalCrystal("void_essence"));
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (crystalTicks <= 0 && itemHandler().getStackInSlot(0).is(EndgameMachineItemAccess.chemicalCrystal("void_essence"))) {
            itemHandler().extractItem(0, 1, false);
            crystalTicks = CRYSTAL_LIFETIME;
        }
        boolean powered = crystalTicks > 0 && consumeExternalEnergy(level, pos, INPUT_FE);
        if (!powered) {
            stability = Math.max(0, stability - 3);
            return ElectricTickResult.stopped(stability, crystalTicks * 100 / CRYSTAL_LIFETIME, 0);
        }
        crystalTicks--;
        stability = Math.min(100, stability + 2);
        return new ElectricTickResult(true, scaledEndgameOutput(140_000, stability / 20),
                stability, crystalTicks * 100 / CRYSTAL_LIFETIME, 1);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("void_siphon_crystal_ticks", crystalTicks);
        tag.putInt("void_siphon_stability", stability);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        crystalTicks = Math.max(0, Math.min(CRYSTAL_LIFETIME, tag.getInt("void_siphon_crystal_ticks")));
        stability = Math.max(0, Math.min(100, tag.getInt("void_siphon_stability")));
    }
}
