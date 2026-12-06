package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.ComputeTier;
import com.halfsword.ultratech.item.ComputeProcessorItem;
import com.halfsword.ultratech.item.ComputeStorageItem;
import com.halfsword.ultratech.item.CreativeComputeProcessorItem;
import com.halfsword.ultratech.item.CreativeComputeStorageItem;
import com.halfsword.ultratech.menu.InferenceComputeTerminalMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InferenceComputeTerminalBlockEntity extends BlockEntity implements MenuProvider {
    public static final int PROCESSOR_SLOT = 0;
    public static final int STORAGE_SLOT = 1;
    public static final int SLOT_COUNT = 2;
    private static final BigInteger CREATIVE_COMPUTE_VALUE = BigInteger.TEN.pow(100);
    private static final int ENERGY_BUFFER_CAPACITY = Integer.MAX_VALUE;
    private static final long PROCESSOR_DAMAGE_THRESHOLD = 100_000L;
    private static final long STORAGE_DAMAGE_THRESHOLD = 200_000L;
    private static final Set<InferenceComputeTerminalBlockEntity> LOADED_TERMINALS = ConcurrentHashMap.newKeySet();

    private final TerminalEnergyStorage energy = new TerminalEnergyStorage(ENERGY_BUFFER_CAPACITY, ENERGY_BUFFER_CAPACITY, ENERGY_BUFFER_CAPACITY);
    private final ItemStackHandler items = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == PROCESSOR_SLOT) {
                return stack.getItem() instanceof ComputeProcessorItem || stack.getItem() instanceof CreativeComputeProcessorItem;
            }
            if (slot == STORAGE_SLOT) {
                return stack.getItem() instanceof ComputeStorageItem || stack.getItem() instanceof CreativeComputeStorageItem;
            }
            return false;
        }
    };

    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private LazyOptional<IItemHandler> lazyItems = LazyOptional.empty();
    private UUID owner;
    private int machineTickCounter;
    private BigInteger lastProduced = BigInteger.ZERO;
    private int displayHoldTicks;
    private int stableWritePercent = 96;
    private int stablePercentTicks;
    private long processorWear;
    private long storageWear;

    public InferenceComputeTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INFERENCE_COMPUTE_TERMINAL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, InferenceComputeTerminalBlockEntity terminal) {
        if (!(level instanceof ServerLevel serverLevel) || terminal.owner == null) {
            terminal.tickDisplayHold();
            return;
        }
        ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(terminal.owner);
        if (player == null) {
            terminal.tickDisplayHold();
            return;
        }
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        if (!terminal.isSelectedNetworkProcessor(serverLevel, research)) {
            terminal.tickDisplayHold();
            return;
        }
        research.setComputeCapacity(terminal.computeCapacity());

        BigInteger requested = research.activeComputeRequest();
        BigInteger availableOutput = terminal.availableNetworkWritePerTick(research);
        if (requested.signum() <= 0 || availableOutput.signum() <= 0) {
            terminal.tickDisplayHold();
            research.reportComputeProvided(BigInteger.ZERO);
            savedData.setDirty();
            return;
        }

        BigInteger minimumRequirement = research.minimumComputeRequirement();
        if (minimumRequirement.signum() > 0 && availableOutput.compareTo(minimumRequirement) < 0) {
            // Research requests are all-or-nothing at their advertised FloPS floor.
            // Keep the request active so replacing the processor resumes work automatically.
            terminal.lastProduced = BigInteger.ZERO;
            terminal.displayHoldTicks = 0;
            research.reportComputeProvided(BigInteger.ZERO);
            savedData.setDirty();
            setChanged(level, pos, state);
            return;
        }

        BigInteger outputTarget = terminal.jitteredNetworkWrite(requested).min(availableOutput);

        BigInteger cost = terminal.energyCostPerTick();
        if (cost.signum() > 0) {
            BigInteger availableEnergy = BigInteger.valueOf(terminal.energy.getEnergyStored());
            if (availableEnergy.signum() <= 0) {
                terminal.lastProduced = BigInteger.ZERO;
                research.reportComputeProvided(BigInteger.ZERO);
                savedData.setDirty();
                return;
            }
            if (availableEnergy.compareTo(cost) < 0) {
                outputTarget = outputTarget.multiply(availableEnergy).divide(cost);
                if (outputTarget.signum() <= 0) {
                    terminal.lastProduced = BigInteger.ZERO;
                    research.reportComputeProvided(BigInteger.ZERO);
                    savedData.setDirty();
                    return;
                }
            }
            BigInteger extracted = availableEnergy.min(cost).min(BigInteger.valueOf(Integer.MAX_VALUE));
            terminal.energy.extractEnergy(extracted.intValue(), false);
        }

        BigInteger written = research.writeNetworkCompute(outputTarget);
        terminal.lastProduced = written;
        terminal.displayHoldTicks = 80;
        research.reportComputeProvided(written);
        research.completeActiveComputeRequest();
        terminal.machineTickCounter++;
        terminal.damageInstalledComponents(player, written, availableOutput);
        savedData.setDirty();
        setChanged(level, pos, state);
    }

    public void bindOwner(ServerPlayer player) {
        owner = player.getUUID();
        setChanged();
    }

    /**
     * The broadcast terminal admits one request only when a bound inference
     * processor can carry that request's complete redundant allocation.
     */
    public static BigInteger strongestBoundProcessorOutput(ServerLevel level, UUID owner,
                                                            PlayerResearchSavedData.PlayerResearch research) {
        if (level == null || owner == null) {
            return BigInteger.ZERO;
        }
        BigInteger strongest = BigInteger.ZERO;
        for (InferenceComputeTerminalBlockEntity terminal : LOADED_TERMINALS) {
            if (terminal.isRemoved() || terminal.level != level || !owner.equals(terminal.owner)) {
                continue;
            }
            strongest = strongest.max(terminal.availableNetworkWritePerTick(research));
        }
        return strongest;
    }

    private boolean isSelectedNetworkProcessor(ServerLevel level, PlayerResearchSavedData.PlayerResearch research) {
        if (owner == null) {
            return false;
        }
        BigInteger ownOutput = availableNetworkWritePerTick(research);
        if (ownOutput.signum() <= 0) {
            return false;
        }
        long ownPosition = worldPosition.asLong();
        for (InferenceComputeTerminalBlockEntity terminal : LOADED_TERMINALS) {
            if (terminal == this || terminal.isRemoved() || terminal.level != level || !owner.equals(terminal.owner)) {
                continue;
            }
            BigInteger candidateOutput = terminal.availableNetworkWritePerTick(research);
            if (candidateOutput.compareTo(ownOutput) > 0
                    || (candidateOutput.equals(ownOutput) && terminal.worldPosition.asLong() < ownPosition)) {
                return false;
            }
        }
        return true;
    }

    private void damageInstalledComponents(ServerPlayer player, BigInteger accepted, BigInteger availableOutput) {
        if (accepted.signum() <= 0 || availableOutput.signum() <= 0) {
            return;
        }
        long wear = accepted.multiply(BigInteger.valueOf(1_000L)).divide(availableOutput).longValue();
        wear = Math.max(1L, Math.min(1_000L, wear));
        processorWear += wear;
        storageWear += wear;
        if (processorWear < PROCESSOR_DAMAGE_THRESHOLD && storageWear < STORAGE_DAMAGE_THRESHOLD) {
            return;
        }
        ItemStack processor = items.getStackInSlot(PROCESSOR_SLOT);
        while (processorWear >= PROCESSOR_DAMAGE_THRESHOLD) {
            processorWear -= PROCESSOR_DAMAGE_THRESHOLD;
            if (processor.isEmpty() || !processor.isDamageableItem()) {
                break;
            }
            if (processor.hurt(1, player.getRandom(), player)) {
                processor.shrink(1);
                processor.setDamageValue(0);
                break;
            }
        }
        ItemStack storage = items.getStackInSlot(STORAGE_SLOT);
        while (storageWear >= STORAGE_DAMAGE_THRESHOLD) {
            storageWear -= STORAGE_DAMAGE_THRESHOLD;
            if (storage.isEmpty() || !storage.isDamageableItem()) {
                break;
            }
            if (storage.hurt(1, player.getRandom(), player)) {
                storage.shrink(1);
                storage.setDamageValue(0);
                break;
            }
        }
    }

    private void tickDisplayHold() {
        if (displayHoldTicks > 0) {
            displayHoldTicks--;
            return;
        }
        lastProduced = BigInteger.ZERO;
    }

    public BigInteger computeProductionPerTick(@Nullable PlayerResearchSavedData.PlayerResearch research) {
        if (items.getStackInSlot(PROCESSOR_SLOT).getItem() instanceof CreativeComputeProcessorItem) {
            return CREATIVE_COMPUTE_VALUE;
        }
        ComputeTier processor = installedProcessor();
        BigInteger base = processor == null ? BigInteger.ZERO : processor.effectiveResearchPerTick();
        if (research == null || base.signum() <= 0) {
            return base;
        }
        int bonusPercent = Math.min(250, research.knownKnowledgeCount() * 2);
        return base.multiply(BigInteger.valueOf(100L + bonusPercent)).divide(BigInteger.valueOf(100L));
    }

    /**
     * A broadcast reserves 120% processor headroom. The terminal's actual
     * write rate is intentionally stable-but-imperfect at 91%-94% of that
     * reserved output, mirroring a real inference pipeline's runtime loss.
     */
    private BigInteger jitteredNetworkWrite(BigInteger requested) {
        if (stablePercentTicks <= 0) {
            stableWritePercent = 91 + (level == null ? 2 : level.random.nextInt(4));
            stablePercentTicks = 80;
        }
        stablePercentTicks--;
        return requested.multiply(BigInteger.valueOf(stableWritePercent)).divide(BigInteger.valueOf(100L));
    }

    /**
     * Uses the same instantaneous constraints for broadcast admission and
     * execution. A request is never advertised as writable when this terminal
     * lacks FE or its associated compute store is already full.
     */
    private BigInteger availableNetworkWritePerTick(@Nullable PlayerResearchSavedData.PlayerResearch research) {
        BigInteger available = computeProductionPerTick(research);
        if (available.signum() <= 0) {
            return BigInteger.ZERO;
        }

        BigInteger energyCost = energyCostPerTick();
        if (energyCost.signum() > 0) {
            BigInteger storedEnergy = BigInteger.valueOf(energy.getEnergyStored());
            if (storedEnergy.signum() <= 0) {
                return BigInteger.ZERO;
            }
            if (storedEnergy.compareTo(energyCost) < 0) {
                available = available.multiply(storedEnergy).divide(energyCost);
            }
        }

        if (research != null) {
            BigInteger storageHeadroom = computeCapacity().subtract(research.computeStored()).max(BigInteger.ZERO);
            available = available.min(storageHeadroom);
        }
        return available.max(BigInteger.ZERO);
    }

    public BigInteger computeCapacity() {
        if (items.getStackInSlot(STORAGE_SLOT).getItem() instanceof CreativeComputeStorageItem) {
            return CREATIVE_COMPUTE_VALUE;
        }
        ComputeTier storage = installedStorage();
        return storage == null ? BigInteger.valueOf(1_000L) : storage.storageCapacity();
    }

    public BigInteger energyCostPerTick() {
        if (items.getStackInSlot(PROCESSOR_SLOT).getItem() instanceof CreativeComputeProcessorItem) {
            return BigInteger.ZERO;
        }
        ComputeTier processor = installedProcessor();
        return processor == null ? BigInteger.ZERO : processor.energyCostPerTick();
    }

    private ComputeTier installedProcessor() {
        ItemStack stack = items.getStackInSlot(PROCESSOR_SLOT);
        return stack.getItem() instanceof ComputeProcessorItem item ? item.tier() : null;
    }

    private ComputeTier installedStorage() {
        ItemStack stack = items.getStackInSlot(STORAGE_SLOT);
        return stack.getItem() instanceof ComputeStorageItem item ? item.tier() : null;
    }

    public ItemStackHandler items() {
        return items;
    }

    public ContainerData createDataFor(UUID viewer) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                PlayerResearchSavedData.PlayerResearch research = lookup(owner == null ? viewer : owner);
                BigInteger demand = research.visibleComputeDemand();
                BigInteger activeRequest = research.visibleBroadcastComputeRequest();
                return switch (index) {
                    case 0 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeStored());
                    case 1 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeStored());
                    case 2 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(computeCapacity());
                    case 3 -> ComputeBroadcastTerminalBlockEntity.compactExponent(computeCapacity());
                    case 4 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(lastProduced);
                    case 5 -> ComputeBroadcastTerminalBlockEntity.compactExponent(lastProduced);
                    case 6 -> energy.getEnergyStored();
                    case 7 -> energy.getMaxEnergyStored();
                    case 8 -> durabilityPercent(items.getStackInSlot(PROCESSOR_SLOT));
                    case 9 -> durabilityPercent(items.getStackInSlot(STORAGE_SLOT));
                    case 10 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(activeRequest);
                    case 11 -> ComputeBroadcastTerminalBlockEntity.compactExponent(activeRequest);
                    case 12 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(demand);
                    case 13 -> ComputeBroadcastTerminalBlockEntity.compactExponent(demand);
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 14;
            }
        };
    }

    private static int durabilityPercent(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (!stack.isDamageableItem()) {
            return 100;
        }
        return Math.max(0, Math.min(100, (stack.getMaxDamage() - stack.getDamageValue()) * 100 / Math.max(1, stack.getMaxDamage())));
    }

    private PlayerResearchSavedData.PlayerResearch lookup(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerResearchSavedData.PlayerResearch();
    }

    public void dropContents() {
        if (level == null) {
            return;
        }
        for (int slot = 0; slot < items.getSlots(); slot++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(slot));
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.inference_compute_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            bindOwner(serverPlayer);
        }
        return new InferenceComputeTerminalMenu(containerId, playerInventory, this, player.getUUID());
    }

    @Override
    public void onLoad() {
        super.onLoad();
        LOADED_TERMINALS.add(this);
        lazyEnergy = LazyOptional.of(() -> energy);
        lazyItems = LazyOptional.of(() -> items);
    }

    @Override
    public void setRemoved() {
        LOADED_TERMINALS.remove(this);
        super.setRemoved();
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
        lazyItems.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            return lazyEnergy.cast();
        }
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItems.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", items.serializeNBT());
        tag.putInt("energy", energy.getEnergyStored());
        tag.putInt("tick_counter", machineTickCounter);
        tag.putInt("display_hold_ticks", displayHoldTicks);
        tag.putInt("stable_write_percent", stableWritePercent);
        tag.putInt("stable_percent_ticks", stablePercentTicks);
        tag.putLong("processor_wear", processorWear);
        tag.putLong("storage_wear", storageWear);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("inventory"));
        energy.setEnergy(Math.max(0, tag.getInt("energy")));
        machineTickCounter = tag.getInt("tick_counter");
        displayHoldTicks = tag.getInt("display_hold_ticks");
        stableWritePercent = tag.contains("stable_write_percent") ? tag.getInt("stable_write_percent") : 96;
        stablePercentTicks = tag.getInt("stable_percent_ticks");
        processorWear = tag.getLong("processor_wear");
        storageWear = tag.getLong("storage_wear");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }

    private static class TerminalEnergyStorage extends EnergyStorage {
        TerminalEnergyStorage(int capacity, int maxReceive, int maxExtract) {
            super(capacity, maxReceive, maxExtract);
        }

        void setEnergy(int energy) {
            this.energy = Math.max(0, Math.min(capacity, energy));
        }
    }
}
