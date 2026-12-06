package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class MuonGeneratorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int HYDROGEN_PER_TICK = 30;
    private static final int INPUT_FE = 1_500;
    private static final int BASE_OUTPUT_FE = 23_000;

    public MuonGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MUON_GENERATOR.get(), pos, state, machine("muon_generator"), 4_200,
                stack -> acceptsFluid(stack, "liquid_hydrogen", "chlor_alkali_hydrogen"), 0, true);
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        int targetCount = countAdjacentBlocks(level, pos, ModBlocks.STAGE_MACHINES.get("proton_accelerator").get());
        boolean fueled = inputTank().getFluidAmount() >= HYDROGEN_PER_TICK;
        if (!fueled || targetCount == 0) {
            return ElectricTickResult.stopped(targetCount * 250, 0, targetCount);
        }
        if (!consumeExternalEnergy(level, pos, INPUT_FE)) {
            return ElectricTickResult.stopped(targetCount * 250, 70, targetCount);
        }
        consumeFluid(HYDROGEN_PER_TICK);
        int flux = targetCount * 250;
        int efficiency = Math.min(100, 72 + targetCount * 8);
        return new ElectricTickResult(true, scaledEndgameOutput(BASE_OUTPUT_FE, targetCount), flux, efficiency, targetCount);
    }
}
