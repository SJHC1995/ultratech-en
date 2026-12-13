package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.menu.IndustrialProcessMachineMenu;
import com.halfsword.ultratech.menu.WaterElectrolyzerLayout;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

/** One native machine GUI: real tank sprites, a split process and unchanged inventory indices. */
@SuppressWarnings({"deprecation", "removal"})
public final class WaterElectrolyzerScreen extends AbstractContainerScreen<IndustrialProcessMachineMenu> {
    private static final ResourceLocation ATLAS = UltraTech.id("textures/gui/water_electrolyzer.png");
    private static final int TEXT = 0xffdde6ec, DIM = 0xff98a7b2, OUTLINE = 0xff12181d;
    private static final int AMBER = 0xffe0a63a, RUNNING = 0xff4fd1b5, BLOCKED = 0xffd9603b;
    private int statusLeft, titleWidth;

    public WaterElectrolyzerScreen(IndustrialProcessMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = WaterElectrolyzerLayout.WIDTH;
        imageHeight = WaterElectrolyzerLayout.HEIGHT;
        titleLabelX = 8; titleLabelY = 6;
        inventoryLabelX = WaterElectrolyzerLayout.INVENTORY_X;
        inventoryLabelY = WaterElectrolyzerLayout.INVENTORY_LABEL_Y;
    }

    private Component tr(String key, Object... args) {
        return Component.translatable("gui.ultratech.electrolyzer." + key, args);
    }
    private void fill(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(leftPos+x,topPos+y,leftPos+x+w,topPos+y+h,color);
    }
    private void label(GuiGraphics g, Component value, int x, int y, int color) {
        g.drawString(font,value,leftPos+x,topPos+y,color,false);
    }
    private void centered(GuiGraphics g, Component value, int x, int y, int color) {
        label(g,value,x-font.width(value)/2,y,color);
    }
    private void widget(GuiGraphics g, int x, int y, int u, int v, int w, int h) {
        g.blit(ATLAS,leftPos+x,topPos+y,(float)u,(float)v,w,h,
                WaterElectrolyzerLayout.ATLAS_SIZE,WaterElectrolyzerLayout.ATLAS_SIZE);
    }
    private String statusKey(IndustrialProcessRecipe recipe) {
        if(recipe==null)return "recipe_missing";
        if(menu.integrationOutputBlocked())return "blocked";
        if(!menu.integrationInputAvailable())return "waiting";
        if(menu.electrolyzerEnergy()<recipe.energyPerTick())return "no_power";
        return "running";
    }
    private int statusColor(String state) {
        return switch(state) {
            case "running" -> RUNNING;
            case "blocked" -> BLOCKED;
            case "no_power" -> AMBER;
            default -> DIM;
        };
    }

    @Override protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        widget(g,0,0,0,0,imageWidth,imageHeight);
        IndustrialProcessRecipe recipe=menu.electrolyzerRecipe().orElse(null);
        String state=statusKey(recipe);
        boolean running=state.equals("running");
        double ticks=minecraft==null||minecraft.level==null?0:minecraft.level.getGameTime()+partialTick;
        drawPipes(g,state,ticks); drawEnergy(g);
        drawGauge(g,WaterElectrolyzerLayout.WATER_X,input(recipe),0,0);
        drawGauge(g,WaterElectrolyzerLayout.HYDROGEN_X,output(recipe,0),3,1);
        drawGauge(g,WaterElectrolyzerLayout.OXYGEN_X,output(recipe,1),3,2);
        drawCell(g,running,ticks);
        Component status=tr("short."+state);
        int statusX=168-font.width(status);
        statusLeft=statusX-9; titleWidth=Math.max(12,statusLeft-titleLabelX-4);
        label(g,Component.literal(font.plainSubstrByWidth(title.getString(),titleWidth)),titleLabelX,titleLabelY,TEXT);
        int glyph=switch(state) {case "running"->0;case "waiting"->1;case "no_power"->2;case "blocked"->3;default->4;};
        int color=statusColor(state);
        g.setColor(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,1);
        try {widget(g,statusLeft,6,WaterElectrolyzerLayout.GLYPH_U+glyph*8,
                WaterElectrolyzerLayout.GLYPH_V,7,7);} finally {g.setColor(1,1,1,1);}
        label(g,status,statusX,6,color);
        centered(g,Component.literal("FE"),18,78,DIM);
        centered(g,Component.literal(compact(menu.electrolyzerEnergy(),22)),18,87,TEXT);
        centered(g,Component.literal(formula(input(recipe),0)),42,78,DIM);
        centered(g,Component.literal(formula(output(recipe,0),1)),127,78,DIM);
        centered(g,Component.literal(formula(output(recipe,1),2)),153,78,DIM);
        centered(g,recipe==null?Component.literal("--"):tr("demand",recipe.energyPerTick()),86,78,DIM);
        centered(g,Component.literal(menu.progressPercent()+"%"),86,87,TEXT);
        label(g,tr("in_tag"),65,110,DIM);
        Component out=tr("out_tag");label(g,out,111-font.width(out),110,DIM);
        for(Slot slot:menu.slots)widget(g,slot.x-1,slot.y-1,
                WaterElectrolyzerLayout.SLOT_U,WaterElectrolyzerLayout.SLOT_V,18,18);
        label(g,playerInventoryTitle,inventoryLabelX,inventoryLabelY,TEXT);
    }
    private String compact(int value,int width) {
        String raw=Integer.toString(value);
        if(font.width(raw)<=width)return raw;
        String shortened=String.format(Locale.ROOT,value>=10000?"%.0fk":"%.1fk",value/1000.0).replace(".0k","k");
        return font.plainSubstrByWidth(shortened,width);
    }
    private void drawEnergy(GuiGraphics g) {
        fill(g,12,31,12,44,OUTLINE);fill(g,13,32,10,42,0xff1f272e);
        int stored=menu.electrolyzerEnergy(),capacity=menu.electrolyzerEnergyCapacity();
        int lit=capacity<=0||stored<=0?0:(int)Math.min(10,((long)stored*10+capacity-1)/capacity);
        for(int i=0;i<10;i++) {
            int y=33+(9-i)*4;
            fill(g,14,y,8,3,i<lit?AMBER:0xff49391e);
            if(i<lit)fill(g,14,y,8,1,0xffffcf78);
        }
    }
    private void pipe(GuiGraphics g,int x,int y,int w,int h) {
        fill(g,x,y,w,h,OUTLINE);
        if(w>h)fill(g,x,y+1,w,h-2,0xff52616d);
        else fill(g,x+1,y,w-2,h,0xff52616d);
    }
    private void drawPipes(GuiGraphics g,String state,double ticks) {
        pipe(g,52,51,16,4);pipe(g,104,51,8,4);pipe(g,108,24,4,31);
        pipe(g,108,24,47,4);pipe(g,125,28,4,3);pipe(g,151,28,4,3);
        if(state.equals("running")) {
            int phase=(int)(ticks/3)%8;
            for(int x=54+phase;x<67;x+=8)fill(g,x,52,Math.min(2,68-x),2,RUNNING);
            for(int y=26+(8-phase)%8;y<53;y+=8)fill(g,109,y,2,Math.min(2,55-y),RUNNING);
            for(int x=110+phase;x<153;x+=8)fill(g,x,25,Math.min(2,155-x),2,RUNNING);
            fill(g,126,28+(int)(ticks/3)%2,2,1,RUNNING);
            fill(g,152,28+(int)(ticks/3)%2,2,1,RUNNING);
        } else if(state.equals("blocked")) {
            // Aggregate warning only: never infer a particular blocked tank.
            for(int x=109;x<154;x+=5)for(int p=0;p<3;p++)fill(g,x+p,24+p,1,1,BLOCKED);
            for(int y=29;y<54;y+=5)for(int p=0;p<3;p++)fill(g,108+p,y+p,1,1,BLOCKED);
        }
    }
    private void drawCell(GuiGraphics g,boolean running,double ticks) {
        fill(g,70,35,32,36,0xff101a21);
        int height=menu.progressScaled(36);
        if(height>0)fill(g,70,71-height,32,height,running?0xff244f4b:0xff38434b);
        int electrode=running?0xffafc1c9:0xff52616b;
        fill(g,78,39,2,28,electrode);fill(g,92,39,2,28,electrode);
        fill(g,77,38,4,2,0xff5c6b77);fill(g,91,38,4,2,0xff5c6b77);
        if(running)for(int i=0;i<3;i++) {
            int x=new int[]{74,85,98}[i],y=69-((int)(ticks/3)+i*11)%31;
            fill(g,x,y,2,2,0xffa9d9cf);
        }
        widget(g,68,33,WaterElectrolyzerLayout.CELL_U,WaterElectrolyzerLayout.CELL_V,36,40);
    }
    private record Group(int amount,int capacity,int occupied,int empty) {}
    private Group group(IndustrialProcessRecipe.FluidEntry entry,int start) {
        int amount=0,capacity=0,occupied=0,empty=0,firstEmptyCapacity=0;
        for(int i=start;i<start+3;i++) {
            FluidStack fluid=menu.electrolyzerTank(i);
            if(fluid.isEmpty()) {empty++;if(firstEmptyCapacity==0)firstEmptyCapacity=menu.electrolyzerTankCapacity(i);}
            else if(entry!=null&&fluid.getFluid().isSame(entry.fluid())) {
                amount+=fluid.getAmount();capacity+=menu.electrolyzerTankCapacity(i);occupied++;
            }
        }
        return new Group(amount,occupied==0?firstEmptyCapacity:capacity,occupied,empty);
    }
    private void drawGauge(GuiGraphics g,int x,IndustrialProcessRecipe.FluidEntry entry,int start,int pattern) {
        int y=WaterElectrolyzerLayout.GAUGE_Y;
        Group group=group(entry,start);
        fill(g,x+2,y+2,16,40,0xff0f171e);
        int height=WaterElectrolyzerLayout.gaugePixels(group.amount,group.capacity);
        if(height>0&&entry!=null&&minecraft!=null) {
            FluidStack fluid=new FluidStack(entry.fluid(),group.amount);
            IClientFluidTypeExtensions extension=IClientFluidTypeExtensions.of(fluid.getFluid());
            ResourceLocation texture=extension.getStillTexture(fluid);
            if(texture!=null) {
                TextureAtlasSprite sprite=minecraft.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(texture);
                int tint=extension.getTintColor(fluid);
                g.enableScissor(leftPos+x+2,topPos+y+42-height,leftPos+x+18,topPos+y+42);
                g.setColor(((tint>>16)&255)/255f,((tint>>8)&255)/255f,(tint&255)/255f,((tint>>>24)&255)/255f);
                try {for(int offset=0;offset<height;offset+=16)
                    g.blit(leftPos+x+2,topPos+y+42-16-offset,0,16,16,sprite);
                } finally {g.setColor(1,1,1,1);g.disableScissor();}
            }
            // Overlay patterns distinguish products without replacing their
            // real sprite/tint or extending beyond the displayed level.
            int top=y+42-height;
            if(pattern>0)for(int row=top+2;row<y+41;row+=pattern==1?7:4)
                for(int col=x+4;col<x+17;col+=pattern==1?7:4)fill(g,col,row,1,1,0x66e0eff5);
            fill(g,x+3,top,14,1,0x88dde6ec);
        }
        widget(g,x,y,WaterElectrolyzerLayout.GAUGE_U,WaterElectrolyzerLayout.GAUGE_V,20,44);
        centered(g,Component.literal(compact(group.amount,22)),x+10,87,TEXT);
    }
    private static String formula(IndustrialProcessRecipe.FluidEntry entry,int index) {
        if(entry==null)return "--";
        String[] ids={"minecraft:water","ultratech:chlor_alkali_hydrogen","ultratech:electrochemical_oxygen"};
        return entry.fluidId().toString().equals(ids[index])?new String[]{"H2O","H2","O2"}[index]:"?";
    }
    private static IndustrialProcessRecipe.FluidEntry input(IndustrialProcessRecipe recipe) {
        return recipe==null||recipe.fluidInputs().isEmpty()?null:recipe.fluidInputs().get(0);
    }
    private static IndustrialProcessRecipe.FluidEntry output(IndustrialProcessRecipe recipe,int index) {
        return recipe==null||recipe.fluidResults().size()<=index?null:recipe.fluidResults().get(index);
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY) { /* Drawn once, at native size. */ }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
        renderBackground(g);super.render(g,mouseX,mouseY,partialTick);renderTooltip(g,mouseX,mouseY);
        if(hoveredSlot!=null&&hoveredSlot.hasItem())return;
        IndustrialProcessRecipe recipe=menu.electrolyzerRecipe().orElse(null);
        List<Component> lines=new ArrayList<>();
        if(isHovering(statusLeft,4,170-statusLeft,11,mouseX,mouseY)) {
            lines.add(tr(statusKey(recipe)));
            if(statusKey(recipe).equals("blocked"))lines.add(tr("aggregate_warning"));
        } else if(isHovering(8,4,titleWidth,11,mouseX,mouseY)) lines.add(title);
        else if(isHovering(6,31,24,65,mouseX,mouseY)) {
            lines.add(Component.translatable("gui.ultratech.machine.energy",menu.electrolyzerEnergy(),menu.electrolyzerEnergyCapacity()));
            if(recipe!=null)lines.add(tr("demand",recipe.energyPerTick()));
            lines.add(tr("energy_note"));
        } else if(isHovering(68,33,36,63,mouseX,mouseY)) {
            lines.add(tr("reaction_cell"));
            lines.add(Component.translatable("gui.ultratech.machine.progress",menu.progressPercent()));
            if(recipe!=null) {
                lines.add(tr("ticks",recipe.processingTime()));
                for(var fluid:recipe.fluidInputs())lines.add(tr("recipe_input",fluid.amount(),new FluidStack(fluid.fluid(),1).getDisplayName()));
                for(var fluid:recipe.fluidResults())lines.add(tr("recipe_output",fluid.amount(),new FluidStack(fluid.fluid(),1).getDisplayName()));
                lines.add(tr("demand",recipe.energyPerTick()));
            }
            lines.add(tr("motion_note"));
        } else {
            int start=-1;IndustrialProcessRecipe.FluidEntry selected=null;
            if(isHovering(32,31,20,65,mouseX,mouseY)){start=0;selected=input(recipe);}
            else if(isHovering(117,31,20,65,mouseX,mouseY)){start=3;selected=output(recipe,0);}
            else if(isHovering(143,31,20,65,mouseX,mouseY)){start=3;selected=output(recipe,1);}
            if(start>=0) {
                if(selected!=null)lines.add(new FluidStack(selected.fluid(),1).getDisplayName());
                Group group=group(selected,start);
                lines.add(tr("group_amount",group.amount,group.capacity));
                lines.add(tr(start==0?"input_tanks":"output_tanks"));
                for(int i=start;i<start+3;i++) {
                    FluidStack fluid=menu.electrolyzerTank(i);
                    lines.add(tr("tank",i-start+1,fluid.isEmpty()?tr("empty"):fluid.getDisplayName(),fluid.getAmount(),menu.electrolyzerTankCapacity(i)));
                }
                lines.add(tr("group_note"));lines.add(tr("reserve_note"));lines.add(tr("minimum_fill_note"));
            } else if(hoveredSlot!=null&&menu.slots.indexOf(hoveredSlot)<6)lines.add(tr("buffer_note"));
        }
        if(!lines.isEmpty())g.renderTooltip(font,lines,Optional.empty(),mouseX,mouseY);
    }
}
