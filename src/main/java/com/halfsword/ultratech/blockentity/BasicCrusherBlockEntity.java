package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.menu.BasicCrusherMenu;
import com.halfsword.ultratech.recipe.BasicCrusherRecipe;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import java.util.Optional;

public class BasicCrusherBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_SLOT = 0;
    public static final int FUEL_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;

    private static final int MAX_PROGRESS = 120;

    private final ItemStackHandler itemHandler = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == OUTPUT_SLOT) {
                return false;
            }
            if (slot == FUEL_SLOT) {
                return isFuel(stack);
            }
            return level == null || hasRecipeResult(level, stack);
        }
    };

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    private int progress = 0;
    private int maxProgress = MAX_PROGRESS;
    private int burnTime = 0;
    private int maxBurnTime = 0;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> BasicCrusherBlockEntity.this.progress;
                case 1 -> BasicCrusherBlockEntity.this.maxProgress;
                case 2 -> BasicCrusherBlockEntity.this.burnTime;
                case 3 -> BasicCrusherBlockEntity.this.maxBurnTime;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> BasicCrusherBlockEntity.this.progress = value;
                case 1 -> BasicCrusherBlockEntity.this.maxProgress = value;
                case 2 -> BasicCrusherBlockEntity.this.burnTime = value;
                case 3 -> BasicCrusherBlockEntity.this.maxBurnTime = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public BasicCrusherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BASIC_CRUSHER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BasicCrusherBlockEntity blockEntity) {
        boolean changed = false;
        Optional<BasicCrusherRecipe> recipe = blockEntity.getCurrentRecipe();
        boolean hasRecipe = recipe.isPresent() && blockEntity.canCrushCurrentInput(recipe.get());

        if (blockEntity.burnTime > 0) {
            blockEntity.burnTime--;
            changed = true;
        }

        if (hasRecipe) {
            if (blockEntity.burnTime <= 0) {
                changed |= blockEntity.consumeFuel();
            }

            if (blockEntity.burnTime > 0) {
                blockEntity.maxProgress = recipe.map(BasicCrusherRecipe::getProcessingTime).orElse(MAX_PROGRESS);
                blockEntity.progress++;
                changed = true;

                if (blockEntity.progress >= blockEntity.maxProgress) {
                    blockEntity.craftItem(recipe.get());
                    blockEntity.progress = 0;
                }
            }
        } else if (blockEntity.progress != 0) {
            blockEntity.progress = 0;
            changed = true;
        }

        if (changed) {
            setChanged(level, pos, state);
        }
    }

    private boolean consumeFuel() {
        ItemStack fuel = itemHandler.getStackInSlot(FUEL_SLOT);
        int burnValue = ForgeHooks.getBurnTime(fuel, RecipeType.SMELTING);
        if (burnValue <= 0) {
            return false;
        }

        burnTime = burnValue;
        maxBurnTime = burnValue;
        fuel.shrink(1);
        return true;
    }

    private Optional<BasicCrusherRecipe> getCurrentRecipe() {
        if (level == null) {
            return Optional.empty();
        }

        ItemStack input = itemHandler.getStackInSlot(INPUT_SLOT);
        return findRecipe(level, input);
    }

    private boolean canCrushCurrentInput(BasicCrusherRecipe recipe) {
        ItemStack result = recipe.getResultItem();
        if (result.isEmpty()) {
            return false;
        }

        ItemStack output = itemHandler.getStackInSlot(OUTPUT_SLOT);
        if (output.isEmpty()) {
            return true;
        }

        return ItemStack.isSameItemSameTags(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    private void craftItem(BasicCrusherRecipe recipe) {
        ItemStack input = itemHandler.getStackInSlot(INPUT_SLOT);
        ItemStack result = recipe.getResultItem();
        if (result.isEmpty() || !canCrushCurrentInput(recipe)) {
            return;
        }

        ItemStack output = itemHandler.getStackInSlot(OUTPUT_SLOT);
        if (output.isEmpty()) {
            itemHandler.setStackInSlot(OUTPUT_SLOT, result.copy());
        } else {
            output.grow(result.getCount());
        }

        input.shrink(1);
    }

    public static Optional<BasicCrusherRecipe> findRecipe(Level level, ItemStack input) {
        if (input.isEmpty()) {
            return Optional.empty();
        }

        return level.getRecipeManager()
                .getRecipeFor(ModRecipes.BASIC_CRUSHING_TYPE, BasicCrusherRecipe.inputContainer(input), level);
    }

    public static boolean hasRecipeResult(Level level, ItemStack input) {
        return findRecipe(level, input).isPresent();
    }

    public static boolean isFuel(ItemStack stack) {
        return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING) > 0;
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public int getBurnTime() {
        return burnTime;
    }

    public int getMaxBurnTime() {
        return maxBurnTime;
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public ContainerData getData() {
        return data;
    }

    public void dropContents() {
        if (level == null) {
            return;
        }

        for (int slot = 0; slot < itemHandler.getSlots(); slot++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    itemHandler.getStackInSlot(slot));
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.basic_crusher");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BasicCrusherMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItemHandler.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("progress", progress);
        tag.putInt("max_progress", maxProgress);
        tag.putInt("burn_time", burnTime);
        tag.putInt("max_burn_time", maxBurnTime);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        itemHandler.deserializeNBT(tag.getCompound("inventory"));
        progress = tag.getInt("progress");
        maxProgress = tag.contains("max_progress") ? tag.getInt("max_progress") : MAX_PROGRESS;
        burnTime = tag.getInt("burn_time");
        maxBurnTime = tag.getInt("max_burn_time");
    }
}
