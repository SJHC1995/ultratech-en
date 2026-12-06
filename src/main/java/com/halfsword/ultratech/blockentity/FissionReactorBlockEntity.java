package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.AlloyComponent;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class FissionReactorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int COOLANT_PER_TICK = 100;
    private static final int FUEL_LIFETIME = 1_200;
    private static final int MAX_TEMPERATURE = 1_000;
    private int coreTemperature = 20;
    private int fuelTicks;
    private boolean meltdownTriggered;

    public FissionReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FISSION_REACTOR.get(), pos, state, machine("fission_reactor"), 3_000,
                stack -> acceptsFluid(stack, "coolant", "cold_reactor_coolant"), 1, false);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && isFissionFuel(stack);
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (meltdownTriggered) {
            return ElectricTickResult.stopped(coreTemperature, 0, 2);
        }
        if (fuelTicks <= 0 && isFissionFuel(itemHandler().getStackInSlot(0))) {
            itemHandler().extractItem(0, 1, false);
            fuelTicks = FUEL_LIFETIME;
        }
        boolean fueled = fuelTicks > 0;
        boolean cooled = fueled && inputTank().getFluidAmount() >= COOLANT_PER_TICK;
        if (fueled) {
            fuelTicks--;
            if (cooled) {
                consumeFluid(COOLANT_PER_TICK);
                coreTemperature = Math.min(MAX_TEMPERATURE, coreTemperature + 32 - (18 + coreTemperature / 20));
            } else {
                coreTemperature = Math.min(MAX_TEMPERATURE, coreTemperature + 32);
            }
        } else {
            coreTemperature = Math.max(20, coreTemperature - 6);
        }

        if (coreTemperature > MAX_TEMPERATURE * 9 / 10 && level.random.nextFloat() < 0.02F) {
            meltdownTriggered = true;
            level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    6.0F, Level.ExplosionInteraction.BLOCK);
            return ElectricTickResult.stopped(coreTemperature, fuelPercent(), 2);
        }

        int output = fueled && cooled
                ? 2_800 * Math.min(coreTemperature, 320) / 320
                : 0;
        int status = coreTemperature > 900 ? 2 : coreTemperature > 650 ? 1 : 0;
        return output > 0
                ? new ElectricTickResult(true, output, coreTemperature, fuelPercent(), status)
                : ElectricTickResult.stopped(coreTemperature, fuelPercent(), status);
    }

    private int fuelPercent() {
        return fuelTicks * 100 / FUEL_LIFETIME;
    }

    private static Item uraniumFuelRod() {
        return ModItems.MATERIAL_COMPONENT_ITEMS.get("uranium").get(AlloyComponent.ROD).get();
    }

    private static boolean isFissionFuel(ItemStack stack) {
        return stack.is(uraniumFuelRod()) || stack.is(ModItems.NUCLEAR_FUEL_CYCLE_ITEMS.get("uranium_fuel_assembly").get());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("fission_temperature", coreTemperature);
        tag.putInt("fission_fuel_ticks", fuelTicks);
        tag.putBoolean("fission_meltdown", meltdownTriggered);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        coreTemperature = Math.max(20, Math.min(MAX_TEMPERATURE, tag.getInt("fission_temperature")));
        fuelTicks = Math.max(0, Math.min(FUEL_LIFETIME, tag.getInt("fission_fuel_ticks")));
        meltdownTriggered = tag.getBoolean("fission_meltdown");
    }
}
