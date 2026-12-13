package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.util.FluidTankGeometry;
import java.util.List;
import java.util.stream.Stream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javax.imageio.ImageIO;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

/** Small reusable industrial surface tiles, without painted liquid or text. */
@SuppressWarnings("deprecation")
public final class ModTankTextureProvider implements DataProvider {
    private static final List<String> COMMON = List.of("deck","metal","vessel","port","glass","lid","scale","closed","intake","outlet","duplex");
    private static final List<String> ALL = Stream.concat(COMMON.stream(),
            Stream.of("titanium", "brass", "stay", "collar", "socket")).toList();

    static List<String> materials(FluidTankGeometry geometry) {
        return geometry == FluidTankGeometry.ADVANCED ? ALL : COMMON;
    }
    private final PackOutput output;
    public ModTankTextureProvider(PackOutput output) {this.output=output;}
    @Override public CompletableFuture<?> run(CachedOutput cache) {
        return CompletableFuture.runAsync(()-> {
            try {
                for(String material:ALL) {
                    BufferedImage image=new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
                    for(int y=0;y<32;y++)for(int x=0;x<32;x++)image.setRGB(x,y,pixel(material,x,y));
                    ByteArrayOutputStream stream=new ByteArrayOutputStream();ImageIO.write(image,"PNG",stream);
                    byte[] data=stream.toByteArray();
                    cache.writeIfNeeded(output.getOutputFolder().resolve(
                            "assets/ultratech/textures/block/tank_r1/"+material+".png"),data,Hashing.sha1().hashBytes(data));
                }
            } catch(IOException error) {throw new CompletionException(error);}
        });
    }
    private static int pixel(String material,int x,int y) {
        switch(material) {
            case "closed","intake","outlet","duplex" -> { return faceMark(material,x,y); }
            case "scale" -> { return 0xFFE4ECEA; }
        }
        int color=switch(material) {
            case "titanium" -> x<2||x>29?0x354552:x==2?0x8699A3:
                    y<3||y>28?0x273340:y==3?0x758996:0x4A6173;
            case "stay" -> x<3||x>28?0x293844:x<7?0x8498A4:x<13?0xC2D2D7:
                    x<22?0x9AACB7:0x5A6F80;
            case "brass" -> {
                int d=Math.min(Math.min(x,31-x),Math.min(y,31-y));
                yield d<3?0x4E3B29:d<6?0xE6C486:d<10?0xB58C54:0x71583B;
            }
            case "collar" -> {
                int d=Math.min(y,31-y);
                yield d<3?0x172630:d<6?0x526674:y<10?0xC1CFD1:y<22?0x869CA7:0x667B88;
            }
            case "socket" -> {
                int dx=Math.min(x,31-x),dy=Math.min(y,31-y);
                int edge=Math.min(dx,dy);
                if (dx>=4 && dx<=6 && dy>=4 && dy<=6) yield dy==4?0xD9C299:0x54493E;
                if (edge>=8) yield edge==8?0x202E38:0x0E161C;
                yield edge==0?0x15202A:edge==1?0xA0B0BB:edge<4?0x495E6A:0x758D99;
            }
            case "deck" -> y<3||y>28?0x131B22:y==4||y==27?0x657580:0x29333B;
            case "metal" -> y%8==0?0xA8B4BC:y%8==1?0x697B86:0x8999A4;
            case "vessel" -> x==0||x==31?0x72838D:
                    y==4||y==26?0x34424B:y==5||y==27?0x73858E:0x4D5D67;
            case "glass" -> x<3?0x6B8796:x<5?0x334B5A:0x101F29;
            case "port" -> {
                int edge=Math.min(Math.min(x,31-x),Math.min(y,31-y));
                if(x>=8&&x<=23&&y>=8&&y<=23)yield 0x10171D;
                boolean bolt=(Math.abs(x-5)<=1||Math.abs(x-26)<=1)
                        &&(Math.abs(y-5)<=1||Math.abs(y-26)<=1);
                yield bolt?0x34414B:edge<2?0x465660:edge==2?0xBAC5CC:0x8B9CA7;
            }
            case "lid" -> {
                int edge=Math.min(Math.min(x,31-x),Math.min(y,31-y));
                int dx=Math.min(x,31-x),dy=Math.min(y,31-y);
                if (dx>=4&&dx<=6&&dy>=4&&dy<=6) yield dy==4?0xBBC8CB:0x35434D;
                if ((dx==8||dy==8)&&dx>=8&&dy>=8) yield 0x3E505D;
                yield edge<2?0x25333D:edge==2?0xAAB6BE:
                    x>=11&&x<=20&&y>=11&&y<=20?0x17252F:0x667985;
            }
            default -> throw new IllegalArgumentException(material);
        };
        // Sparse single-pixel material grain, never anti-aliased or translucent.
        if(!material.equals("glass")&&!material.equals("port")&&(x*17+y*11)%43==0)
            color=((color&0xFEFEFE)>>>1)+0x293039;
        return 0xFF000000|color;
    }
    // Cutout decals. Two mirrored chevrons leave the center free for a real fitting.
    private static int faceMark(String mode,int x,int y) {
        int edge=Math.min(x,31-x);
        // A centered pipe masks the chevrons. Repeat the state on the two exposed
        // rim shoulders, with both colors on either side of a duplex port.
        int rim=Math.min(y,31-y);
        if (edge>=6&&edge<=12&&rim<=4) {
            if (rim==0||rim==4||edge==6||edge==12) return 0xFF18232E;
            return switch(mode) {
                case "intake" -> 0xFF49BCFF;
                case "outlet" -> 0xFFFFA443;
                case "duplex" -> edge<9?0xFF49BCFF:edge>9?0xFFFFA443:0xFF18232E;
                default -> 0xFF454F58;
            };
        }
        if (mode.equals("closed")) {
            if (x>=8&&x<24&&y>=8&&y<24)
                return y==8||y==23?0xFF95A3AC:y==15||y==16?0xFF253038:0xFF454F58;
            return edge>=3&&edge<=5&&y>=11&&y<=20?0xFF303B44:0;
        }
        boolean in=mode.equals("intake")||(mode.equals("duplex")&&x<16);
        int offset=Math.abs(y*2-31)/2;
        if (offset>4) return 0;
        int tip=in?6-offset:2+offset;
        if (edge>=tip&&edge<tip+2) return in?0xFF49BCFF:0xFFFFA443;
        return edge==tip-1||edge==tip+2?0xFF18232E:0;
    }
    @Override public String getName(){return "UltraTech instrumented tank material tiles";}
}
