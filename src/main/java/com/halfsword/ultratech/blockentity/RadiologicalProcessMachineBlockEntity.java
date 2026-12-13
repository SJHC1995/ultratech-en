package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.block.InstrumentedProcessMachineBlock;
import com.halfsword.ultratech.block.CentrifugeBlock;
import net.minecraft.world.phys.AABB;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Nuclear-fuel equipment exposes a deterministic radiation simulation through
 * the shared industrial-process menu status slots. It deliberately models
 * containment state instead of dealing player damage, leaving room for later
 * radiation-suit integration without making normal factory operation lethal.
 */
public final class RadiologicalProcessMachineBlockEntity extends IndustrialProcessMachineBlockEntity {
    private int radiationDose;
    private int containment;
    // Client-only phase in ticks, not saved, sent to the server or inferred from world time.
    private static final int LOOP_TICKS = 40;
    private int rotorPhase;
    private boolean rotating;

    @Override
    public AABB getRenderBoundingBox() {
        return getBlockState().getBlock() instanceof CentrifugeBlock
                ? new AABB(worldPosition, worldPosition.offset(1, 2, 1)) : super.getRenderBoundingBox();
    }

    public void tickRotor(BlockState state) {
        // Commit the last interpolated interval before freezing at its endpoint.
        if (rotating) rotorPhase = (rotorPhase + 1) % LOOP_TICKS;
        rotating = state.getValue(InstrumentedProcessMachineBlock.RUNNING);
    }

    public float rotorAngle(float partialTick) {
        return (rotorPhase + (rotating ? partialTick : 0)) * (360F / LOOP_TICKS);
    }

    public RadiologicalProcessMachineBlockEntity(BlockPos pos, BlockState state, IndustrialProcessMachine machine) {
        super(pos, state, machine, ModBlockEntities.RADIOLOGICAL_PROCESS_MACHINE.get());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RadiologicalProcessMachineBlockEntity machine) {
        machine.updateRadiation();
        IndustrialProcessMachineBlockEntity.serverTick(level, pos, state, machine);
    }

    @Override
    protected int getMachineStatusPrimary() {
        return radiationDose;
    }

    @Override
    protected int getMachineStatusSecondary() {
        return containment;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("radiological_dose", radiationDose);
        tag.putInt("radiological_containment", containment);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        radiationDose = tag.getInt("radiological_dose");
        containment = tag.contains("radiological_containment") ? tag.getInt("radiological_containment") : 100;
    }

    private void updateRadiation() {
        int baseline = switch (getMachine().id()) {
            case "spent_fuel_shear", "spent_fuel_dissolver", "plutonium_extraction_tower" -> 720;
            case "plutonium_conversion_furnace", "plutonium_pellet_press", "mox_fuel_assembly_machine" -> 600;
            case "uranium_gas_centrifuge", "uranium_conversion_furnace" -> 430;
            default -> 240;
        };
        radiationDose = isProcessing() ? baseline : Math.max(0, baseline / 4);
        containment = radiationDose >= 700 ? 92 : radiationDose >= 500 ? 96 : 100;
        setChanged();
    }
}
