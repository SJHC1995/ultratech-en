package com.halfsword.ultratech.gametest;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.blockentity.FluidTankBlockEntity;
import com.halfsword.ultratech.util.FluidTankGauge;
import com.halfsword.ultratech.util.FluidTankGeometry;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Opt-in client-side observations of disposable fixtures, never shipped in release jars. */
@Mod.EventBusSubscriber(modid="ultratech",value=Dist.CLIENT)
public final class FluidTankWorldGaugeClientStudy {
    private static String previous="";
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END||!Boolean.getBoolean("ultratech.copperNetworkStudy"))return;
        Minecraft client=Minecraft.getInstance();
        if(client.level==null||client.player==null){previous="";return;}
        JsonObject root=new JsonObject();
        root.addProperty("screen",client.screen==null?"none":client.screen.getClass().getSimpleName());
        JsonArray tanks=new JsonArray();
        for(int x:new int[]{200,203,206,209,212}) {
            if(!(client.level.getBlockEntity(new BlockPos(x,64,14)) instanceof FluidTankBlockEntity tank))continue;
            var fluid=tank.getFluidStack();JsonObject o=new JsonObject();
            o.addProperty("x",x);o.addProperty("tier",tank.tier().id());
            o.addProperty("fluid",ForgeRegistries.FLUIDS.getKey(fluid.getFluid()).toString());
            o.addProperty("amount",fluid.getAmount());o.addProperty("capacity",tank.tier().capacityMb());
            o.addProperty("gauge_height_px",FluidTankGeometry.forTier(tank.tier().id()).instrumented()
                    ?FluidTankGauge.displayHeightPx(fluid.getAmount(),tank.tier().capacityMb()):0);
            JsonArray modes=new JsonArray();
            for(var face:net.minecraft.core.Direction.values())modes.add(tank.getSideMode(face));
            o.add("modes",modes);
            tanks.add(o);
        }
        root.add("tanks",tanks);
        String json=new GsonBuilder().setPrettyPrinting().create().toJson(root);
        if(json.equals(previous))return;
        try {
            var directory=client.gameDirectory.toPath();
            Files.writeString(directory.resolve("fluid-tank-world-r1-state.json"),json);
            Files.writeString(directory.resolve("fluid-tank-world-r1-history.jsonl"),root.toString()+"\n",
                    StandardOpenOption.CREATE,StandardOpenOption.APPEND);
            previous=json;
        } catch(java.io.IOException error) {throw new IllegalStateException("Could not write world tank study",error);}
    }
}
