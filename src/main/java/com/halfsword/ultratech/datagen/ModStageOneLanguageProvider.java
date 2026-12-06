package com.halfsword.ultratech.datagen;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

public class ModStageOneLanguageProvider extends LanguageProvider {
    public ModStageOneLanguageProvider(PackOutput output, String locale) {
        super(output, UltraTech.MODID, locale);
    }

    @Override
    protected void addTranslations() {
        add("block.ultratech.animal_power_millstone", "Animal Mill");
        add("item.ultratech.flour", "Flour");
        add("item.ultratech.hay_feed", "Hay Feed");
        add("item.ultratech.wooden_frame", "Wooden Frame");
        add("item.ultratech.stone_millstone", "Stone Millstone");
        add("item.ultratech.belt_drive_wheel", "Belt Drive Wheel");
        add("item.ultratech.wooden_gear", "Wooden Gear");
        add("item.ultratech.iron_bolt", "Iron Bolt");
        add("block.ultratech.wooden_item_pipe", "Wooden Item Pipe");
        add("block.ultratech.hand_crank", "Hand Crank");
    }
}
