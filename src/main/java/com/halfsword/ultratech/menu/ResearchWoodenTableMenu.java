package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.ResearchWoodenTableBlockEntity;
import com.halfsword.ultratech.item.KnowledgeBookFragmentItem;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public class ResearchWoodenTableMenu extends AbstractContainerMenu {
    private static final int TABLE_SLOT_COUNT = ResearchWoodenTableBlockEntity.SLOT_COUNT;
    private final ResearchWoodenTableBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ResearchWoodenTableMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(4));
    }

    public ResearchWoodenTableMenu(int containerId, Inventory playerInventory, ResearchWoodenTableBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> blockEntity.status();
                    case 1 -> blockEntity.displayStage();
                    case 2 -> blockEntity.knownCount();
                    case 3 -> blockEntity.lastUnlocked().isEmpty() ? 0 : 1;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 4;
            }
        });
    }

    private ResearchWoodenTableMenu(int containerId, Inventory playerInventory, ResearchWoodenTableBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.RESEARCH_WOODEN_TABLE.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addTableSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static ResearchWoodenTableBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof ResearchWoodenTableBlockEntity table) {
            return table;
        }
        throw new IllegalStateException("Research wooden table block entity was missing on client menu open");
    }

    private void addTableSlots() {
        int[][] fragmentPositions = {
                {17, 24}, {39, 24}, {61, 24}, {83, 24},
                {17, 48}, {39, 48}, {61, 48}, {83, 48}
        };
        for (int i = 0; i < ResearchWoodenTableBlockEntity.FRAGMENT_COUNT; i++) {
            final int slot = i;
            addSlot(new SlotItemHandler(blockEntity.items(), slot, fragmentPositions[i][0], fragmentPositions[i][1]) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.getItem() instanceof KnowledgeBookFragmentItem;
                }
            });
        }
        addSlot(new SlotItemHandler(blockEntity.items(), ResearchWoodenTableBlockEntity.BOOK_SLOT, 124, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.BLANK_KNOWLEDGE_BOOK.get()) || stack.is(Items.BOOK);
            }
        });
        addSlot(new SlotItemHandler(blockEntity.items(), ResearchWoodenTableBlockEntity.DATA_SLOT, 124, 54) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 94 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 152));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!player.level().isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            blockEntity.updatePreview(player);
            if (id == 0) {
                blockEntity.assembleRandomKnowledge(serverPlayer);
                return true;
            }
            if (id == 1) {
                blockEntity.processFullResearch(serverPlayer);
                return true;
            }
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < TABLE_SLOT_COUNT) {
            if (!moveItemStackTo(source, TABLE_SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (source.getItem() instanceof KnowledgeBookFragmentItem) {
            if (!moveItemStackTo(source, ResearchWoodenTableBlockEntity.FRAGMENT_START, ResearchWoodenTableBlockEntity.FRAGMENT_START + ResearchWoodenTableBlockEntity.FRAGMENT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        } else if (source.is(ModItems.BLANK_KNOWLEDGE_BOOK.get()) || source.is(Items.BOOK)) {
            if (!moveItemStackTo(source, ResearchWoodenTableBlockEntity.BOOK_SLOT, ResearchWoodenTableBlockEntity.BOOK_SLOT + 1, false)) {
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.RESEARCH_WOODEN_TABLE.get());
    }

    public int status() {
        return data.get(0);
    }

    public int displayStage() {
        return data.get(1);
    }

    public int knownCount() {
        return data.get(2);
    }
}
