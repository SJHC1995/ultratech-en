package com.halfsword.ultratech.gametest;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.menu.FluidTankMenu;
import com.halfsword.ultratech.screen.InstrumentedFluidTankScreen;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Opt-in native client evidence, excluded from distributable jars. */
@Mod.EventBusSubscriber(modid="ultratech",value=Dist.CLIENT)
public final class FluidTankR1ClientStudy {
    private static String previous="";
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END||!Boolean.getBoolean("ultratech.copperNetworkStudy"))return;
        Minecraft client=Minecraft.getInstance();
        if(client.player==null||!(client.player.containerMenu instanceof FluidTankMenu menu)||client.screen==null){previous="";return;}
        JsonObject o=new JsonObject();o.addProperty("tier",menu.tier().id());
        o.addProperty("screen",client.screen.getClass().getSimpleName());
        o.addProperty("amount",menu.amount());o.addProperty("capacity",menu.capacity());
        o.addProperty("transfer_rate",menu.transferRate());o.addProperty("input_rate",menu.inputRate());
        o.addProperty("output_rate",menu.outputRate());o.addProperty("fluid",menu.fluidStack().getDisplayName().getString());
        o.addProperty("gauge_pixels",menu.tankScaled(52));o.addProperty("slots",menu.slots.size());
        o.addProperty("gui_scale",client.options.guiScale().get());
        o.addProperty("gui_width",client.getWindow().getGuiScaledWidth());
        o.addProperty("gui_height",client.getWindow().getGuiScaledHeight());
        o.addProperty("carried_count",menu.getCarried().getCount());
        o.addProperty("carried_type",net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(menu.getCarried().getItem()).toString());
        if(client.screen instanceof InstrumentedFluidTankScreen screen) {
            o.addProperty("state",screen.stateKey());o.addProperty("config_open",screen.isSideConfigOpen());
            JsonArray extra=new JsonArray();for(var area:screen.sideConfigAreas()) {
                JsonObject a=new JsonObject();a.addProperty("x",area.getX());a.addProperty("y",area.getY());
                a.addProperty("width",area.getWidth());a.addProperty("height",area.getHeight());extra.add(a);
            }o.add("jei_extra_areas",extra);
            int visible=0,active=0;for(var child:screen.children())if(child instanceof net.minecraft.client.gui.components.AbstractWidget widget
                    &&widget.getWidth()==18) {if(widget.visible)visible++;if(widget.active)active++;}
            o.addProperty("visible_faces",visible);o.addProperty("active_faces",active);
            if(screen.getFocused() instanceof net.minecraft.client.gui.components.AbstractWidget focused)
                o.addProperty("focused_widget",focused.getMessage().getString());
            JsonObject widths=new JsonObject();for(String text:new String[]{"IN","OUT","16,000 mB","of 16,000 mB","64,000 mB",
                    "262,143,999 mB","of 262,144,000 mB","Draining","100%"})widths.addProperty(text,client.font.width(text));
            widths.addProperty("line_height",client.font.lineHeight);o.add("font_metrics",widths);
        }
        JsonArray modes=new JsonArray();for(int i=0;i<6;i++)modes.add(menu.sideMode(i));o.add("side_modes",modes);
        String json=new GsonBuilder().setPrettyPrinting().create().toJson(o);
        if(json.equals(previous))return;
        try {Files.writeString(client.gameDirectory.toPath().resolve("fluid-tank-r1-state.json"),json);previous=json;}
        catch(java.io.IOException error) {throw new IllegalStateException("Could not write tank client evidence",error);}
    }
}
