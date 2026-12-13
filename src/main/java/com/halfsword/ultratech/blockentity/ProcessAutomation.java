package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModRecipes;
import java.util.EnumMap;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import static com.halfsword.ultratech.blockentity.ProcessPorts.*;

/** Sided capabilities and bounded, opt-in transfers. No extra inventory or network. */
final class ProcessAutomation {
    private final IndustrialProcessMachineBlockEntity owner;
    final ProcessPorts ports;
    private final EnumMap<Direction, LazyOptional<IItemHandler>> items = new EnumMap<>(Direction.class);
    private final EnumMap<Direction, LazyOptional<IFluidHandler>> fluids = new EnumMap<>(Direction.class);
    private final IFluidHandler feed, exhaust;
    private boolean loaded;

    ProcessAutomation(IndustrialProcessMachineBlockEntity owner, IFluidHandler feed, IFluidHandler exhaust) {
        this.owner = owner;
        this.feed = feed;
        this.exhaust = exhaust;
        ports = new ProcessPorts(exhaust.getTanks() > 0);
    }

    void start() { loaded = true; }
    void stop() {
        loaded = false;
        items.values().forEach(LazyOptional::invalidate);
        fluids.values().forEach(LazyOptional::invalidate);
        items.clear();
        fluids.clear();
    }

    void refresh(Direction side, boolean fluid) {
        var old = fluid ? fluids.remove(side) : items.remove(side);
        if (old != null) old.invalidate();
    }

    LazyOptional<IItemHandler> items(Direction side) {
        if (!loaded || ports.mode(ITEMS, side) == CLOSED) return LazyOptional.empty();
        return items.computeIfAbsent(side, face -> LazyOptional.of(() -> new ItemPort(face)));
    }

    LazyOptional<IFluidHandler> fluids(Direction side) {
        if (!loaded || ports.mode(FLUIDS, side) == CLOSED) return LazyOptional.empty();
        return fluids.computeIfAbsent(side, face -> LazyOptional.of(() -> new FluidPort(face)));
    }

    private final class ItemPort implements IItemHandler {
        private final Direction face;
        ItemPort(Direction face) { this.face = face; }
        private int mode() { return loaded ? ports.mode(ITEMS, face) : CLOSED; }
        @Override public int getSlots() { return owner.getItemHandler().getSlots(); }
        @Override public int getSlotLimit(int slot) { return owner.getItemHandler().getSlotLimit(slot); }
        @Override public ItemStack getStackInSlot(int slot) { return owner.getItemHandler().getStackInSlot(slot).copy(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return (mode() == DEFAULT || mode() == INPUT) && owner.getItemHandler().isItemValid(slot, stack);
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return isItemValid(slot, stack) ? owner.getItemHandler().insertItem(slot, stack, simulate) : stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return mode() == DEFAULT || (mode() == OUTPUT && slot >= IndustrialProcessMachineBlockEntity.OUTPUT_START)
                    ? owner.getItemHandler().extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    }

    private final class FluidPort implements IFluidHandler {
        private final Direction face;
        FluidPort(Direction face) { this.face = face; }
        private int mode() { return loaded ? ports.mode(FLUIDS, face) : CLOSED; }
        private boolean output() { return mode() == OUTPUT || (mode() == DEFAULT && face == Direction.DOWN); }
        private IFluidHandler tanks() { return output() ? exhaust : feed; }
        private boolean legacy() { return mode() == DEFAULT && !owner.getMachine().id().equals("water_electrolyzer"); }
        private boolean canFill() { return mode() != CLOSED && (!output() || legacy()); }
        private boolean canDrain() { return mode() != CLOSED && (output() || legacy()); }
        @Override public int getTanks() { return tanks().getTanks(); }
        @Override public FluidStack getFluidInTank(int i) { return tanks().getFluidInTank(i).copy(); }
        @Override public int getTankCapacity(int i) { return tanks().getTankCapacity(i); }
        @Override public boolean isFluidValid(int i, FluidStack stack) { return canFill() && tanks().isFluidValid(i, stack); }
        @Override public int fill(FluidStack stack, FluidAction action) {
            int amount = canFill() ? tanks().fill(stack, action) : 0;
            if (action.execute() && amount > 0) owner.setChanged();
            return amount;
        }
        @Override public FluidStack drain(FluidStack stack, FluidAction action) {
            return finish(canDrain() ? tanks().drain(stack, action) : FluidStack.EMPTY, action);
        }
        @Override public FluidStack drain(int amount, FluidAction action) {
            return finish(canDrain() ? tanks().drain(amount, action) : FluidStack.EMPTY, action);
        }
        private FluidStack finish(FluidStack result, FluidAction action) {
            if (action.execute() && !result.isEmpty()) owner.setChanged();
            return result;
        }
    }

    boolean tick(Level level) {
        var pos = owner.getBlockPos();
        if (ports.paused(ports.get(SIGNAL) != IGNORE && level.hasNeighborSignal(pos))) return false;
        if (!ports.automatic() || (level.getGameTime() + pos.asLong()) % 20 != 0) return true;
        int start = Math.floorMod(level.getGameTime() / 20, 6);
        int moved = 0;
        for (int i = 0; i < 6; i++) {
            Direction face = Direction.from3DDataValue((start + i) % 6);
            int item = action(ITEMS, face, moved), fluid = action(FLUIDS, face, moved);
            if (item < 0 && fluid < 0) continue;
            var next = pos.relative(face);
            if (!level.hasChunkAt(next)) continue;
            var neighbor = level.getBlockEntity(next);
            if (neighbor == null) continue;
            if (item >= 0) {
                var external = neighbor.getCapability(ForgeCapabilities.ITEM_HANDLER, face.getOpposite()).orElse(null);
                if (external != null && moveItem(level, external, item == PULL_ITEMS)) moved |= 1 << item;
            }
            if (fluid >= 0) {
                var external = neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, face.getOpposite()).orElse(null);
                if (external != null && moveFluid(level, external, fluid == PULL_FLUID)) moved |= 1 << fluid;
            }
        }
        if (moved != 0) owner.setChanged();
        return true;
    }

    private int action(int channel, Direction face, int moved) {
        int mode = ports.mode(channel, face);
        if (mode != INPUT && mode != OUTPUT) return -1;
        int id = (channel == ITEMS ? PULL_ITEMS : PULL_FLUID) + (mode == INPUT ? 0 : 1);
        return ports.get(id) == 1 && (moved & (1 << id)) == 0 ? id : -1;
    }

    private boolean moveItem(Level level, IItemHandler external, boolean pull) {
        var inventory = owner.getItemHandler();
        IItemHandler source = pull ? external : inventory;
        IItemHandler target = pull ? inventory : external;
        for (int i = pull ? 0 : IndustrialProcessMachineBlockEntity.OUTPUT_START; i < source.getSlots(); i++) {
            ItemStack one = source.extractItem(i, 1, true);
            if (one.isEmpty() || !ItemHandlerHelper.insertItem(target, one.copy(), true).isEmpty()) continue;
            if (pull && level.getRecipeManager().getAllRecipesFor(ModRecipes.INDUSTRIAL_PROCESS_TYPE).stream()
                    .filter(r -> r.machine().equals(owner.getMachine().id()))
                    .noneMatch(r -> r.countedIngredients().stream().anyMatch(entry -> entry.ingredient().test(one)))) continue;
            if (!pull) {
                // Output slots reject reinsertion. Commit to the neighbor before debiting our own slot.
                if (!ItemHandlerHelper.insertItem(target, one.copy(), false).isEmpty()) continue;
                inventory.extractItem(i, 1, false);
                return true;
            }
            ItemStack taken = source.extractItem(i, 1, false);
            if (taken.isEmpty()) continue;
            ItemStack rest = ItemHandlerHelper.insertItem(target, taken, false);
            if (!rest.isEmpty()) source.insertItem(i, rest, false);
            return rest.isEmpty();
        }
        return false;
    }

    private boolean moveFluid(Level level, IFluidHandler external, boolean pull) {
        IFluidHandler source = pull ? external : exhaust;
        IFluidHandler target = pull ? feed : external;
        for (int i = 0; i < source.getTanks(); i++) {
            FluidStack sample = source.getFluidInTank(i).copy();
            if (sample.isEmpty()) continue;
            if (pull && level.getRecipeManager().getAllRecipesFor(ModRecipes.INDUSTRIAL_PROCESS_TYPE).stream()
                    .filter(r -> r.machine().equals(owner.getMachine().id()))
                    .noneMatch(r -> r.fluidInputs().stream().anyMatch(entry -> entry.fluid().isSame(sample.getFluid())))) continue;
            sample.setAmount(Math.min(50, sample.getAmount()));
            if (!FluidUtil.tryFluidTransfer(target, source, sample, true).isEmpty()) return true;
        }
        return false;
    }
}
