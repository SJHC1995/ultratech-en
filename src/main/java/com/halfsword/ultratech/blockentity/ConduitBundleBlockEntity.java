package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.ConnectedPipeBlock;
import com.halfsword.ultratech.block.ConduitBundleBlock;
import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.IStrainEnergyStorage;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.util.ConduitLinkRules;
import com.halfsword.ultratech.util.ConduitVisualState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.client.model.data.ModelData;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class ConduitBundleBlockEntity extends BlockEntity implements SideModeBlockEntity {
    public static final int MAX_CONDUIT_KINDS = 4;
    private static final Comparator<BlockPos> POS_COMPARATOR = Comparator
            .comparingInt((BlockPos pos) -> pos.getX())
            .thenComparingInt(pos -> pos.getY())
            .thenComparingInt(pos -> pos.getZ());

    private final int[] conduitTiers = new int[ConduitKind.values().length];
    private final int[] sideModes = new int[Direction.values().length];
    private final int[] itemRemainders = new int[ConduitKind.values().length];
    private final int[] lastTransfer = new int[ConduitKind.values().length];
    private int lastRedstoneSignal;
    private volatile ConduitVisualState visualState = ConduitVisualState.EMPTY;
    private volatile ModelData modelData = ModelData.builder().with(ConduitVisualState.PROPERTY, visualState).build();

    public ConduitBundleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONDUIT_BUNDLE.get(), pos, state);
        Arrays.fill(conduitTiers, -1);
        for (Direction direction : Direction.values()) {
            sideModes[direction.ordinal()] = MODE_BOTH;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ConduitBundleBlockEntity bundle) {
        bundle.tickServer(level, pos);
    }

    private void tickServer(Level level, BlockPos pos) {
        if (level.getGameTime() % 20L == 0L && getBlockState().getBlock() instanceof ConnectedPipeBlock pipe) {
            pipe.refreshConnections(level, pos);
        }
        if (level.getGameTime() % 2L == 0L) {
            Arrays.fill(lastTransfer, 0);
        }
        for (ConduitKind kind : ConduitKind.values()) {
            if (!hasConduit(kind)) {
                continue;
            }
            NetworkView network = collectNetwork(level, pos, kind);
            if (!pos.equals(network.controller())) {
                continue;
            }
            switch (kind) {
                case ITEM -> transferItems(level, kind, network);
                case STRAIN -> transferStrain(level, kind, network);
                case FLUID, GAS -> transferFluids(level, kind, network);
                case ELECTRIC, ADVANCED_ENERGY, THERMAL -> transferEnergy(level, kind, network);
                case REDSTONE -> updateRedstone(level, kind, network);
            }
        }
    }

    public boolean hasConduit(ConduitKind kind) {
        return conduitTiers[kind.ordinal()] >= 0;
    }

    /** Shared symmetric edge rule for an adjacent bundle, used by models and traversal. */
    public boolean canLinkTo(ConduitKind kind, Direction direction, ConduitBundleBlockEntity neighbor) {
        return ConduitLinkRules.canLink(hasConduit(kind), getSideMode(direction),
                neighbor.hasConduit(kind), neighbor.getSideMode(direction.getOpposite()));
    }

    public int conduitCount() {
        int count = 0;
        for (int tier : conduitTiers) {
            if (tier >= 0) {
                count++;
            }
        }
        return count;
    }

    public boolean canAddConduit(ConduitKind kind) {
        return hasConduit(kind) || conduitCount() < MAX_CONDUIT_KINDS;
    }

    public boolean addConduit(ConduitKind kind, ConduitTier tier) {
        int tierIndex = ConduitTier.TIERS.indexOf(tier);
        if (tierIndex < 0 || !kind.isAvailableFor(tier) || !canAddConduit(kind)
                || tierIndex <= conduitTiers[kind.ordinal()]) {
            return false;
        }
        conduitTiers[kind.ordinal()] = tierIndex;
        setChangedAndSync();
        return true;
    }

    /** Plain recovery items only; never copy shared modes, counters or timing. */
    public List<ItemStack> installedConduitDrops() {
        List<ItemStack> drops = new ArrayList<>();
        for (ConduitKind kind : ConduitKind.values()) {
            ConduitTier tier = tierFor(kind);
            if (tier != null && kind.isAvailableFor(tier)) {
                drops.add(new ItemStack(ModItems.CONDUIT_ITEMS.get(tier.id()).get(kind.id()).get()));
            }
        }
        return drops;
    }

    public ConduitTier tierFor(ConduitKind kind) {
        int index = conduitTiers[kind.ordinal()];
        if (index < 0 || index >= ConduitTier.TIERS.size()) {
            return null;
        }
        return ConduitTier.TIERS.get(index);
    }

    public int lastTransfer(ConduitKind kind) {
        return lastTransfer[kind.ordinal()];
    }

    public int lastRedstoneSignal() {
        return lastRedstoneSignal;
    }

    @Override
    public int getSideMode(Direction direction) {
        return sideModes[direction.ordinal()];
    }

    @Override
    public void setSideMode(Direction direction, int mode) {
        int next = SideModeBlockEntity.clampMode(mode);
        if (sideModes[direction.ordinal()] == next) return;
        sideModes[direction.ordinal()] = next;
        setChangedAndSync();
    }

    public ConduitVisualState visualState() { return visualState; }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide) requestModelDataUpdate();
        else refreshVisualState();
    }

    private ConduitVisualState captureVisualState() {
        int[] links = new int[conduitTiers.length];
        int[] endpoints = new int[conduitTiers.length];
        int gasOffsetFaces = 0, gasMachineFaces = 0;
        int fluidOffsetFaces = 0, fluidMachineFaces = 0;
        int electricMachineFaces = 0;
        if (level != null && !level.isClientSide && getBlockState().getBlock() instanceof ConduitBundleBlock block) {
            for (ConduitKind kind : ConduitKind.values()) {
                if (!hasConduit(kind)) continue;
                for (Direction face : Direction.values()) {
                    // A visual snapshot never requests an unloaded neighbor chunk.
                    if (!level.hasChunkAt(worldPosition.relative(face))) continue;
                    int type = block.connectionType(level, worldPosition, face, kind);
                    if (type != 0) links[kind.ordinal()] |= ConduitVisualState.bit(face);
                    if (type >= 2) endpoints[kind.ordinal()] |= ConduitVisualState.bit(face);
                    if(kind==ConduitKind.ELECTRIC && type==2
                            && !(level.getBlockEntity(worldPosition.relative(face)) instanceof ConduitBundleBlockEntity))
                        electricMachineFaces |= ConduitVisualState.bit(face);
                    if ((kind == ConduitKind.GAS || kind == ConduitKind.FLUID) && type != 0) {
                        BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(face));
                        if (neighbor instanceof ConduitBundleBlockEntity other) {
                            if (other.conduitCount() > 1) {
                                if(kind==ConduitKind.GAS)gasOffsetFaces |= ConduitVisualState.bit(face);
                                else fluidOffsetFaces |= ConduitVisualState.bit(face);
                            }
                        } else if (type == 2) {
                            if(kind==ConduitKind.GAS)gasMachineFaces |= ConduitVisualState.bit(face);
                            else fluidMachineFaces |= ConduitVisualState.bit(face);
                        }
                    }
                }
            }
        }
        return new ConduitVisualState(conduitTiers, sideModes, links, endpoints, gasOffsetFaces, gasMachineFaces,
                fluidOffsetFaces,fluidMachineFaces,electricMachineFaces);
    }

    public boolean refreshVisualState() {
        if (level != null && level.isClientSide) return false;
        ConduitVisualState next = captureVisualState();
        if (next.equals(visualState)) return false;
        applyVisualState(next);
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        return true;
    }

    private void applyVisualState(ConduitVisualState next) {
        if (next.equals(visualState)) return;
        visualState = next;
        modelData = ModelData.builder().with(ConduitVisualState.PROPERTY, next).build();
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public ModelData getModelData() { return modelData; }

    @Override
    public CompoundTag getUpdateTag() {
        return (level != null && !level.isClientSide ? captureVisualState() : visualState).write();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        ConduitVisualState next = ConduitVisualState.read(tag);
        CompoundTag clean = next.write();
        int[] tiers = clean.getIntArray("conduit_tiers");
        int[] modes = clean.getIntArray("side_modes");
        System.arraycopy(tiers, 0, conduitTiers, 0, conduitTiers.length);
        System.arraycopy(modes, 0, sideModes, 0, sideModes.length);
        applyVisualState(next);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) handleUpdateTag(packet.getTag());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putIntArray("conduit_tiers", conduitTiers);
        tag.putIntArray("side_modes", sideModes);
        tag.putIntArray("item_remainders", itemRemainders);
        tag.putIntArray("last_transfer", lastTransfer);
        tag.putInt("last_redstone_signal", lastRedstoneSignal);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        Arrays.fill(conduitTiers, -1);
        if (tag.contains("conduit_tiers")) {
            int[] stored = tag.getIntArray("conduit_tiers");
            for (int i = 0; i < Math.min(conduitTiers.length, stored.length); i++) {
                conduitTiers[i] = stored[i];
            }
        }
        if (tag.contains("side_modes")) {
            int[] modes = tag.getIntArray("side_modes");
            for (int i = 0; i < Math.min(sideModes.length, modes.length); i++) {
                sideModes[i] = SideModeBlockEntity.clampMode(modes[i]);
            }
        }
        if (tag.contains("item_remainders")) {
            int[] remainders = tag.getIntArray("item_remainders");
            for (int i = 0; i < Math.min(itemRemainders.length, remainders.length); i++) {
                itemRemainders[i] = Math.max(0, remainders[i]);
            }
        }
        if (tag.contains("last_transfer")) {
            int[] transferred = tag.getIntArray("last_transfer");
            for (int i = 0; i < Math.min(lastTransfer.length, transferred.length); i++) {
                lastTransfer[i] = Math.max(0, transferred[i]);
            }
        }
        lastRedstoneSignal = tag.getInt("last_redstone_signal");
        applyVisualState(new ConduitVisualState(conduitTiers, sideModes, new int[conduitTiers.length], new int[conduitTiers.length]));
    }

    private NetworkView collectNetwork(Level level, BlockPos start, ConduitKind kind) {
        Map<BlockPos, ConduitBundleBlockEntity> members = new HashMap<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty()) {
            BlockPos current = queue.remove();
            BlockEntity entity = level.getBlockEntity(current);
            if (!(entity instanceof ConduitBundleBlockEntity bundle) || !bundle.hasConduit(kind)) {
                continue;
            }
            members.put(current.immutable(), bundle);
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                if (visited.contains(next)) {
                    continue;
                }
                BlockEntity nextEntity = level.getBlockEntity(next);
                if (nextEntity instanceof ConduitBundleBlockEntity nextBundle && bundle.canLinkTo(kind, direction, nextBundle)) {
                    // A rejected edge must not hide a valid alternate route to this node.
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        BlockPos controller = members.keySet().stream().min(POS_COMPARATOR).orElse(start);
        ConduitTier rateTier = members.values().stream()
                .map(bundle -> bundle.tierFor(kind))
                .filter(tier -> tier != null)
                .min(Comparator.comparingInt(ConduitTier.TIERS::indexOf))
                .orElse(ConduitTier.TIERS.get(0));
        return new NetworkView(members, controller, rateTier);
    }

    private void forEachExternalEndpoint(Level level, ConduitKind kind, NetworkView network, EndpointVisitor visitor) {
        for (Map.Entry<BlockPos, ConduitBundleBlockEntity> entry : network.members().entrySet()) {
            BlockPos pipePos = entry.getKey();
            ConduitBundleBlockEntity pipe = entry.getValue();
            for (Direction direction : Direction.values()) {
                if (isConduitMember(level, pipePos, direction, kind)) {
                    continue;
                }
                BlockEntity neighbor = level.getBlockEntity(pipePos.relative(direction));
                if (neighbor != null) {
                    visitor.visit(pipe, pipePos, direction, neighbor);
                }
            }
        }
    }

    private void transferItems(Level level, ConduitKind kind, NetworkView network) {
        int index = kind.ordinal();
        int perSecond = Math.max(1, kind.rate(network.rateTier()));
        itemRemainders[index] += perSecond;
        int budget = itemRemainders[index] / 20;
        itemRemainders[index] %= 20;
        if (budget <= 0) {
            return;
        }
        List<ItemEndpoint> sources = new ArrayList<>();
        List<ItemEndpoint> targets = new ArrayList<>();
        forEachExternalEndpoint(level, kind, network, (pipe, pipePos, direction, neighbor) -> {
            IItemHandler handler = neighbor.getCapability(ForgeCapabilities.ITEM_HANDLER, direction.getOpposite()).orElse(null);
            if (handler != null) {
                if (pipe.canSideInput(direction)) {
                    sources.add(new ItemEndpoint(handler));
                }
                if (pipe.canSideOutput(direction)) {
                    targets.add(new ItemEndpoint(handler));
                }
            }
        });
        int moved = 0;
        outer:
        for (ItemEndpoint source : sources) {
            for (ItemEndpoint target : targets) {
                if (source.handler() == target.handler()) {
                    continue;
                }
                while (moved < budget) {
                    int amount = moveItems(source.handler(), target.handler(), budget - moved);
                    if (amount <= 0) {
                        break;
                    }
                    moved += amount;
                }
                if (moved >= budget) {
                    break outer;
                }
            }
        }
        if (moved > 0) {
            setNetworkTransfer(level, network, kind, moved);
        }
    }

    private int moveItems(IItemHandler source, IItemHandler target, int maxCount) {
        for (int sourceSlot = 0; sourceSlot < source.getSlots(); sourceSlot++) {
            ItemStack simulatedExtract = source.extractItem(sourceSlot, maxCount, true);
            if (simulatedExtract.isEmpty()) {
                continue;
            }
            ItemStack remaining = insertItem(target, simulatedExtract.copy(), true);
            int accepted = simulatedExtract.getCount() - remaining.getCount();
            if (accepted <= 0) {
                continue;
            }
            ItemStack extracted = source.extractItem(sourceSlot, accepted, false);
            ItemStack realRemaining = insertItem(target, extracted, false);
            return Math.max(0, accepted - realRemaining.getCount());
        }
        return 0;
    }

    private ItemStack insertItem(IItemHandler target, ItemStack stack, boolean simulate) {
        ItemStack remaining = stack;
        for (int slot = 0; slot < target.getSlots() && !remaining.isEmpty(); slot++) {
            remaining = target.insertItem(slot, remaining, simulate);
        }
        return remaining;
    }

    private void transferFluids(Level level, ConduitKind kind, NetworkView network) {
        int rate = Math.max(1, kind.rate(network.rateTier()));
        List<FluidEndpoint> sources = new ArrayList<>();
        List<FluidEndpoint> targets = new ArrayList<>();
        collectFluidEndpoints(level, kind, network, sources, targets);
        int moved = 0;
        outer:
        for (FluidEndpoint source : sources) {
            // A full destination for tank 0 must not starve another fluid in
            // tank 1. Request each candidate by exact fluid AND tags, bounded
            // by the same single network-wide rate budget as before.
            for (int tank = 0; tank < source.handler().getTanks(); tank++) {
                FluidStack candidate = source.handler().getFluidInTank(tank).copy();
                if (candidate.isEmpty()) continue;
                FluidStack simulated = source.handler().drain(new FluidStack(candidate, rate - moved),
                        IFluidHandler.FluidAction.SIMULATE);
                if (simulated.isEmpty()) continue;
                for (FluidEndpoint target : targets) {
                    if (source.handler() == target.handler()) continue;
                    int accepted = target.handler().fill(simulated, IFluidHandler.FluidAction.SIMULATE);
                    if (accepted <= 0) continue;
                    FluidStack drained = source.handler().drain(
                            new FluidStack(candidate, Math.min(accepted, rate - moved)),
                            IFluidHandler.FluidAction.EXECUTE);
                    int filled = target.handler().fill(drained, IFluidHandler.FluidAction.EXECUTE);
                    moved += filled;
                    if (moved >= rate) break outer;
                    simulated = source.handler().drain(new FluidStack(candidate, rate - moved),
                            IFluidHandler.FluidAction.SIMULATE);
                    if (simulated.isEmpty()) break;
                }
            }
        }
        if (moved > 0) {
            setNetworkTransfer(level, network, kind, moved);
        }
    }

    private void collectFluidEndpoints(Level level, ConduitKind kind, NetworkView network, List<FluidEndpoint> sources, List<FluidEndpoint> targets) {
        forEachExternalEndpoint(level, kind, network, (pipe, pipePos, direction, neighbor) -> {
            IFluidHandler handler = neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
            if (handler != null) {
                if (pipe.canSideInput(direction)) {
                    sources.add(new FluidEndpoint(handler));
                }
                if (pipe.canSideOutput(direction)) {
                    targets.add(new FluidEndpoint(handler));
                }
            }
        });
    }

    private void transferStrain(Level level, ConduitKind kind, NetworkView network) {
        int rate = Math.max(1, kind.strainMilliRate(network.rateTier()));
        List<StrainEndpoint> sources = new ArrayList<>();
        List<StrainEndpoint> targets = new ArrayList<>();
        forEachExternalEndpoint(level, kind, network, (pipe, pipePos, direction, neighbor) -> {
            if (!KineticOutputShaftBlockEntity.isValidPipeConnectionTarget(neighbor)) {
                return;
            }
            IStrainEnergyStorage storage = neighbor.getCapability(CapabilityStrainEnergy.STRAIN, direction.getOpposite()).orElse(null);
            if (storage != null) {
                if (pipe.canSideInput(direction) && storage.canExtract()) {
                    sources.add(new StrainEndpoint(storage));
                }
                if (pipe.canSideOutput(direction) && storage.canReceive()) {
                    targets.add(new StrainEndpoint(storage));
                }
            }
        });
        int moved = 0;
        outer:
        for (StrainEndpoint source : sources) {
            int simulatedExtract = source.storage().extractStrain(rate - moved, true);
            if (simulatedExtract <= 0) {
                continue;
            }
            for (StrainEndpoint target : targets) {
                if (source.storage() == target.storage()) {
                    continue;
                }
                int accepted = target.storage().receiveStrain(simulatedExtract, true);
                if (accepted <= 0) {
                    continue;
                }
                int extracted = source.storage().extractStrain(Math.min(accepted, rate - moved), false);
                int inserted = target.storage().receiveStrain(extracted, false);
                moved += inserted;
                if (moved >= rate) {
                    break outer;
                }
                simulatedExtract = source.storage().extractStrain(rate - moved, true);
                if (simulatedExtract <= 0) {
                    break;
                }
            }
        }
        if (moved > 0) {
            setNetworkTransfer(level, network, kind, moved / 1000);
        }
    }

    private void transferEnergy(Level level, ConduitKind kind, NetworkView network) {
        int rate = Math.max(1, kind.rate(network.rateTier()));
        List<EnergyEndpoint> sources = new ArrayList<>();
        List<EnergyEndpoint> targets = new ArrayList<>();
        forEachExternalEndpoint(level, kind, network, (pipe, pipePos, direction, neighbor) -> {
            IEnergyStorage storage = neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite()).orElse(null);
            if (storage != null) {
                if (pipe.canSideInput(direction) && storage.canExtract()) {
                    sources.add(new EnergyEndpoint(storage));
                }
                if (pipe.canSideOutput(direction) && storage.canReceive()) {
                    targets.add(new EnergyEndpoint(storage));
                }
            }
        });
        int moved = 0;
        outer:
        for (EnergyEndpoint source : sources) {
            int simulatedExtract = source.storage().extractEnergy(rate - moved, true);
            if (simulatedExtract <= 0) {
                continue;
            }
            for (EnergyEndpoint target : targets) {
                if (source.storage() == target.storage()) {
                    continue;
                }
                int accepted = target.storage().receiveEnergy(simulatedExtract, true);
                if (accepted <= 0) {
                    continue;
                }
                int extracted = source.storage().extractEnergy(Math.min(accepted, rate - moved), false);
                int inserted = target.storage().receiveEnergy(extracted, false);
                moved += inserted;
                if (moved >= rate) {
                    break outer;
                }
                simulatedExtract = source.storage().extractEnergy(rate - moved, true);
                if (simulatedExtract <= 0) {
                    break;
                }
            }
        }
        if (moved > 0) {
            setNetworkTransfer(level, network, kind, moved);
        }
    }

    private void updateRedstone(Level level, ConduitKind kind, NetworkView network) {
        final int[] maxSignal = {0};
        forEachExternalEndpoint(level, kind, network, (pipe, pipePos, direction, neighbor) -> {
            if (pipe.canSideInput(direction)) {
                maxSignal[0] = Math.max(maxSignal[0], level.getSignal(pipePos.relative(direction), direction));
                maxSignal[0] = Math.max(maxSignal[0], level.getDirectSignal(pipePos.relative(direction), direction));
            }
        });
        int signal = Math.min(15, maxSignal[0]);
        boolean changed = false;
        for (Map.Entry<BlockPos, ConduitBundleBlockEntity> entry : network.members().entrySet()) {
            ConduitBundleBlockEntity pipe = entry.getValue();
            if (pipe.lastRedstoneSignal != signal) {
                pipe.lastRedstoneSignal = signal;
                pipe.setChanged();
                level.updateNeighborsAt(entry.getKey(), pipe.getBlockState().getBlock());
                changed = true;
            }
        }
        if (changed || signal > 0) {
            setNetworkTransfer(level, network, kind, signal);
        }
    }

    private boolean isConduitMember(Level level, BlockPos pipePos, Direction direction, ConduitKind kind) {
        // Classification is not link openness: closed same-kind neighbors must not
        // become external endpoints, especially external redstone signal sources.
        return level.getBlockEntity(pipePos.relative(direction)) instanceof ConduitBundleBlockEntity bundle && bundle.hasConduit(kind);
    }

    private void setNetworkTransfer(Level level, NetworkView network, ConduitKind kind, int amount) {
        for (Map.Entry<BlockPos, ConduitBundleBlockEntity> entry : network.members().entrySet()) {
            ConduitBundleBlockEntity pipe = entry.getValue();
            pipe.lastTransfer[kind.ordinal()] = amount;
            pipe.setChanged();
        }
    }

    private void setChangedAndSync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            if (getBlockState().getBlock() instanceof ConnectedPipeBlock pipe) {
                pipe.refreshConnections(level, worldPosition);
                ConnectedPipeBlock.refreshAdjacentPipes(level, worldPosition);
            }
            refreshVisualState();
        }
    }

    private record NetworkView(Map<BlockPos, ConduitBundleBlockEntity> members, BlockPos controller, ConduitTier rateTier) {}
    private record ItemEndpoint(IItemHandler handler) {}
    private record FluidEndpoint(IFluidHandler handler) {}
    private record EnergyEndpoint(IEnergyStorage storage) {}
    private record StrainEndpoint(IStrainEnergyStorage storage) {}

    @FunctionalInterface
    private interface EndpointVisitor {
        void visit(ConduitBundleBlockEntity pipe, BlockPos pipePos, Direction direction, BlockEntity neighbor);
    }
}
