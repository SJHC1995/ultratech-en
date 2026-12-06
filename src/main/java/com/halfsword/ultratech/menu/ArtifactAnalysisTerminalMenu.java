package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.ArtifactAnalysisTerminalBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public class ArtifactAnalysisTerminalMenu extends AbstractContainerMenu {
    private final ArtifactAnalysisTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ArtifactAnalysisTerminalMenu(int containerId, Inventory inventory, FriendlyByteBuf extraData) {
        this(containerId, inventory, getBlockEntity(inventory, extraData));
    }

    public ArtifactAnalysisTerminalMenu(int containerId, Inventory inventory, ArtifactAnalysisTerminalBlockEntity blockEntity) {
        super(ModMenuTypes.ARTIFACT_ANALYSIS_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = inventory.player.level();
        this.data = blockEntity.data();
        addSlot(new SlotItemHandler(blockEntity.items(), ArtifactAnalysisTerminalBlockEntity.INPUT_SLOT, 44, 35));
        addSlot(new SlotItemHandler(blockEntity.items(), ArtifactAnalysisTerminalBlockEntity.DATA_SLOT, 116, 27) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.items(), ArtifactAnalysisTerminalBlockEntity.OUTPUT_SLOT, 116, 51) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 88 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 146));
        }
        addDataSlots(data);
    }

    private static ArtifactAnalysisTerminalBlockEntity getBlockEntity(Inventory inventory, FriendlyByteBuf extraData) {
        BlockEntity entity = inventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (entity instanceof ArtifactAnalysisTerminalBlockEntity terminal) {
            return terminal;
        }
        throw new IllegalStateException("Artifact analysis terminal was missing on menu open");
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < ArtifactAnalysisTerminalBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(source, ArtifactAnalysisTerminalBlockEntity.SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, ArtifactAnalysisTerminalBlockEntity.INPUT_SLOT,
                ArtifactAnalysisTerminalBlockEntity.INPUT_SLOT + 1, false)) {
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
                ModBlocks.ARTIFACT_ANALYSIS_TERMINAL.get());
    }

    public int progress() {
        return data.get(0);
    }

    public int maxProgress() {
        return data.get(1);
    }

    public int energy() {
        return data.get(2);
    }

    public int maxEnergy() {
        return data.get(3);
    }

    public int status() {
        return data.get(4);
    }
}
