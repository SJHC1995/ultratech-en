package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.block.FusionAssemblyWorkbenchBlock;
import com.halfsword.ultratech.blockentity.FusionAssemblyWorkbenchBlockEntity;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public final class FusionAssemblyWorkbenchMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOTS = 5;
    private final FusionAssemblyWorkbenchBlockEntity workbench;
    private final Level level;
    private final ContainerData data;

    public FusionAssemblyWorkbenchMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getWorkbench(playerInventory, extraData), new SimpleContainerData(5));
    }

    public FusionAssemblyWorkbenchMenu(int containerId, Inventory playerInventory, FusionAssemblyWorkbenchBlockEntity workbench) {
        this(containerId, playerInventory, workbench, workbench.data());
    }

    private FusionAssemblyWorkbenchMenu(int containerId, Inventory playerInventory,
                                        FusionAssemblyWorkbenchBlockEntity workbench, ContainerData data) {
        super(ModMenuTypes.FUSION_ASSEMBLY_WORKBENCH.get(), containerId);
        this.workbench = workbench;
        this.level = playerInventory.player.level();
        this.data = data;
        for (int slot = 0; slot < FusionAssemblyWorkbenchBlockEntity.INPUT_SLOTS; slot++) {
            addSlot(new SlotItemHandler(workbench.inventory(), slot, 26 + slot * 18, 38));
        }
        addSlot(new SlotItemHandler(workbench.inventory(), FusionAssemblyWorkbenchBlockEntity.OUTPUT_SLOT, 134, 38) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 112 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 170));
        }
        addDataSlots(data);
    }

    private static FusionAssemblyWorkbenchBlockEntity getWorkbench(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof FusionAssemblyWorkbenchBlockEntity workbench) {
            return workbench;
        }
        throw new IllegalStateException("Fusion assembly workbench was missing when opening its menu");
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot source = slots.get(index);
        if (!source.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = source.getItem();
        ItemStack copy = stack.copy();
        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(stack, MACHINE_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, FusionAssemblyWorkbenchBlockEntity.INPUT_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) source.set(ItemStack.EMPTY); else source.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return workbench.getBlockState().getBlock() instanceof FusionAssemblyWorkbenchBlock
                && stillValid(ContainerLevelAccess.create(level, workbench.getBlockPos()), player,
                workbench.getBlockState().getBlock());
    }

    public boolean formed() {
        return data.get(0) != 0;
    }

    public int progressScaled(int width) {
        return data.get(2) <= 0 ? 0 : data.get(1) * width / data.get(2);
    }

    public int gridSize() {
        return data.get(3);
    }

    public int requiredStage() {
        return data.get(4);
    }

    public String diagnostic() {
        return workbench.diagnostic();
    }
}
