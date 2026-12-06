package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.SpaceIndustryTerminalBlockEntity;
import com.halfsword.ultratech.content.SpaceIndustryTerminalKind;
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

public class SpaceIndustryTerminalMenu extends AbstractContainerMenu {
    private final SpaceIndustryTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public SpaceIndustryTerminalMenu(int containerId, Inventory inventory, FriendlyByteBuf extraData) {
        this(containerId, inventory, getBlockEntity(inventory, extraData), inventory.player.getUUID(), new SimpleContainerData(SpaceIndustryTerminalBlockEntity.DATA_COUNT));
    }

    public SpaceIndustryTerminalMenu(int containerId, Inventory inventory, SpaceIndustryTerminalBlockEntity blockEntity, UUID playerId) {
        this(containerId, inventory, blockEntity, playerId, blockEntity.createDataFor(playerId));
    }

    private SpaceIndustryTerminalMenu(int containerId, Inventory inventory, SpaceIndustryTerminalBlockEntity blockEntity, UUID playerId, ContainerData data) {
        super(ModMenuTypes.SPACE_INDUSTRY_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = inventory.player.level();
        this.data = data;
        addDataSlots(data);
    }

    private static SpaceIndustryTerminalBlockEntity getBlockEntity(Inventory inventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = inventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof SpaceIndustryTerminalBlockEntity terminal) {
            return terminal;
        }
        throw new IllegalStateException("Space industry terminal block entity was missing on client menu open");
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            blockEntity.handleButton(serverPlayer, id);
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.SPACE_COMPUTE_STATION_MONITOR_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.SPACE_COMPUTE_STATION_LAUNCH_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PLANET_GROUND_TRANSFER_STATION_DEPLOY_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PLANET_GROUND_TRANSFER_STATION_MONITOR_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PLANET_ORBIT_TRANSFER_STATION_DEPLOY_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PLANET_ORBIT_TRANSFER_STATION_MONITOR_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.SPACE_COMPUTE_STATION_ASSEMBLY_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PLANETARY_PROBE_ASSEMBLY_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.RELAY_SIGNAL_STATION_ASSEMBLY_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_DEPLOYMENT_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_MONITOR_TERMINAL.get())
                || stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.VIRTUAL_RESOURCE_CONVERTER.get());
    }

    public SpaceIndustryTerminalKind kind() { return SpaceIndustryTerminalKind.values()[Math.max(0, Math.min(SpaceIndustryTerminalKind.values().length - 1, data.get(0)))]; }
    public int selectedBody() { return data.get(1); }
    public int spaceComputeLevel() { return data.get(2); }
    public int earthTransferScale() { return data.get(3); }
    public int groundLevel() { return data.get(4); }
    public int orbitLevel() { return data.get(5); }
    public int throughput() { return data.get(6); }
    public int totalRobots() { return data.get(7); }
    public int solidRobots() { return data.get(8); }
    public int liquidRobots() { return data.get(9); }
    public int gasRobots() { return data.get(10); }
    public int solidBodyVirtual() { return data.get(11); }
    public int liquidBodyVirtual() { return data.get(12); }
    public int gasBodyVirtual() { return data.get(13); }
    public int computeCost() { return data.get(14); }
    public boolean surveyed() { return data.get(15) > 0; }
    public int solidVirtual() { return data.get(16); }
    public int liquidVirtual() { return data.get(17); }
    public int gasVirtual() { return data.get(18); }
    public String computeStored() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(19), data.get(20)); }
    public String assemblyEnergyStored() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(21), data.get(22)); }
    public int deploymentPlanId() { return data.get(23); }
    public int deploymentStatus() { return data.get(24); }
    public int deploymentLevel() { return data.get(25); }
    public int deploymentProgress() { return data.get(26); }
    public int deploymentStage() { return data.get(27); }
    public int deploymentStep() { return data.get(28); }
    public int deploymentRobots() { return data.get(29); }
    public int deploymentRobotsL3() { return data.get(30); }
    public int deploymentRobotsL4() { return data.get(31); }
    public int deploymentRobotsL5() { return data.get(32); }
    public int deploymentRobotsL6() { return data.get(33); }
    public int deploymentRobotsL7() { return data.get(34); }
    public String deploymentComputeRequest() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(35), data.get(36)); }
    public String deploymentComputeAllocated() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(37), data.get(38)); }
    public String deploymentEnergyRequest() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(39), data.get(40)); }
    public String deploymentEnergyAllocated() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(41), data.get(42)); }
    public int deploymentElapsedSeconds() { return data.get(43); }
    public int deploymentRemainingSeconds() { return data.get(44); }
    public int deploymentTotalSeconds() { return data.get(45); }
    public String deploymentFeCache() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(46), data.get(47)); }
    public boolean deploymentPackageSubmitted() { return data.get(48) > 0; }
    public int deploymentValidationCode() { return data.get(49); }
}
