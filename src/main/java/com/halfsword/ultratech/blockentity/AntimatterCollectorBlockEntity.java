package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class AntimatterCollectorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int INPUT_FE = 3_000;
    private static final int CYCLE_TICKS = 2_400;
    private int activeTicks;
    private int containment = 100;
    private boolean containmentFailure;

    public AntimatterCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANTIMATTER_COLLECTOR.get(), pos, state, machine("antimatter_collector"),
                0, stack -> false, 2, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return switch (slot) {
            case 0 -> stack.is(EndgameMachineItemAccess.chemicalCrystal("antimatter_particle"));
            case 1 -> stack.is(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("magnetic_confinement_bottle").get());
            default -> false;
        };
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (containmentFailure) {
            return ElectricTickResult.stopped(containment, 0, 2);
        }
        boolean hasContainmentBottle = itemHandler().getStackInSlot(1)
                .is(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("magnetic_confinement_bottle").get());
        if (activeTicks <= 0 && hasContainmentBottle
                && itemHandler().getStackInSlot(0).is(EndgameMachineItemAccess.chemicalCrystal("antimatter_particle"))) {
            itemHandler().extractItem(0, 1, false);
            activeTicks = CYCLE_TICKS;
        }
        boolean powered = activeTicks > 0 && hasContainmentBottle && consumeExternalEnergy(level, pos, INPUT_FE);
        if (activeTicks > 0 && !powered) {
            containment = Math.max(0, containment - 8);
        } else if (powered) {
            containment = Math.min(100, containment + 3);
            activeTicks--;
        }
        if (activeTicks > 0 && containment < 90 && level.random.nextFloat() < 0.05F) {
            containmentFailure = true;
            level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    8.0F, Level.ExplosionInteraction.BLOCK);
            return ElectricTickResult.stopped(containment, activeTicks * 100 / CYCLE_TICKS, 2);
        }
        int stored = activeTicks * 100 / CYCLE_TICKS;
        return powered
                ? new ElectricTickResult(true, scaledEndgameOutput(62_000, containment >= 98 ? 2 : 0),
                containment, stored, 1)
                : ElectricTickResult.stopped(containment, stored, activeTicks > 0 ? 1 : 0);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("antimatter_active_ticks", activeTicks);
        tag.putInt("antimatter_containment", containment);
        tag.putBoolean("antimatter_failure", containmentFailure);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        activeTicks = Math.max(0, Math.min(CYCLE_TICKS, tag.getInt("antimatter_active_ticks")));
        containment = Math.max(0, Math.min(100, tag.getInt("antimatter_containment")));
        containmentFailure = tag.getBoolean("antimatter_failure");
    }
}
