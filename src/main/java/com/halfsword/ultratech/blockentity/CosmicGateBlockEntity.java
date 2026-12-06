package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class CosmicGateBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int INPUT_FE = 4_000;
    private static final int ALLOY_LIFETIME = 1_200;
    private int alloyTicks;
    private int warpPercent;
    private int finalProject;

    public CosmicGateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COSMIC_GATE.get(), pos, state, machine("cosmic_gate"), 0, stack -> false, 1, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && (stack.is(EndgameMachineItemAccess.alloyIngot("cosmic_alloy")) || finalProjectIndex(stack) > 0);
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (alloyTicks <= 0) {
            ItemStack input = itemHandler().getStackInSlot(0);
            int project = finalProjectIndex(input);
            if (input.is(EndgameMachineItemAccess.alloyIngot("cosmic_alloy"))) {
                itemHandler().extractItem(0, 1, false);
                alloyTicks = ALLOY_LIFETIME;
                finalProject = 0;
            } else if (project > 0) {
                itemHandler().extractItem(0, 1, false);
                alloyTicks = ALLOY_LIFETIME * 2;
                finalProject = project;
            }
        }
        boolean powered = alloyTicks > 0 && consumeExternalEnergy(level, pos, INPUT_FE);
        if (!powered) {
            warpPercent = Math.max(0, warpPercent - 2);
            return ElectricTickResult.stopped(warpPercent, Math.max(0, 100 - warpPercent / 2), 0);
        }
        alloyTicks--;
        warpPercent = Math.min(100, warpPercent + 1);
        int stability = Math.max(0, 100 - warpPercent / 2);
        int projectBoost = finalProject == 0 ? 0 : finalProject;
        return new ElectricTickResult(true, scaledEndgameOutput(190_000, warpPercent / 20 + projectBoost),
                warpPercent, stability, finalProject);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("cosmic_gate_alloy_ticks", alloyTicks);
        tag.putInt("cosmic_gate_warp", warpPercent);
        tag.putInt("cosmic_gate_project", finalProject);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        alloyTicks = Math.max(0, Math.min(ALLOY_LIFETIME * 2, tag.getInt("cosmic_gate_alloy_ticks")));
        warpPercent = Math.max(0, Math.min(100, tag.getInt("cosmic_gate_warp")));
        finalProject = Math.max(0, Math.min(4, tag.getInt("cosmic_gate_project")));
    }

    private static int finalProjectIndex(ItemStack stack) {
        Item item = stack.getItem();
        if (item == ModItems.COSMIC_MEGAMACHINE_ITEMS.get("stable_wormhole").get()) return 1;
        if (item == ModItems.COSMIC_MEGAMACHINE_ITEMS.get("warp_drive_core").get()) return 2;
        if (item == ModItems.COSMIC_MEGAMACHINE_ITEMS.get("dimension_barrier_projector").get()) return 3;
        if (item == ModItems.COSMIC_MEGAMACHINE_ITEMS.get("universe_reset_device").get()) return 4;
        return 0;
    }
}
