package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.OxygenGeneratorBlockEntity;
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

public class OxygenGeneratorMenu extends AbstractContainerMenu {
    private final OxygenGeneratorBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public OxygenGeneratorMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(6));
    }

    public OxygenGeneratorMenu(int containerId, Inventory playerInventory, OxygenGeneratorBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getData());
    }

    private OxygenGeneratorMenu(int containerId, Inventory playerInventory, OxygenGeneratorBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.OXYGEN_GENERATOR.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), OxygenGeneratorBlockEntity.ICE_SLOT, 48, 35));
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), OxygenGeneratorBlockEntity.TANK_SLOT, 108, 35));
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
        }
        addDataSlots(data);
    }

    private static OxygenGeneratorBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof OxygenGeneratorBlockEntity generator) {
            return generator;
        }
        throw new IllegalStateException("Oxygen generator block entity was missing on client menu open");
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < OxygenGeneratorBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(source, OxygenGeneratorBlockEntity.SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (source.is(ModBlocks.WATER_ICE.get().asItem())) {
            if (!moveItemStackTo(source, OxygenGeneratorBlockEntity.ICE_SLOT, OxygenGeneratorBlockEntity.ICE_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (source.is(ModItems.OXYGEN_TANK.get())) {
            if (!moveItemStackTo(source, OxygenGeneratorBlockEntity.TANK_SLOT, OxygenGeneratorBlockEntity.TANK_SLOT + 1, false)) {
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.OXYGEN_GENERATOR.get());
    }

    public int progressScaled(int width) {
        return data.get(1) <= 0 ? 0 : data.get(0) * width / data.get(1);
    }

    public int status() {
        return data.get(2);
    }

    public int oxygen() {
        return data.get(3);
    }

    public int energyScaled(int height) {
        return data.get(5) <= 0 ? 0 : data.get(4) * height / data.get(5);
    }

    public int energy() {
        return data.get(4);
    }

    public int maxEnergy() {
        return data.get(5);
    }
}
