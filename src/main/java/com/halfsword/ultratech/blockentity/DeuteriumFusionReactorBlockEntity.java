package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class DeuteriumFusionReactorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int DEUTERIUM_PER_TICK = 30;
    private static final int PREHEAT_TICKS = 300;
    private static final int PREHEAT_FE_PER_TICK = 1_000;
    private static final int IGNITION_FE = 100_000;
    private static final int BASE_OUTPUT_FE = 6_200;
    private int preheatTicks;
    private int plasmaTemperatureMc;
    private boolean ignited;

    public DeuteriumFusionReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEUTERIUM_FUSION_REACTOR.get(), pos, state, machine("deuterium_fusion_reactor"), 4_200,
                stack -> acceptsFluid(stack, "fusion_deuterium_gas", "deuterium_tritium_mix", "dt_fuel"), 0, true);
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        boolean fueled = hasAnyFluid(DEUTERIUM_PER_TICK, "fusion_deuterium_gas", "deuterium_tritium_mix", "dt_fuel");
        if (ignited) {
            if (!fueled) {
                ignited = false;
                plasmaTemperatureMc = Math.max(0, plasmaTemperatureMc - 12);
                return ElectricTickResult.stopped(plasmaTemperatureMc, 0, 0);
            }
            consumeFluid(DEUTERIUM_PER_TICK);
            plasmaTemperatureMc = Math.min(120, plasmaTemperatureMc + 1);
            return new ElectricTickResult(true, BASE_OUTPUT_FE, plasmaTemperatureMc, 100, 2);
        }

        if (!fueled) {
            preheatTicks = Math.max(0, preheatTicks - 3);
            plasmaTemperatureMc = preheatTicks * 100 / PREHEAT_TICKS;
            return ElectricTickResult.stopped(plasmaTemperatureMc, preheatPercent(), 0);
        }
        if (!consumeExternalEnergy(level, pos, PREHEAT_FE_PER_TICK)) {
            plasmaTemperatureMc = preheatTicks * 100 / PREHEAT_TICKS;
            return ElectricTickResult.stopped(plasmaTemperatureMc, preheatPercent(), preheatTicks > 0 ? 1 : 0);
        }

        preheatTicks = Math.min(PREHEAT_TICKS, preheatTicks + 1);
        plasmaTemperatureMc = preheatTicks * 100 / PREHEAT_TICKS;
        if (preheatTicks < PREHEAT_TICKS) {
            consumeFluid(DEUTERIUM_PER_TICK);
            return new ElectricTickResult(true, 0, plasmaTemperatureMc, preheatPercent(), 1);
        }
        if (!consumeExternalEnergyBurst(level, pos, IGNITION_FE)) {
            preheatTicks = PREHEAT_TICKS - 1;
            return ElectricTickResult.stopped(plasmaTemperatureMc, preheatPercent(), 1);
        }

        consumeFluid(DEUTERIUM_PER_TICK);
        ignited = true;
        plasmaTemperatureMc = 100;
        return new ElectricTickResult(true, BASE_OUTPUT_FE, plasmaTemperatureMc, 100, 2);
    }

    private int preheatPercent() {
        return preheatTicks * 100 / PREHEAT_TICKS;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("deuterium_preheat_ticks", preheatTicks);
        tag.putInt("deuterium_plasma_temperature", plasmaTemperatureMc);
        tag.putBoolean("deuterium_ignited", ignited);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        preheatTicks = Math.max(0, Math.min(PREHEAT_TICKS, tag.getInt("deuterium_preheat_ticks")));
        plasmaTemperatureMc = Math.max(0, Math.min(120, tag.getInt("deuterium_plasma_temperature")));
        ignited = tag.getBoolean("deuterium_ignited");
    }
}
