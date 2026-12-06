package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.CreativeInfiniteFluidTankBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import com.halfsword.ultratech.util.FluidContainerTransferHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;

public class CreativeInfiniteFluidTankMenu extends AbstractContainerMenu {
    private final CreativeInfiniteFluidTankBlockEntity blockEntity;
    private final Level level;

    public CreativeInfiniteFluidTankMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
        this(id, inv, getBlockEntity(inv, extraData));
    }

    public CreativeInfiniteFluidTankMenu(int id, Inventory inv, CreativeInfiniteFluidTankBlockEntity be) {
        super(ModMenuTypes.CREATIVE_INFINITE_FLUID_TANK.get(), id);
        this.blockEntity = be;
        this.level = inv.player.level();
        addPlayerInventory(inv);
        addPlayerHotbar(inv);
    }

    private static CreativeInfiniteFluidTankBlockEntity getBlockEntity(Inventory inv, FriendlyByteBuf extraData) {
        BlockEntity be = inv.player.level().getBlockEntity(extraData.readBlockPos());
        if (be instanceof CreativeInfiniteFluidTankBlockEntity tank) return tank;
        throw new IllegalStateException("Creative infinite fluid tank block entity was missing on client menu open");
    }

    private void addPlayerInventory(Inventory inv) { for (int r=0;r<3;r++) for(int c=0;c<9;c++) addSlot(new Slot(inv,c+r*9+9,8+c*18,92+r*18)); }
    private void addPlayerHotbar(Inventory inv) { for(int c=0;c<9;c++) addSlot(new Slot(inv,c,8+c*18,150)); }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < 27) {
            if (!moveItemStackTo(source, 27, slots.size(), false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(source, 0, 27, false)) {
            return ItemStack.EMPTY;
        }
        if (source.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
    @Override public boolean stillValid(Player player) { return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.CREATIVE_INFINITE_FLUID_TANK_BLOCKS.get(blockEntity.fluidId()).get()); }

    @Override
    public void clicked(int slotId, int button, ClickType type, Player player) {
        if (button == 1 && type == ClickType.PICKUP && FluidContainerTransferHelper.isFluidContainer(getCarried())) {
            boolean moved = blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER).map(h -> FluidContainerTransferHelper.transferCarriedItem(this, player, h)).orElse(false);
            if (moved) return;
        }
        super.clicked(slotId, button, type, player);
    }

    public FluidStack fluidStack() { return blockEntity.displayStack(); }
}
