package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.WirelessPowerBlockEntity;
import com.halfsword.ultratech.content.WirelessPowerComponent;
import com.halfsword.ultratech.item.IdentityCardItem;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

public class WirelessPowerMenu extends AbstractContainerMenu {
    public static final int MACHINE_SLOT_COUNT = 1;
    private final WirelessPowerBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public WirelessPowerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(37));
    }

    public WirelessPowerMenu(int containerId, Inventory playerInventory, WirelessPowerBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getData());
    }

    private WirelessPowerMenu(int containerId, Inventory playerInventory, WirelessPowerBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.WIRELESS_POWER.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        if (!blockEntity.component().isEnergyNetworkTerminal()) {
            addSlot(new SlotItemHandler(blockEntity.getItemHandler(), WirelessPowerBlockEntity.CARD_SLOT, 80, 36) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return mayInteract(playerInventory.player) && isActive() && stack.getItem() instanceof IdentityCardItem;
                }
                @Override
                public boolean mayPickup(Player player) {
                    return mayInteract(player) && isActive() && super.mayPickup(player);
                }
                @Override
                public boolean isActive() { return component() == WirelessPowerComponent.CARD_READER; }
            });
            addPlayerInventory(playerInventory);
            addPlayerHotbar(playerInventory);
        }
        addDataSlots(data);
    }

    private static WirelessPowerBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof WirelessPowerBlockEntity wireless) return wireless;
        throw new IllegalStateException("Wireless power block entity was missing on client menu open");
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
        if (!mayInteract(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        ItemStack copy = ItemStack.EMPTY;
        Slot source = slots.get(index);
        if (!source.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = source.getItem();
        copy = stack.copy();
        if (index < MACHINE_SLOT_COUNT) {
            if (!moveItemStackTo(stack, MACHINE_SLOT_COUNT, slots.size(), true)) return ItemStack.EMPTY;
        } else if (stack.getItem() instanceof IdentityCardItem && component() == WirelessPowerComponent.CARD_READER) {
            if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (index < MACHINE_SLOT_COUNT + 27) {
            if (!moveItemStackTo(stack, MACHINE_SLOT_COUNT + 27, slots.size(), false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, MACHINE_SLOT_COUNT, MACHINE_SLOT_COUNT + 27, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) source.set(ItemStack.EMPTY); else source.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        if (player.level() != level || blockEntity.isRemoved() || !level.isLoaded(blockEntity.getBlockPos())
                || level.getBlockEntity(blockEntity.getBlockPos()) != blockEntity) {
            return false;
        }
        if (!level.isClientSide && !blockEntity.canConfigure(player)) return false;
        return stillValid(net.minecraft.world.inventory.ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, blockEntity.getBlockState().getBlock());
    }

    private boolean mayInteract(Player player) {
        // Clients predict their UI; the server validates every actual mutation.
        return level.isClientSide || stillValid(player);
    }

    @Override
    public void clicked(int slot, int button, ClickType clickType, Player player) {
        if (mayInteract(player)) super.clicked(slot, button, clickType, player);
    }

    /** Shared server-side target validation for both wireless configuration messages. */
    public static @Nullable WirelessPowerBlockEntity configurationTarget(@Nullable ServerPlayer player, BlockPos pos) {
        if (player == null || !player.level().isLoaded(pos)
                || player.blockPosition().distSqr(pos) > 64.0D
                || !(player.containerMenu instanceof WirelessPowerMenu menu)
                || !menu.blockPos().equals(pos) || !menu.stillValid(player)) {
            return null;
        }
        return menu.blockEntity;
    }

    public WirelessPowerComponent component() { return WirelessPowerComponent.values()[Math.max(0, Math.min(WirelessPowerComponent.values().length - 1, data.get(6)))]; }
    public int energy() { return data.get(0); }
    public int maxEnergy() { return data.get(1); }
    public int transfer() { return data.get(2); }
    public int lastOutput() { return data.get(3); }
    public int lossPercent() { return data.get(4); }
    public int boundCount() { return data.get(5); }
    public int chargedTotal() { return data.get(7); }
    public boolean hasCard() { return data.get(8) != 0; }
    public long cardTotalConsumed() { return combine(data.get(9), data.get(10)); }
    public int cardPeakPower() { return data.get(11); }
    public int cardConnectedDevices() { return data.get(12); }
    public int energyScaled(int width) { return maxEnergy() <= 0 ? 0 : energy() * width / maxEnergy(); }
    public net.minecraft.core.BlockPos blockPos() { return blockEntity.getBlockPos(); }
    public String targetRequestDisplay() { return formatCompact(data.get(13), data.get(14)); }
    public String acceptedRequestDisplay() { return formatCompact(data.get(15), data.get(16)); }
    public String allocatedDisplay() { return formatCompact(data.get(17), data.get(18)); }
    public String computeCostDisplay() { return formatCompact(data.get(19), data.get(20)); }
    public String totalRequestedDisplay() { return formatCompact(data.get(21), data.get(22)); }
    public String amplifiedDisplay() { return formatCompact(data.get(23), data.get(24)); }
    public String gridRequestDisplay() { return formatCompact(data.get(25), data.get(26)); }
    public String inputReceivedDisplay() { return formatCompact(data.get(27), data.get(28)); }
    public int efficiencyBps() { return data.get(29); }
    public int activeRequestCount() { return data.get(30); }
    public int receiverPriority() { return data.get(31); }
    public boolean receiverStandby() { return data.get(32) != 0; }
    public String cumulativeReceivedDisplay() { return formatCompact(data.get(33), data.get(34)); }
    public boolean receiverConnected() { return data.get(35) != 0; }
    public int receiverCount() { return data.get(36); }
    public int receiverCacheScaled(int width) { return maxEnergy() <= 0 ? 0 : (int) Math.min(width, (long) energy() * width / maxEnergy()); }
    public String receiverPriorityKey() {
        return switch (receiverPriority()) {
            case 2 -> "gui.ultratech.wireless_energy.receiver.priority.high";
            case 0 -> "gui.ultratech.wireless_energy.receiver.priority.low";
            default -> "gui.ultratech.wireless_energy.receiver.priority.medium";
        };
    }
    public int allocationScaled(int width) {
        double accepted = compactAsDouble(data.get(15), data.get(16));
        double allocated = compactAsDouble(data.get(17), data.get(18));
        return accepted <= 0.0D ? 0 : (int) Math.min(width, allocated * width / accepted);
    }
    public int broadcastScaled(int width) {
        double amplified = compactAsDouble(data.get(23), data.get(24));
        double received = compactAsDouble(data.get(27), data.get(28));
        return amplified <= 0.0D ? 0 : (int) Math.min(width, received * width / amplified);
    }
    public static String formatCompact(int mantissa, int exponent) {
        if (mantissa <= 0) {
            return "0";
        }
        java.math.BigInteger value = java.math.BigInteger.valueOf(mantissa).multiply(java.math.BigInteger.TEN.pow(Math.max(0, exponent)));
        return com.halfsword.ultratech.content.ComputeTier.formatAmount(value);
    }
    private static double compactAsDouble(int mantissa, int exponent) {
        if (mantissa <= 0) {
            return 0.0D;
        }
        return mantissa * Math.pow(10.0D, exponent);
    }
    private static long combine(int low, int high) { return (Integer.toUnsignedLong(high) << 32) | Integer.toUnsignedLong(low); }
}
