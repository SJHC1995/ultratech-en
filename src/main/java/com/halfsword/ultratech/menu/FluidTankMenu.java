package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.FluidTankBlockEntity;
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

public class FluidTankMenu extends AbstractContainerMenu {
    private final FluidTankBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public FluidTankMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(FluidTankMenuData.SIZE));
    }

    public FluidTankMenu(int containerId, Inventory playerInventory, FluidTankBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity,
                FluidTankMenuData.server(blockEntity.getTankData(), blockEntity::getFluidStack));
    }

    private FluidTankMenu(int containerId, Inventory playerInventory, FluidTankBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.FLUID_TANK.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static FluidTankBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof FluidTankBlockEntity tank) {
            return tank;
        }
        throw new IllegalStateException("Fluid tank block entity was missing on client menu open");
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
    public boolean clickMenuButton(Player player, int id) {
        blockEntity.handleMenuButton(id);
        return true;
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player,
                ModBlocks.FLUID_TANK_BLOCKS.get(blockEntity.tier().id()).get());
    }

    public int amount() { return FluidTankMenuData.integer(data, 0); }
    public int capacity() { return FluidTankMenuData.integer(data, 1); }
    public int transferRate() { return FluidTankMenuData.integer(data, 2); }
    public int inputRate() { return FluidTankMenuData.integer(data, 3); }
    public int outputRate() { return FluidTankMenuData.integer(data, 4); }
    public int sideMode(int ordinal) { return ordinal < 0 || ordinal >= 6 ? 0 : data.get(12 + ordinal); }
    public FluidStack fluidStack() { return FluidTankMenuData.fluid(data); }
    public com.halfsword.ultratech.content.FluidTankTier tier() { return blockEntity.tier(); }

    public int tankScaled(int height) {
        return FluidTankMenuData.gaugePixels(amount(), capacity(), height);
    }

    public int rateScaled(int width, int rate) {
        return transferRate() <= 0 ? 0 : (int) Math.max(0, Math.min(width, (long) rate * width / transferRate()));
    }
}
