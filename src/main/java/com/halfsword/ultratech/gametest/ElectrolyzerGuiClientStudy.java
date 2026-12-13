package com.halfsword.ultratech.gametest;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Opt-in disposable-client checks. Excluded with the other development fixtures. */
@Mod.EventBusSubscriber(modid = "ultratech", value = Dist.CLIENT)
public final class ElectrolyzerGuiClientStudy {
    private ElectrolyzerGuiClientStudy() {}

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        if (!Boolean.getBoolean("ultratech.copperNetworkStudy")) return;
        event.getDispatcher().register(Commands.literal("electrolyzer_gui_scale")
                .then(Commands.argument("scale", IntegerArgumentType.integer(2, 4)).executes(context -> {
                    Minecraft client = Minecraft.getInstance();
                    client.options.guiScale().set(IntegerArgumentType.getInteger(context, "scale"));
                    client.resizeDisplay();
                    JsonObject report = new JsonObject();
                    report.addProperty("scale", client.options.guiScale().get());
                    report.addProperty("gui_width", client.getWindow().getGuiScaledWidth());
                    report.addProperty("gui_height", client.getWindow().getGuiScaledHeight());
                    for (String word : new String[]{"H2O", "H2", "O2", "330", "165", "8k", "60k", "150 FE/t"})
                        report.addProperty(word, client.font.width(word));
                    for (String state : new String[]{"running", "waiting", "no_power", "blocked"})
                        report.addProperty(state, client.font.width(Component.translatable(
                                "gui.ultratech.electrolyzer.short." + state)));
                    try {
                        Files.writeString(Path.of("electrolyzer-gui-metrics.json"),
                                new GsonBuilder().setPrettyPrinting().create().toJson(report));
                    } catch (java.io.IOException failure) {
                        throw new IllegalStateException("Could not save GUI study metrics", failure);
                    }
                    return 1;
                })));
    }
}
