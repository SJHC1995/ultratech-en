package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.SciFiMegastructureControllerBlockEntity;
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

public class SciFiMegastructureControllerMenu extends BaseMachineContainer {
    private static final int VISIBLE_INPUT_SLOTS = 6;
    private static final int VISIBLE_OUTPUT_SLOTS = 4;
    private static final int VISIBLE_MACHINE_SLOTS = VISIBLE_INPUT_SLOTS + VISIBLE_OUTPUT_SLOTS;
    private final SciFiMegastructureControllerBlockEntity controller;
    private final Level level;
    private final ContainerData data;

    public SciFiMegastructureControllerMenu(int id, Inventory inventory, FriendlyByteBuf extraData) {
        this(id, inventory, controller(inventory, extraData), new SimpleContainerData(17));
    }

    public SciFiMegastructureControllerMenu(int id, Inventory inventory, SciFiMegastructureControllerBlockEntity controller) {
        this(id, inventory, controller, controller.data());
    }

    private SciFiMegastructureControllerMenu(int id, Inventory inventory, SciFiMegastructureControllerBlockEntity controller,
                                             ContainerData data) {
        super(ModMenuTypes.SCIFI_MEGASTRUCTURE_CONTROLLER.get(), id, data);
        this.controller = controller;
        this.level = inventory.player.level();
        this.data = data;
        for (int slot = 0; slot < VISIBLE_INPUT_SLOTS; slot++) {
            addSlot(new SlotItemHandler(controller.inventory(), slot, 16 + (slot % 3) * 18, 28 + (slot / 3) * 18));
        }
        for (int slot = SciFiMegastructureControllerBlockEntity.OUTPUT_START;
             slot < SciFiMegastructureControllerBlockEntity.OUTPUT_START + VISIBLE_OUTPUT_SLOTS; slot++) {
            addSlot(new SlotItemHandler(controller.inventory(), slot,
                    136 + ((slot - SciFiMegastructureControllerBlockEntity.OUTPUT_START) % 2) * 18,
                    28 + ((slot - SciFiMegastructureControllerBlockEntity.OUTPUT_START) / 2) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        addStandardPlayerInventory(inventory);
    }

    private static SciFiMegastructureControllerBlockEntity controller(Inventory inventory, FriendlyByteBuf extraData) {
        BlockEntity entity = inventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (entity instanceof SciFiMegastructureControllerBlockEntity controller) {
            return controller;
        }
        throw new IllegalStateException("Sci-fi megastructure controller was missing when opening its menu");
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, controller.getBlockPos()), player, controller.getBlockState().getBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < VISIBLE_MACHINE_SLOTS) {
            if (!moveItemStackTo(stack, VISIBLE_MACHINE_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, VISIBLE_INPUT_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }

    public boolean formed() { return data.get(0) != 0; }
    @Override public int progressScaled(int width) { return data.get(2) == 0 ? 0 : data.get(1) * width / data.get(2); }
    @Override public int progressPercent() { return data.get(2) == 0 ? 0 : data.get(1) * 100 / data.get(2); }
    @Override public int energyScaled(int width) { return data.get(4) == 0 ? 0 : data.get(3) * width / data.get(4); }
    @Override public int storedEnergy() { return data.get(3); }
    @Override public int energyCapacity() { return data.get(4); }
    public int coolantScaled(int width) { return data.get(6) == 0 ? 0 : data.get(5) * width / data.get(6); }
    public int status() { return data.get(7); }
    public int kindOrdinal() { return data.get(8); }
    public int stability() { return data.get(9); }
    public int outputPowerPerTick() { return data.get(10); }
    public int inputCount() { return data.get(11); }
    public int outputCount() { return data.get(12); }
    public int outputFluidScaled(int width) { return data.get(14) == 0 ? 0 : data.get(13) * width / data.get(14); }
    public int outputFluidAmount() { return data.get(13); }
    public int processFluidScaled(int width) { return data.get(16) == 0 ? 0 : data.get(15) * width / data.get(16); }
    public int processFluidAmount() { return data.get(15); }
}
