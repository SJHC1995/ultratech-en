package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.AtmosphericExtractorBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import com.halfsword.ultratech.util.FluidContainerTransferHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;

public class AtmosphericExtractorMenu extends AbstractContainerMenu {
    private final AtmosphericExtractorBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public AtmosphericExtractorMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(6));
    }

    public AtmosphericExtractorMenu(int containerId, Inventory playerInventory, AtmosphericExtractorBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getData());
    }

    private AtmosphericExtractorMenu(int containerId, Inventory playerInventory, AtmosphericExtractorBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.ATMOSPHERIC_EXTRACTOR.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static AtmosphericExtractorBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof AtmosphericExtractorBlockEntity extractor) {
            return extractor;
        }
        throw new IllegalStateException("Atmospheric extractor block entity was missing on client menu open");
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 92 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 150));
        }
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (button == 1 && clickType == ClickType.PICKUP && FluidContainerTransferHelper.isFluidContainer(getCarried())) {
            boolean transferred = blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER)
                    .map(handler -> FluidContainerTransferHelper.transferCarriedItem(this, player, handler))
                    .orElse(false);
            if (transferred) {
                blockEntity.setChanged();
                return;
            }
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < 27) {
            if (!moveItemStackTo(source, 27, slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 0, 27, false)) {
            return ItemStack.EMPTY;
        }
        if (source.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.ATMOSPHERIC_EXTRACTOR.get());
    }

    public int amount() {
        return data.get(0);
    }

    public int capacity() {
        return data.get(1);
    }

    public int production() {
        return data.get(2);
    }

    public int corrosion() {
        return data.get(3);
    }

    public int maxCorrosion() {
        return data.get(4);
    }

    public int status() {
        return data.get(5);
    }

    public FluidStack fluidStack() {
        return blockEntity.getFluidStack();
    }

    public int tankScaled(int height) {
        return capacity() <= 0 ? 0 : Math.min(height, (int) ((long) amount() * height / capacity()));
    }

    public int corrosionScaled(int width) {
        return maxCorrosion() <= 0 ? 0 : Math.min(width, (int) ((long) corrosion() * width / maxCorrosion()));
    }
}
