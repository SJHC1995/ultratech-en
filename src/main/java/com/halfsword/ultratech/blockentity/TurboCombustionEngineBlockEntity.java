package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public final class TurboCombustionEngineBlockEntity extends AbstractMachineBlockEntity {
    private static final int DIESEL_PER_TICK = 60;
    private static final double BASE_OUTPUT_SU = 520.0D;

    public TurboCombustionEngineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TURBO_COMBUSTION_ENGINE.get(), pos, state, machine("turbo_combustion_engine"), 10_000,
                stack -> acceptsFluid(stack, "petroleum_diesel", "palm_biodiesel"));
    }

    @Override
    protected MachineTickResult runMachine(Level level, BlockPos pos, BlockState state) {
        int pressure = compressedAirPressure(level, pos);
        boolean hasDiesel = hasAnyFluid(DIESEL_PER_TICK, "petroleum_diesel", "palm_biodiesel");
        if (!hasDiesel || pressure <= 0) {
            return MachineTickResult.stopped(pressure, hasDiesel ? 1 : 0, 0);
        }
        consumeFluid(DIESEL_PER_TICK);
        return new MachineTickResult(true, outputMilliSu(BASE_OUTPUT_SU), pressure, 1, 0);
    }

    private int compressedAirPressure(Level level, BlockPos pos) {
        int stored = 0;
        int capacity = 0;
        for (Direction direction : Direction.values()) {
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor == null) {
                continue;
            }
            var optional = neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite());
            if (!optional.isPresent()) {
                continue;
            }
            IFluidHandler handler = optional.orElseThrow(IllegalStateException::new);
            for (int tank = 0; tank < handler.getTanks(); tank++) {
                FluidStack stack = handler.getFluidInTank(tank);
                if (isFluid(stack.getFluid(), "compressed_air")) {
                    stored += stack.getAmount();
                    capacity += Math.max(1, handler.getTankCapacity(tank));
                }
            }
        }
        return capacity == 0 ? 0 : Math.min(100, stored * 100 / capacity);
    }
}
