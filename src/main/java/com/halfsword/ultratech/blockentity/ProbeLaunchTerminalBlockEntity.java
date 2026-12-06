package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.ProbeTerminalBlock;
import com.halfsword.ultratech.content.ProbeTier;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.item.PlanetaryProbeItem;
import com.halfsword.ultratech.menu.ProbeLaunchTerminalMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.UUID;

public class ProbeLaunchTerminalBlockEntity extends BlockEntity implements MenuProvider, ProbeTerminalBlock.ServerPlayerBoundTerminal {
    public static final int PROBE_SLOT = 0;
    public static final int FUEL_SLOT = 1;
    public static final int SLOT_COUNT = 2;
    public static final int SOLID_ROCKET_FUEL_HEAT = 2_400;
    public static final int SOLID_ROCKET_FUEL_ITEMS_PER_LAUNCH = 16;

    private final ItemStackHandler items = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == PROBE_SLOT) {
                return stack.getItem() instanceof PlanetaryProbeItem;
            }
            return slot == FUEL_SLOT && fuelTicks(stack) > 0;
        }
    };
    private UUID owner;
    private int lastTargetBody;
    private int status;

    public ProbeLaunchTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PROBE_LAUNCH_TERMINAL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ProbeLaunchTerminalBlockEntity terminal) {
        if (!(level instanceof ServerLevel serverLevel) || terminal.owner == null) {
            return;
        }
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(terminal.owner);
        PlayerProbeSavedData.ProbeState probe = PlayerProbeSavedData.get(serverLevel.getServer()).getOrCreate(terminal.owner);
        int insertedTier = terminal.insertedProbeTier();
        int nextBody = nextEligibleBody(research, probe, insertedTier);
        if (nextBody >= 0) {
            research.requestNetworkCompute(PlayerResearchSavedData.machineRequestSource(
                    "probe_launch_terminal", serverLevel, pos), computeCost(nextBody));
            savedData.setDirty();
        }
    }

    public void launch(ServerPlayer player) {
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(player.server);
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        PlayerProbeSavedData probes = PlayerProbeSavedData.get(player.server);
        PlayerProbeSavedData.ProbeState probeState = probes.getOrCreate(player.getUUID());
        if (!probeState.hasThreadCapacity()) {
            status = 20;
            player.displayClientMessage(Component.translatable("message.ultratech.probe_launch.active_probe").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        ItemStack probe = items.getStackInSlot(PROBE_SLOT);
        ItemStack fuel = items.getStackInSlot(FUEL_SLOT);
        if (!(probe.getItem() instanceof PlanetaryProbeItem)) {
            status = 1;
            player.displayClientMessage(Component.translatable("message.ultratech.probe_launch.need_probe").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        ProbeTier probeTier = ((PlanetaryProbeItem) probe.getItem()).tier();
        int targetBody = nextEligibleBody(research, probeState, probeTier.level());
        lastTargetBody = targetBody;
        if (targetBody < 0) {
            status = 21;
            player.displayClientMessage(Component.translatable("message.ultratech.probe_launch.no_target_for_probe", probeTier.level()).withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        SpaceBody body = SpaceBody.byIndex(targetBody);
        if (fuel.getCount() < SOLID_ROCKET_FUEL_ITEMS_PER_LAUNCH || fuelTicks(fuel) < fuelCost(targetBody)) {
            status = 2;
            player.displayClientMessage(Component.translatable("message.ultratech.probe_launch.need_fuel").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        BigInteger cost = computeCost(targetBody);
        if (!player.isCreative() && !research.consumeNetworkCompute(cost)) {
            research.restartNetworkComputeRequest(PlayerResearchSavedData.machineRequestSource(
                    "probe_launch_terminal", level, worldPosition),
                    cost.subtract(research.computeStored()).max(BigInteger.ZERO));
            savedData.setDirty();
            status = 3;
            player.displayClientMessage(Component.translatable("message.ultratech.probe_launch.need_compute").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        items.extractItem(PROBE_SLOT, 1, false);
        items.extractItem(FUEL_SLOT, SOLID_ROCKET_FUEL_ITEMS_PER_LAUNCH, false);
        probeState.launch(targetBody, worldPosition.getX(), worldPosition.getZ(), probeTier.level());
        savedData.setDirty();
        probes.setDirty();
        PlayerProbeSavedData.flush(player.server);
        status = 4 + targetBody;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
        player.displayClientMessage(Component.translatable("message.ultratech.probe_launch.launched", Component.translatable(bodyNameKey(targetBody))).withStyle(ChatFormatting.AQUA), true);
    }

    public ContainerData createDataFor(UUID viewer) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                PlayerProbeSavedData.ProbeState probe = lookupProbe(owner == null ? viewer : owner);
                PlayerResearchSavedData.PlayerResearch research = lookupResearch(owner == null ? viewer : owner);
                int probeTier = insertedProbeTier();
                int nextBody = nextEligibleBody(research, probe, probeTier);
                BigInteger cost = nextBody < 0 ? BigInteger.ZERO : computeCost(nextBody);
                return switch (index) {
                    case 0 -> nextBody;
                    case 1 -> status;
                    case 2 -> probe.progress();
                    case 3 -> probe.signal();
                    case 4 -> probe.body();
                    case 5 -> probe.status();
                    case 6 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeStored());
                    case 7 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeStored());
                    case 8 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeCapacity());
                    case 9 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeCapacity());
                    case 10 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(cost);
                    case 11 -> ComputeBroadcastTerminalBlockEntity.compactExponent(cost);
                    case 12 -> nextBody < 0 ? 0 : fuelCost(nextBody);
                    case 13 -> fuelTicks(items.getStackInSlot(FUEL_SLOT));
                    case 14 -> probeTier;
                    case 15 -> nextBody < 0 ? 0 : SpaceBody.byIndex(nextBody).minProbeTier();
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

    private PlayerResearchSavedData.PlayerResearch lookupResearch(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerResearchSavedData.PlayerResearch();
    }

    private static int nextEligibleBody(PlayerResearchSavedData.PlayerResearch research, PlayerProbeSavedData.ProbeState probe) {
        return nextEligibleBody(research, probe, 0);
    }

    private static int nextEligibleBody(PlayerResearchSavedData.PlayerResearch research, PlayerProbeSavedData.ProbeState probe, int probeTier) {
        for (SpaceBody body : SpaceBody.IMPLEMENTED) {
            if (!body.unlockedBy(research.unlockedStage())) {
                continue;
            }
            if (probeTier > 0 && !body.canUseProbeTier(probeTier)) {
                continue;
            }
            if (probe.canLaunchThread(body.index())) {
                return body.index();
            }
        }
        return -1;
    }

    private int insertedProbeTier() {
        return items.getStackInSlot(PROBE_SLOT).getItem() instanceof PlanetaryProbeItem probeItem ? probeItem.tier().level() : 0;
    }

    private PlayerProbeSavedData.ProbeState lookupProbe(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerProbeSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerProbeSavedData.ProbeState();
    }

    public ItemStackHandler items() {
        return items;
    }

    public void dropContents() {
        if (level == null) {
            return;
        }
        for (int i = 0; i < items.getSlots(); i++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(i));
        }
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
        return Component.translatable("container.ultratech.probe_launch_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ProbeLaunchTerminalMenu(containerId, playerInventory, this, player.getUUID());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", items.serializeNBT());
        tag.putInt("last_target_body", lastTargetBody);
        tag.putInt("status", status);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("inventory"));
        lastTargetBody = tag.contains("last_target_body") ? tag.getInt("last_target_body") : tag.getInt("selected_body");
        status = tag.getInt("status");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }

    public static int fuelTicks(ItemStack stack) {
        return stack.is(ModItems.SOLID_ROCKET_FUEL.get()) ? stack.getCount() * SOLID_ROCKET_FUEL_HEAT : 0;
    }

    public static BigInteger computeCost(int body) {
        if (body < 0) {
            return BigInteger.ZERO;
        }
        long distance = SpaceBody.byIndex(body).distanceKm();
        return BigInteger.valueOf(Math.max(5_000L, distance / 10_000L));
    }

    public static int fuelCost(int body) {
        if (body < 0) {
            return 0;
        }
        return Math.max(800, Math.min(9_600, (int) (SpaceBody.byIndex(body).distanceKm() / 45_000L)));
    }

    public static String bodyNameKey(int body) {
        return SpaceBody.byIndex(body).nameKey();
    }
}
