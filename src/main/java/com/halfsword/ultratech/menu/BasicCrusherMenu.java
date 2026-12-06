package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.BasicCrusherBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public class BasicCrusherMenu extends AbstractContainerMenu {
    public static final int MACHINE_SLOT_COUNT = 3;

    private final BasicCrusherBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public BasicCrusherMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(4));
    }

    public BasicCrusherMenu(int containerId, Inventory playerInventory, BasicCrusherBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getData());
    }

    private BasicCrusherMenu(int containerId, Inventory playerInventory, BasicCrusherBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.BASIC_CRUSHER.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;

        addMachineSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static BasicCrusherBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof BasicCrusherBlockEntity crusher) {
            return crusher;
        }
        throw new IllegalStateException("Basic Crusher block entity was missing on client menu open");
    }

    private void addMachineSlots() {
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), BasicCrusherBlockEntity.INPUT_SLOT, 44, 35));
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), BasicCrusherBlockEntity.FUEL_SLOT, 44, 60) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return BasicCrusherBlockEntity.isFuel(stack);
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), BasicCrusherBlockEntity.OUTPUT_SLOT, 116, 47) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copiedStack = ItemStack.EMPTY;
        Slot sourceSlot = slots.get(index);

        if (sourceSlot.hasItem()) {
            ItemStack sourceStack = sourceSlot.getItem();
            copiedStack = sourceStack.copy();

            if (index < MACHINE_SLOT_COUNT) {
                if (!moveItemStackTo(sourceStack, MACHINE_SLOT_COUNT, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (BasicCrusherBlockEntity.hasRecipeResult(level, sourceStack)) {
                if (!moveItemStackTo(sourceStack, BasicCrusherBlockEntity.INPUT_SLOT, BasicCrusherBlockEntity.INPUT_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (BasicCrusherBlockEntity.isFuel(sourceStack)) {
                if (!moveItemStackTo(sourceStack, BasicCrusherBlockEntity.FUEL_SLOT, BasicCrusherBlockEntity.FUEL_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < MACHINE_SLOT_COUNT + 27) {
                if (!moveItemStackTo(sourceStack, MACHINE_SLOT_COUNT + 27, slots.size(), false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(sourceStack, MACHINE_SLOT_COUNT, MACHINE_SLOT_COUNT + 27, false)) {
                return ItemStack.EMPTY;
            }

            if (sourceStack.isEmpty()) {
                sourceSlot.set(ItemStack.EMPTY);
            } else {
                sourceSlot.setChanged();
            }
        }

        return copiedStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(net.minecraft.world.inventory.ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player, ModBlocks.BASIC_CRUSHER.get());
    }

    public int getProgressScaled() {
        int progress = data.get(0);
        int maxProgress = data.get(1);
        return maxProgress == 0 ? 0 : progress * 28 / maxProgress;
    }

    public int getBurnScaled() {
        int burnTime = data.get(2);
        int maxBurnTime = data.get(3);
        return maxBurnTime == 0 ? 0 : burnTime * 14 / maxBurnTime;
    }

    public int getProgressPercent() {
        int progress = data.get(0);
        int maxProgress = data.get(1);
        return maxProgress == 0 ? 0 : progress * 100 / maxProgress;
    }

    public int getProgressTicks() {
        return data.get(0);
    }

    public int getMaxProgressTicks() {
        return data.get(1);
    }

    public float getElapsedSeconds() {
        return getProgressTicks() / 20.0F;
    }

    public float getTotalSeconds() {
        return Math.max(0, getMaxProgressTicks()) / 20.0F;
    }

    public boolean isBurning() {
        return data.get(2) > 0;
    }
}
