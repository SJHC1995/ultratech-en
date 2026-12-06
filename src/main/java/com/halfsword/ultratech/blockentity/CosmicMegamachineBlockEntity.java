package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.CosmicMegamachineBlock;
import com.halfsword.ultratech.menu.CosmicMegamachineMenu;
import com.halfsword.ultratech.multiblock.MultiblockComponentType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.scifi.CosmicMegamachineKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Self-contained control system for the six cosmic-scale installations. It
 * scans only its local shell and owns local capability buffers; it does not
 * reference the earlier sci-fi megastructure controller or completion chain.
 */
public final class CosmicMegamachineBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_SLOT_COUNT = 32;
    public static final int OUTPUT_START = INPUT_SLOT_COUNT;
    public static final int SLOT_COUNT = OUTPUT_START + 4;
    private static final int ENERGY_CAPACITY = 1_500_000_000;
    private static final int VALIDATION_INTERVAL = 100;
    private static final int REQUIRED_VENTS = 4;
    private static final int REQUIRED_CIRCUITRY = 4;
    private static final int BLACK_HOLE_BATCH_SIZE = 1_024;

    private final CosmicMegamachineKind kind;
    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < OUTPUT_START;
        }

        @Override
        protected void onContentsChanged(int slot) {
            markUpdated();
        }
    };
    private final ManagedEnergyStorage energy = new ManagedEnergyStorage(ENERGY_CAPACITY, 30_000_000, 30_000_000);
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();

    private boolean formed;
    private int progress;
    private int status;
    private int validationCooldown;
    private int selectedInterval;
    private int metric;
    private int outputRate;
    private int shellBlocks;
    private int requiredShellBlocks;
    private int ventCount;
    private int circuitryCount;
    private int blackHoleMass;
    private int riftPulse;
    private long cumulativeFe;
    @Nullable
    private UUID owner;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> kind.processTicks();
                case 2 -> energy.getEnergyStored();
                case 3 -> energy.getMaxEnergyStored();
                case 4 -> kind.ordinal();
                case 5 -> status;
                case 6 -> formed ? 1 : 0;
                case 7 -> metric;
                case 8 -> outputRate;
                case 9 -> selectedInterval;
                case 10 -> itemCount(true);
                case 11 -> itemCount(false);
                case 12 -> shellBlocks;
                case 13 -> requiredShellBlocks;
                case 14 -> REQUIRED_VENTS;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 15;
        }
    };

    public CosmicMegamachineBlockEntity(BlockPos pos, BlockState state, CosmicMegamachineKind kind) {
        super(ModBlockEntities.COSMIC_MEGAMACHINE.get(), pos, state);
        this.kind = kind;
        this.requiredShellBlocks = shellBlockCount(kind);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CosmicMegamachineBlockEntity machine) {
        machine.tickServer();
    }

    private void tickServer() {
        if (++validationCooldown >= VALIDATION_INTERVAL) {
            validationCooldown = 0;
            StructureReport report = scanShell();
            updateStructureReport(report);
            if (formed && !report.formed()) {
                formed = false;
                progress = 0;
                status = 1;
            }
        }
        outputRate = 0;
        if (!formed) {
            status = 1;
            markUpdated();
            return;
        }
        switch (kind) {
            case QUANTUM_ENTANGLEMENT_NETWORK_CORE -> tickEntanglementCore();
            case FASTER_THAN_LIGHT_PARTICLE_ACCELERATOR -> tickFasterThanLightAccelerator();
            case COSMIC_STRING_FORGE -> tickCosmicStringForge();
            case BLACK_HOLE_FARM -> tickBlackHoleFarm();
            case DIMENSIONAL_ERODER -> tickDimensionalEroder();
            case TEMPORAL_TRANSLOCATOR -> tickTemporalTranslocator();
        }
        markUpdated();
    }

    public void attemptForm(ServerPlayer player) {
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(player.server).getOrCreate(player.getUUID());
        if (!player.isCreative() && research.unlockedStage() < kind.stage()) {
            status = 2;
            player.displayClientMessage(Component.translatable("gui.ultratech.cosmic_megamachine.research_locked",
                    kind.stage()), true);
            markUpdated();
            return;
        }
        StructureReport report = scanShell();
        updateStructureReport(report);
        if (!report.formed()) {
            formed = false;
            status = 1;
            player.displayClientMessage(Component.translatable("gui.ultratech.cosmic_megamachine.structure_missing",
                    kind.width(), kind.depth(), kind.height(), REQUIRED_VENTS, REQUIRED_CIRCUITRY), true);
            markUpdated();
            return;
        }
        formed = true;
        owner = player.getUUID();
        status = 0;
        validationCooldown = 0;
        player.displayClientMessage(Component.translatable("gui.ultratech.cosmic_megamachine.structure_ready",
                kind.width(), kind.depth(), kind.height()), true);
        markUpdated();
    }

    private void tickEntanglementCore() {
        metric = 100;
        ItemStack result = new ItemStack(cosmicItem("entanglement_link"), 2);
        if (!hasOutputSpace(result)) {
            status = 5;
            return;
        }
        if (!hasEnergy(kind.fePerTick())) {
            status = 3;
            return;
        }
        consumeEnergy(kind.fePerTick());
        progress++;
        status = 0;
        if (progress >= kind.processTicks()) {
            result.getOrCreateTag().putUUID("link_id", UUID.randomUUID());
            result.getOrCreateTag().putString("scope", level.dimension().location().toString());
            insertOutput(result);
            progress = 0;
        }
    }

    private void tickFasterThanLightAccelerator() {
        metric = Math.min(100, progress * 100 / kind.processTicks());
        ItemStack result = new ItemStack(cosmicItem("timelike_particle"));
        if (!hasOutputSpace(result)) {
            status = 5;
            return;
        }
        if (!hasEnergy(kind.fePerTick())) {
            status = 3;
            return;
        }
        consumeEnergy(kind.fePerTick());
        progress++;
        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 40L == 0L) {
            serverLevel.sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + 0.5D,
                    worldPosition.getY() + kind.height() * 0.5D, worldPosition.getZ() + 0.5D,
                    28, 0.02D, kind.height() * 0.45D, 0.02D, 0.0D);
        }
        status = 0;
        if (progress >= kind.processTicks()) {
            insertOutput(result);
            progress = 0;
        }
    }

    private void tickCosmicStringForge() {
        Item cosmicString = ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get();
        ItemStack result = new ItemStack(cosmicItem("cosmic_string_wire"), 4);
        metric = 100;
        if (countInput(cosmicString) < 8) {
            status = 4;
            return;
        }
        if (!hasOutputSpace(result)) {
            status = 5;
            return;
        }
        if (!hasEnergy(kind.fePerTick())) {
            status = 3;
            return;
        }
        consumeEnergy(kind.fePerTick());
        progress++;
        status = 0;
        if (progress >= kind.processTicks()) {
            consumeItem(cosmicString, 8);
            insertOutput(result);
            progress = 0;
        }
    }

    private void tickBlackHoleFarm() {
        metric = blackHoleMass;
        if (countOrdinaryMatter() < BLACK_HOLE_BATCH_SIZE) {
            if (blackHoleMass > 0 && level.getGameTime() % 20L == 0L) {
                blackHoleMass = Math.max(0, blackHoleMass - 1);
            }
            progress = 0;
            status = 4;
            return;
        }
        ItemStack result = new ItemStack(cosmicItem("black_hole_matter"), 4);
        if (!hasOutputSpace(result)) {
            status = 5;
            return;
        }
        if (!hasEnergy(kind.fePerTick())) {
            status = 3;
            return;
        }
        consumeEnergy(kind.fePerTick());
        energy.receiveEnergy(1_800_000, false);
        outputRate = 1_800_000;
        cumulativeFe += outputRate;
        blackHoleMass = Math.min(20_000, blackHoleMass + 1);
        progress++;
        status = 0;
        if (progress >= kind.processTicks()) {
            consumeOrdinaryMatter(BLACK_HOLE_BATCH_SIZE);
            insertOutput(result);
            blackHoleMass = Math.min(20_000, blackHoleMass + 400);
            progress = 0;
        }
    }

    private void tickDimensionalEroder() {
        ItemStack stripping = new ItemStack(cosmicItem("dimensional_stripping"), 4);
        ItemStack fragments = new ItemStack(cosmicItem("dimensional_fragment"), 16);
        metric = riftPulse;
        if (!hasOutputSpace(stripping, fragments)) {
            status = 5;
            return;
        }
        if (!hasEnergy(kind.fePerTick())) {
            status = 3;
            return;
        }
        consumeEnergy(kind.fePerTick());
        progress++;
        riftPulse = (riftPulse + 1) % 100;
        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 20L == 0L) {
            serverLevel.sendParticles(ParticleTypes.PORTAL, worldPosition.getX() + 0.5D,
                    worldPosition.getY() + 2.0D, worldPosition.getZ() + 0.5D,
                    24, 4.0D, 2.0D, 4.0D, 0.02D);
        }
        status = 0;
        if (progress >= kind.processTicks()) {
            insertOutput(stripping);
            insertOutput(fragments);
            progress = 0;
        }
    }

    private void tickTemporalTranslocator() {
        ItemStack source = firstInput();
        metric = selectedIntervalMinutes();
        if (source.isEmpty()) {
            status = 4;
            return;
        }
        ItemStack result = new ItemStack(cosmicItem("temporal_completion_capsule"));
        if (!hasOutputSpace(result)) {
            status = 5;
            return;
        }
        if (!hasEnergy(kind.fePerTick())) {
            status = 3;
            return;
        }
        consumeEnergy(kind.fePerTick());
        progress++;
        status = 0;
        if (progress >= kind.processTicks()) {
            CompoundTag tag = result.getOrCreateTag();
            tag.put("preloaded_batch", source.copyWithCount(1).save(new CompoundTag()));
            tag.putInt("interval_minutes", selectedIntervalMinutes());
            tag.putLong("simulated_ticks", selectedIntervalMinutes() * 1_200L);
            source.shrink(1);
            insertOutput(result);
            progress = 0;
        }
    }

    public void setInterval(int value) {
        if (kind != CosmicMegamachineKind.TEMPORAL_TRANSLOCATOR) return;
        selectedInterval = Math.floorMod(value, 3);
        markUpdated();
    }

    private int selectedIntervalMinutes() {
        return switch (selectedInterval) {
            case 1 -> 30;
            case 2 -> 60;
            default -> 10;
        };
    }

    private StructureReport scanShell() {
        if (level == null || !(getBlockState().getBlock() instanceof CosmicMegamachineBlock)) {
            return new StructureReport(false, 0, shellBlockCount(kind), 0, 0);
        }
        Direction facing = getBlockState().getValue(CosmicMegamachineBlock.FACING);
        Direction right = facing.getClockWise();
        int shell = 0;
        int vents = 0;
        int circuitry = 0;
        for (int y = 0; y < kind.height(); y++) {
            for (int x = 0; x < kind.width(); x++) {
                for (int z = 0; z < kind.depth(); z++) {
                    if (!isShellCoordinate(kind, x, y, z) || x == 0 && y == 0 && z == 0) continue;
                    Block block = level.getBlockState(worldPosition.relative(right, x).relative(facing, z).above(y)).getBlock();
                    if (isShellComponent(block)) {
                        shell++;
                    } else {
                        return new StructureReport(false, shell, shellBlockCount(kind), vents, circuitry);
                    }
                    if (block == ModBlocks.multiblockComponent(MultiblockTier.NIHILITY,
                            MultiblockComponentType.MACHINE_VENT).get()) vents++;
                    if (block == ModBlocks.multiblockComponent(MultiblockTier.NIHILITY,
                            MultiblockComponentType.MACHINE_CIRCUITRY).get()) circuitry++;
                }
            }
        }
        return new StructureReport(vents >= REQUIRED_VENTS && circuitry >= REQUIRED_CIRCUITRY,
                shell, shellBlockCount(kind), vents, circuitry);
    }

    private boolean isShellComponent(Block block) {
        return block == ModBlocks.multiblockCasing(MultiblockTier.NIHILITY).get()
                || block == ModBlocks.multiblockComponent(MultiblockTier.NIHILITY,
                MultiblockComponentType.REINFORCED_MACHINE_CASING).get()
                || block == ModBlocks.multiblockComponent(MultiblockTier.NIHILITY,
                MultiblockComponentType.MACHINE_VENT).get()
                || block == ModBlocks.multiblockComponent(MultiblockTier.NIHILITY,
                MultiblockComponentType.MACHINE_CIRCUITRY).get();
    }

    private void updateStructureReport(StructureReport report) {
        shellBlocks = report.shellBlocks();
        requiredShellBlocks = report.requiredShellBlocks();
        ventCount = report.vents();
        circuitryCount = report.circuitry();
    }

    private static boolean isShellCoordinate(CosmicMegamachineKind kind, int x, int y, int z) {
        return x == 0 || y == 0 || z == 0
                || x == kind.width() - 1 || y == kind.height() - 1 || z == kind.depth() - 1;
    }

    private static int shellBlockCount(CosmicMegamachineKind kind) {
        int count = 0;
        for (int y = 0; y < kind.height(); y++) {
            for (int x = 0; x < kind.width(); x++) {
                for (int z = 0; z < kind.depth(); z++) {
                    if (isShellCoordinate(kind, x, y, z) && !(x == 0 && y == 0 && z == 0)) count++;
                }
            }
        }
        return count;
    }

    private boolean hasEnergy(int amount) {
        return energy.getEnergyStored() >= amount;
    }

    private void consumeEnergy(int amount) {
        energy.extractInternal(amount);
    }

    private Item cosmicItem(String id) {
        return ModItems.COSMIC_MEGAMACHINE_ITEMS.get(id).get();
    }

    private int itemCount(boolean input) {
        int start = input ? 0 : OUTPUT_START;
        int end = input ? OUTPUT_START : SLOT_COUNT;
        int total = 0;
        for (int slot = start; slot < end; slot++) total += inventory.getStackInSlot(slot).getCount();
        return total;
    }

    private int countInput(Item item) {
        int total = 0;
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private void consumeItem(Item item, int amount) {
        for (int slot = 0; slot < OUTPUT_START && amount > 0; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.is(item)) continue;
            int consumed = Math.min(amount, stack.getCount());
            stack.shrink(consumed);
            amount -= consumed;
        }
    }

    private int countOrdinaryMatter() {
        int total = 0;
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && !isProtectedFeedstock(stack.getItem())) total += stack.getCount();
        }
        return total;
    }

    private void consumeOrdinaryMatter(int amount) {
        for (int slot = 0; slot < OUTPUT_START && amount > 0; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty() || isProtectedFeedstock(stack.getItem())) continue;
            int consumed = Math.min(amount, stack.getCount());
            stack.shrink(consumed);
            amount -= consumed;
        }
    }

    private boolean isProtectedFeedstock(Item item) {
        return item == ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get()
                || item == ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("magnetic_monopole").get()
                || ModItems.COSMIC_MEGAMACHINE_ITEMS.values().stream().anyMatch(entry -> item == entry.get());
    }

    private ItemStack firstInput() {
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) return stack;
        }
        return ItemStack.EMPTY;
    }

    private boolean hasOutputSpace(ItemStack... proposedStacks) {
        ItemStack[] simulated = new ItemStack[SLOT_COUNT - OUTPUT_START];
        for (int slot = OUTPUT_START; slot < SLOT_COUNT; slot++) {
            simulated[slot - OUTPUT_START] = inventory.getStackInSlot(slot).copy();
        }
        for (ItemStack proposed : proposedStacks) {
            int remaining = proposed.getCount();
            for (int slot = 0; slot < simulated.length && remaining > 0; slot++) {
                ItemStack current = simulated[slot];
                if (current.isEmpty()) {
                    int inserted = Math.min(remaining, proposed.getMaxStackSize());
                    simulated[slot] = proposed.copyWithCount(inserted);
                    remaining -= inserted;
                } else if (ItemStack.isSameItemSameTags(current, proposed)) {
                    int inserted = Math.min(remaining, current.getMaxStackSize() - current.getCount());
                    current.grow(inserted);
                    remaining -= inserted;
                }
            }
            if (remaining > 0) return false;
        }
        return true;
    }

    private void insertOutput(ItemStack stack) {
        for (int slot = OUTPUT_START; slot < SLOT_COUNT && !stack.isEmpty(); slot++) {
            ItemStack current = inventory.getStackInSlot(slot);
            if (current.isEmpty()) {
                inventory.setStackInSlot(slot, stack.copy());
                stack.setCount(0);
            } else if (ItemStack.isSameItemSameTags(current, stack)) {
                int accepted = Math.min(stack.getCount(), current.getMaxStackSize() - current.getCount());
                current.grow(accepted);
                stack.shrink(accepted);
            }
        }
    }

    public ItemStackHandler inventory() { return inventory; }
    public ContainerData data() { return data; }
    public CosmicMegamachineKind kind() { return kind; }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech." + kind.id());
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new CosmicMegamachineMenu(containerId, inventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        itemCapability = LazyOptional.of(() -> inventory);
        energyCapability = LazyOptional.of(() -> energy);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
        energyCapability.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
        if (capability == ForgeCapabilities.ENERGY) return energyCapability.cast();
        return super.getCapability(capability, side);
    }

    public void dropContents() {
        if (level == null) return;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    inventory.getStackInSlot(slot));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putInt("energy", energy.getEnergyStored());
        tag.putBoolean("formed", formed);
        tag.putInt("progress", progress);
        tag.putInt("status", status);
        tag.putInt("interval", selectedInterval);
        tag.putInt("metric", metric);
        tag.putInt("output_rate", outputRate);
        tag.putInt("shell_blocks", shellBlocks);
        tag.putInt("vent_count", ventCount);
        tag.putInt("circuitry_count", circuitryCount);
        tag.putInt("black_hole_mass", blackHoleMass);
        tag.putInt("rift_pulse", riftPulse);
        tag.putLong("cumulative_fe", cumulativeFe);
        if (owner != null) tag.putUUID("owner", owner);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("inventory"));
        energy.setEnergy(tag.getInt("energy"));
        formed = tag.getBoolean("formed");
        progress = tag.getInt("progress");
        status = tag.getInt("status");
        selectedInterval = tag.getInt("interval");
        metric = tag.getInt("metric");
        outputRate = tag.getInt("output_rate");
        shellBlocks = tag.getInt("shell_blocks");
        ventCount = tag.getInt("vent_count");
        circuitryCount = tag.getInt("circuitry_count");
        blackHoleMass = tag.getInt("black_hole_mass");
        riftPulse = tag.getInt("rift_pulse");
        cumulativeFe = tag.getLong("cumulative_fe");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        requiredShellBlocks = shellBlockCount(kind);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public @Nullable ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) load(tag);
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private record StructureReport(boolean formed, int shellBlocks, int requiredShellBlocks, int vents, int circuitry) {
    }
}
