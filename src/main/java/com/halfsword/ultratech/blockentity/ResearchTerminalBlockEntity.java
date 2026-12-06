package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.energy.CapabilityBigEnergy;
import com.halfsword.ultratech.api.energy.IBigEnergyStorage;
import com.halfsword.ultratech.block.ResearchTerminalBlock;
import com.halfsword.ultratech.content.ComputeTier;
import com.halfsword.ultratech.content.StageResearchPlan;
import com.halfsword.ultratech.content.UltraResearchCatalog;
import com.halfsword.ultratech.menu.ResearchTerminalMenu;
import com.halfsword.ultratech.network.ModNetwork;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import com.halfsword.ultratech.research.EarlyResearchProgression;
import com.halfsword.ultratech.item.ResearchDataItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.UUID;

public class ResearchTerminalBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_COUNT = 0;
    private static final int DATA_VERSION = 2;

    private static final BigInteger ENERGY_CAPACITY = ComputeTier.TIERS.get(ComputeTier.TIERS.size() - 1).energyCostPerTick().multiply(BigInteger.valueOf(20_000L));
    private static final BigInteger ENERGY_TRANSFER = BigInteger.valueOf(Integer.MAX_VALUE);

    private final MachineEnergyStorage energyStorage = new MachineEnergyStorage(ENERGY_CAPACITY, ENERGY_TRANSFER, ENERGY_TRANSFER);
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private LazyOptional<IBigEnergyStorage> lazyBigEnergy = LazyOptional.empty();

    private UUID activeResearcher;
    private boolean researchRequested;
    private String activeResearchId = "";
    private int machineTickCounter;

    public ResearchTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RESEARCH_TERMINAL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ResearchTerminalBlockEntity terminal) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        ServerPlayer player = terminal.activeResearcher == null ? null : serverLevel.getServer().getPlayerList().getPlayer(terminal.activeResearcher);
        if (player == null || player.level() != serverLevel
                || player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > 64.0D) {
            return;
        }

        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        boolean changed = terminal.tickResearchForPlayer(player, research);
        if (changed) {
            savedData.setDirty();
            setChanged(level, pos, state);
        }
    }

    private boolean tickResearchForPlayer(ServerPlayer player, PlayerResearchSavedData.PlayerResearch research) {
        boolean changed = false;
        BigInteger capacity = research.computeCapacity();
        if (research.computeStored().compareTo(capacity) > 0) {
            research.setComputeStored(capacity);
            changed = true;
        }

        if (!researchRequested) {
            return changed;
        }

        UltraResearchCatalog.ResearchEntry entry = activeResearchEntry(research);
        if (!canResearchEntry(research, entry)) {
            research.clearResearchComputeRequest(activeResearchId);
            researchRequested = false;
            activeResearchId = "";
            research.setMinimumComputeRequirement(BigInteger.ZERO);
            syncResearchState(player, research);
            return true;
        }

        research.setMinimumComputeRequirement(entry.minimumComputePerTick());
        if (research.isResearchRequestBlacklisted(entry.id())) {
            return changed;
        }
        if (!canSpendEnergy(energyCostPerTick())) {
            return changed;
        }

        BigInteger cost = currentResearchCost(research);
        BigInteger missing = cost.subtract(research.computeStored()).max(BigInteger.ZERO);
        research.refreshResearchComputeRequest(entry.id(), missing);
        if (missing.signum() > 0) {
            changed = true;
        }
        if (research.computeStored().compareTo(cost) >= 0) {
            spendEnergy(energyCostPerTick());
            research.consumeNetworkCompute(cost);
            completeActiveResearch(player, research, entry);
            research.clearResearchComputeRequest(entry.id());
            research.setMinimumComputeRequirement(BigInteger.ZERO);
            researchRequested = false;
            syncResearchState(player, research);
            machineTickCounter++;
            changed = true;
        }
        return changed;
    }

    private boolean canSpendEnergy(BigInteger amount) {
        return amount.signum() <= 0 || energyStorage.energy().compareTo(amount) >= 0;
    }

    private void spendEnergy(BigInteger amount) {
        if (amount.signum() <= 0) {
            return;
        }
        energyStorage.extractEnergyInternal(amount);
    }

    private void completeActiveResearch(ServerPlayer player,
                                        PlayerResearchSavedData.PlayerResearch research,
                                        UltraResearchCatalog.ResearchEntry entry) {
        if (entry.stageMachine()) {
            research.setUnlockedStage(entry.stage());
            ResearchDataItem.grantTo(player, entry.stage());
        } else {
            research.unlockBlueprint(entry.id());
        }
        activeResearchId = "";
    }

    public BigInteger computeProductionPerTick() {
        return BigInteger.ZERO;
    }

    public BigInteger computeProductionPerTick(@Nullable PlayerResearchSavedData.PlayerResearch research) {
        return research == null ? BigInteger.ZERO : research.lastComputeProvided();
    }

    public BigInteger energyCostPerTick() {
        return BigInteger.ZERO;
    }

    public BigInteger computeCapacity() {
        return BigInteger.valueOf(1_000L);
    }

    public ComputeTier terminalTier() {
        return getBlockState().getBlock() instanceof ResearchTerminalBlock terminalBlock ? terminalBlock.tier() : ComputeTier.TIERS.get(0);
    }

    public int terminalTierIndex() {
        return ComputeTier.indexOf(terminalTier());
    }

    public int terminalStageCap() {
        return terminalTier().stage();
    }

    public int processorTierIndex() {
        return -1;
    }

    public int storageTierIndex() {
        return -1;
    }

    public int queueStage(PlayerResearchSavedData.PlayerResearch research) {
        return Math.max(1, Math.min(30, research.unlockedStage() + 1));
    }

    public BigInteger currentResearchCost(PlayerResearchSavedData.PlayerResearch research) {
        return activeResearchEntry(research).computeCost();
    }

    private boolean terminalCanResearch(PlayerResearchSavedData.PlayerResearch research) {
        return queueStage(research) > 4 && queueStage(research) <= terminalStageCap();
    }

    private UltraResearchCatalog.ResearchEntry activeResearchEntry(PlayerResearchSavedData.PlayerResearch research) {
        return UltraResearchCatalog.byId(activeResearchId)
                .orElseGet(() -> UltraResearchCatalog.forStage(queueStage(research)));
    }

    private boolean canResearchEntry(PlayerResearchSavedData.PlayerResearch research,
                                      UltraResearchCatalog.ResearchEntry entry) {
        if (!entry.researchable()) {
            return false;
        }
        if (entry.stage() > terminalStageCap()) {
            return false;
        }
        if (!prerequisitesSatisfied(research, entry)) {
            return false;
        }
        if (entry.stageMachine()) {
            return entry.stage() > research.unlockedStage()
                    && entry.stage() == queueStage(research) && terminalCanResearch(research);
        }
        return research.unlockedStage() >= entry.stage() && !research.hasResearchedBlueprint(entry.id());
    }

    private boolean prerequisitesSatisfied(PlayerResearchSavedData.PlayerResearch research,
                                          UltraResearchCatalog.ResearchEntry entry) {
        for (String prerequisite : entry.prerequisites()) {
            if (prerequisite.startsWith("stage:")) {
                try {
                    int requiredStage = Integer.parseInt(prerequisite.substring("stage:".length()));
                    if (research.unlockedStage() < requiredStage) {
                        return false;
                    }
                    continue;
                } catch (NumberFormatException ignored) {
                    return false;
                }
            }
            UltraResearchCatalog.ResearchEntry required = UltraResearchCatalog.byId(prerequisite).orElse(null);
            if (required == null) {
                return false;
            }
            if (required.stageMachine()) {
                if (research.unlockedStage() < required.stage()) {
                    return false;
                }
            } else if (!research.hasResearchedBlueprint(required.id())) {
                return false;
            }
        }
        return true;
    }

    public int progressHundredths(PlayerResearchSavedData.PlayerResearch research) {
        return percentHundredths(research.computeStored(), currentResearchCost(research));
    }

    public boolean requestResearch(ServerPlayer player) {
        return requestResearch(player, UltraResearchCatalog.forStage(queueStage(lookupResearch(player.getUUID()))).id());
    }

    public boolean requestResearch(ServerPlayer player, String researchId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        if (researchRequested && activeResearcher != null && !activeResearcher.equals(player.getUUID())) {
            return false;
        }
        UltraResearchCatalog.ResearchEntry entry = UltraResearchCatalog.byId(researchId).orElse(null);
        if (entry == null || !canResearchEntry(research, entry)) {
            syncResearchState(player, research);
            return false;
        }
        setActiveResearcher(player.getUUID());
        activeResearchId = entry.id();
        BigInteger cost = currentResearchCost(research);
        research.startResearchComputeRequest(entry.id(), cost.subtract(research.computeStored()).max(BigInteger.ZERO));
        research.setMinimumComputeRequirement(entry.minimumComputePerTick());
        researchRequested = true;
        savedData.setDirty();
        syncResearchState(player, research);
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        return true;
    }

    public boolean upgradeSpaceSuitTier(ServerPlayer player) {
        return upgradePlayerSystem(player, PlayerResearchSavedData.PlayerResearch::upgradeSpaceSuitTier);
    }

    private boolean upgradePlayerSystem(ServerPlayer player, java.util.function.Predicate<PlayerResearchSavedData.PlayerResearch> upgrade) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        boolean changed = upgrade.test(research);
        if (changed) {
            savedData.setDirty();
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
        return changed;
    }

    public ContainerData createDataFor(UUID playerId) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                PlayerResearchSavedData.PlayerResearch research = lookupResearch(playerId);
                BigInteger capacity = research.computeCapacity();
                BigInteger production = computeProductionPerTick(research);
                BigInteger energyCost = energyCostPerTick();
                return switch (index) {
                    case 0 -> progressHundredths(research);
                    case 1 -> 10_000;
                    case 2 -> percent(energyStorage.energy(), energyStorage.capacity());
                    case 3 -> 100;
                    case 4 -> compactMantissa(research.computeStored());
                    case 5 -> compactExponent(research.computeStored());
                    case 6 -> compactMantissa(capacity);
                    case 7 -> compactExponent(capacity);
                    case 8 -> compactMantissa(production);
                    case 9 -> compactExponent(production);
                    case 10 -> research.unlockedStage();
                    case 11 -> queueStage(research);
                    case 12 -> processorTierIndex();
                    case 13 -> storageTierIndex();
                    case 14 -> compactMantissa(currentResearchCost(research));
                    case 15 -> compactExponent(currentResearchCost(research));
                    case 16 -> compactMantissa(energyCost);
                    case 17 -> compactExponent(energyCost);
                    case 18 -> canResearchEntry(research, activeResearchEntry(research)) ? 1 : 0;
                    case 19 -> 0;
                    case 20 -> 0;
                    case 21 -> compactMantissa(energyStorage.energy());
                    case 22 -> compactExponent(energyStorage.energy());
                    case 23 -> compactMantissa(energyStorage.capacity());
                    case 24 -> compactExponent(energyStorage.capacity());
                    case 25 -> terminalTierIndex();
                    case 26 -> terminalStageCap();
                    case 27 -> researchRequested && activeResearcher != null && activeResearcher.equals(playerId) ? 1 : 0;
                    case 28 -> research.spaceSuitTier();
                    case 29 -> 0;
                    case 30 -> activeResearcher == null ? 0 : 1;
                    case 31 -> compactMantissa(research.spaceSuitUpgradeCost());
                    case 32 -> research.isResearchRequestBlacklisted(activeResearchId) ? 1 : 0;
                    case 33 -> completedBranchCount(research);
                    case 34 -> 2;
                    case 35 -> StageResearchPlan.finalBranchesComplete(research) ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                if (index == 2) {
                    energyStorage.setEnergy(BigInteger.valueOf(value));
                }
            }

            @Override
            public int getCount() {
                return 36;
            }
        };
    }

    private static int completedBranchCount(PlayerResearchSavedData.PlayerResearch research) {
        int stage = Math.max(1, Math.min(30, research.unlockedStage()));
        return (int) StageResearchPlan.branchIdsForStage(stage).stream()
                .filter(research::hasResearchedBlueprint)
                .count();
    }

    private PlayerResearchSavedData.PlayerResearch lookupResearch(UUID playerId) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(playerId);
        }
        return new PlayerResearchSavedData.PlayerResearch();
    }

    public void setActiveResearcher(UUID activeResearcher) {
        this.activeResearcher = activeResearcher;
    }

    public void clearActiveResearcher(UUID playerId) {
        if (activeResearcher != null && activeResearcher.equals(playerId)) {
            activeResearcher = null;
            researchRequested = false;
            activeResearchId = "";
        }
    }

    public BlockPos terminalPosition() {
        return worldPosition;
    }

    public String activeResearchId() {
        return activeResearchId;
    }

    private void syncResearchState(ServerPlayer player, PlayerResearchSavedData.PlayerResearch research) {
        ModNetwork.sendResearchState(player, activeResearchId, research.researchedBlueprints());
    }

    public void dropContents() {
        // Research terminal knowledge is player-bound; the terminal no longer owns item slots.
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.research_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        if (player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel) {
            PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
            PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
            if (EarlyResearchProgression.unlockEligibleStages(serverPlayer, research) > 0) {
                savedData.setDirty();
            }
            syncResearchState(serverPlayer, research);
        }
        return new ResearchTerminalMenu(containerId, playerInventory, this, player.getUUID());
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyEnergy = LazyOptional.of(() -> energyStorage);
        lazyBigEnergy = LazyOptional.of(() -> energyStorage);
    }

    public CompoundTag createUpgradeData() {
        CompoundTag tag = new CompoundTag();
        tag.putString("energy_big", energyStorage.energy().toString());
        tag.putInt("research_tick_counter", machineTickCounter);
        return tag;
    }

    public void applyUpgradeData(CompoundTag tag) {
        if (tag == null) {
            return;
        }
        energyStorage.setEnergy(parseBigInteger(tag.getString("energy_big")));
        machineTickCounter = tag.getInt("research_tick_counter");
        setChanged();
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
        lazyBigEnergy.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY) {
            return lazyEnergy.cast();
        }
        if (capability == CapabilityBigEnergy.BIG_ENERGY) {
            return lazyBigEnergy.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("ultratech_data_version", DATA_VERSION);
        tag.putString("energy_big", energyStorage.energy().toString());
        tag.putInt("energy", energyStorage.getEnergyStored());
        tag.putInt("research_tick_counter", machineTickCounter);
        tag.putBoolean("research_requested", researchRequested);
        tag.putString("active_research_id", activeResearchId);
        if (activeResearcher != null) {
            tag.putUUID("active_researcher", activeResearcher);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int dataVersion = tag.contains("ultratech_data_version", net.minecraft.nbt.Tag.TAG_INT)
                ? tag.getInt("ultratech_data_version") : 0;
        if (tag.contains("energy_big", net.minecraft.nbt.Tag.TAG_STRING)) {
            energyStorage.setEnergy(parseBigInteger(tag.getString("energy_big")));
        } else if (tag.contains("stored_energy", net.minecraft.nbt.Tag.TAG_STRING)) {
            energyStorage.setEnergy(parseBigInteger(tag.getString("stored_energy")));
        } else {
            energyStorage.setEnergy(BigInteger.valueOf(tag.getInt("energy")));
        }
        machineTickCounter = tag.getInt("research_tick_counter");
        researchRequested = tag.contains("research_requested") ? tag.getBoolean("research_requested")
                : tag.getBoolean("researchRequested");
        activeResearchId = tag.contains("active_research_id") ? tag.getString("active_research_id")
                : tag.getString("activeResearchId");
        activeResearcher = tag.hasUUID("active_researcher") ? tag.getUUID("active_researcher")
                : tag.hasUUID("activeResearcher") ? tag.getUUID("activeResearcher") : null;
        if (dataVersion < DATA_VERSION && activeResearchId.isBlank()) {
            researchRequested = false;
        }
        if (researchRequested && activeResearchId.isBlank()) {
            researchRequested = false;
        }
    }

    private int percent(BigInteger value, BigInteger max) {
        if (max.signum() <= 0 || value.signum() <= 0) {
            return 0;
        }
        BigInteger percentage = value.multiply(BigInteger.valueOf(100L)).divide(max);
        return Math.max(0, Math.min(100, percentage.intValue()));
    }

    private int percentHundredths(BigInteger value, BigInteger max) {
        if (max.signum() <= 0 || value.signum() <= 0) {
            return 0;
        }
        BigInteger percentage = value.multiply(BigInteger.valueOf(10_000L)).divide(max);
        return Math.max(0, Math.min(10_000, percentage.intValue()));
    }

    private static int compactMantissa(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return 0;
        }
        String digits = value.toString();
        if (digits.length() <= 6) {
            return Integer.parseInt(digits);
        }
        return Integer.parseInt(digits.substring(0, 6));
    }

    private static int compactExponent(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return 0;
        }
        int length = value.toString().length();
        return Math.max(0, length - 6);
    }

    private static BigInteger parseBigInteger(String value) {
        try {
            return new BigInteger(value == null || value.isBlank() ? "0" : value);
        } catch (NumberFormatException ignored) {
            return BigInteger.ZERO;
        }
    }

    private static class MachineEnergyStorage implements IEnergyStorage, IBigEnergyStorage {
        private final BigInteger capacity;
        private final BigInteger maxReceive;
        private final BigInteger maxExtract;
        private BigInteger energy = BigInteger.ZERO;

        MachineEnergyStorage(BigInteger capacity, BigInteger maxReceive, BigInteger maxExtract) {
            this.capacity = capacity;
            this.maxReceive = maxReceive;
            this.maxExtract = maxExtract;
        }

        BigInteger energy() {
            return energy;
        }

        BigInteger capacity() {
            return capacity;
        }

        void setEnergy(BigInteger energy) {
            if (energy == null || energy.signum() < 0) {
                this.energy = BigInteger.ZERO;
            } else {
                this.energy = energy.min(capacity);
            }
        }

        BigInteger extractEnergyInternal(BigInteger amount) {
            if (amount == null || amount.signum() <= 0) {
                return BigInteger.ZERO;
            }
            BigInteger extracted = energy.min(amount);
            energy = energy.subtract(extracted);
            return extracted;
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            if (maxReceive <= 0 || energy.compareTo(capacity) >= 0) {
                return 0;
            }
            BigInteger requested = BigInteger.valueOf(maxReceive);
            BigInteger accepted = requested.min(this.maxReceive).min(capacity.subtract(energy)).min(BigInteger.valueOf(Integer.MAX_VALUE));
            if (!simulate) {
                energy = energy.add(accepted);
            }
            return accepted.intValue();
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            if (maxExtract <= 0 || energy.signum() <= 0) {
                return 0;
            }
            BigInteger extracted = BigInteger.valueOf(maxExtract).min(this.maxExtract).min(energy).min(BigInteger.valueOf(Integer.MAX_VALUE));
            if (!simulate) {
                energy = energy.subtract(extracted);
            }
            return extracted.intValue();
        }

        @Override
        public int getEnergyStored() {
            return energy.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
        }

        @Override
        public int getMaxEnergyStored() {
            return capacity.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
        }

        @Override
        public boolean canExtract() {
            return maxExtract.signum() > 0;
        }

        @Override
        public boolean canReceive() {
            return maxReceive.signum() > 0;
        }

        @Override
        public BigInteger receiveEnergy(BigInteger maxReceive, boolean simulate) {
            if (maxReceive == null || maxReceive.signum() <= 0 || energy.compareTo(capacity) >= 0) {
                return BigInteger.ZERO;
            }
            BigInteger accepted = maxReceive.min(capacity.subtract(energy));
            if (!simulate) {
                energy = energy.add(accepted);
            }
            return accepted;
        }

        @Override
        public BigInteger extractEnergy(BigInteger maxExtract, boolean simulate) {
            if (maxExtract == null || maxExtract.signum() <= 0 || energy.signum() <= 0) {
                return BigInteger.ZERO;
            }
            BigInteger extracted = maxExtract.min(energy);
            if (!simulate) {
                energy = energy.subtract(extracted);
            }
            return extracted;
        }

        @Override
        public BigInteger getEnergyStoredBig() {
            return energy;
        }

        @Override
        public BigInteger getMaxEnergyStoredBig() {
            return capacity;
        }

        @Override
        public boolean canExtractBig() {
            return maxExtract.signum() > 0;
        }

        @Override
        public boolean canReceiveBig() {
            return maxReceive.signum() > 0;
        }
    }
}
