package com.halfsword.ultratech.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.level.Level;

/**
 * Converts the construction leaflet into a permanent vanilla written book on first use.
 * Patchouli ships the same content as an optional, richer reference book.
 */
public final class BlastFurnaceManualItem extends Item {
    private static final String[] PAGE_KEYS = {
            "book.ultratech.blast_furnace.page.1",
            "book.ultratech.blast_furnace.page.2",
            "book.ultratech.blast_furnace.page.3",
            "book.ultratech.blast_furnace.page.4",
            "book.ultratech.blast_furnace.page.5",
            "book.ultratech.blast_furnace.page.6"
    };

    public BlastFurnaceManualItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            ItemStack book = createBook();
            player.setItemInHand(hand, book);
            serverPlayer.openItemGui(book, hand);
            return new InteractionResultHolder<>(InteractionResult.CONSUME, book);
        }
        return new InteractionResultHolder<>(InteractionResult.CONSUME, stack);
    }

    private static ItemStack createBook() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putString(WrittenBookItem.TAG_TITLE, "UltraTech Blast Furnace Manual");
        tag.putString(WrittenBookItem.TAG_AUTHOR, "UltraTech");

        ListTag pages = new ListTag();
        for (String key : PAGE_KEYS) {
            pages.add(StringTag.valueOf(Component.Serializer.toJson(Component.translatable(key))));
        }
        tag.put(WrittenBookItem.TAG_PAGES, pages);
        return book;
    }
}
