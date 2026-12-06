package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.ComputeBroadcastTerminalBlockEntity;
import com.halfsword.ultratech.content.ComputeTier;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.math.BigInteger;
import java.util.UUID;

public class ComputeBroadcastTerminalMenu extends AbstractContainerMenu {
    private final ComputeBroadcastTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ComputeBroadcastTerminalMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), playerInventory.player.getUUID(), new SimpleContainerData(12));
    }

    public ComputeBroadcastTerminalMenu(int containerId, Inventory playerInventory, ComputeBroadcastTerminalBlockEntity blockEntity, UUID playerId) {
        this(containerId, playerInventory, blockEntity, playerId, blockEntity.createDataFor(playerId));
    }

    private ComputeBroadcastTerminalMenu(int containerId, Inventory playerInventory, ComputeBroadcastTerminalBlockEntity blockEntity, UUID playerId, ContainerData data) {
        super(ModMenuTypes.COMPUTE_BROADCAST_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static ComputeBroadcastTerminalBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof ComputeBroadcastTerminalBlockEntity terminal) {
            return terminal;
        }
        throw new IllegalStateException("Compute broadcast terminal block entity was missing on client menu open");
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 142 + column * 18, 153 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 142 + column * 18, 211));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < 27) {
            if (!moveItemStackTo(source, 27, slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 0, 27, false)) {
            return ItemStack.EMPTY;
        }
        if (source.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.COMPUTE_BROADCAST_TERMINAL.get());
    }

    public String storedDisplay() {
        return formatCompact(data.get(0), data.get(1));
    }

    public String capacityDisplay() {
        return formatCompact(data.get(2), data.get(3));
    }

    public int storedScaled(int width) {
        double cap = compactAsDouble(data.get(2), data.get(3));
        return cap <= 0 ? 0 : (int) Math.min(width, compactAsDouble(data.get(0), data.get(1)) * width / cap);
    }

    public int unlockedStage() {
        return data.get(4);
    }

    public int knownKnowledgeCount() {
        return data.get(5);
    }

    public String demandDisplay() {
        return formatCompact(data.get(6), data.get(7));
    }

    public String broadcastRequestDisplay() {
        return formatCompact(data.get(8), data.get(9));
    }

    public String providedDisplay() {
        return formatCompact(data.get(10), data.get(11));
    }

    public int requestScaled(int width) {
        double request = compactAsDouble(data.get(8), data.get(9));
        double provided = compactAsDouble(data.get(10), data.get(11));
        return request <= 0 ? 0 : (int) Math.min(width, provided * width / request);
    }

    static String formatCompact(int mantissa, int exponent) {
        if (mantissa <= 0) {
            return "0 FloPS";
        }
        BigInteger value = BigInteger.valueOf(mantissa).multiply(BigInteger.TEN.pow(Math.max(0, exponent)));
        return ComputeTier.formatCompute(value);
    }

    static double compactAsDouble(int mantissa, int exponent) {
        if (mantissa <= 0) {
            return 0.0D;
        }
        return mantissa * Math.pow(10.0D, exponent);
    }

    public static String formatFe(long value) {
        if (value <= 0L) {
            return "0FE";
        }
        String[] suffixes = {"FE", "KFE", "MFE", "GFE", "TFE", "PFE", "EFE"};
        double scaled = value;
        int group = 0;
        while (scaled >= 1000.0D && group < suffixes.length - 1) {
            scaled /= 1000.0D;
            group++;
        }
        if (group == 0) {
            return value + suffixes[group];
        }
        if (scaled >= 100.0D || Math.abs(scaled - Math.floor(scaled)) < 0.05D) {
            return String.format(java.util.Locale.ROOT, "%.0f%s", scaled, suffixes[group]);
        }
        return String.format(java.util.Locale.ROOT, "%.1f%s", scaled, suffixes[group]);
    }
}
