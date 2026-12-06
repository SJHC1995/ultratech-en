package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TokamakRingBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int EACH_FUEL_PER_TICK = 20;
    private static final int INPUT_FE = 1_500;
    private static final int BASE_OUTPUT_FE = 14_000;
    private static final int CONFINEMENT_LIMIT = 3_600;
    private final FluidTank tritiumTank = new FluidTank(5_000, stack -> acceptsFluid(stack, "tritium")) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private LazyOptional<IFluidHandler> fusionFuelHandler = LazyOptional.empty();
    private int magneticFieldTesla;
    private int confinementTicks;

    public TokamakRingBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TOKAMAK_RING.get(), pos, state, machine("tokamak_ring"), 5_000,
                stack -> acceptsFluid(stack, "fusion_deuterium_gas", "deuterium_tritium_mix", "dt_fuel"), 0, true);
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        int supports = countAdjacentBlocks(level, pos,
                ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("superconducting_film_deposition_system").get());
        boolean magnetOnline = supports > 0;
        boolean premixedFuel = hasAnyFluid(EACH_FUEL_PER_TICK * 2, "deuterium_tritium_mix", "dt_fuel");
        boolean fueled = premixedFuel || (hasFluid("fusion_deuterium_gas", EACH_FUEL_PER_TICK)
                && tritiumTank.getFluidAmount() >= EACH_FUEL_PER_TICK);
        boolean powered = fueled && magnetOnline && consumeExternalEnergy(level, pos, INPUT_FE);
        if (!powered) {
            magneticFieldTesla = magnetOnline ? Math.max(0, magneticFieldTesla - 1) : 0;
            confinementTicks = Math.max(0, confinementTicks - (magnetOnline ? 12 : 80));
            return ElectricTickResult.stopped(magneticFieldTesla, confinementTicks, magnetOnline ? 1 : 0);
        }

        if (premixedFuel) {
            consumeFluid(EACH_FUEL_PER_TICK * 2);
        } else {
            consumeFluid(EACH_FUEL_PER_TICK);
            tritiumTank.drain(EACH_FUEL_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
        }
        magneticFieldTesla = Math.min(24, 12 + supports * 4);
        confinementTicks = Math.min(CONFINEMENT_LIMIT, confinementTicks + 1);
        int exponent = Math.min(13, confinementTicks / 280);
        return new ElectricTickResult(true, scaledEndgameOutput(BASE_OUTPUT_FE, exponent),
                magneticFieldTesla, confinementTicks, 1);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        fusionFuelHandler = LazyOptional.of(this::createFusionFuelHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fusionFuelHandler.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return fusionFuelHandler.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("tokamak_tritium", tritiumTank.writeToNBT(new CompoundTag()));
        tag.putInt("tokamak_field_tesla", magneticFieldTesla);
        tag.putInt("tokamak_confinement_ticks", confinementTicks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("tokamak_tritium")) {
            tritiumTank.readFromNBT(tag.getCompound("tokamak_tritium"));
        }
        magneticFieldTesla = Math.max(0, Math.min(24, tag.getInt("tokamak_field_tesla")));
        confinementTicks = Math.max(0, Math.min(CONFINEMENT_LIMIT, tag.getInt("tokamak_confinement_ticks")));
    }

    private IFluidHandler createFusionFuelHandler() {
        return new IFluidHandler() {
            @Override
            public int getTanks() {
                return 2;
            }

            @Override
            public FluidStack getFluidInTank(int tank) {
                return tank == 0 ? inputTank().getFluid() : tank == 1 ? tritiumTank.getFluid() : FluidStack.EMPTY;
            }

            @Override
            public int getTankCapacity(int tank) {
                return tank == 0 ? inputTank().getCapacity() : tank == 1 ? tritiumTank.getCapacity() : 0;
            }

            @Override
            public boolean isFluidValid(int tank, FluidStack stack) {
                return tank == 0
                        ? acceptsFluid(stack, "fusion_deuterium_gas", "deuterium_tritium_mix", "dt_fuel")
                        : tank == 1 && acceptsFluid(stack, "tritium");
            }

            @Override
            public int fill(FluidStack resource, FluidAction action) {
                if (acceptsFluid(resource, "fusion_deuterium_gas", "deuterium_tritium_mix", "dt_fuel")) {
                    return inputTank().fill(resource, action);
                }
                if (acceptsFluid(resource, "tritium")) {
                    return tritiumTank.fill(resource, action);
                }
                return 0;
            }

            @Override
            public FluidStack drain(FluidStack resource, FluidAction action) {
                FluidStack deuterium = inputTank().drain(resource, action);
                return deuterium.isEmpty() ? tritiumTank.drain(resource, action) : deuterium;
            }

            @Override
            public FluidStack drain(int maxDrain, FluidAction action) {
                FluidStack deuterium = inputTank().drain(maxDrain, action);
                return deuterium.isEmpty() ? tritiumTank.drain(maxDrain, action) : deuterium;
            }
        };
    }
}
