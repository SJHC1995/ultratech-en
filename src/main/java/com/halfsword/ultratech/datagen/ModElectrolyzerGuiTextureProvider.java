package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.menu.WaterElectrolyzerLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

/** Original pixel widgets for one GUI. No reference-mod assets or baked text. */
@SuppressWarnings({"deprecation", "removal"})
public final class ModElectrolyzerGuiTextureProvider implements DataProvider {
    private final PackOutput output;
    private static final int OUTLINE = 0xff12181d;
    private static final int LIGHT = 0xff5c6b77;
    private static final int DARK = 0xff1f272e;
    public ModElectrolyzerGuiTextureProvider(PackOutput output) { this.output = output; }

    private static void rect(Graphics2D g, int x, int y, int w, int h, int color) {
        g.setColor(new Color(color, true));
        g.fillRect(x, y, w, h);
    }

    private static void recess(Graphics2D g, int x, int y, int w, int h, int face) {
        rect(g,x,y,w,h,OUTLINE);
        rect(g,x+1,y+1,w-2,h-2,face);
        rect(g,x+1,y+1,w-2,1,DARK);
        rect(g,x+1,y+1,1,h-2,DARK);
        rect(g,x+1,y+h-2,w-2,1,LIGHT);
        rect(g,x+w-2,y+1,1,h-2,LIGHT);
    }

    @Override public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            BufferedImage image = new BufferedImage(256,256,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            rect(g,0,0,176,222,OUTLINE);
            rect(g,1,1,174,220,0xff3b4650);
            rect(g,1,1,174,1,LIGHT); rect(g,1,1,1,220,LIGHT);
            rect(g,1,220,174,1,DARK); rect(g,174,1,1,220,DARK);
            recess(g,7,18,162,82,0xff1b2229);
            // Transparent gauge window. Edge layers and ticks cover the actual
            // fluid sprite at runtime instead of baking a colored fill.
            int x=WaterElectrolyzerLayout.GAUGE_U, y=WaterElectrolyzerLayout.GAUGE_V;
            rect(g,x,y,20,2,OUTLINE); rect(g,x,y+42,20,2,OUTLINE);
            rect(g,x,y,2,44,OUTLINE); rect(g,x+18,y,2,44,OUTLINE);
            rect(g,x+1,y+1,18,1,LIGHT); rect(g,x+1,y+1,1,42,LIGHT);
            rect(g,x+18,y+1,1,42,DARK); rect(g,x+1,y+42,18,1,DARK);
            for (int i=1;i<=3;i++) {
                int length=i==2?6:3;
                rect(g,x+18-length,y+2+i*10,length,1,0x990b1117);
            }
            // Reaction-cell frame; electrodes and live progress are separate.
            x=WaterElectrolyzerLayout.CELL_U; y=WaterElectrolyzerLayout.CELL_V;
            rect(g,x,y,36,2,OUTLINE); rect(g,x,y+38,36,2,OUTLINE);
            rect(g,x,y,2,40,OUTLINE); rect(g,x+34,y,2,40,OUTLINE);
            rect(g,x+1,y+1,34,1,LIGHT);rect(g,x+1,y+1,1,38,LIGHT);
            rect(g,x+34,y+1,1,38,DARK);rect(g,x+1,y+38,34,1,DARK);
            recess(g,WaterElectrolyzerLayout.SLOT_U,WaterElectrolyzerLayout.SLOT_V,18,18,0xff252e36);
            String[][] glyphs={
                    {"#......","###....","#####..","#######","#####..","###....","#......"},
                    {"..###..",".#...#.","#.....#","#.....#","#.....#",".#...#.","..###.."},
                    {"....##.","...##..","..##...",".#####.","...##..","..##...",".##...."},
                    {".......",".#####.",".#####.",".#####.",".#####.",".#####.","......."},
                    {".#####.",".....#.","....#..","...#...",".......","...#...","......."}
            };
            for(int n=0;n<glyphs.length;n++)for(int row=0;row<7;row++)for(int col=0;col<7;col++)
                if(glyphs[n][row].charAt(col)=='#')rect(g,WaterElectrolyzerLayout.GLYPH_U+n*8+col,
                        WaterElectrolyzerLayout.GLYPH_V+row,1,1,0xffffffff);
            g.dispose();
            try {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                ImageIO.write(image,"png",bytes);
                cachedOutput.writeIfNeeded(output.getOutputFolder().resolve("assets/"+UltraTech.MODID+
                        "/textures/gui/water_electrolyzer.png"),bytes.toByteArray(),Hashing.sha1().hashBytes(bytes.toByteArray()));
            } catch(IOException e) { throw new IllegalStateException("Could not generate electrolyzer GUI atlas",e); }
        });
    }

    @Override public String getName() { return "UltraTech Electrolyzer GUI Atlas"; }
}
