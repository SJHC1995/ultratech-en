package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.menu.CeresIceDrillMenu;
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
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class CeresIceDrillBlockEntity extends BlockEntity implements MenuProvider {
    public static final int BIT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int SLOT_COUNT = 2;
    private static final int MAX_PROGRESS = 180;
    private static final int ENERGY_PER_TICK = 80;
    private final ManagedEnergyStorage energy = new ManagedEnergyStorage(40_000, 512, 0);
    private final ItemStackHandler items = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == BIT_SLOT && stack.is(ModItems.CERES_ICE_DRILL_BIT.get());
        }
    };
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private LazyOptional<IItemHandler> lazyItems = LazyOptional.empty();
    private int progress;
    private int status;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> MAX_PROGRESS;
                case 2 -> energy.getEnergyStored();
                case 3 -> energy.getMaxEnergyStored();
                case 4 -> status;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public CeresIceDrillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CERES_ICE_DRILL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CeresIceDrillBlockEntity drill) {
        if (!level.dimension().equals(UltraTechDimensions.CERES)) {
            drill.reset(5);
            return;
        }
        ItemStack bit = drill.items.getStackInSlot(BIT_SLOT);
        if (!bit.is(ModItems.CERES_ICE_DRILL_BIT.get())) {
            drill.reset(1);
            return;
        }
        if (drill.energy.extractInternal(ENERGY_PER_TICK) < ENERGY_PER_TICK) {
            drill.reset(2);
            return;
        }
        drill.status = 3;
        drill.progress++;
        if (drill.progress >= MAX_PROGRESS) {
            ItemStack result = drill.resultForDepth(pos.getY(), level.random.nextInt(100));
            ItemStack output = drill.items.getStackInSlot(OUTPUT_SLOT);
            if (output.isEmpty()) {
                drill.items.setStackInSlot(OUTPUT_SLOT, result);
            } else if (ItemStack.isSameItemSameTags(output, result) && output.getCount() + result.getCount() <= output.getMaxStackSize()) {
                output.grow(result.getCount());
            } else {
                drill.status = 4;
                return;
            }
            bit.setDamageValue(bit.getDamageValue() + 1);
            if (bit.getDamageValue() >= bit.getMaxDamage()) {
                bit.shrink(1);
            }
            drill.progress = 0;
        }
        setChanged(level, pos, state);
    }

    private ItemStack resultForDepth(int y, int roll) {
        if (y < 80 && roll < 10) {
            return new ItemStack(ModBlocks.CERES_CARBONACEOUS_CHONDRITE_ORE.get());
        }
        if (roll < 18) {
            return new ItemStack(ModBlocks.CERES_AMMONIA_ICE.get());
        }
        if (roll < 32) {
            return new ItemStack(ModBlocks.CERES_CARBONATE_MINERAL.get());
        }
        return new ItemStack(ModBlocks.CERES_SURFACE_ICE.get());
    }

    private void reset(int status) {
        this.status = status;
        this.progress = 0;
        setChanged();
    }

    public ItemStackHandler items() {
        return items;
    }

    public ContainerData data() {
        return data;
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
    public void onLoad() {
        super.onLoad();
        lazyEnergy = LazyOptional.of(() -> energy);
        lazyItems = LazyOptional.of(() -> items);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
        lazyItems.invalidate();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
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
        tag.putInt("progress", progress);
        tag.putInt("status", status);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("inventory"));
        energy.setEnergy(tag.getInt("energy"));
        progress = tag.getInt("progress");
        status = tag.getInt("status");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.ceres_ice_drill");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CeresIceDrillMenu(containerId, playerInventory, this);
    }
}
