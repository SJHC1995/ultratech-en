package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javax.imageio.ImageIO;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.loaders.ObjModelBuilder;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;

/** Original cabinet art for the existing six-face creative power source. */
@SuppressWarnings("deprecation")
public final class ModCreativePowerVisualProvider implements DataProvider {
    private final PackOutput output;
    public static final String PREFIX = "block/creative_power/";
    public static final String[] SURFACES = {"panel", "rail", "shoulder", "socket", "bolt", "core", "shell"};

    public ModCreativePowerVisualProvider(PackOutput output) { this.output = output; }

    /** Forge's existing OBJ loader keeps actual bevel normals and non-cubic yokes. */
    public static void buildModel(BlockModelBuilder model, boolean inventory, ExistingFileHelper helper) {
        String name=inventory?"creative_power_shell_inventory":"creative_power_shell";
        helper.trackGenerated(new ResourceLocation("ultratech","block/"+name),PackType.CLIENT_RESOURCES,".obj","models");
        helper.trackGenerated(new ResourceLocation("ultratech","block/creative_power_shell"),PackType.CLIENT_RESOURCES,".mtl","models");
        model.ao(false).renderType("minecraft:solid").customLoader(ObjModelBuilder::begin)
                .modelLocation(new ResourceLocation("ultratech","models/block/"+name+".obj"))
                .automaticCulling(false).shadeQuads(true).flipV(false).emissiveAmbient(false).end();
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return CompletableFuture.runAsync(() -> {
            try {
                CreativePowerShellMesh mesh=CreativePowerShellMesh.shell();
                writeText(cache,"models/block/creative_power_shell.obj",mesh.obj());
                mesh.inventoryCore();
                writeText(cache,"models/block/creative_power_shell_inventory.obj",mesh.obj());
                writeText(cache,"models/block/creative_power_shell.mtl",CreativePowerShellMesh.materials());
                for(String surface:SURFACES) {
                    BufferedImage image=new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
                    for(int y=0;y<32;y++) for(int x=0;x<32;x++) image.setRGB(x,y,0xFF000000|pixel(surface,x,y));
                    ByteArrayOutputStream stream=new ByteArrayOutputStream();
                    ImageIO.write(image,"PNG",stream);
                    byte[] bytes=stream.toByteArray();
                    cache.writeIfNeeded(output.getOutputFolder().resolve("assets/ultratech/textures/"+PREFIX+surface+".png"),
                            bytes,Hashing.sha1().hashBytes(bytes));
                }
            } catch(IOException error) { throw new CompletionException(error); }
        });
    }

    private void writeText(CachedOutput cache,String path,String text) throws IOException {
        byte[] bytes=text.getBytes(StandardCharsets.US_ASCII);
        cache.writeIfNeeded(output.getOutputFolder().resolve("assets/ultratech/"+path),bytes,Hashing.sha1().hashBytes(bytes));
    }

    private static int pixel(String surface,int x,int y) {
        int grain=(x*13+y*7)%53;
        return switch(surface) {
            case "panel" -> panel(x,y,grain);
            case "rail" -> x<2||y<2?0x8B999E:x>29||y>29?0x303F48:grain==0?0x60717A:0x53636D;
            case "shoulder" -> x<2||y<2?0x667985:x>29||y>29?0x202E37:grain==0?0x40535E:0x344751;
            case "socket" -> socket(x,y);
            case "bolt" -> x<3||y<3?0x87969D:x>28||y>28?0x24323B:Math.abs(x-y)<2?0x293944:0x60747E;
            case "core" -> (x+y)%13==0?0xD5F9FF:(x/4+y/4)%3==0?0x5CC9E6:0x3195C0;
            case "shell" -> grain==0?0xE3E5E5:grain<4?0xECEEEE:0xF4F5F5;
            default -> throw new IllegalArgumentException(surface);
        };
    }

    private static int panel(int x,int y,int grain) {
        if(x==0||y==0) return 0x75848C;
        if(x==31||y==31) return 0x1B2932;
        // Separate ventilation and service indicators, with no baked lettering.
        if(x>=6&&x<=25&&((y>=3&&y<=7)||(y>=25&&y<=28)))
            return y%2==1?0x17232B:0x526771;
        if(x>=3&&x<=4&&y>=11&&y<=15) return y==11?0xDFB66A:0xAE7D3D;
        if(x>=27&&x<=28&&y>=12&&y<=14) return y==12?0x9ACCD1:0x518C9E;
        if(x==2||x==29) return 0x344853;
        return grain==0?0x465C68:grain<4?0x354953:0x3C505C;
    }

    private static int socket(int x,int y) {
        int edge=Math.min(Math.min(x,31-x),Math.min(y,31-y));
        if(edge<2) return x+y<31?0x99A7AE:0x4A5C68;
        if(edge<5) return 0x657B86;
        if(edge==5) return 0x253844;
        if(edge<8) return 0x3D5663;
        if((x==9||x==22)&&(y==9||y==22)) return 0x6396A4;
        // Dark central contact remains readable when an output cable hides it.
        if(x>=13&&x<=18&&y>=13&&y<=18) return x==13||y==13?0x4C7386:0x233A48;
        return 0x182A35;
    }

    @Override public String getName() { return "UltraTech creative power cabinet visual resources"; }
}
