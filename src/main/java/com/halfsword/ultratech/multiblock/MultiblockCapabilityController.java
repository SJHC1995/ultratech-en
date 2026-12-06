package com.halfsword.ultratech.multiblock;

import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;

/**
 * A formed controller owns all inventory, fluid, and FE state. Hatches only
 * proxy these capabilities so a structure cannot duplicate storage.
 */
public interface MultiblockCapabilityController extends FormableMultiblockController {
    IItemHandler getPortItemHandler(MultiblockPortType portType);

    IEnergyStorage getPortEnergyStorage();

    IFluidHandler getPortFluidHandler(MultiblockPortType portType);
}
