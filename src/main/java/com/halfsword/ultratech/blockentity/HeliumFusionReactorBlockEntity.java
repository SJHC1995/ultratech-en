package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class HeliumFusionReactorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int HELIUM3_PER_TICK = 20;
    private static final int HELIUM3_PER_CAPSULE = 2_000;
    private static final int HELIUM3_CAPACITY = 4_200;
    private static final int BASE_OUTPUT_FE = 8_400;
    private int storedHelium3Mb;
    private int selfSustainPercent;

    public HeliumFusionReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HELIUM_FUSION_REACTOR.get(), pos, state, machine("helium_fusion_reactor"), HELIUM3_CAPACITY,
                stack -> acceptsFluid(stack, "liquid_helium3", "helium3_deuterium_fuel", "dt_fuel"), 1, false);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(ModItems.HELIUM3_CAPSULE.get());
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        refillFromCapsule();
        boolean fueled = storedHelium3Mb >= HELIUM3_PER_TICK
                || hasAnyFluid(HELIUM3_PER_TICK, "liquid_helium3", "helium3_deuterium_fuel", "dt_fuel");
        if (!fueled) {
            selfSustainPercent = Math.max(0, selfSustainPercent - 2);
            return ElectricTickResult.stopped(selfSustainPercent, storedHeliumPercent(), 0);
        }

        if (storedHelium3Mb >= HELIUM3_PER_TICK) {
            storedHelium3Mb -= HELIUM3_PER_TICK;
        } else {
            consumeFluid(HELIUM3_PER_TICK);
        }
        selfSustainPercent = Math.min(100, selfSustainPercent + 2);
        boolean selfSustaining = selfSustainPercent > 80;
        int output = selfSustaining ? BASE_OUTPUT_FE * 2 : BASE_OUTPUT_FE;
        return new ElectricTickResult(true, output, selfSustainPercent, storedHeliumPercent(), selfSustaining ? 1 : 0);
    }

    private int storedHeliumPercent() {
        return Math.min(100, (storedHelium3Mb + inputTank().getFluidAmount()) * 100 / HELIUM3_CAPACITY);
    }

    private void refillFromCapsule() {
        if (storedHelium3Mb > HELIUM3_CAPACITY - HELIUM3_PER_CAPSULE
                || !itemHandler().getStackInSlot(0).is(ModItems.HELIUM3_CAPSULE.get())) {
            return;
        }
        itemHandler().extractItem(0, 1, false);
        storedHelium3Mb += HELIUM3_PER_CAPSULE;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("helium_stored_mb", storedHelium3Mb);
        tag.putInt("helium_self_sustain", selfSustainPercent);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        storedHelium3Mb = Math.max(0, Math.min(HELIUM3_CAPACITY, tag.getInt("helium_stored_mb")));
        selfSustainPercent = Math.max(0, Math.min(100, tag.getInt("helium_self_sustain")));
    }
}
