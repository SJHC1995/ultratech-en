package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.menu.Helium3CollectorMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.world.UltraTechDimensions;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class Helium3CollectorBlockEntity extends BlockEntity implements MenuProvider {
    public static final int REGOLITH_SLOT = 0;
    public static final int CAPSULE_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;
    public static final int SLOT_COUNT = 3;
    private static final int MAX_PROGRESS = 600;

    private final ItemStackHandler itemHandler = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == REGOLITH_SLOT) {
                return isRegolithInput(stack);
            }
            if (slot == CAPSULE_SLOT) {
                return stack.is(ModItems.EMPTY_HELIUM3_CAPSULE.get());
            }
            return false;
        }
    };

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();
    private int progress;
    private int maxProgress = MAX_PROGRESS;
    private int status;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> status;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value;
                case 1 -> maxProgress = value;
                case 2 -> status = value;
            }
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public Helium3CollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HELIUM3_COLLECTOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, Helium3CollectorBlockEntity blockEntity) {
        boolean changed = false;
        boolean lunar = level.dimension().equals(UltraTechDimensions.MOON) || level.dimension().equals(UltraTechDimensions.LUNAR);
        boolean saturnOrbit = level.dimension().equals(UltraTechDimensions.SATURNIAN);
        if (!lunar && !saturnOrbit) {
            changed |= blockEntity.resetWithStatus(1);
        } else if (!blockEntity.hasValidInputs(saturnOrbit)) {
            changed |= blockEntity.resetWithStatus(2);
        } else if (!blockEntity.canOutput()) {
            changed |= blockEntity.resetWithStatus(3);
        } else {
            blockEntity.status = saturnOrbit ? 5 : 4;
            blockEntity.maxProgress = saturnOrbit ? 400 : blockEntity.currentInputIsEnriched() ? 240 : MAX_PROGRESS;
            blockEntity.progress++;
            changed = true;
            if (blockEntity.progress >= blockEntity.maxProgress) {
                blockEntity.finishCollection(saturnOrbit);
                blockEntity.progress = 0;
            }
        }
        if (changed) {
            setChanged(level, pos, state);
        }
    }

    private boolean resetWithStatus(int newStatus) {
        boolean changed = status != newStatus || progress != 0;
        status = newStatus;
        progress = 0;
        maxProgress = MAX_PROGRESS;
        return changed;
    }

    private boolean hasValidInputs(boolean saturnOrbit) {
        return itemHandler.getStackInSlot(CAPSULE_SLOT).is(ModItems.EMPTY_HELIUM3_CAPSULE.get())
                && (saturnOrbit || isRegolithInput(itemHandler.getStackInSlot(REGOLITH_SLOT)));
    }

    private boolean currentInputIsEnriched() {
        return itemHandler.getStackInSlot(REGOLITH_SLOT).is(ModBlocks.SOLAR_WIND_ENRICHED_REGOLITH.get().asItem());
    }

    private boolean canOutput() {
        ItemStack output = itemHandler.getStackInSlot(OUTPUT_SLOT);
        return output.isEmpty()
                || (output.is(ModItems.HELIUM3_CAPSULE.get()) && output.getCount() < output.getMaxStackSize());
    }

    private void finishCollection(boolean saturnOrbit) {
        if (!hasValidInputs(saturnOrbit) || !canOutput()) {
            return;
        }
        if (!saturnOrbit) {
            itemHandler.extractItem(REGOLITH_SLOT, 1, false);
        }
        itemHandler.extractItem(CAPSULE_SLOT, 1, false);
        ItemStack output = itemHandler.getStackInSlot(OUTPUT_SLOT);
        if (output.isEmpty()) {
            itemHandler.setStackInSlot(OUTPUT_SLOT, new ItemStack(ModItems.HELIUM3_CAPSULE.get()));
        } else {
            output.grow(1);
        }
    }

    public static boolean isRegolithInput(ItemStack stack) {
        return stack.is(ModBlocks.MOON_REGOLITH.get().asItem())
                || stack.is(ModBlocks.MOON_DUST.get().asItem())
                || stack.is(ModBlocks.SOLAR_WIND_ENRICHED_REGOLITH.get().asItem());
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
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), itemHandler.getStackInSlot(slot));
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.helium3_collector");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new Helium3CollectorMenu(containerId, playerInventory, this);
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
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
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
        tag.putInt("status", status);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        itemHandler.deserializeNBT(tag.getCompound("inventory"));
        progress = tag.getInt("progress");
        maxProgress = tag.contains("max_progress") ? tag.getInt("max_progress") : MAX_PROGRESS;
        status = tag.getInt("status");
    }
}
