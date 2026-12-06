package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.SuperconductingFactoryControllerBlockEntity;
import com.halfsword.ultratech.registry.ModMenuTypes;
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

public class SuperconductingFactoryControllerMenu extends BaseMachineContainer {
    private final SuperconductingFactoryControllerBlockEntity controller;
    private final Level level;
    private final ContainerData data;

    public SuperconductingFactoryControllerMenu(int id, Inventory inventory, FriendlyByteBuf extraData) {
        this(id, inventory, controller(inventory, extraData), new SimpleContainerData(14));
    }

    public SuperconductingFactoryControllerMenu(int id, Inventory inventory, SuperconductingFactoryControllerBlockEntity controller) {
        this(id, inventory, controller, controller.data());
    }

    private SuperconductingFactoryControllerMenu(int id, Inventory inventory, SuperconductingFactoryControllerBlockEntity controller,
                                                 ContainerData data) {
        super(ModMenuTypes.SUPERCONDUCTING_FACTORY_CONTROLLER.get(), id, data);
        this.controller = controller;
        this.level = inventory.player.level();
        this.data = data;
        for (int slot = 0; slot < 2; slot++) {
            addSlot(new SlotItemHandler(controller.inventory(), slot, 26, 28 + slot * 18));
        }
        for (int slot = 2; slot < 4; slot++) {
            addSlot(new SlotItemHandler(controller.inventory(), slot, 134, 28 + (slot - 2) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        addStandardPlayerInventory(inventory);
    }

    private static SuperconductingFactoryControllerBlockEntity controller(Inventory inventory, FriendlyByteBuf extraData) {
        BlockEntity entity = inventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (entity instanceof SuperconductingFactoryControllerBlockEntity controller) {
            return controller;
        }
        throw new IllegalStateException("Superconducting factory controller was missing when opening its menu");
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, controller.getBlockPos()), player, controller.getBlockState().getBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < SuperconductingFactoryControllerBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(stack, SuperconductingFactoryControllerBlockEntity.SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, 2, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    public boolean formed() { return data.get(0) != 0; }
    @Override
    public int progressScaled(int width) { return data.get(2) == 0 ? 0 : data.get(1) * width / data.get(2); }
    @Override
    public int progressPercent() { return data.get(2) == 0 ? 0 : data.get(1) * 100 / data.get(2); }
    @Override
    public int energyScaled(int width) { return data.get(4) == 0 ? 0 : data.get(3) * width / data.get(4); }
    @Override
    public int storedEnergy() { return data.get(3); }
    @Override
    public int energyCapacity() { return data.get(4); }
    public int inputScaled(int width) { return data.get(6) == 0 ? 0 : data.get(5) * width / data.get(6); }
    public int outputScaled(int width) { return data.get(8) == 0 ? 0 : data.get(7) * width / data.get(8); }
    public int fieldLevel() { return data.get(9); }
    public int status() { return data.get(10); }
    public int kindOrdinal() { return data.get(11); }
    public int temperatureDeciKelvin() { return data.get(12); }
    public int outputPowerPerTick() { return data.get(13); }
    public int energy() { return data.get(3); }
    public int capacity() { return data.get(4); }
}
