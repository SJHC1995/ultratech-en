package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.StorageBoxTier;
import com.halfsword.ultratech.menu.StorageBoxMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StorageBoxBlockEntity extends BlockEntity implements MenuProvider {
    private final StorageBoxTier tier;
    private final ItemStackHandler items;
    private LazyOptional<ItemStackHandler> itemCap;
    private int page;

    public StorageBoxBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, state.getBlock() instanceof com.halfsword.ultratech.block.StorageBoxBlock block ? block.tier() : StorageBoxTier.TIERS.get(0));
    }

    public StorageBoxBlockEntity(BlockPos pos, BlockState state, StorageBoxTier tier) {
        super(ModBlockEntities.STORAGE_BOX.get(), pos, state);
        this.tier = tier;
        this.items = new ItemStackHandler(tier.totalSlots()) {
            @Override
            protected void onContentsChanged(int slot) {
                StorageBoxBlockEntity.this.setChanged();
            }
        };
        this.itemCap = LazyOptional.of(() -> items);
    }

    public ItemStackHandler items() { return items; }
    public StorageBoxTier tier() { return tier; }
    public int page() { return page; }
    public void setPage(int page) { this.page = Math.max(0, Math.min(tier.pages() - 1, page)); setChanged(); }
    public void nextPage() { setPage(page + 1); }
    public void previousPage() { setPage(page - 1); }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.storage_box");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new StorageBoxMenu(containerId, playerInventory, this);
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable net.minecraft.core.Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return itemCap.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        itemCap = LazyOptional.of(() -> items);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", items.serializeNBT());
        tag.putInt("page", page);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("items")) items.deserializeNBT(tag.getCompound("items"));
        setPage(tag.getInt("page"));
    }
}
