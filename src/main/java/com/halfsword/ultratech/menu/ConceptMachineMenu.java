package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.ConceptMachineBlockEntity;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public final class ConceptMachineMenu extends BaseMachineContainer {
    private final ConceptMachineBlockEntity machine;
    private final Level level;
    private final ContainerData data;

    public ConceptMachineMenu(int id, Inventory inventory, FriendlyByteBuf extraData) {
        this(id, inventory, machine(inventory, extraData), new SimpleContainerData(15));
    }

    public ConceptMachineMenu(int id, Inventory inventory, ConceptMachineBlockEntity machine) {
        this(id, inventory, machine, machine.data());
    }

    private ConceptMachineMenu(int id, Inventory inventory, ConceptMachineBlockEntity machine, ContainerData data) {
        super(ModMenuTypes.CONCEPT_MACHINE.get(), id, data);
        this.machine = machine;
        this.level = inventory.player.level();
        this.data = data;
        for (int slot = 0; slot < 2; slot++) {
            addSlot(new SlotItemHandler(machine.inventory(), slot, 26, 28 + slot * 18));
        }
        for (int slot = 2; slot < 4; slot++) {
            addSlot(new SlotItemHandler(machine.inventory(), slot, 134, 28 + (slot - 2) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        addStandardPlayerInventory(inventory);
    }

    private static ConceptMachineBlockEntity machine(Inventory inventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = inventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof ConceptMachineBlockEntity machine) return machine;
        throw new IllegalStateException("Concept machine was missing when opening its menu");
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, machine.getBlockPos()), player, machine.getBlockState().getBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 4) {
            if (!moveItemStackTo(stack, 4, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 2, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }

    public BlockPos machinePos() { return machine.getBlockPos(); }
    @Override public int progressScaled(int width) { return data.get(1) == 0 ? 0 : data.get(0) * width / data.get(1); }
    @Override public int progressPercent() { return data.get(1) == 0 ? 0 : data.get(0) * 100 / data.get(1); }
    @Override public int energyScaled(int width) { return data.get(3) == 0 ? 0 : data.get(2) * width / data.get(3); }
    @Override public int storedEnergy() { return data.get(2); }
    @Override public int energyCapacity() { return data.get(3); }
    public int inputFluidAmount() { return data.get(4); }
    public int inputFluidCapacity() { return data.get(5); }
    public int outputFluidAmount() { return data.get(6); }
    public int outputFluidCapacity() { return data.get(7); }
    public int kindOrdinal() { return data.get(8); }
    public int status() { return data.get(9); }
    public boolean structureReady() { return data.get(10) != 0; }
    public int metric() { return data.get(11); }
    public int selectedVariant() { return data.get(12); }
    public int remainingDailyUses() { return data.get(13); }
    public int outputRate() { return data.get(14); }
}
