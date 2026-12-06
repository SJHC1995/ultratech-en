package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.AlloyComponent;
import com.halfsword.ultratech.content.ChemicalForm;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class BreederReactorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int COOLANT_PER_TICK = 120;
    private static final int FUEL_LIFETIME = 1_200;
    private int fuelTicks;
    private boolean pendingPlutoniumRod;

    public BreederReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BREEDER_REACTOR.get(), pos, state, machine("breeder_reactor"), 3_600,
                stack -> acceptsFluid(stack, "coolant", "cold_reactor_coolant"), 3, false);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return switch (slot) {
            case 0 -> isBreederFuel(stack);
            case 1 -> stack.is(plutoniumPrecursor());
            default -> false;
        };
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        boolean shielded = countAdjacentBlocks(level, pos, ModBlocks.MATERIAL_BLOCKS.get("lead").get()) >= 2;
        if (pendingPlutoniumRod) {
            if (tryProducePlutoniumRod()) {
                pendingPlutoniumRod = false;
            }
        }
        ItemStack fuel = itemHandler().getStackInSlot(0);
        boolean moxFuel = fuel.is(ModItems.NUCLEAR_FUEL_CYCLE_ITEMS.get("mox_fuel_assembly").get());
        if (fuelTicks <= 0 && !pendingPlutoniumRod && isBreederFuel(fuel)
                && (moxFuel || itemHandler().getStackInSlot(1).is(plutoniumPrecursor()))) {
            itemHandler().extractItem(0, 1, false);
            if (!moxFuel) {
                itemHandler().extractItem(1, 1, false);
            }
            fuelTicks = FUEL_LIFETIME;
        }

        boolean fueled = fuelTicks > 0;
        boolean cooled = fueled && inputTank().getFluidAmount() >= COOLANT_PER_TICK;
        if (fueled && shielded && cooled) {
            consumeFluid(COOLANT_PER_TICK);
            fuelTicks--;
            if (fuelTicks == 0) {
                pendingPlutoniumRod = true;
            }
            return new ElectricTickResult(true, 3_600, 1_000, fuelPercent(), 1);
        }
        return ElectricTickResult.stopped(fueled ? (cooled ? 700 : 400) : 0, fuelPercent(), shielded ? 1 : 0);
    }

    private int fuelPercent() {
        return fuelTicks * 100 / FUEL_LIFETIME;
    }

    private static Item uraniumFuelRod() {
        return ModItems.MATERIAL_COMPONENT_ITEMS.get("uranium").get(AlloyComponent.ROD).get();
    }

    private static boolean isBreederFuel(ItemStack stack) {
        return stack.is(uraniumFuelRod())
                || stack.is(ModItems.NUCLEAR_FUEL_CYCLE_ITEMS.get("uranium_fuel_assembly").get())
                || stack.is(ModItems.NUCLEAR_FUEL_CYCLE_ITEMS.get("mox_fuel_assembly").get());
    }

    private static Item plutoniumPrecursor() {
        return ModItems.CHEMICAL_INTERMEDIATE_ITEMS.get("plutonium_oxide").get(ChemicalForm.POWDER).get();
    }

    private static Item plutoniumRod() {
        return ModItems.MATERIAL_COMPONENT_ITEMS.get("plutonium").get(AlloyComponent.ROD).get();
    }

    private boolean tryProducePlutoniumRod() {
        ItemStack output = itemHandler().getStackInSlot(2);
        if (output.isEmpty()) {
            itemHandler().setStackInSlot(2, new ItemStack(plutoniumRod()));
            return true;
        }
        if (output.is(plutoniumRod()) && output.getCount() < output.getMaxStackSize()) {
            output.grow(1);
            itemHandler().setStackInSlot(2, output);
            return true;
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("breeder_fuel_ticks", fuelTicks);
        tag.putBoolean("breeder_pending_plutonium", pendingPlutoniumRod);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        fuelTicks = Math.max(0, Math.min(FUEL_LIFETIME, tag.getInt("breeder_fuel_ticks")));
        pendingPlutoniumRod = tag.getBoolean("breeder_pending_plutonium");
    }
}
