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

public final class MoltenSaltReactorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int MOLTEN_SALT_PER_TICK = 50;
    private static final int FUEL_LIFETIME = 2_400;
    private static final int BASE_OUTPUT_FE = 4_300;
    private static final int TARGET_TEMPERATURE = 700;
    private int moltenSaltTemperature = 420;
    private int fuelTicks;

    public MoltenSaltReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MOLTEN_SALT_REACTOR.get(), pos, state, machine("molten_salt_reactor"), 6_000,
                stack -> acceptsFluid(stack, "hot_molten_salt", "cold_molten_salt"), 1, false);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(plutoniumFuelRod());
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (fuelTicks <= 0 && itemHandler().getStackInSlot(0).is(plutoniumFuelRod())) {
            itemHandler().extractItem(0, 1, false);
            fuelTicks = FUEL_LIFETIME;
        }

        boolean fueled = fuelTicks > 0;
        boolean saltFlowing = fueled && inputTank().getFluidAmount() >= MOLTEN_SALT_PER_TICK;
        if (!saltFlowing) {
            moltenSaltTemperature = Math.max(320, moltenSaltTemperature - 4);
            return ElectricTickResult.stopped(moltenSaltTemperature, fuelPercent(), fueled ? 1 : 0);
        }

        consumeFluid(MOLTEN_SALT_PER_TICK);
        fuelTicks--;
        if (moltenSaltTemperature < TARGET_TEMPERATURE) {
            moltenSaltTemperature = Math.min(TARGET_TEMPERATURE, moltenSaltTemperature + 5);
        } else if (moltenSaltTemperature > TARGET_TEMPERATURE) {
            moltenSaltTemperature = Math.max(TARGET_TEMPERATURE, moltenSaltTemperature - 3);
        }
        return new ElectricTickResult(true, BASE_OUTPUT_FE, moltenSaltTemperature, fuelPercent(), 1);
    }

    private int fuelPercent() {
        return fuelTicks * 100 / FUEL_LIFETIME;
    }

    private static Item plutoniumFuelRod() {
        return ModItems.MATERIAL_COMPONENT_ITEMS.get("plutonium").get(AlloyComponent.ROD).get();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("molten_salt_temperature", moltenSaltTemperature);
        tag.putInt("molten_salt_fuel_ticks", fuelTicks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        moltenSaltTemperature = Math.max(320, Math.min(900, tag.getInt("molten_salt_temperature")));
        fuelTicks = Math.max(0, Math.min(FUEL_LIFETIME, tag.getInt("molten_salt_fuel_ticks")));
    }
}
