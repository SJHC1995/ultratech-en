package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.WirelessPowerComponent;
import com.halfsword.ultratech.item.IdentityCardItem;
import com.halfsword.ultratech.menu.WirelessPowerMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class WirelessPowerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int CARD_SLOT = 0;
    private static final int DATA_COUNT = 37;
    private static final int DEFAULT_REQUEST_FE = 1_000;
    private static final int MAX_REQUEST_FE = 2_000_000_000;

    private WirelessPowerComponent component;
    private final ManagedEnergyStorage energyStorage;
    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null) level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof IdentityCardItem;
        }
    };
    private final Map<UUID, String> boundPlayers = new LinkedHashMap<>();
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private LazyOptional<IItemHandler> lazyItems = LazyOptional.empty();

    private UUID owner;
    private long targetRequestFe;
    private long acceptedRequestFe;
    private long allocatedFe;
    private long computeCost;
    private long totalRequestedFe;
    private long amplifiedFe;
    private long gridRequestFe;
    private long inputReceivedFe;
    private long cumulativeReceivedFe;
    private int receiverPriority = 1;
    private boolean receiverStandby;
    private boolean receiverConnected;
    private int receiverCount;
    private int efficiencyBps;
    private int activeRequestCount;
    private int lastOutput;
    private int chargedTotal;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored();
                case 1 -> energyStorage.getMaxEnergyStored();
                case 2 -> component.transfer();
                case 3 -> lastOutput;
                case 4 -> component.lossPercent();
                case 5 -> boundPlayers.size();
                case 6 -> component.ordinal();
                case 7 -> chargedTotal;
                case 8 -> hasCard() ? 1 : 0;
                case 9 -> low(cardTotalConsumed());
                case 10 -> high(cardTotalConsumed());
                case 11 -> cardPeakPower();
                case 12 -> cardConnectedDevices();
                case 13 -> compactMantissa(targetRequestFe);
                case 14 -> compactExponent(targetRequestFe);
                case 15 -> compactMantissa(acceptedRequestFe);
                case 16 -> compactExponent(acceptedRequestFe);
                case 17 -> compactMantissa(allocatedFe);
                case 18 -> compactExponent(allocatedFe);
                case 19 -> compactMantissa(computeCost);
                case 20 -> compactExponent(computeCost);
                case 21 -> compactMantissa(totalRequestedFe);
                case 22 -> compactExponent(totalRequestedFe);
                case 23 -> compactMantissa(amplifiedFe);
                case 24 -> compactExponent(amplifiedFe);
                case 25 -> compactMantissa(gridRequestFe);
                case 26 -> compactExponent(gridRequestFe);
                case 27 -> compactMantissa(inputReceivedFe);
                case 28 -> compactExponent(inputReceivedFe);
                case 29 -> efficiencyBps;
                case 30 -> activeRequestCount;
                case 31 -> receiverPriority;
                case 32 -> receiverStandby ? 1 : 0;
                case 33 -> compactMantissa(cumulativeReceivedFe);
                case 34 -> compactExponent(cumulativeReceivedFe);
                case 35 -> receiverConnected ? 1 : 0;
                case 36 -> receiverCount;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) energyStorage.setEnergy(value);
            if (index == 13) targetRequestFe = MthLike.clamp(value, 0, MAX_REQUEST_FE);
        }

        @Override
        public int getCount() { return DATA_COUNT; }
    };

    public WirelessPowerBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, componentFromState(state));
    }

    public WirelessPowerBlockEntity(BlockPos pos, BlockState state, WirelessPowerComponent component) {
        super(ModBlockEntities.WIRELESS_POWER.get(), pos, state);
        this.component = component;
        this.energyStorage = new ManagedEnergyStorage(component.capacity(), component.transfer(), component.transfer());
        this.targetRequestFe = component == WirelessPowerComponent.ENERGY_REQUEST_TERMINAL ? DEFAULT_REQUEST_FE : 0L;
    }

    private static WirelessPowerComponent componentFromState(BlockState state) {
        if (state.getBlock() instanceof com.halfsword.ultratech.block.WirelessPowerBlock block) return block.component();
        return WirelessPowerComponent.HUB;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WirelessPowerBlockEntity wireless) {
        wireless.component = componentFromState(state);
        wireless.lastOutput = 0;
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (wireless.component == WirelessPowerComponent.ENERGY_REQUEST_TERMINAL) {
            wireless.tickEnergyRequest(serverLevel);
        } else if (wireless.component == WirelessPowerComponent.POWER_BROADCAST_TERMINAL) {
            wireless.tickPowerBroadcast(serverLevel);
        } else if (wireless.component == WirelessPowerComponent.POWER_NETWORK_INPUT_TERMINAL) {
            wireless.tickPowerInput(serverLevel);
        } else if (wireless.component.isEnergyReceiver()) {
            wireless.tickEnergyReceiver(serverLevel);
        } else if (wireless.component == WirelessPowerComponent.HUB) {
            for (ServerPlayer player : serverLevel.players()) {
                if (wireless.boundPlayers.containsKey(player.getUUID())) {
                    int moved = WirelessPowerNetwork.chargePlayerInventory(player, wireless.component.transfer(), amount -> wireless.energyStorage.extractInternal(amount));
                    wireless.lastOutput += moved;
                    wireless.chargedTotal += moved;
                }
            }
        } else if (wireless.component == WirelessPowerComponent.CHARGING_PLATE) {
            for (Player player : level.players()) {
                if (player.blockPosition().equals(pos.above())) {
                    int moved = WirelessPowerNetwork.chargePlayerInventory(player, wireless.component.transfer(), amount -> wireless.energyStorage.extractInternal(amount));
                    wireless.lastOutput += moved;
                    wireless.chargedTotal += moved;
                }
            }
        }
        if (wireless.lastOutput > 0) setChanged(level, pos, state);
    }

    private void tickEnergyRequest(ServerLevel serverLevel) {
        if (owner == null) {
            clearRequestState();
            return;
        }
        long gameTime = serverLevel.getGameTime();
        computeCost = WirelessPowerNetwork.computeCostForEnergyRequest(targetRequestFe);
        if (targetRequestFe <= 0L || computeCost <= 0L) {
            clearRequestState();
            WirelessPowerNetwork.removeEnergyRequest(owner, terminalId());
            return;
        }
        if (gameTime % 20L == 0L) {
            PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
            PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(owner);
            BigInteger cost = BigInteger.valueOf(computeCost);
            BigInteger consumed = research.consumeNetworkComputeUpTo(cost);
            if (consumed.compareTo(cost) < 0) {
                research.requestNetworkCompute(PlayerResearchSavedData.machineRequestSource(
                        "wireless_power_request", serverLevel, worldPosition), cost.subtract(consumed));
            } else {
                research.clearNetworkComputeRequest(PlayerResearchSavedData.machineRequestSource(
                        "wireless_power_request", serverLevel, worldPosition));
            }
            acceptedRequestFe = Math.min(targetRequestFe, consumed.longValue() * WirelessPowerNetwork.REQUEST_COMPUTE_FE_DIVISOR);
            savedData.setDirty();
            if (acceptedRequestFe > 0L) {
                WirelessPowerNetwork.submitEnergyRequest(owner, terminalId(), targetRequestFe, acceptedRequestFe, gameTime);
            } else {
                WirelessPowerNetwork.removeEnergyRequest(owner, terminalId());
            }
        }
        allocatedFe = WirelessPowerNetwork.allocationFor(owner, terminalId());
        applySnapshot(WirelessPowerNetwork.snapshot(owner));
        setChanged();
    }

    private void tickEnergyReceiver(ServerLevel serverLevel) {
        if (owner == null) {
            clearNetworkState();
            receiverConnected = false;
            lastOutput = 0;
            return;
        }
        WirelessPowerNetwork.EnergySnapshot snapshot = WirelessPowerNetwork.snapshot(owner);
        applySnapshot(snapshot);
        long allocation = WirelessPowerNetwork.tickReceiver(owner, terminalId(), receiverPriority, receiverStandby,
                energyStorage.getMaxEnergyStored(), energyStorage.getEnergyStored(), component.transfer(), serverLevel.getGameTime());
        int received = allocation <= 0L ? 0 : energyStorage.receiveEnergy((int) Math.min(Integer.MAX_VALUE, allocation), false);
        lastOutput = received;
        if (received > 0) {
            cumulativeReceivedFe = saturatedAdd(cumulativeReceivedFe, received);
        }
        receiverConnected = !receiverStandby && owner != null && (snapshot.activeRequestCount() > 0 || snapshot.inputReceivedFe() > 0L || snapshot.receiverCount() > 0);
        chargeNearbyPlayers(serverLevel);
        setChanged();
    }

    private void chargeNearbyPlayers(ServerLevel serverLevel) {
        if (energyStorage.getEnergyStored() <= 0) {
            return;
        }
        AABB area = new AABB(worldPosition).inflate(2.0D);
        for (Player player : serverLevel.getEntitiesOfClass(Player.class, area)) {
            int budget = Math.min(component.transfer(), energyStorage.getEnergyStored());
            if (budget <= 0) {
                return;
            }
            WirelessPowerNetwork.chargePlayerInventory(player, budget, amount -> energyStorage.extractInternal(amount));
        }
    }

    private void tickPowerBroadcast(ServerLevel serverLevel) {
        if (owner == null) {
            clearNetworkState();
            return;
        }
        WirelessPowerNetwork.EnergySnapshot snapshot = WirelessPowerNetwork.tickBroadcast(owner, serverLevel.getGameTime());
        applySnapshot(snapshot);
        setChanged();
    }

    private void tickPowerInput(ServerLevel serverLevel) {
        if (owner == null) {
            clearNetworkState();
            return;
        }
        WirelessPowerNetwork.EnergySnapshot beforePull = WirelessPowerNetwork.snapshot(owner);
        gridRequestFe = beforePull.gridRequestFe();
        int needed = (int) Math.min(Integer.MAX_VALUE, Math.max(0L, gridRequestFe - energyStorage.getEnergyStored()));
        if (needed > 0) {
            pullEnergyFromNeighbors(serverLevel, needed);
        }
        int received = Math.min(energyStorage.getEnergyStored(), (int) Math.min(Integer.MAX_VALUE, gridRequestFe));
        inputReceivedFe = received;
        if (received > 0) {
            energyStorage.extractInternal(received);
        }
        WirelessPowerNetwork.EnergySnapshot snapshot = WirelessPowerNetwork.tickInput(owner, inputReceivedFe);
        applySnapshot(snapshot);
        setChanged();
    }

    private void pullEnergyFromNeighbors(ServerLevel serverLevel, int needed) {
        int remaining = needed;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) {
                break;
            }
            BlockEntity neighbor = serverLevel.getBlockEntity(worldPosition.relative(direction));
            if (neighbor == null) {
                continue;
            }
            Direction neighborSide = direction.getOpposite();
            int request = remaining;
            int pulled = neighbor.getCapability(ForgeCapabilities.ENERGY, neighborSide)
                    .map(storage -> {
                        if (!storage.canExtract()) {
                            return 0;
                        }
                        int canReceive = energyStorage.receiveEnergy(request, true);
                        if (canReceive <= 0) {
                            return 0;
                        }
                        int extracted = storage.extractEnergy(canReceive, false);
                        return energyStorage.receiveEnergy(extracted, false);
                    }).orElse(0);
            remaining -= pulled;
        }
    }

    public void setOwner(ServerPlayer player) {
        if (player != null) {
            owner = player.getUUID();
            setChanged();
        }
    }

    public void setTargetRequestFe(long targetRequestFe) {
        this.targetRequestFe = Math.max(0L, Math.min(MAX_REQUEST_FE, targetRequestFe));
        setChanged();
    }

    public void adjustTargetRequestFe(long deltaFe) {
        // Clamp the delta before addition: the stored target is already bounded.
        long boundedDelta = Math.max(-MAX_REQUEST_FE, Math.min(MAX_REQUEST_FE, deltaFe));
        setTargetRequestFe(targetRequestFe + boundedDelta);
    }

    public boolean canConfigure(Player player) {
        return player instanceof ServerPlayer && (player.hasPermissions(2)
                || owner != null && owner.equals(player.getUUID()));
    }

    public long targetRequestFe() {
        return targetRequestFe;
    }

    private void applySnapshot(WirelessPowerNetwork.EnergySnapshot snapshot) {
        totalRequestedFe = snapshot.totalRequestedFe();
        amplifiedFe = snapshot.amplifiedFe();
        gridRequestFe = snapshot.gridRequestFe();
        inputReceivedFe = snapshot.inputReceivedFe();
        efficiencyBps = snapshot.efficiencyBps();
        activeRequestCount = snapshot.activeRequestCount();
        receiverCount = snapshot.receiverCount();
    }

    private void clearRequestState() {
        acceptedRequestFe = 0L;
        allocatedFe = 0L;
        computeCost = 0L;
        clearNetworkState();
    }

    private void clearNetworkState() {
        totalRequestedFe = 0L;
        amplifiedFe = 0L;
        gridRequestFe = 0L;
        inputReceivedFe = 0L;
        efficiencyBps = 0;
        activeRequestCount = 0;
        receiverCount = 0;
    }

    private String terminalId() {
        return level == null ? worldPosition.toShortString() : WirelessEnergyRequest.terminalId(level.dimension(), worldPosition);
    }

    public void cycleReceiverPriority() {
        receiverPriority = (receiverPriority + 1) % 3;
        setChanged();
    }

    public void toggleReceiverStandby() {
        receiverStandby = !receiverStandby;
        if (receiverStandby && owner != null) {
            WirelessPowerNetwork.removeReceiver(owner, terminalId());
        }
        setChanged();
    }

    public void removeNetworkRegistrations() {
        if (owner != null) {
            WirelessPowerNetwork.removeEnergyRequest(owner, terminalId());
            WirelessPowerNetwork.removeReceiver(owner, terminalId());
        }
    }

    public boolean bindCard(Player player, ItemStack stack) {
        if (!canConfigure(player) || component != WirelessPowerComponent.HUB) {
            return false;
        }
        UUID uuid = IdentityCardItem.ownerUuid(stack);
        if (uuid != null) {
            boundPlayers.put(uuid, IdentityCardItem.ownerName(stack));
            setChanged();
            return true;
        }
        return false;
    }

    public boolean hasCard() {
        return !itemHandler.getStackInSlot(CARD_SLOT).isEmpty() && itemHandler.getStackInSlot(CARD_SLOT).getItem() instanceof IdentityCardItem;
    }

    private UUID cardUuid() {
        ItemStack card = itemHandler.getStackInSlot(CARD_SLOT);
        return IdentityCardItem.ownerUuid(card);
    }

    private long cardTotalConsumed() {
        UUID uuid = cardUuid();
        return uuid == null ? 0L : WirelessPowerNetwork.totalConsumed(uuid);
    }

    private int cardPeakPower() {
        UUID uuid = cardUuid();
        return uuid == null ? 0 : WirelessPowerNetwork.peakPower(uuid);
    }

    public int cardConnectedDevices() {
        UUID uuid = cardUuid();
        return uuid == null ? 0 : WirelessPowerNetwork.connectedDevices(uuid);
    }

    public WirelessPowerComponent component() { return component; }
    public ItemStackHandler getItemHandler() { return itemHandler; }
    public ContainerData getData() { return data; }

    public void dropContents() {
        if (level != null) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), itemHandler.getStackInSlot(0));
    }

    @Override
    public Component getDisplayName() { return Component.translatable("container.ultratech." + component.id()); }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return canConfigure(player) ? new WirelessPowerMenu(containerId, playerInventory, this) : null;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyEnergy = LazyOptional.of(() -> energyStorage);
        lazyItems = LazyOptional.of(() -> itemHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
        lazyItems.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) return lazyEnergy.cast();
        if (capability == ForgeCapabilities.ITEM_HANDLER) return lazyItems.cast();
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("component", component.ordinal());
        tag.putInt("energy", energyStorage.getEnergyStored());
        if (owner != null) tag.putUUID("owner", owner);
        tag.putLong("target_request_fe", targetRequestFe);
        tag.putLong("accepted_request_fe", acceptedRequestFe);
        tag.putLong("allocated_fe", allocatedFe);
        tag.putLong("cumulative_received_fe", cumulativeReceivedFe);
        tag.putInt("receiver_priority", receiverPriority);
        tag.putBoolean("receiver_standby", receiverStandby);
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("charged_total", chargedTotal);
        ListTag players = new ListTag();
        for (Map.Entry<UUID, String> entry : boundPlayers.entrySet()) {
            CompoundTag playerTag = new CompoundTag();
            playerTag.putUUID("uuid", entry.getKey());
            playerTag.putString("name", entry.getValue());
            players.add(playerTag);
        }
        tag.put("bound_players", players);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("component")) {
            int idx = Math.max(0, Math.min(WirelessPowerComponent.values().length - 1, tag.getInt("component")));
            component = WirelessPowerComponent.values()[idx];
        }
        energyStorage.setEnergy(tag.getInt("energy"));
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        targetRequestFe = tag.contains("target_request_fe") ? Math.max(0L, Math.min(MAX_REQUEST_FE, tag.getLong("target_request_fe"))) : (component == WirelessPowerComponent.ENERGY_REQUEST_TERMINAL ? DEFAULT_REQUEST_FE : 0L);
        acceptedRequestFe = Math.max(0L, tag.getLong("accepted_request_fe"));
        allocatedFe = Math.max(0L, tag.getLong("allocated_fe"));
        cumulativeReceivedFe = Math.max(0L, tag.getLong("cumulative_received_fe"));
        receiverPriority = Math.max(0, Math.min(2, tag.getInt("receiver_priority")));
        receiverStandby = tag.getBoolean("receiver_standby");
        itemHandler.deserializeNBT(tag.getCompound("inventory"));
        chargedTotal = tag.getInt("charged_total");
        boundPlayers.clear();
        ListTag players = tag.getList("bound_players", Tag.TAG_COMPOUND);
        for (int i = 0; i < players.size(); i++) {
            CompoundTag playerTag = players.getCompound(i);
            boundPlayers.put(playerTag.getUUID("uuid"), playerTag.getString("name"));
        }
    }

    private static int low(long value) { return (int) (value & 0xFFFFFFFFL); }
    private static int high(long value) { return (int) ((value >>> 32) & 0xFFFFFFFFL); }
    private static long saturatedAdd(long left, long right) {
        return right > 0L && left > Long.MAX_VALUE - right ? Long.MAX_VALUE : left + Math.max(0L, right);
    }
    private static int compactMantissa(long value) {
        if (value <= 0L) return 0;
        String digits = Long.toString(value);
        if (digits.length() <= 6) return Integer.parseInt(digits);
        return Integer.parseInt(digits.substring(0, 6));
    }
    private static int compactExponent(long value) {
        if (value <= 0L) return 0;
        return Math.max(0, Long.toString(value).length() - 6);
    }

    private static final class MthLike {
        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }
    }
}
