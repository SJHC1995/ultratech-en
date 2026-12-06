package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.SpacecraftNavigationConsoleBlockEntity;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.content.SpaceflightMath;
import com.halfsword.ultratech.item.StarChartItem;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraftforge.items.SlotItemHandler;

import java.util.UUID;

public class SpacecraftNavigationConsoleMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOT_COUNT = SpacecraftNavigationConsoleBlockEntity.SLOT_COUNT;
    private static final int DATA_SLOT_COUNT = 14 + SpaceBody.IMPLEMENTED.size() * 5;
    private final SpacecraftNavigationConsoleBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public SpacecraftNavigationConsoleMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), playerInventory.player.getUUID(), new SimpleContainerData(DATA_SLOT_COUNT));
    }

    public SpacecraftNavigationConsoleMenu(int containerId, Inventory playerInventory, SpacecraftNavigationConsoleBlockEntity blockEntity, UUID playerId) {
        this(containerId, playerInventory, blockEntity, playerId, blockEntity.createDataFor(playerId));
    }

    private SpacecraftNavigationConsoleMenu(int containerId, Inventory playerInventory, SpacecraftNavigationConsoleBlockEntity blockEntity, UUID playerId, ContainerData data) {
        super(ModMenuTypes.SPACECRAFT_NAVIGATION_CONSOLE.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addSlot(new SlotItemHandler(blockEntity.items(), SpacecraftNavigationConsoleBlockEntity.STAR_CHART_SLOT, 66, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof StarChartItem;
            }
        });
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static SpacecraftNavigationConsoleBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof SpacecraftNavigationConsoleBlockEntity console) {
            return console;
        }
        throw new IllegalStateException("Spacecraft navigation console block entity was missing on client menu open");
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
    public boolean clickMenuButton(Player player, int id) {
        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            blockEntity.locate(serverPlayer, Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, id)));
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < MACHINE_SLOT_COUNT) {
            if (!moveItemStackTo(source, MACHINE_SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (source.getItem() instanceof StarChartItem) {
            if (!moveItemStackTo(source, SpacecraftNavigationConsoleBlockEntity.STAR_CHART_SLOT, SpacecraftNavigationConsoleBlockEntity.STAR_CHART_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, MACHINE_SLOT_COUNT, slots.size(), false)) {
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.SPACECRAFT_NAVIGATION_CONSOLE.get());
    }

    public int status() {
        return data.get(0);
    }

    public int selectedBody() {
        return data.get(1);
    }

    public String computeStoredDisplay() {
        return ComputeBroadcastTerminalMenu.formatCompact(data.get(2), data.get(3));
    }

    public String computeCapacityDisplay() {
        return ComputeBroadcastTerminalMenu.formatCompact(data.get(4), data.get(5));
    }

    public String computeCostDisplay() {
        return ComputeBroadcastTerminalMenu.formatCompact(data.get(6), data.get(7));
    }

    public int distanceKm() {
        return data.get(8);
    }

    public int minProbeTier() {
        return data.get(9);
    }

    public int minRelayTier() {
        return data.get(10);
    }

    public int signalInterferencePercent() {
        return data.get(11);
    }

    public String etaDisplay() {
        java.math.BigInteger ticks = expandCompact(data.get(12), data.get(13));
        return SpaceflightMath.formatMcDuration(ticks.min(java.math.BigInteger.valueOf(Long.MAX_VALUE)).longValue());
    }

    public String selectedBodyNameKey() {
        return SpaceBody.byIndex(selectedBody()).nameKey();
    }

    public boolean bodyExplored(int body) {
        return data.get(14 + Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body))) > 0;
    }

    public int knownRuinCount(int body) {
        int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
        return data.get(14 + SpaceBody.IMPLEMENTED.size() + clamped);
    }

    public int exploredRuinCount(int body) {
        int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
        return data.get(14 + SpaceBody.IMPLEMENTED.size() * 2 + clamped);
    }

    public int knownRuinX(int body) {
        int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
        return data.get(14 + SpaceBody.IMPLEMENTED.size() * 3 + clamped);
    }

    public int knownRuinZ(int body) {
        int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
        return data.get(14 + SpaceBody.IMPLEMENTED.size() * 4 + clamped);
    }

    private static java.math.BigInteger expandCompact(int mantissa, int exponent) {
        if (mantissa <= 0) {
            return java.math.BigInteger.ZERO;
        }
        return new java.math.BigInteger(Integer.toString(mantissa)).multiply(java.math.BigInteger.TEN.pow(Math.max(0, exponent)));
    }
}
