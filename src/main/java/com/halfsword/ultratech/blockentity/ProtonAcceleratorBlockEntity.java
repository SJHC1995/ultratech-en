package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class ProtonAcceleratorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int HYDROGEN_PER_TICK = 50;
    private static final int INPUT_FE = 2_000;
    private static final int BASE_OUTPUT_FE = 10_500;
    private static final int TARGET_LIFETIME = 2_400;
    private int targetTicks;
    private int accelerationVoltageGev;

    public ProtonAcceleratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PROTON_ACCELERATOR.get(), pos, state, machine("proton_accelerator"), 2_000,
                stack -> acceptsFluid(stack, "liquid_hydrogen", "chlor_alkali_hydrogen"), 1, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(EndgameMachineItemAccess.precision("pvd_target"));
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (targetTicks <= 0 && itemHandler().getStackInSlot(0).is(EndgameMachineItemAccess.precision("pvd_target"))) {
            itemHandler().extractItem(0, 1, false);
            targetTicks = TARGET_LIFETIME;
        }

        boolean fueled = inputTank().getFluidAmount() >= HYDROGEN_PER_TICK;
        boolean operational = fueled && targetTicks > 0 && consumeExternalEnergy(level, pos, INPUT_FE);
        if (!operational) {
            accelerationVoltageGev = Math.max(0, accelerationVoltageGev - 4);
            return ElectricTickResult.stopped(accelerationVoltageGev, targetPercent(), targetTicks > 0 ? 1 : 0);
        }

        consumeFluid(HYDROGEN_PER_TICK);
        targetTicks--;
        accelerationVoltageGev = Math.min(450, accelerationVoltageGev + 3);
        int exponent = Math.min(9, accelerationVoltageGev / 45);
        return new ElectricTickResult(true, scaledEndgameOutput(BASE_OUTPUT_FE, exponent),
                accelerationVoltageGev, targetPercent(), 1);
    }

    private int targetPercent() {
        return targetTicks * 100 / TARGET_LIFETIME;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("proton_target_ticks", targetTicks);
        tag.putInt("proton_voltage_gev", accelerationVoltageGev);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        targetTicks = Math.max(0, Math.min(TARGET_LIFETIME, tag.getInt("proton_target_ticks")));
        accelerationVoltageGev = Math.max(0, Math.min(450, tag.getInt("proton_voltage_gev")));
    }
}
