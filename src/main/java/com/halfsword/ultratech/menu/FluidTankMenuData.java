package com.halfsword.ultratech.menu;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.ContainerData;
import net.minecraftforge.fluids.FluidStack;

/** Menu-scoped exact values: six full integers, then the six face modes. */
public final class FluidTankMenuData {
    public static final int SIZE = 18;
    private FluidTankMenuData() {}

    public static ContainerData server(ContainerData base, Supplier<FluidStack> fluid) {
        return new ContainerData() {
            @Override public int get(int index) {
                if (index < 0 || index >= SIZE) return 0;
                if (index >= 12) return base.get(index - 7);
                int field = index / 2;
                int value = field < 5 ? base.get(field)
                        : BuiltInRegistries.FLUID.getId(fluid.get().getFluid());
                return (value >>> ((index & 1) * 16)) & 0xffff;
            }
            @Override public void set(int index, int value) { /* Server-authoritative view. */ }
            @Override public int getCount() { return SIZE; }
        };
    }

    public static int integer(ContainerData data, int field) {
        int offset = field * 2;
        return (data.get(offset) & 0xffff) | ((data.get(offset + 1) & 0xffff) << 16);
    }

    public static FluidStack fluid(ContainerData data) {
        int amount = integer(data, 0);
        var fluid = BuiltInRegistries.FLUID.byId(integer(data, 5));
        return amount <= 0 || fluid == null ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    /** Empty is empty, any content is visible, and only full reaches the top. */
    public static int gaugePixels(int amount, int capacity, int height) {
        if (amount <= 0 || capacity <= 0 || height <= 0) return 0;
        if (amount >= capacity) return height;
        return Math.min(height - 1, Math.max(Math.min(2, height - 1),
                (int) ((long) amount * height / capacity)));
    }
}
