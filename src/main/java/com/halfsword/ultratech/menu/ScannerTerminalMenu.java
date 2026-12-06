package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.ScannerTerminalBlockEntity;
import com.halfsword.ultratech.item.KnowledgeBookItem;
import com.halfsword.ultratech.item.ResearchDataItem;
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

public class ScannerTerminalMenu extends AbstractContainerMenu {
    private static final int SCANNER_SLOT_COUNT = ScannerTerminalBlockEntity.SLOT_COUNT;
    private final ScannerTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ScannerTerminalMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(4));
    }

    public ScannerTerminalMenu(int containerId, Inventory playerInventory, ScannerTerminalBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> blockEntity.status();
                    case 1 -> blockEntity.targetStage();
                    case 2 -> blockEntity.unlockedStage();
                    case 3 -> blockEntity.knowledgeBookMode() ? 1 : 0;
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

    private ScannerTerminalMenu(int containerId, Inventory playerInventory, ScannerTerminalBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.SCANNER_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addScannerSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static ScannerTerminalBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof ScannerTerminalBlockEntity scanner) {
            return scanner;
        }
        throw new IllegalStateException("Scanner terminal block entity was missing on client menu open");
    }

    private void addScannerSlots() {
        addSlot(new SlotItemHandler(blockEntity.items(), ScannerTerminalBlockEntity.RESEARCH_DATA_SLOT, 50, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return (stack.getItem() instanceof ResearchDataItem data && data.stage().stage() >= 5)
                        || stack.getItem() instanceof KnowledgeBookItem;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.items(), ScannerTerminalBlockEntity.SOURCE_DATA_SLOT, 82, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.STELLAR_RUIN_DATA.get()) || stack.is(ModItems.INTERSTELLAR_TRADE_DATA.get());
            }
        });
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 142 + column * 18, 145 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 142 + column * 18, 203));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!player.level().isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            blockEntity.decode(serverPlayer);
            return true;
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
        if (index < SCANNER_SLOT_COUNT) {
            if (!moveItemStackTo(source, SCANNER_SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if ((source.getItem() instanceof ResearchDataItem data && data.stage().stage() >= 5)
                || source.getItem() instanceof KnowledgeBookItem) {
            if (!moveItemStackTo(source, ScannerTerminalBlockEntity.RESEARCH_DATA_SLOT, ScannerTerminalBlockEntity.RESEARCH_DATA_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (source.is(ModItems.STELLAR_RUIN_DATA.get()) || source.is(ModItems.INTERSTELLAR_TRADE_DATA.get())) {
            if (!moveItemStackTo(source, ScannerTerminalBlockEntity.SOURCE_DATA_SLOT, ScannerTerminalBlockEntity.SOURCE_DATA_SLOT + 1, false)) {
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.SCANNER_TERMINAL.get());
    }

    public int status() {
        return data.get(0);
    }

    public int targetStage() {
        return data.get(1);
    }

    public int unlockedStage() {
        return data.get(2);
    }

    public boolean knowledgeBookMode() {
        return data.get(3) != 0;
    }
}
