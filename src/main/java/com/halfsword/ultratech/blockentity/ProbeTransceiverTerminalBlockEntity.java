package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.ProbeTerminalBlock;
import com.halfsword.ultratech.menu.ProbeTransceiverTerminalMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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

public class ProbeTransceiverTerminalBlockEntity extends BlockEntity implements MenuProvider, ProbeTerminalBlock.ServerPlayerBoundTerminal {
    private static final BigInteger COMPUTE_PER_TICK = BigInteger.valueOf(25L);
    private static final int METEOR_EVENT_AVERAGE_TICKS_PER_THREAD = 1_200_000;
    private UUID owner;
    private int status;
    private int lastAdvance;
    private int saveTicker;

    public ProbeTransceiverTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PROBE_TRANSCEIVER_TERMINAL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ProbeTransceiverTerminalBlockEntity terminal) {
        if (!(level instanceof ServerLevel serverLevel) || terminal.owner == null) {
            terminal.status = 0;
            terminal.lastAdvance = 0;
            return;
        }
        PlayerProbeSavedData probeData = PlayerProbeSavedData.get(serverLevel.getServer());
        PlayerProbeSavedData.ProbeState probe = probeData.getOrCreate(terminal.owner);
        int activeThreads = probe.activeThreadCount();
        if (activeThreads <= 0) {
            terminal.status = probe.status();
            terminal.lastAdvance = 0;
            return;
        }
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(terminal.owner);
        BigInteger requestedCompute = COMPUTE_PER_TICK.multiply(BigInteger.valueOf(activeThreads));
        research.requestNetworkCompute(PlayerResearchSavedData.machineRequestSource(
                "probe_transceiver_terminal", serverLevel, pos), requestedCompute);
        BigInteger consumedCompute = research.consumeNetworkComputeUpTo(requestedCompute);
        if (consumedCompute.signum() > 0) {
            BigInteger computePerThread = consumedCompute.divide(BigInteger.valueOf(activeThreads));
            if (computePerThread.signum() <= 0) {
                computePerThread = BigInteger.ONE;
            }
            long totalAdvance = 0L;
            int worstStatus = 1;
            int mask = probe.activeBodyMask();
            for (int body = 0; body < PlayerProbeSavedData.ProbeState.BODY_COUNT; body++) {
                if ((mask & (1 << body)) == 0) {
                    continue;
                }
                long fullAdvance = PlayerProbeSavedData.ProbeState.progressMicroPerTick(body, probe.probeTierForBody(body));
                long advance = Math.max(1L, BigInteger.valueOf(fullAdvance).multiply(computePerThread).divide(COMPUTE_PER_TICK).longValue());
                probe.advanceMicroForBody(body, advance);
                totalAdvance = Math.min(Integer.MAX_VALUE, totalAdvance + advance);
                if (level.random.nextInt(METEOR_EVENT_AVERAGE_TICKS_PER_THREAD) == 0) {
                    probe.meteorDamageForBody(body, level.random.nextInt(4), 80 + level.random.nextInt(181));
                }
                int status = probe.statusForBody(body);
                if (status == 4) {
                    worstStatus = 4;
                } else if (status == 2 && worstStatus != 4) {
                    worstStatus = 2;
                }
            }
            terminal.lastAdvance = (int) Math.min(Integer.MAX_VALUE, totalAdvance);
            terminal.status = worstStatus;
            PlayerResearchSavedData.get(serverLevel.getServer()).setDirty();
            probeData.setDirty();
            terminal.saveTicker++;
            if (probe.activeThreadCount() != activeThreads || terminal.saveTicker >= 100) {
                terminal.saveTicker = 0;
                PlayerProbeSavedData.flush(serverLevel.getServer());
            }
            setChanged(level, pos, state);
        } else {
            probe.refreshTelemetryLink();
            terminal.lastAdvance = 0;
            terminal.status = 2;
            probeData.setDirty();
            terminal.saveTicker++;
            if (terminal.saveTicker >= 200) {
                terminal.saveTicker = 0;
                PlayerProbeSavedData.flush(serverLevel.getServer());
            }
        }
    }

    public ContainerData createDataFor(UUID viewer) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                PlayerProbeSavedData.ProbeState probe = lookup(owner == null ? viewer : owner);
                PlayerResearchSavedData.PlayerResearch research = lookupResearch(owner == null ? viewer : owner);
                return switch (index) {
                    case 0 -> status;
                    case 1 -> probe.body();
                    case 2 -> probe.progress();
                    case 3 -> probe.signal();
                    case 4 -> lastAdvance;
                    case 5 -> probe.status();
                    case 6 -> probe.phase();
                    case 7 -> probe.lastEvent();
                    case 8 -> probe.hullDurability() / 10;
                    case 9 -> probe.antennaDurability() / 10;
                    case 10 -> probe.engineDurability() / 10;
                    case 11 -> probe.sensorDurability() / 10;
                    case 12 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeStored());
                    case 13 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeStored());
                    case 14 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeCapacity());
                    case 15 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeCapacity());
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 16;
            }
        };
    }

    private PlayerProbeSavedData.ProbeState lookup(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerProbeSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerProbeSavedData.ProbeState();
    }

    private PlayerResearchSavedData.PlayerResearch lookupResearch(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerResearchSavedData.PlayerResearch();
    }

    @Override
    public void bindOwner(ServerPlayer player) {
        owner = player.getUUID();
        setChanged();
    }

    @Override
    public MenuProvider menuProvider() {
        return this;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.probe_transceiver_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ProbeTransceiverTerminalMenu(containerId, playerInventory, this, player.getUUID());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("status", status);
        tag.putInt("last_advance", lastAdvance);
        tag.putInt("save_ticker", saveTicker);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        status = tag.getInt("status");
        lastAdvance = tag.getInt("last_advance");
        saveTicker = tag.getInt("save_ticker");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }

    public static BigInteger computePerTick() {
        return COMPUTE_PER_TICK;
    }

    public static int meteorEventChance() {
        return METEOR_EVENT_AVERAGE_TICKS_PER_THREAD;
    }
}
