package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.Helium3CollectorBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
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

public class Helium3CollectorMenu extends AbstractContainerMenu {
    public static final int MACHINE_SLOT_COUNT = Helium3CollectorBlockEntity.SLOT_COUNT;
    private final Helium3CollectorBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public Helium3CollectorMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(3));
    }

    public Helium3CollectorMenu(int containerId, Inventory playerInventory, Helium3CollectorBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getData());
    }

    private Helium3CollectorMenu(int containerId, Inventory playerInventory, Helium3CollectorBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.HELIUM3_COLLECTOR.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addMachineSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static Helium3CollectorBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof Helium3CollectorBlockEntity collector) {
            return collector;
        }
        throw new IllegalStateException("Helium-3 collector block entity was missing on client menu open");
    }

    private void addMachineSlots() {
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), Helium3CollectorBlockEntity.REGOLITH_SLOT, 36, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return Helium3CollectorBlockEntity.isRegolithInput(stack);
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), Helium3CollectorBlockEntity.CAPSULE_SLOT, 62, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.EMPTY_HELIUM3_CAPSULE.get());
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), Helium3CollectorBlockEntity.OUTPUT_SLOT, 124, 35) {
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
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < MACHINE_SLOT_COUNT) {
            if (!moveItemStackTo(source, MACHINE_SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (Helium3CollectorBlockEntity.isRegolithInput(source)) {
            if (!moveItemStackTo(source, Helium3CollectorBlockEntity.REGOLITH_SLOT, Helium3CollectorBlockEntity.REGOLITH_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (source.is(ModItems.EMPTY_HELIUM3_CAPSULE.get())) {
            if (!moveItemStackTo(source, Helium3CollectorBlockEntity.CAPSULE_SLOT, Helium3CollectorBlockEntity.CAPSULE_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else {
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.HELIUM3_COLLECTOR.get());
    }

    public int progressScaled(int width) {
        int max = data.get(1);
        return max <= 0 ? 0 : Math.min(width, data.get(0) * width / max);
    }

    public int progressPercent() {
        int max = data.get(1);
        return max <= 0 ? 0 : data.get(0) * 100 / max;
    }

    public int status() {
        return data.get(2);
    }
}
