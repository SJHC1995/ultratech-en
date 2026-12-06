package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.MiningRobotCollectionTerminalBlockEntity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.UUID;

public class MiningRobotCollectionTerminalMenu extends AbstractContainerMenu {
    private static final int DATA_SLOT_COUNT = 27;
    private final MiningRobotCollectionTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public MiningRobotCollectionTerminalMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), playerInventory.player.getUUID(), new SimpleContainerData(DATA_SLOT_COUNT));
    }

    public MiningRobotCollectionTerminalMenu(int containerId, Inventory playerInventory, MiningRobotCollectionTerminalBlockEntity blockEntity, UUID playerId) {
        this(containerId, playerInventory, blockEntity, playerId, blockEntity.createDataFor(playerId));
    }

    private MiningRobotCollectionTerminalMenu(int containerId, Inventory playerInventory, MiningRobotCollectionTerminalBlockEntity blockEntity, UUID playerId, ContainerData data) {
        super(ModMenuTypes.MINING_ROBOT_COLLECTION_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addDataSlots(data);
    }

    private static MiningRobotCollectionTerminalBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof MiningRobotCollectionTerminalBlockEntity terminal) {
            return terminal;
        }
        throw new IllegalStateException("Mining robot collection terminal block entity was missing on client menu open");
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!player.level().isClientSide && player instanceof ServerPlayer) {
            blockEntity.selectBody(id);
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.MINING_ROBOT_COLLECTION_TERMINAL.get());
    }

    public int selectedBody() { return data.get(0); }
    public boolean overview() { return selectedBody() < 0; }
    public int totalRobots() { return data.get(1); }
    public int bodyRobots() { return data.get(2); }
    public int resourcePercent() { return data.get(3); }
    public int activeProbeThreads() { return data.get(4); }
    public int totalRelays() { return data.get(5); }
    public int earthRelays() { return data.get(6); }
    public int targetRelays() { return data.get(7); }
    public int transitBuffer() { return data.get(8); }
    public int computeCost() { return data.get(9); }
    public int researchStage() { return data.get(10); }
    public int discoveredBodies() { return data.get(11); }
    public int oreBuffer() { return data.get(12); }
    public int yieldPerTick() { return data.get(13); }
    public int quality() { return data.get(14); }
    public int solidVirtual() { return data.get(15); }
    public int liquidVirtual() { return data.get(16); }
    public int gasVirtual() { return data.get(17); }
    public int groundStationLevel() { return data.get(18); }
    public int orbitStationLevel() { return data.get(19); }
    public int transferThroughput() { return data.get(20); }
    public int solidRobots() { return data.get(21); }
    public int liquidRobots() { return data.get(22); }
    public int gasRobots() { return data.get(23); }
    public int activityBits() { return data.get(24); }
    public int spaceComputeStationLevel() { return data.get(25); }
    public int earthTransferScale() { return data.get(26); }
}
