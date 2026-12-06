package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Math;

public final class AcSubstationTowerBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int TRANSFER_FE = 1_500;
    private static final int DELIVERED_FE = 1_380;
    private static final int VOLTAGE_KV = 220;
    private int lastInputFe;

    public AcSubstationTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AC_SUBSTATION_TOWER.get(), pos, state, machine("ac_substation_tower"), 0, stack -> false, 0, true);
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        boolean transformerOnline = hasAdjacentBlock(level, pos, ModBlocks.STAGE_MACHINES.get("dc_converter_station").get());
        lastInputFe = transformerOnline ? pullEnergy(level, pos, Math.max(0, TRANSFER_FE - storedEnergy())) : 0;
        if (!transformerOnline || storedEnergy() < TRANSFER_FE) {
            return ElectricTickResult.stopped(VOLTAGE_KV, lastInputFe, transformerOnline ? 1 : 0);
        }
        consumeStoredEnergy(TRANSFER_FE);
        return new ElectricTickResult(true, DELIVERED_FE, VOLTAGE_KV, TRANSFER_FE, 1);
    }
}
