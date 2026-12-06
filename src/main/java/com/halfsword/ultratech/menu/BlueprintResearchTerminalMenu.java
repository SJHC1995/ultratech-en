package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.BlueprintResearchTerminalBlockEntity;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

import javax.annotation.Nullable;
import java.util.UUID;

public class BlueprintResearchTerminalMenu extends AbstractContainerMenu {
    private final BlueprintResearchTerminalBlockEntity terminal;
    private final Level level;
    private final ContainerData data;

    public BlueprintResearchTerminalMenu(int id, Inventory inventory, FriendlyByteBuf extraData) {
        this(id, inventory, getTerminal(inventory, extraData), null);
    }

    public BlueprintResearchTerminalMenu(int id, Inventory playerInventory, BlueprintResearchTerminalBlockEntity terminal) {
        this(id, playerInventory, terminal, playerInventory.player.getUUID());
    }

    public BlueprintResearchTerminalMenu(int id, Inventory playerInventory, BlueprintResearchTerminalBlockEntity terminal,
                                         @Nullable UUID viewer) {
        super(ModMenuTypes.BLUEPRINT_RESEARCH_TERMINAL.get(), id);
        this.terminal = terminal;
        this.level = playerInventory.player.level();
        this.data = playerInventory.player.level().isClientSide
                ? new SimpleContainerData(16)
                : terminal.data(viewer);
        addSlot(new SlotItemHandler(terminal.inventory(), BlueprintResearchTerminalBlockEntity.BLUEPRINT_SLOT, 19, 80));
        for (int index = 0; index < BlueprintResearchTerminalBlockEntity.MATERIAL_COUNT; index++) {
            addSlot(new SlotItemHandler(terminal.inventory(), BlueprintResearchTerminalBlockEntity.MATERIAL_START + index, 18 + index * 18, 111));
        }
        addSlot(new SlotItemHandler(terminal.inventory(), BlueprintResearchTerminalBlockEntity.OUTPUT_SLOT, 162, 80) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 166 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) addSlot(new Slot(playerInventory, column, 8 + column * 18, 224));
        addDataSlots(data);
    }

    private static BlueprintResearchTerminalBlockEntity getTerminal(Inventory inventory, FriendlyByteBuf data) {
        BlockEntity blockEntity = inventory.player.level().getBlockEntity(data.readBlockPos());
        if (blockEntity instanceof BlueprintResearchTerminalBlockEntity terminal) return terminal;
        throw new IllegalStateException("Blueprint research terminal was missing on client menu open");
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer && id >= 0 && id < 8) {
            return terminal.selectAndStart(serverPlayer, id);
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack copied = slot.getItem().copy();
        if (index < BlueprintResearchTerminalBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(slot.getItem(), BlueprintResearchTerminalBlockEntity.SLOT_COUNT, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(slot.getItem(), 0, BlueprintResearchTerminalBlockEntity.SLOT_COUNT, false)) {
            return ItemStack.EMPTY;
        }
        if (slot.getItem().isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        return copied;
    }

    @Override
    public boolean stillValid(Player player) {
        return !terminal.isRemoved() && level.getBlockEntity(terminal.getBlockPos()) == terminal
                && player.distanceToSqr(terminal.getBlockPos().getX() + .5, terminal.getBlockPos().getY() + .5, terminal.getBlockPos().getZ() + .5) <= 64.0D;
    }

    public int progress() { return data.get(0); }
    public int energy() { return data.get(2); }
    public int maxEnergy() { return data.get(3); }
    public int fluidAmount() { return data.get(4); }
    public int fluidCapacity() { return data.get(5); }
    public int selectedIndex() { return data.get(6); }
    public boolean active() { return data.get(7) > 0; }
    public boolean complete(int index) { return (data.get(8) & (1 << index)) != 0; }
    public int activeRecipeIndex() { return data.get(9); }
    public int stalledTicks() { return data.get(10); }
    public int remainingTicks() { return data.get(11); }
    public int cachedCompute() { return data.get(13); }
    public int activeResearchCount() { return data.get(14); }
    public int unlockedStage() { return data.get(15); }
    public BlockPos terminalPosition() { return terminal.terminalPosition(); }
}
