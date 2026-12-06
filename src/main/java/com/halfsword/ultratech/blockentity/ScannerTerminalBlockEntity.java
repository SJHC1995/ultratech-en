package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.TechTreeStage;
import com.halfsword.ultratech.item.KnowledgeBookItem;
import com.halfsword.ultratech.item.ResearchDataItem;
import com.halfsword.ultratech.menu.ScannerTerminalMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;

public class ScannerTerminalBlockEntity extends BlockEntity implements MenuProvider {
    public static final int KNOWLEDGE_SCAN_PERCENT = 5;
    public static final int RESEARCH_DATA_SLOT = 0;
    public static final int SOURCE_DATA_SLOT = 1;
    public static final int SLOT_COUNT = 2;

    private final ItemStackHandler items = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == RESEARCH_DATA_SLOT) {
                return (stack.getItem() instanceof ResearchDataItem data && data.stage().stage() >= 5)
                        || stack.getItem() instanceof KnowledgeBookItem;
            }
            if (slot == SOURCE_DATA_SLOT) {
                return stack.is(ModItems.STELLAR_RUIN_DATA.get()) || stack.is(ModItems.INTERSTELLAR_TRADE_DATA.get());
            }
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private int status;
    private int targetStage;
    private int unlockedStage;
    private boolean knowledgeBookMode;

    public ScannerTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SCANNER_TERMINAL.get(), pos, state);
    }

    public ItemStackHandler items() {
        return items;
    }

    public int status() {
        return status;
    }

    public int targetStage() {
        return targetStage;
    }

    public int unlockedStage() {
        return unlockedStage;
    }

    public boolean knowledgeBookMode() {
        return knowledgeBookMode;
    }

    public SimpleContainer asContainer() {
        SimpleContainer container = new SimpleContainer(SLOT_COUNT);
        for (int i = 0; i < SLOT_COUNT; i++) {
            container.setItem(i, items.getStackInSlot(i).copy());
        }
        return container;
    }

    public void updatePreview(Player player) {
        ItemStack dataStack = items.getStackInSlot(RESEARCH_DATA_SLOT);
        if (player.getServer() != null) {
            unlockedStage = PlayerResearchSavedData.get(player.getServer()).getOrCreate(player.getUUID()).unlockedStage();
        }
        knowledgeBookMode = dataStack.getItem() instanceof KnowledgeBookItem;
        if (dataStack.getItem() instanceof ResearchDataItem data) {
            targetStage = data.stage().stage();
        } else if (knowledgeBookMode) {
            targetStage = Math.max(5, Math.min(30, unlockedStage + 1));
        } else {
            targetStage = 0;
        }
    }

    public boolean decode(ServerPlayer player) {
        updatePreview(player);
        ItemStack dataStack = items.getStackInSlot(RESEARCH_DATA_SLOT);
        if (dataStack.getItem() instanceof KnowledgeBookItem) {
            return scanKnowledgeBook(player, dataStack);
        }
        if (!(dataStack.getItem() instanceof ResearchDataItem data)) {
            setStatus(1);
            return false;
        }
        int stage = data.stage().stage();
        targetStage = stage;
        if (stage <= 4) {
            setStatus(2);
            return false;
        }

        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(player.server);
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        unlockedStage = research.unlockedStage();
        if (stage <= unlockedStage) {
            setStatus(3);
            return false;
        }
        if (stage != unlockedStage + 1) {
            setStatus(4);
            return false;
        }
        if (!consumeRequiredSource(player, stage)) {
            setStatus(stage >= 25 ? 6 : 5);
            return false;
        }
        research.setUnlockedStage(stage);
        research.setComputeStored(BigInteger.ZERO);
        savedData.setDirty();
        unlockedStage = stage;
        if (!player.getAbilities().instabuild) {
            dataStack.shrink(1);
        }
        setStatus(7);
        return true;
    }

    private boolean scanKnowledgeBook(ServerPlayer player, ItemStack bookStack) {
        if (KnowledgeBookItem.entry(bookStack).isEmpty()) {
            setStatus(8);
            return false;
        }

        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(player.server);
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        int nextStage = Math.max(5, Math.min(30, research.unlockedStage() + 1));
        targetStage = nextStage;
        BigInteger requestedCredit = BigInteger.valueOf(TechTreeStage.byStage(nextStage).researchCost())
                .multiply(BigInteger.valueOf(KNOWLEDGE_SCAN_PERCENT))
                .divide(BigInteger.valueOf(100L));
        BigInteger acceptedCredit = research.addNetworkCompute(requestedCredit);
        if (acceptedCredit.signum() <= 0) {
            setStatus(9);
            return false;
        }

        if (!player.getAbilities().instabuild) {
            bookStack.shrink(1);
        }
        savedData.setDirty();
        setStatus(10);
        return true;
    }

    private boolean consumeRequiredSource(ServerPlayer player, int stage) {
        if (stage < 9 || player.getAbilities().instabuild) {
            return true;
        }
        ItemStack required = stage >= 25
                ? ModItems.INTERSTELLAR_TRADE_DATA.get().getDefaultInstance()
                : ModItems.STELLAR_RUIN_DATA.get().getDefaultInstance();
        ItemStack sourceStack = items.getStackInSlot(SOURCE_DATA_SLOT);
        if (ItemStack.isSameItemSameTags(sourceStack, required)) {
            sourceStack.shrink(1);
            return true;
        }
        return false;
    }

    private void setStatus(int status) {
        this.status = status;
        setChanged();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.scanner_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        updatePreview(player);
        return new ScannerTerminalMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", items.serializeNBT());
        tag.putInt("status", status);
        tag.putInt("target_stage", targetStage);
        tag.putInt("unlocked_stage", unlockedStage);
        tag.putBoolean("knowledge_book_mode", knowledgeBookMode);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("items")) {
            items.deserializeNBT(tag.getCompound("items"));
        }
        status = tag.getInt("status");
        targetStage = tag.getInt("target_stage");
        unlockedStage = tag.getInt("unlocked_stage");
        knowledgeBookMode = tag.getBoolean("knowledge_book_mode");
    }
}
