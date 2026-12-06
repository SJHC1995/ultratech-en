package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.menu.ComputeBroadcastTerminalMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.UUID;

public class ComputeBroadcastTerminalBlockEntity extends BlockEntity implements MenuProvider {
    private UUID owner;

    public ComputeBroadcastTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COMPUTE_BROADCAST_TERMINAL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ComputeBroadcastTerminalBlockEntity terminal) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel) || terminal.owner == null) {
            return;
        }
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(terminal.owner);
        BigInteger processorQuota = InferenceComputeTerminalBlockEntity.strongestBoundProcessorOutput(
                serverLevel, terminal.owner, research);
        research.broadcastPendingComputeRequests(serverLevel.getGameTime(), processorQuota);
        PlayerResearchSavedData.get(serverLevel.getServer()).setDirty();
        setChanged(level, pos, state);
    }

    public void bindOwner(ServerPlayer player) {
        owner = player.getUUID();
        setChanged();
    }

    public ContainerData createDataFor(UUID viewer) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                UUID id = owner == null ? viewer : owner;
                PlayerResearchSavedData.PlayerResearch research = lookup(id);
                BigInteger demand = research.visibleComputeDemand();
                BigInteger activeRequest = research.visibleBroadcastComputeRequest();
                return switch (index) {
                    case 0 -> compactMantissa(research.computeStored());
                    case 1 -> compactExponent(research.computeStored());
                    case 2 -> compactMantissa(research.computeCapacity());
                    case 3 -> compactExponent(research.computeCapacity());
                    case 4 -> research.unlockedStage();
                    case 5 -> research.knownKnowledgeCount();
                    case 6 -> compactMantissa(demand);
                    case 7 -> compactExponent(demand);
                    case 8 -> compactMantissa(activeRequest);
                    case 9 -> compactExponent(activeRequest);
                    case 10 -> compactMantissa(research.lastComputeProvided());
                    case 11 -> compactExponent(research.lastComputeProvided());
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 12;
            }
        };
    }

    private PlayerResearchSavedData.PlayerResearch lookup(UUID uuid) {
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            return PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerResearchSavedData.PlayerResearch();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.compute_broadcast_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            bindOwner(serverPlayer);
        }
        return new ComputeBroadcastTerminalMenu(containerId, playerInventory, this, player.getUUID());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }

    public static int compactMantissa(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return 0;
        }
        String digits = value.toString();
        if (digits.length() <= 6) {
            return Integer.parseInt(digits);
        }
        return Integer.parseInt(digits.substring(0, 6));
    }

    public static int compactExponent(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return 0;
        }
        return Math.max(0, value.toString().length() - 6);
    }
}
