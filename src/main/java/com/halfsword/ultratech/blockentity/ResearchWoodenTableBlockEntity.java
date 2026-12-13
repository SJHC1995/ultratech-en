package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.item.KnowledgeBookFragmentItem;
import com.halfsword.ultratech.item.KnowledgeBookItem;
import com.halfsword.ultratech.item.ResearchDataItem;
import com.halfsword.ultratech.menu.ResearchWoodenTableMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.research.EarlyKnowledgeCatalog;
import com.halfsword.ultratech.research.EarlyResearchProgression;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.List;

public class ResearchWoodenTableBlockEntity extends BlockEntity implements MenuProvider {
    public static final int FRAGMENT_START = 0;
    public static final int FRAGMENT_COUNT = 8;
    public static final int BOOK_SLOT = 8;
    public static final int DATA_SLOT = 9;
    public static final int SLOT_COUNT = 10;

    private final ItemStackHandler items = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot >= FRAGMENT_START && slot < FRAGMENT_START + FRAGMENT_COUNT) {
                return stack.getItem() instanceof KnowledgeBookFragmentItem;
            }
            if (slot == BOOK_SLOT) {
                return stack.is(ModItems.BLANK_KNOWLEDGE_BOOK.get()) || stack.is(Items.BOOK);
            }
            if (slot == DATA_SLOT) {
                return false;
            }
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private int status;
    private int displayStage;
    private int knownCount;
    private String lastUnlocked = "";

    public ResearchWoodenTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RESEARCH_WOODEN_TABLE.get(), pos, state);
    }

    public ItemStackHandler items() {
        return items;
    }

    public int status() {
        return status;
    }

    public int displayStage() {
        return displayStage;
    }

    public int knownCount() {
        return knownCount;
    }

    public String lastUnlocked() {
        return lastUnlocked;
    }

    public SimpleContainer asContainer() {
        SimpleContainer container = new SimpleContainer(SLOT_COUNT);
        for (int i = 0; i < SLOT_COUNT; i++) {
            container.setItem(i, items.getStackInSlot(i).copy());
        }
        return container;
    }

    public void updatePreview(Player player) {
        int stage = detectFragmentStage();
        if (player.level() instanceof ServerLevel serverLevel) {
            PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(player.getUUID());
            int nextEarlyStage = research.unlockedStage() < 4 ? research.unlockedStage() + 1 : 0;
            displayStage = stage > 0 ? stage : nextEarlyStage;
            knownCount = displayStage > 0 ? research.knownKnowledgeCountForStage(displayStage) : 0;
        } else {
            displayStage = Math.max(0, stage);
        }
    }

    public boolean processFullResearch(ServerPlayer player) {
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(player.server);
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        int currentStage = research.unlockedStage();
        if (currentStage >= 4) {
            for (int stage = 1; stage <= currentStage; stage++) {
                ResearchDataItem.grantTo(player, stage);
            }
            setStatus(4);
            return true;
        }
        int targetStage = currentStage + 1;
        displayStage = targetStage;
        knownCount = research.knownKnowledgeCountForStage(targetStage);
        int newlyOpenedStages = EarlyResearchProgression.unlockEligibleStages(player, research);
        if (newlyOpenedStages <= 0) {
            setStatus(1);
            return false;
        }
        savedData.setDirty();
        displayStage = research.unlockedStage();
        knownCount = research.knownKnowledgeCountForStage(displayStage);
        setStatus(4);
        return true;
    }

    public boolean assembleRandomKnowledge(ServerPlayer player) {
        int stage = detectFragmentStage();
        displayStage = Math.max(0, stage);
        if (stage <= 0 || !hasCompleteInsertedSeries(stage)) {
            setStatus(5);
            return false;
        }
        ItemStack book = items.getStackInSlot(BOOK_SLOT);
        if (!(book.is(ModItems.BLANK_KNOWLEDGE_BOOK.get()) || book.is(Items.BOOK))) {
            setStatus(6);
            return false;
        }

        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(player.server);
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        List<EarlyKnowledgeCatalog.KnowledgeEntry> unknown = unknownKnowledgeEntries(stage, research);
        knownCount = research.knownKnowledgeCountForStage(stage);
        if (unknown.isEmpty()) {
            setStatus(7);
            return false;
        }

        EarlyKnowledgeCatalog.KnowledgeEntry unlocked = unknown.get(player.getRandom().nextInt(unknown.size()));
        lastUnlocked = unlocked.translationKey();
        if (!player.getAbilities().instabuild) {
            for (int i = FRAGMENT_START; i < FRAGMENT_START + FRAGMENT_COUNT; i++) {
                items.extractItem(i, 1, false);
            }
        }
        // The same slot holds the finished book, so return every unused input book.
        // Copy before replacement to preserve any custom NBT on the remainder.
        ItemStack remainder = book.copy();
        remainder.shrink(1);
        items.setStackInSlot(BOOK_SLOT, KnowledgeBookItem.create(unlocked));
        if (!remainder.isEmpty() && !player.getInventory().add(remainder)) {
            player.drop(remainder, false);
        }
        setStatus(8);
        return true;
    }

    private int detectFragmentStage() {
        int stage = 0;
        boolean any = false;
        for (int i = FRAGMENT_START; i < FRAGMENT_START + FRAGMENT_COUNT; i++) {
            ItemStack stack = items.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (!(stack.getItem() instanceof KnowledgeBookFragmentItem fragment)) {
                return 0;
            }
            any = true;
            if (stage == 0) {
                stage = fragment.stage();
            } else if (stage != fragment.stage()) {
                return 0;
            }
        }
        return any ? stage : 0;
    }

    private boolean hasCompleteInsertedSeries(int stage) {
        boolean[] pieces = new boolean[FRAGMENT_COUNT + 1];
        for (int i = FRAGMENT_START; i < FRAGMENT_START + FRAGMENT_COUNT; i++) {
            ItemStack stack = items.getStackInSlot(i);
            if (!(stack.getItem() instanceof KnowledgeBookFragmentItem fragment) || fragment.stage() != stage) {
                return false;
            }
            pieces[fragment.piece()] = true;
        }
        for (int piece = 1; piece <= FRAGMENT_COUNT; piece++) {
            if (!pieces[piece]) {
                return false;
            }
        }
        return true;
    }

    private static List<EarlyKnowledgeCatalog.KnowledgeEntry> unknownKnowledgeEntries(int stage, PlayerResearchSavedData.PlayerResearch research) {
        List<EarlyKnowledgeCatalog.KnowledgeEntry> entries = new java.util.ArrayList<>(EarlyKnowledgeCatalog.entriesForStage(stage));
        entries.removeIf(entry -> research.knows(entry.id()));
        return entries;
    }

    private void setStatus(int status) {
        this.status = status;
        setChanged();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.research_wooden_table");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        updatePreview(player);
        return new ResearchWoodenTableMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", items.serializeNBT());
        tag.putInt("status", status);
        tag.putInt("display_stage", displayStage);
        tag.putInt("known_count", knownCount);
        tag.putString("last_unlocked", lastUnlocked);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("items")) {
            items.deserializeNBT(tag.getCompound("items"));
        }
        status = tag.getInt("status");
        displayStage = tag.getInt("display_stage");
        knownCount = tag.getInt("known_count");
        lastUnlocked = tag.getString("last_unlocked");
    }
}
