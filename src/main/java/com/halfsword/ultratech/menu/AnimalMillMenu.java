package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.AnimalMillBlockEntity;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

import java.util.Locale;

public class AnimalMillMenu extends AbstractContainerMenu {
    public static final int MACHINE_SLOT_COUNT = 3;
    private final AnimalMillBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public AnimalMillMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(14));
    }

    public AnimalMillMenu(int containerId, Inventory playerInventory, AnimalMillBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getData());
    }

    private AnimalMillMenu(int containerId, Inventory playerInventory, AnimalMillBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.ANIMAL_MILL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addMachineSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static AnimalMillBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof AnimalMillBlockEntity mill) {
            return mill;
        }
        throw new IllegalStateException("Animal mill block entity was missing on client menu open");
    }

    private void addMachineSlots() {
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), AnimalMillBlockEntity.FEED_SLOT, 25, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.HAY_FEED.get());
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), AnimalMillBlockEntity.INPUT_SLOT, 55, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.WHEAT);
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), AnimalMillBlockEntity.OUTPUT_SLOT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 92 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 150));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot sourceSlot = slots.get(index);
        if (!sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack sourceStack = sourceSlot.getItem();
        copy = sourceStack.copy();
        if (index < MACHINE_SLOT_COUNT) {
            if (!moveItemStackTo(sourceStack, MACHINE_SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (sourceStack.is(ModItems.HAY_FEED.get())) {
            if (!moveItemStackTo(sourceStack, AnimalMillBlockEntity.FEED_SLOT, AnimalMillBlockEntity.FEED_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (sourceStack.is(Items.WHEAT)) {
            if (!moveItemStackTo(sourceStack, AnimalMillBlockEntity.INPUT_SLOT, AnimalMillBlockEntity.INPUT_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < MACHINE_SLOT_COUNT + 27) {
            if (!moveItemStackTo(sourceStack, MACHINE_SLOT_COUNT + 27, slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(sourceStack, MACHINE_SLOT_COUNT, MACHINE_SLOT_COUNT + 27, false)) {
            return ItemStack.EMPTY;
        }
        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(net.minecraft.world.inventory.ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player, ModBlocks.STAGE_MACHINES.get("animal_power_millstone").get());
    }

    public int progressScaled(int width) {
        int max = data.get(1);
        return max == 0 ? 0 : data.get(0) * width / max;
    }

    public int feedScaled(int width) {
        int maxFeedTicks = Math.max(1, UltraTechConfig.ANIMAL_MILL_FEED_TICKS_PER_ITEM.get());
        return (int) Math.min(width, Math.max(0L, (long) data.get(2) * width / maxFeedTicks));
    }

    public int energyScaled(int width) {
        int max = data.get(6);
        return max == 0 ? 0 : Math.min(width, data.get(4) * width / max);
    }

    public int progressPercent() { return data.get(1) == 0 ? 0 : data.get(0) * 100 / data.get(1); }
    public int progressTicks() { return data.get(0); }
    public int maxProgressTicks() { return data.get(1); }
    public int feedTicks() { return data.get(2); }
    public int animalCount() { return data.get(3); }
    public int outputTenthsSu() { return data.get(4); }
    public int outputFePerTick() { return data.get(4) / 1000; }
    public int realtimeEnergy() { return data.get(5) / 1000; }
    public boolean working() { return data.get(7) != 0; }
    public int outputMilliSu() { return data.get(4); }
    public int deliveredMilliSu() { return data.get(5); }
    public int maintenancePercent() { return data.get(8); }
    public boolean connected() { return data.get(9) != 0; }
    public boolean idling() { return data.get(10) != 0; }
    public int targetType() { return data.get(11); }
    public int auxiliaryKindOrdinal() { return data.get(12); }
    public int auxiliaryMultiplierBps() { return data.get(13); }
    public String outputSuText() { return String.format(Locale.ROOT, "%.2f", outputMilliSu() / 1000.0D); }
    public String deliveredSuText() { return String.format(Locale.ROOT, "%.2f", deliveredMilliSu() / 1000.0D); }
}
