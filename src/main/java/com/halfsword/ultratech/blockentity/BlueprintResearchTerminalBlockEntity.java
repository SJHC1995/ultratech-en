package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.blueprint.BlueprintRecipe;
import com.halfsword.ultratech.blueprint.ModBlueprintRecipes;
import com.halfsword.ultratech.item.ActivatedBlueprintItem;
import com.halfsword.ultratech.menu.BlueprintResearchTerminalMenu;
import com.halfsword.ultratech.research.PlayerBlueprintData;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

@SuppressWarnings({"deprecation", "removal"})

public class BlueprintResearchTerminalBlockEntity extends BlockEntity implements MenuProvider {
    private static final int DATA_VERSION = 2;
    public static final int BLUEPRINT_SLOT = 0;
    public static final int MATERIAL_START = 1;
    public static final int MATERIAL_COUNT = 3;
    public static final int OUTPUT_SLOT = 4;
    public static final int SLOT_COUNT = 5;
    private static final int ENERGY_CAPACITY = 8_000_000;
    private static final int ENERGY_TRANSFER = 250_000;
    private static final int FAILURE_TIMEOUT_TICKS = 200;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case BLUEPRINT_SLOT -> stack.is(ModItems.BLANK_INDUSTRIAL_BLUEPRINT.get());
                case OUTPUT_SLOT -> false;
                default -> true;
            };
        }
    };
    private final EnergyStorage energy = new EnergyStorage(ENERGY_CAPACITY, ENERGY_TRANSFER, ENERGY_TRANSFER);
    private final FluidTank fluidTank = new FluidTank(16_000) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.empty();

    private UUID activeResearcher;
    private String activeBlueprintId = "";
    private int selectedIndex;
    private int stalledTicks;

    public BlueprintResearchTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLUEPRINT_RESEARCH_TERMINAL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlueprintResearchTerminalBlockEntity terminal) {
        if (!(level instanceof ServerLevel serverLevel) || terminal.activeResearcher == null) return;
        ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(terminal.activeResearcher);

        PlayerBlueprintData data = PlayerBlueprintData.get(serverLevel.getServer());
        PlayerBlueprintData.BlueprintProgress progress = data.getOrCreate(terminal.activeResearcher);
        BlueprintRecipe recipe = ModBlueprintRecipes.byId(terminal.activeBlueprintId).orElse(null);
        if (recipe == null || !progress.hasActiveResearch()) {
            terminal.activeBlueprintId = "";
            terminal.activeResearcher = null;
            terminal.setChanged();
            return;
        }

        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(serverLevel.getServer())
                .getOrCreate(terminal.activeResearcher);
        int fePerTick = (int) Math.max(1L, Math.ceil(recipe.requiredFE() / (double) recipe.researchTime()));
        BigInteger computePerTick = BigInteger.valueOf(Math.max(1L, (long) Math.ceil(recipe.requiredCompute() / recipe.researchTime())));
        boolean powered = terminal.energy.getEnergyStored() >= fePerTick;
        String computeSource = PlayerResearchSavedData.machineRequestSource(
                "blueprint_research_terminal", serverLevel, pos);
        if (research.computeStored().compareTo(computePerTick) < 0) {
            research.requestNetworkCompute(computeSource, computePerTick.subtract(research.computeStored()));
        } else {
            research.clearNetworkComputeRequest(computeSource);
        }
        boolean computed = research.computeStored().compareTo(computePerTick) >= 0;
        if (!powered || !computed) {
            terminal.stalledTicks++;
            if (terminal.stalledTicks >= FAILURE_TIMEOUT_TICKS) {
                progress.fail();
                research.clearNetworkComputeRequest(computeSource);
                terminal.activeBlueprintId = "";
                terminal.activeResearcher = null;
                terminal.stalledTicks = 0;
                if (player != null) {
                    player.displayClientMessage(Component.translatable("message.ultratech.blueprint.research_failed"), true);
                }
            }
            data.setDirty();
            terminal.setChanged();
            return;
        }

        terminal.stalledTicks = 0;
        terminal.energy.extractEnergy(fePerTick, false);
        research.consumeNetworkCompute(computePerTick);
        progress.advance(recipe.researchTime());
        if (progress.remainingTicks() <= 0) {
            if (terminal.inventory.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
                terminal.inventory.setStackInSlot(OUTPUT_SLOT, ActivatedBlueprintItem.create(recipe.blueprintId()));
                progress.complete();
                research.clearNetworkComputeRequest(computeSource);
                terminal.activeBlueprintId = "";
                terminal.activeResearcher = null;
                if (player != null) {
                    player.displayClientMessage(Component.translatable("message.ultratech.blueprint.research_complete",
                            Component.translatable(recipe.displayNameKey())), true);
                }
            }
        }
        data.setDirty();
        PlayerResearchSavedData.get(serverLevel.getServer()).setDirty();
        terminal.setChanged();
        level.sendBlockUpdated(pos, state, state, 3);
    }

    public boolean selectAndStart(ServerPlayer player, int recipeIndex) {
        if (!(level instanceof ServerLevel serverLevel)) return false;
        selectedIndex = recipeIndex;
        BlueprintRecipe recipe = ModBlueprintRecipes.byIndex(recipeIndex).orElse(null);
        if (recipe == null) return false;
        PlayerBlueprintData blueprintData = PlayerBlueprintData.get(serverLevel.getServer());
        PlayerBlueprintData.BlueprintProgress progress = blueprintData.getOrCreate(player.getUUID());
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(player.getUUID());
        if (progress.completed(recipe.blueprintId())) {
            player.displayClientMessage(Component.translatable("message.ultratech.blueprint.already_decoded"), true);
            return false;
        }
        if (progress.hasActiveResearch() || activeResearcher != null) {
            player.displayClientMessage(Component.translatable("message.ultratech.blueprint.terminal_busy"), true);
            return false;
        }
        if (!hasPrerequisites(research, recipe)) {
            player.displayClientMessage(Component.translatable("message.ultratech.blueprint.prerequisites_incomplete"), true);
            return false;
        }
        if (!hasInputs(recipe) || !inventory.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
            player.displayClientMessage(Component.translatable("message.ultratech.blueprint.inputs_incomplete"), true);
            return false;
        }
        consumeInputs(recipe);
        progress.start(recipe.blueprintId(), recipe.researchTime(), itemSummary(recipe), fluidSummary(recipe));
        activeResearcher = player.getUUID();
        PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(player.getUUID())
                .restartNetworkComputeRequest(PlayerResearchSavedData.machineRequestSource(
                        "blueprint_research_terminal", serverLevel, worldPosition), BigInteger.ZERO);
        activeBlueprintId = recipe.blueprintId();
        stalledTicks = 0;
        blueprintData.setDirty();
        PlayerResearchSavedData.get(serverLevel.getServer()).setDirty();
        setChanged();
        return true;
    }

    private boolean hasPrerequisites(PlayerResearchSavedData.PlayerResearch research, BlueprintRecipe recipe) {
        for (String prerequisite : recipe.prerequisites()) {
            if (prerequisite.startsWith("stage:")) {
                if (research.unlockedStage() < Integer.parseInt(prerequisite.substring(6))) return false;
            } else if (prerequisite.equals("ac_substation_tower")) {
                if (!research.hasResearchedBlueprint(prerequisite)) return false;
            } else if (prerequisite.equals("precision_assembly_machine")) {
                if (!research.hasResearchedBlueprint("precision_lathe")) return false;
            } else if (prerequisite.equals("research_station_level_2")) {
                if (research.unlockedStage() < 15) return false;
            } else if (!research.hasResearchedBlueprint(prerequisite)) {
                return false;
            }
        }
        return true;
    }

    private boolean hasInputs(BlueprintRecipe recipe) {
        if (!inventory.getStackInSlot(BLUEPRINT_SLOT).is(ModItems.BLANK_INDUSTRIAL_BLUEPRINT.get())) return false;
        for (Map.Entry<Item, Integer> entry : recipe.requiredItems().entrySet()) {
            int count = 0;
            for (int slot = MATERIAL_START; slot < MATERIAL_START + MATERIAL_COUNT; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack.is(entry.getKey())) count += stack.getCount();
            }
            if (count < entry.getValue()) return false;
        }
        return recipe.requiredFluids().entrySet().stream()
                .allMatch(entry -> fluidTank.getFluid().getFluid().isSame(entry.getKey())
                        && fluidTank.getFluidAmount() >= entry.getValue());
    }

    private void consumeInputs(BlueprintRecipe recipe) {
        inventory.extractItem(BLUEPRINT_SLOT, 1, false);
        for (Map.Entry<Item, Integer> entry : recipe.requiredItems().entrySet()) {
            int remaining = entry.getValue();
            for (int slot = MATERIAL_START; slot < MATERIAL_START + MATERIAL_COUNT && remaining > 0; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack.is(entry.getKey())) {
                    int consumed = Math.min(remaining, stack.getCount());
                    inventory.extractItem(slot, consumed, false);
                    remaining -= consumed;
                }
            }
        }
        recipe.requiredFluids().forEach((fluid, amount) -> fluidTank.drain(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE));
    }

    private String itemSummary(BlueprintRecipe recipe) {
        return recipe.requiredItems().entrySet().stream().map(entry -> entry.getKey().builtInRegistryHolder().key().location() + "x" + entry.getValue())
                .reduce((left, right) -> left + "," + right).orElse("");
    }

    private String fluidSummary(BlueprintRecipe recipe) {
        return recipe.requiredFluids().entrySet().stream().map(entry -> entry.getKey().builtInRegistryHolder().key().location() + ":" + entry.getValue())
                .reduce((left, right) -> left + "," + right).orElse("");
    }

    private PlayerBlueprintData.BlueprintProgress progressFor(UUID playerId) {
        if (!(level instanceof ServerLevel serverLevel) || playerId == null) return null;
        return PlayerBlueprintData.get(serverLevel.getServer()).getOrCreate(playerId);
    }

    private int completedMask(UUID playerId) {
        PlayerBlueprintData.BlueprintProgress progress = progressFor(playerId);
        if (progress == null) return 0;
        int mask = 0;
        for (int index = 0; index < ModBlueprintRecipes.all().size(); index++) {
            if (progress.completed(ModBlueprintRecipes.all().get(index).blueprintId())) mask |= 1 << index;
        }
        return mask;
    }

    private int activeRecipeIndex() {
        return activeBlueprintId.isBlank() ? -1 : ModBlueprintRecipes.indexOf(activeBlueprintId);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.blueprint_research_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new BlueprintResearchTerminalMenu(containerId, inventory, this, player.getUUID());
    }

    public ItemStackHandler inventory() { return inventory; }
    public FluidTank fluidTank() { return fluidTank; }
    public ContainerData data(UUID viewer) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                PlayerBlueprintData.BlueprintProgress progress = progressFor(viewer);
                PlayerResearchSavedData.PlayerResearch research = level instanceof ServerLevel serverLevel && viewer != null
                        ? PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(viewer)
                        : null;
                return switch (index) {
                    case 0 -> progress == null ? 0 : progress.progress() * 100;
                    case 1 -> 10_000;
                    case 2 -> energy.getEnergyStored();
                    case 3 -> energy.getMaxEnergyStored();
                    case 4 -> fluidTank.getFluidAmount();
                    case 5 -> fluidTank.getCapacity();
                    case 6 -> selectedIndex;
                    case 7 -> activeBlueprintId.isBlank() ? 0 : 1;
                    case 8 -> completedMask(viewer);
                    case 9 -> activeRecipeIndex();
                    case 10 -> stalledTicks;
                    case 11 -> progress == null ? 0 : progress.remainingTicks();
                    case 12 -> activeResearcher == null ? 0 : 1;
                    case 13 -> research == null ? 0 : research.computeStored().min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
                    case 14 -> activeResearcher == null ? 0 : 1;
                    case 15 -> research == null ? 0 : research.unlockedStage();
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                if (index == 6) {
                    selectedIndex = Math.max(0, Math.min(ModBlueprintRecipes.all().size() - 1, value));
                }
            }

            @Override
            public int getCount() {
                return 16;
            }
        };
    }
    public BlockPos terminalPosition() { return worldPosition; }

    public void dropContents() {
        if (level == null || level.isClientSide) return;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        itemCapability = LazyOptional.of(() -> inventory);
        energyCapability = LazyOptional.of(() -> energy);
        fluidCapability = LazyOptional.of(() -> fluidTank);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
        energyCapability.invalidate();
        fluidCapability.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
        if (capability == ForgeCapabilities.ENERGY) return energyCapability.cast();
        if (capability == ForgeCapabilities.FLUID_HANDLER) return fluidCapability.cast();
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("ultratech_data_version", DATA_VERSION);
        tag.put("items", inventory.serializeNBT());
        tag.put("fluid", fluidTank.writeToNBT(new CompoundTag()));
        tag.putInt("energy", energy.getEnergyStored());
        tag.putString("active_blueprint", activeBlueprintId);
        tag.putInt("selected_index", selectedIndex);
        tag.putInt("stalled_ticks", stalledTicks);
        if (activeResearcher != null) tag.putUUID("active_researcher", activeResearcher);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int dataVersion = tag.contains("ultratech_data_version", net.minecraft.nbt.Tag.TAG_INT)
                ? tag.getInt("ultratech_data_version") : 0;
        inventory.deserializeNBT(tag.getCompound("items"));
        if (tag.contains("fluid")) fluidTank.readFromNBT(tag.getCompound("fluid"));
        else if (tag.contains("tank")) fluidTank.readFromNBT(tag.getCompound("tank"));
        energy.receiveEnergy(tag.contains("energy") ? tag.getInt("energy") : tag.getInt("stored_energy"), false);
        activeBlueprintId = tag.contains("active_blueprint") ? tag.getString("active_blueprint")
                : tag.getString("activeBlueprintId");
        selectedIndex = tag.contains("selected_index") ? tag.getInt("selected_index") : tag.getInt("selectedIndex");
        stalledTicks = tag.contains("stalled_ticks") ? tag.getInt("stalled_ticks") : tag.getInt("stalledTicks");
        activeResearcher = tag.hasUUID("active_researcher") ? tag.getUUID("active_researcher")
                : tag.hasUUID("activeResearcher") ? tag.getUUID("activeResearcher") : null;
        if (dataVersion < DATA_VERSION && activeBlueprintId.isBlank()) {
            stalledTicks = 0;
        }
    }
}
