package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.IndustrialProcessMachineBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

/** Server-authoritative, menu-scoped tank samples; full integers use two 16-bit words. */
public final class ElectrolyzerMenuData {
    public static final int TANK_COUNT = 6;
    public static final int SIZE = 4 + TANK_COUNT * 6;
    private ElectrolyzerMenuData() {}

    public static ContainerData server(IndustrialProcessMachineBlockEntity machine, ContainerData base) {
        return new ContainerData() {
            @Override public int get(int index) {
                if (index < 0 || index >= SIZE) return 0;
                int value;
                if (index < 4) {
                    value = base.get(index < 2 ? 2 : 3);
                } else {
                    int offset = index - 4;
                    int tank = offset / 6;
                    int field = offset % 6;
                    IFluidHandler handler = machine.getCapability(ForgeCapabilities.FLUID_HANDLER,
                            tank < 3 ? Direction.UP : Direction.DOWN).orElse(null);
                    int local = tank % 3;
                    if (handler == null || local >= handler.getTanks()) return 0;
                    FluidStack stored = handler.getFluidInTank(local);
                    value = field < 2 ? BuiltInRegistries.FLUID.getId(stored.getFluid())
                            : field < 4 ? stored.getAmount() : handler.getTankCapacity(local);
                }
                return (value >>> ((index & 1) * 16)) & 0xffff;
            }
            @Override public void set(int index, int value) { /* Read-only server view. */ }
            @Override public int getCount() { return SIZE; }
        };
    }

    public static int integer(ContainerData data, int offset) {
        return (data.get(offset) & 0xffff) | ((data.get(offset + 1) & 0xffff) << 16);
    }

    public static FluidStack fluid(ContainerData data, int tank) {
        if (tank < 0 || tank >= TANK_COUNT) return FluidStack.EMPTY;
        int start = 4 + tank * 6;
        Fluid fluid = BuiltInRegistries.FLUID.byId(integer(data, start));
        int amount = integer(data, start + 2);
        return fluid == null || amount <= 0 ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    public static int capacity(ContainerData data, int tank) {
        return tank < 0 || tank >= TANK_COUNT ? 0 : integer(data, 4 + tank * 6 + 4);
    }
}
