package com.halfsword.ultratech.blockentity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class WirelessPowerNetwork {
    public static final int REQUEST_COMPUTE_FE_DIVISOR = 100;
    public static final int BROADCAST_MULTIPLIER_NUMERATOR = 12;
    public static final int BROADCAST_MULTIPLIER_DENOMINATOR = 10;
    public static final int INPUT_MULTIPLIER_NUMERATOR = 14;
    public static final int INPUT_MULTIPLIER_DENOMINATOR = 10;
    public static final int MIN_EFFICIENCY_BPS = 8_900;
    public static final int MAX_EFFICIENCY_BPS = 9_400;
    private static final long REQUEST_TIMEOUT_TICKS = 45L;

    private static final Map<UUID, Long> TOTAL_CONSUMED = new HashMap<>();
    private static final Map<UUID, Integer> PEAK_POWER = new HashMap<>();
    private static final Map<UUID, Integer> CONNECTED_DEVICES = new HashMap<>();
    private static final Map<UUID, Map<String, WirelessEnergyRequest>> ENERGY_REQUESTS = new HashMap<>();
    private static final Map<UUID, Map<String, ReceiverNode>> RECEIVER_NODES = new HashMap<>();
    private static final Map<UUID, EnergySnapshot> ENERGY_SNAPSHOTS = new HashMap<>();
    private static final RandomSource RANDOM = RandomSource.create();

    private WirelessPowerNetwork() {
    }

    public static int chargePlayerInventory(Player player, int maxAmount, EnergyExtractor extractor) {
        int remaining = Math.max(0, maxAmount);
        int charged = 0;
        int devices = 0;
        for (ItemStack stack : player.getInventory().items) {
            int moved = chargeStack(stack, remaining, extractor);
            if (moved > 0) {
                charged += moved;
                remaining -= moved;
                devices++;
                if (remaining <= 0) break;
            }
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            int moved = chargeStack(stack, remaining, extractor);
            if (moved > 0) {
                charged += moved;
                remaining -= moved;
                devices++;
                if (remaining <= 0) break;
            }
        }
        if (charged > 0) {
            UUID id = player.getUUID();
            TOTAL_CONSUMED.merge(id, (long) charged, Long::sum);
            PEAK_POWER.merge(id, charged, Math::max);
            CONNECTED_DEVICES.put(id, devices);
        }
        return charged;
    }

    private static int chargeStack(ItemStack stack, int maxAmount, EnergyExtractor extractor) {
        if (stack.isEmpty() || maxAmount <= 0) return 0;
        return stack.getCapability(ForgeCapabilities.ENERGY).map(storage -> {
            if (!storage.canReceive()) return 0;
            int simulated = storage.receiveEnergy(maxAmount, true);
            if (simulated <= 0) return 0;
            int extracted = extractor.extract(simulated);
            return storage.receiveEnergy(extracted, false);
        }).orElse(0);
    }

    public static long totalConsumed(UUID player) { return TOTAL_CONSUMED.getOrDefault(player, 0L); }
    public static int peakPower(UUID player) { return PEAK_POWER.getOrDefault(player, 0); }
    public static int connectedDevices(UUID player) { return CONNECTED_DEVICES.getOrDefault(player, 0); }

    public static long tickReceiver(UUID owner, String terminalId, int priority, boolean standby, long capacity, long stored,
                                    long maxReceive, long gameTime) {
        if (owner == null || terminalId == null) {
            return 0L;
        }
        Map<String, ReceiverNode> nodes = RECEIVER_NODES.computeIfAbsent(owner, ignored -> new LinkedHashMap<>());
        ReceiverNode node = nodes.computeIfAbsent(terminalId, ignored -> new ReceiverNode(gameTime));
        node.priority = Mth.clamp(priority, 0, 2);
        node.standby = standby;
        node.capacity = Math.max(0L, capacity);
        node.stored = Math.max(0L, Math.min(node.capacity, stored));
        node.maxReceive = Math.max(0L, maxReceive);
        node.lastSeen = gameTime;
        allocateReceivers(owner, gameTime);
        return node.lastAllocated;
    }

    public static void removeReceiver(UUID owner, String terminalId) {
        if (owner == null || terminalId == null) {
            return;
        }
        Map<String, ReceiverNode> nodes = RECEIVER_NODES.get(owner);
        if (nodes == null) {
            return;
        }
        nodes.remove(terminalId);
        if (nodes.isEmpty()) {
            RECEIVER_NODES.remove(owner);
        }
    }

    public static void submitEnergyRequest(UUID owner, String terminalId, long requestedFe, long acceptedFe, long gameTime) {
        if (owner == null || terminalId == null) {
            return;
        }
        if (acceptedFe <= 0L) {
            removeEnergyRequest(owner, terminalId);
            return;
        }
        ENERGY_REQUESTS.computeIfAbsent(owner, ignored -> new LinkedHashMap<>())
                .put(terminalId, new WirelessEnergyRequest(owner, terminalId, requestedFe, acceptedFe, gameTime));
    }

    public static void removeEnergyRequest(UUID owner, String terminalId) {
        if (owner == null || terminalId == null) {
            return;
        }
        Map<String, WirelessEnergyRequest> requests = ENERGY_REQUESTS.get(owner);
        if (requests == null) {
            return;
        }
        requests.remove(terminalId);
        if (requests.isEmpty()) {
            ENERGY_REQUESTS.remove(owner);
        }
    }

    public static EnergySnapshot tickBroadcast(UUID owner, long gameTime) {
        if (owner == null) {
            return EnergySnapshot.EMPTY;
        }
        Map<String, WirelessEnergyRequest> requests = ENERGY_REQUESTS.get(owner);
        long total = 0L;
        int active = 0;
        if (requests != null) {
            Iterator<WirelessEnergyRequest> iterator = requests.values().iterator();
            while (iterator.hasNext()) {
                WirelessEnergyRequest request = iterator.next();
                if (gameTime - request.gameTime() > REQUEST_TIMEOUT_TICKS || request.acceptedFe() <= 0L) {
                    iterator.remove();
                    continue;
                }
                total = saturatedAdd(total, request.acceptedFe());
                active++;
            }
            if (requests.isEmpty()) {
                ENERGY_REQUESTS.remove(owner);
            }
        }
        EnergySnapshot previous = ENERGY_SNAPSHOTS.getOrDefault(owner, EnergySnapshot.EMPTY);
        int efficiency = active <= 0 ? 0 : chooseStableEfficiency(previous.efficiencyBps());
        long amplified = multiplyCeil(total, BROADCAST_MULTIPLIER_NUMERATOR, BROADCAST_MULTIPLIER_DENOMINATOR);
        long gridRequest = multiplyCeil(amplified, INPUT_MULTIPLIER_NUMERATOR, INPUT_MULTIPLIER_DENOMINATOR);
        long targetDistribution = multiplyCeil(amplified, efficiency, 10_000);
        long distributable = previous.inputReceivedFe() <= 0L ? 0L : Math.min(previous.inputReceivedFe(), targetDistribution);
        int receivers = onlineReceiverCount(owner, gameTime);
        EnergySnapshot snapshot = new EnergySnapshot(total, amplified, gridRequest, previous.inputReceivedFe(), distributable, efficiency, active, receivers);
        ENERGY_SNAPSHOTS.put(owner, snapshot);
        allocateReceivers(owner, gameTime);
        return snapshot;
    }

    public static EnergySnapshot tickInput(UUID owner, long receivedFe) {
        if (owner == null) {
            return EnergySnapshot.EMPTY;
        }
        EnergySnapshot previous = ENERGY_SNAPSHOTS.getOrDefault(owner, EnergySnapshot.EMPTY);
        long targetDistribution = multiplyCeil(previous.amplifiedFe(), previous.efficiencyBps(), 10_000);
        long distributable = Math.min(Math.max(0L, receivedFe), targetDistribution);
        EnergySnapshot snapshot = new EnergySnapshot(previous.totalRequestedFe(), previous.amplifiedFe(), previous.gridRequestFe(), Math.max(0L, receivedFe), distributable, previous.efficiencyBps(), previous.activeRequestCount(), previous.receiverCount());
        ENERGY_SNAPSHOTS.put(owner, snapshot);
        return snapshot;
    }

    public static EnergySnapshot snapshot(UUID owner) {
        return owner == null ? EnergySnapshot.EMPTY : ENERGY_SNAPSHOTS.getOrDefault(owner, EnergySnapshot.EMPTY);
    }

    public static long allocationFor(UUID owner, String terminalId) {
        if (owner == null || terminalId == null) {
            return 0L;
        }
        Map<String, WirelessEnergyRequest> requests = ENERGY_REQUESTS.get(owner);
        WirelessEnergyRequest request = requests == null ? null : requests.get(terminalId);
        EnergySnapshot snapshot = snapshot(owner);
        if (request == null || snapshot.totalRequestedFe() <= 0L || snapshot.distributableFe() <= 0L) {
            return 0L;
        }
        long desired = multiplyCeil(request.acceptedFe(), BROADCAST_MULTIPLIER_NUMERATOR * snapshot.efficiencyBps(), BROADCAST_MULTIPLIER_DENOMINATOR * 10_000);
        long allDesired = multiplyCeil(snapshot.amplifiedFe(), snapshot.efficiencyBps(), 10_000);
        if (allDesired <= 0L || snapshot.distributableFe() >= allDesired) {
            return desired;
        }
        return multiplyFloor(desired, snapshot.distributableFe(), allDesired);
    }

    public static long computeCostForEnergyRequest(long requestedFe) {
        if (requestedFe <= 0L) {
            return 0L;
        }
        return Math.max(1L, multiplyCeil(requestedFe, 1, REQUEST_COMPUTE_FE_DIVISOR));
    }

    private static void allocateReceivers(UUID owner, long gameTime) {
        Map<String, ReceiverNode> nodes = RECEIVER_NODES.get(owner);
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        Iterator<ReceiverNode> cleanup = nodes.values().iterator();
        while (cleanup.hasNext()) {
            ReceiverNode node = cleanup.next();
            if (gameTime - node.lastSeen > REQUEST_TIMEOUT_TICKS) {
                cleanup.remove();
            } else {
                node.lastAllocated = 0L;
            }
        }
        if (nodes.isEmpty()) {
            RECEIVER_NODES.remove(owner);
            return;
        }
        EnergySnapshot snapshot = ENERGY_SNAPSHOTS.getOrDefault(owner, EnergySnapshot.EMPTY);
        long available = snapshot.distributableFe();
        if (available <= 0L) {
            return;
        }
        for (int priority = 2; priority >= 0 && available > 0L; priority--) {
            available = allocatePriorityGroup(nodes.values(), priority, available);
        }
    }

    private static long allocatePriorityGroup(Iterable<ReceiverNode> nodes, int priority, long available) {
        List<ReceiverNode> group = new ArrayList<>();
        for (ReceiverNode node : nodes) {
            if (node.priority == priority && !node.standby && node.capacity > node.stored && node.maxReceive > 0L) {
                group.add(node);
            }
        }
        group.sort(Comparator.comparingLong(node -> node.firstSeen));
        while (available > 0L && !group.isEmpty()) {
            long share = Math.max(1L, available / group.size());
            long usedThisRound = 0L;
            Iterator<ReceiverNode> iterator = group.iterator();
            while (iterator.hasNext() && available > 0L) {
                ReceiverNode node = iterator.next();
                long free = node.capacity - node.stored - node.lastAllocated;
                long speedLeft = node.maxReceive - node.lastAllocated;
                long room = Math.min(free, speedLeft);
                if (room <= 0L) {
                    iterator.remove();
                    continue;
                }
                long allocated = Math.min(available, Math.min(room, share));
                node.lastAllocated = saturatedAdd(node.lastAllocated, allocated);
                available -= allocated;
                usedThisRound += allocated;
                if (room <= allocated) {
                    iterator.remove();
                }
            }
            if (usedThisRound <= 0L) {
                break;
            }
        }
        return available;
    }

    @SuppressWarnings("unused")
    private static long allocatePriorityGroupSequentially(Iterable<ReceiverNode> nodes, int priority, long available) {
        for (ReceiverNode node : nodes) {
            if (available <= 0L) {
                break;
            }
            if (node.priority != priority || node.standby || node.capacity <= node.stored || node.maxReceive <= 0L) {
                continue;
            }
            long free = node.capacity - node.stored;
            long allocated = Math.min(available, Math.min(free, node.maxReceive));
            node.lastAllocated = allocated;
            available -= allocated;
        }
        return available;
    }

    private static int onlineReceiverCount(UUID owner, long gameTime) {
        Map<String, ReceiverNode> nodes = RECEIVER_NODES.get(owner);
        if (nodes == null || nodes.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (ReceiverNode node : nodes.values()) {
            if (!node.standby && gameTime - node.lastSeen <= REQUEST_TIMEOUT_TICKS) {
                count++;
            }
        }
        return count;
    }

    private static int chooseStableEfficiency(int previousBps) {
        if (previousBps <= 0) {
            return Mth.nextInt(RANDOM, MIN_EFFICIENCY_BPS, MAX_EFFICIENCY_BPS);
        }
        int drift = Mth.nextInt(RANDOM, -35, 35);
        return Mth.clamp(previousBps + drift, MIN_EFFICIENCY_BPS, MAX_EFFICIENCY_BPS);
    }

    private static long multiplyCeil(long value, long numerator, long denominator) {
        if (value <= 0L || numerator <= 0L || denominator <= 0L) {
            return 0L;
        }
        if (value > Long.MAX_VALUE / numerator) {
            return Long.MAX_VALUE;
        }
        long product = value * numerator;
        return product / denominator + (product % denominator == 0L ? 0L : 1L);
    }

    private static long multiplyFloor(long value, long numerator, long denominator) {
        if (value <= 0L || numerator <= 0L || denominator <= 0L) {
            return 0L;
        }
        if (value > Long.MAX_VALUE / numerator) {
            return Long.MAX_VALUE;
        }
        return (value * numerator) / denominator;
    }

    private static long saturatedAdd(long left, long right) {
        if (right > 0L && left > Long.MAX_VALUE - right) {
            return Long.MAX_VALUE;
        }
        return left + right;
    }

    public record EnergySnapshot(long totalRequestedFe, long amplifiedFe, long gridRequestFe, long inputReceivedFe,
                                 long distributableFe, int efficiencyBps, int activeRequestCount, int receiverCount) {
        public static final EnergySnapshot EMPTY = new EnergySnapshot(0L, 0L, 0L, 0L, 0L, 0, 0, 0);
    }

    private static final class ReceiverNode {
        private final long firstSeen;
        private int priority = 1;
        private boolean standby;
        private long capacity;
        private long stored;
        private long maxReceive;
        private long lastSeen;
        private long lastAllocated;

        private ReceiverNode(long firstSeen) {
            this.firstSeen = firstSeen;
            this.lastSeen = firstSeen;
        }
    }

    @FunctionalInterface
    public interface EnergyExtractor {
        int extract(int amount);
    }
}
