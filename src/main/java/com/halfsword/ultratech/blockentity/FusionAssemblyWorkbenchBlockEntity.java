package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.FusionFacility;
import com.halfsword.ultratech.menu.FusionAssemblyWorkbenchMenu;
import com.halfsword.ultratech.recipe.FusionAssemblyRecipe;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import com.halfsword.ultratech.research.PlayerResearchSavedData;

/**
 * Controller for staged decks and terminal assembly structures.  Actual
 * recipe execution is data-driven and uses a buffered item bus rather than
 * pretending that a 10x10 vanilla menu exists.
 */
public final class FusionAssemblyWorkbenchBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_SLOTS = 4;
    public static final int OUTPUT_SLOT = 4;
    public static final int SLOT_COUNT = 5;
    private static final int PROCESS_TICKS = 160;

    private final FusionFacility facility;
    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            markUpdated();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < INPUT_SLOTS;
        }
    };
    private boolean formed;
    private int progress;
    private String activeRecipeId = "";
    private String diagnostic = "gui.ultratech.fusion_workbench.not_formed";
    @Nullable
    private UUID researchOwner;
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> formed ? 1 : 0;
                case 1 -> progress;
                case 2 -> PROCESS_TICKS;
                case 3 -> facility.gridSize();
                case 4 -> facility.requiredStage();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 1) progress = Math.max(0, Math.min(PROCESS_TICKS, value));
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public FusionAssemblyWorkbenchBlockEntity(BlockPos pos, BlockState state, FusionFacility facility) {
        super(ModBlockEntities.FUSION_ASSEMBLY_WORKBENCH.get(), pos, state);
        this.facility = facility;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FusionAssemblyWorkbenchBlockEntity workbench) {
        workbench.tickServer();
    }

    private void tickServer() {
        if (!formed) {
            progress = 0;
            return;
        }
        Optional<FusionAssemblyRecipe> recipe = findRecipe();
        if (recipe.isEmpty()) {
            progress = 0;
            activeRecipeId = "";
            diagnostic = "gui.ultratech.fusion_workbench.no_recipe";
            return;
        }
        if (!hasResearchAccess(recipe.get())) {
            progress = 0;
            activeRecipeId = "";
            diagnostic = researchOwner == null ? "gui.ultratech.fusion_workbench.owner_missing"
                    : "gui.ultratech.fusion_workbench.research_locked";
            return;
        }
        if (!canOutput(recipe.get().getResultItem(level.registryAccess()))) {
            progress = 0;
            activeRecipeId = "";
            diagnostic = "gui.ultratech.fusion_workbench.output_blocked";
            return;
        }
        activeRecipeId = recipe.get().getId().toString();
        diagnostic = "gui.ultratech.fusion_workbench.assembling";
        if (++progress < PROCESS_TICKS) {
            markUpdated();
            return;
        }
        consume(recipe.get());
        insertOutput(recipe.get().getResultItem(level.registryAccess()));
        progress = 0;
        diagnostic = "gui.ultratech.fusion_workbench.complete";
        markUpdated();
    }

    public void attemptForm() {
        formed = validateFrameDeck();
        diagnostic = formed ? "gui.ultratech.fusion_workbench.formed"
                : "gui.ultratech.fusion_workbench.frame_missing";
        if (!formed) {
            progress = 0;
        }
        markUpdated();
    }

    private boolean validateFrameDeck() {
        if (level == null) return false;
        Block frame = ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse("extendedcrafting:frame"));
        if (frame == null) return false;
        int size = facility.gridSize();
        int min = -(size / 2 - 1);
        int max = min + size - 1;
        for (int y = 0; y < facility.structureHeight(); y++) {
            for (int x = min; x <= max; x++) {
                for (int z = min; z <= max; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    if (!level.getBlockState(worldPosition.offset(x, y, z)).is(frame)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private Optional<FusionAssemblyRecipe> findRecipe() {
        if (level == null) return Optional.empty();
        SimpleContainer inputs = new SimpleContainer(INPUT_SLOTS);
        for (int slot = 0; slot < INPUT_SLOTS; slot++) {
            inputs.setItem(slot, inventory.getStackInSlot(slot).copy());
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.FUSION_ASSEMBLY_TYPE).stream()
                .filter(recipe -> recipe.facility() == facility)
                .filter(recipe -> recipe.matches(inputs, level))
                .sorted(Comparator.comparing(recipe -> recipe.getId().toString()))
                .findFirst();
    }

    private boolean hasResearchAccess(FusionAssemblyRecipe recipe) {
        if (researchOwner == null || !(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(serverLevel.getServer())
                .getOrCreate(researchOwner);
        return research.unlockedStage() >= recipe.unlockStage()
                && (recipe.researchId().isBlank() || research.hasResearchedBlueprint(recipe.researchId()));
    }

    public void bindResearchOwner(ServerPlayer player) {
        if (researchOwner != null || player == null) {
            return;
        }
        researchOwner = player.getUUID();
        diagnostic = "gui.ultratech.fusion_workbench.owner_bound";
        markUpdated();
    }

    private boolean canOutput(ItemStack result) {
        ItemStack output = inventory.getStackInSlot(OUTPUT_SLOT);
        return output.isEmpty() || (ItemStack.isSameItemSameTags(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize());
    }

    private void consume(FusionAssemblyRecipe recipe) {
        for (FusionAssemblyRecipe.CountedIngredient required : recipe.countedIngredients()) {
            int remaining = required.count();
            for (int slot = 0; slot < INPUT_SLOTS && remaining > 0; slot++) {
                ItemStack candidate = inventory.getStackInSlot(slot);
                if (!required.ingredient().test(candidate)) continue;
                int extracted = Math.min(remaining, candidate.getCount());
                inventory.extractItem(slot, extracted, false);
                remaining -= extracted;
            }
        }
    }

    private void insertOutput(ItemStack result) {
        ItemStack output = inventory.getStackInSlot(OUTPUT_SLOT);
        if (output.isEmpty()) {
            inventory.setStackInSlot(OUTPUT_SLOT, result.copy());
        } else {
            output.grow(result.getCount());
            inventory.setStackInSlot(OUTPUT_SLOT, output);
        }
    }

    public ItemStackHandler inventory() {
        return inventory;
    }

    public ContainerData data() {
        return data;
    }

    public boolean formed() {
        return formed;
    }

    public FusionFacility facility() {
        return facility;
    }

    public String diagnostic() {
        return diagnostic;
    }

    public String activeRecipeId() {
        return activeRecipeId;
    }

    public @Nullable UUID researchOwner() {
        return researchOwner;
    }

    public void dropContents() {
        if (level == null) return;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    inventory.getStackInSlot(slot));
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.fusion_assembly_workbench",
                facility.dimensions());
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new FusionAssemblyWorkbenchMenu(containerId, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", inventory.serializeNBT());
        tag.putBoolean("formed", formed);
        tag.putInt("progress", progress);
        tag.putString("active_recipe", activeRecipeId);
        tag.putString("diagnostic", diagnostic);
        if (researchOwner != null) {
            tag.putUUID("research_owner", researchOwner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("items"));
        formed = tag.getBoolean("formed");
        progress = tag.getInt("progress");
        activeRecipeId = tag.getString("active_recipe");
        diagnostic = tag.contains("diagnostic") ? tag.getString("diagnostic")
                : "gui.ultratech.fusion_workbench.not_formed";
        researchOwner = tag.hasUUID("research_owner") ? tag.getUUID("research_owner") : null;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public @Nullable ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
