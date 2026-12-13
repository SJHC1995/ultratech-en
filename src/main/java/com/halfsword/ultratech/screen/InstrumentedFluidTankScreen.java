package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.FluidTankGuiLayout;
import com.halfsword.ultratech.menu.FluidTankGuiLayout.Area;
import com.halfsword.ultratech.menu.FluidTankMenu;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.util.FluidTankGeometry;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;

/** Shared R4 instruments. Side configuration never occupies the reading well. */
@SuppressWarnings({"deprecation","removal"})
public final class InstrumentedFluidTankScreen extends AbstractContainerScreen<FluidTankMenu> {
    private static final int TEXT=0xFFDBE5EC,DIM=0xFF97A9B5,EDGE=0xFF10171D;
    private static final int IN = 0xFF62C6FF, OUT = 0xFFFFAD54, MINT = 0xFF84DBB5;
    private static final int LEFT = 37, RIGHT = 166, LANE = 62;
    private static boolean rememberedOpen;
    private final List<FaceButton> faces=new ArrayList<>();
    private final ItemStack tankIcon;
    private ConfigButton configButton;
    private boolean configOpen;
    private long flowUntil;
    private String lastFlow="idle";

    public static AbstractContainerScreen<FluidTankMenu> create(FluidTankMenu menu,Inventory inventory,Component title) {
        return FluidTankGeometry.forTier(menu.tier().id()).instrumented()
                ? new InstrumentedFluidTankScreen(menu, inventory, title)
                : new FluidTankScreen(menu, inventory, title);
    }
    public InstrumentedFluidTankScreen(FluidTankMenu menu,Inventory inventory,Component title) {
        super(menu,inventory,title);imageWidth=FluidTankGuiLayout.WIDTH;imageHeight=FluidTankGuiLayout.HEIGHT;
        tankIcon = new ItemStack(ModBlocks.FLUID_TANK_BLOCKS.get(menu.tier().id()).get());
        titleLabelX=23;titleLabelY=6;inventoryLabelX=8;inventoryLabelY=80;
    }
    private Component tr(String key,Object...args) {return Component.translatable("gui.ultratech.tank_r1."+key,args);}
    private Component r2(String key,Object...args) {return Component.translatable("gui.ultratech.tank_r2."+key,args);}
    @Override protected void init() {
        super.init();faces.clear();configOpen=rememberedOpen&&leftPos>=72;
        configButton=addRenderableWidget(new ConfigButton());configButton.active=leftPos>=72;
        configButton.setTooltip(Tooltip.create(configButton.active?r2("config_help"):r2("narrow")));
        for(Direction direction:FluidTankGuiLayout.READING_ORDER) {
            FaceButton button=new FaceButton(direction);faces.add(button);addRenderableWidget(button);
        }
        updateVisibility();
    }
    private void toggleConfig() {
        configOpen=!configOpen;rememberedOpen=configOpen;updateVisibility();if(!configOpen)setFocused(configButton);
    }
    private void updateVisibility() {
        for(FaceButton button:faces) {button.visible=configOpen;button.active=configOpen;if(!configOpen)button.setFocused(false);}
    }
    public boolean isSideConfigOpen(){return configOpen;}
    public List<Rect2i> sideConfigAreas() {
        Area a=configOpen?FluidTankGuiLayout.PANEL:FluidTankGuiLayout.TAB;
        return List.of(new Rect2i(leftPos+a.x(),topPos+a.y(),a.width(),a.height()));
    }
    @Override protected boolean hasClickedOutside(double x,double y,int left,int top,int button) {
        if(FluidTankGuiLayout.ownsExternalPoint(x-left,y-top,configOpen))return false;
        return super.hasClickedOutside(x,y,left,top,button);
    }
    @Override protected void containerTick() {
        super.containerTick();
        if(menu.inputRate()>0||menu.outputRate()>0) {
            lastFlow=menu.inputRate()>0&&menu.outputRate()>0?"flowing":menu.inputRate()>0?"filling":"draining";
            if(minecraft!=null&&minecraft.level!=null)flowUntil=minecraft.level.getGameTime()+10;
        }
    }
    public String stateKey() {
        boolean sealed=true;for(int i=0;i<6;i++)sealed&=menu.sideMode(i)==0;
        if(sealed)return "sealed";if(menu.amount()<=0)return "empty";
        if(menu.amount()>=menu.capacity()&&menu.capacity()>0)return "full";
        return minecraft!=null&&minecraft.level!=null&&minecraft.level.getGameTime()<flowUntil?lastFlow:"idle";
    }
    private void fill(GuiGraphics g,int x,int y,int w,int h,int color) {g.fill(leftPos+x,topPos+y,leftPos+x+w,topPos+y+h,color);}
    private void frame(GuiGraphics g,int x,int y,int w,int h,int color) {
        fill(g,x,y,w,h,EDGE);fill(g,x+1,y+1,w-2,h-2,color);fill(g,x+1,y+1,w-2,1,0xFF6D808C);
    }
    @Override protected void renderBg(GuiGraphics g,float partialTick,int mouseX,int mouseY) {
        frame(g,0,0,imageWidth,imageHeight,0xFF303D47);
        fill(g,2,2,172,14,0xFF405360);
        fill(g,2,16,172,1,EDGE);
        // Stamped droplet and inset tier plate.
        fill(g,7,4,12,11,0xFF21333F);
        fill(g,12,5,2,2,IN);
        fill(g,11,7,4,2,IN);
        fill(g,10,9,6,3,IN);
        fill(g,11,12,4,1,IN);
        fill(g,11,9,1,2,0xFFD4F1FF);
        int plate=RIGHT-font.width(menu.tier().enName())-6;
        fill(g,plate,4,171-plate,11,0xFF263540);
        fill(g,plate,4,2,11,0xFF92A9B7);

        fill(g,6,18,164,60,EDGE);
        fill(g,7,19,162,58,0xFF14212B);
        drawGauge(g);
        fill(g,LEFT,47,RIGHT-LEFT,1,0xFF374954);
        fill(g,101,51,1,22,0xFF344651);
        drawMeter(g,LEFT,menu.inputRate(),IN);
        drawMeter(g,RIGHT-LANE,menu.outputRate(),OUT);

        int start=inventoryLabelX+font.width(playerInventoryTitle)+5;
        if(start<169)fill(g,start,84,169-start,1,0xFF51626E);
        for(var slot:menu.slots) slot(g,slot.x,slot.y);
        if(configOpen) drawPanel(g);
    }

    private void drawPanel(GuiGraphics g) {
        Area a=FluidTankGuiLayout.PANEL;
        frame(g,a.x(),a.y(),a.width(),a.height(),0xFF303D47);
        fill(g,-70,10,47,18,0xFF405360);
        fill(g,-68,30,64,62,0xFF17232C);
        fill(g,-68,93,64,22,0xFF202D36);
        Area center=FluidTankGuiLayout.CENTER;
        frame(g,center.x(),center.y(),18,18,0xFF0F171D);
        g.renderItem(tankIcon,leftPos+center.x()+1,topPos+center.y()+1);
    }

    private void slot(GuiGraphics g,int x,int y) {
        fill(g,x-1,y-1,18,18,0xFF111A21);
        fill(g,x,y,16,16,0xFF33424D);
        fill(g,x,y,16,1,0xFF222F39);
        fill(g,x,y+1,1,15,0xFF222F39);
        fill(g,x,y+15,16,1,0xFF566975);
        fill(g,x+15,y,1,15,0xFF495C67);
    }

    private void drawGauge(GuiGraphics g) {
        frame(g,10,20,24,56,0xFF677E8D);
        fill(g,13,22,18,52,0xFF08121B);
        drawFluid(g);
        fill(g,14,22,1,52,0x408ACDEB);
        fill(g,29,22,2,52,0x40000000);
        for(int step=1;step<4;step++) {
            int y=74-step*13, length=step==2?7:4;
            fill(g,31-length,y+1,length,1,0xFF243444);
            fill(g,31-length,y,length,1,0xFFE4EFF2);
        }
        for(int y=20;y<=74;y+=54) {
            fill(g,10,y,24,2,0xFF91A7B4);
            fill(g,12,y,20,1,0xFFD2DFE3);
        }
    }

    private void drawMeter(GuiGraphics g,int x,int rate,int color) {
        // Twelve windows on a 60-pixel track. The numeric reading is NOT capped.
        fill(g,x,64,LANE,8,0xFF091218);
        int width=rate>0?Math.max(1,menu.rateScaled(LANE-2,rate)):0;
        for(int offset=0;offset<60;offset+=5) {
            int start=x+1+offset;
            fill(g,start,65,4,6,0xFF2D414C);
            int lit=Math.min(4,width-offset);
            if(lit>0) {
                fill(g,start,65,lit,6,color);
                fill(g,start,65,lit,1,0x65FFFFFF);
                fill(g,start,70,lit,1,0x55000000);
            }
        }
    }

    private void drawFluid(GuiGraphics g) {
        var fluid=menu.fluidStack();int height=menu.tankScaled(52);if(fluid.isEmpty()||height<=0||minecraft==null)return;
        var extension=IClientFluidTypeExtensions.of(fluid.getFluid());var texture=extension.getStillTexture(fluid);if(texture==null)return;
        var sprite=minecraft.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(texture);int tint=extension.getTintColor(fluid);
        g.enableScissor(leftPos+13,topPos+74-height,leftPos+31,topPos+74);
        g.setColor(((tint>>16)&255)/255f,((tint>>8)&255)/255f,(tint&255)/255f,((tint>>>24)&255)/255f);
        try {for(int y=0;y<height;y+=16)for(int x=0;x<18;x+=16)g.blit(leftPos+13+x,topPos+58-y,0,16,16,sprite);}
        finally {g.setColor(1,1,1,1);g.disableScissor();}fill(g,13,74-height,18,1,0xFFADBEC7);
    }
    private String clipped(String text,int width) {
        if(font.width(text)<=width)return text;
        int end=width-font.width("...");
        return end<0?"":font.plainSubstrByWidth(text,end)+"...";
    }
    private int stateColor(String state) {
        return switch(state) {
            case "filling" -> IN;
            case "draining" -> OUT;
            case "flowing","full" -> MINT;
            case "sealed" -> 0xFFFFCE78;
            default -> DIM;
        };
    }

    private void drawReading(GuiGraphics g) {
        var fluid=menu.fluidStack();
        String name=(fluid.isEmpty()?r2("no_fluid"):fluid.getDisplayName()).getString();
        String key=stateKey();
        int color=stateColor(key);
        String state=clipped(tr(key).getString(),58);
        int stateX=RIGHT-font.width(state);
        g.drawString(font,clipped(name,stateX-LEFT-12),LEFT,23,fluid.isEmpty()?DIM:TEXT,false);
        g.fill(stateX-7,25,stateX-3,29,color);
        g.drawString(font,state,stateX,23,color,false);

        int amount=menu.amount(), capacity=menu.capacity();
        long percent=capacity>0?Math.min(100,100L*amount/capacity):0;
        String pc=amount>0&&percent==0?"<1%":percent+"%";
        int pcX=RIGHT-font.width(pc);
        // Keep both numbers exact, including 15,999 / 16,000 mB.
        String stored=String.format(Locale.ROOT,"%,d",amount);
        String limit=String.format(Locale.ROOT," / %,d mB",capacity);
        int space=pcX-LEFT-5;
        if(font.width(stored+limit)>space) {
            stored=Integer.toString(amount);
            limit="/"+capacity+" mB";
        }
        g.drawString(font,stored,LEFT,36,0xFFF2F7FA,false);
        int used=font.width(stored);
        g.drawString(font,clipped(limit,space-used),LEFT+used,36,DIM,false);
        g.drawString(font,pc,pcX,36,amount>0?TEXT:DIM,false);
    }

    private void drawRate(GuiGraphics g,int x,Component label,int rate,int color) {
        int available=LANE-font.width(label)-3;
        String value=rate+" mB/t";
        if(font.width(value)>available)value=rate+"mB/t";
        if(font.width(value)>available)value=String.format(Locale.ROOT,"%.1fB/t",rate/1000.0).replace(".0B","B");
        if(font.width(value)>available)value=Integer.toString(rate);
        value=clipped(value,available);
        g.drawString(font,label,x,53,color,false);
        g.drawString(font,value,x+LANE-font.width(value),53,rate>0?TEXT:DIM,false);
    }

    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY) {
        int titleWidth = RIGHT - font.width(menu.tier().enName()) - 10 - titleLabelX;
        g.drawString(font,clipped(title.getString(),titleWidth),titleLabelX,titleLabelY,TEXT,false);
        String tier=menu.tier().enName();
        g.drawString(font,tier,RIGHT-font.width(tier),6,TEXT,false);
        drawReading(g);
        drawRate(g,LEFT,tr("in"),menu.inputRate(),IN);
        drawRate(g,RIGHT-LANE,tr("out"),menu.outputRate(),OUT);
        g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,DIM,false);
        if(configOpen) {
            g.drawString(font,r2("sides"),-65,15,TEXT,false);
            FaceButton selected=null;
            for(FaceButton b:faces) {
                if(b.isMouseOver(mouseX,mouseY)) {selected=b;break;}
                if(b.isFocused())selected=b;
            }
            int mode=selected==null?0:menu.sideMode(selected.direction.ordinal());
            Component first=selected==null?r2("pick"):faceName(selected.direction);
            Component second=selected==null?r2("world_axes"):modeName(mode);
            g.drawString(font,clipped(first.getString(),60),-66,95,TEXT,false);
            g.drawString(font,clipped(second.getString(),60),-66,105,mode==0?DIM:modeColor(mode),false);
        }
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
        for(FaceButton face:faces)face.refresh();renderBackground(g);super.render(g,mouseX,mouseY,partialTick);renderTooltip(g,mouseX,mouseY);
        // Separate hit areas: a broad fluid tooltip must never mask the flow row.
        if(isHovering(LEFT,50,RIGHT-LEFT,24,mouseX,mouseY)) {
            g.renderTooltip(font,List.of(Component.translatable("gui.ultratech.fluid_tank.input",menu.inputRate()),
                    Component.translatable("gui.ultratech.fluid_tank.output",menu.outputRate())),Optional.empty(),mouseX,mouseY);
        } else if(isHovering(10,20,24,56,mouseX,mouseY)||isHovering(LEFT,21,RIGHT-LEFT,25,mouseX,mouseY)) {
            var fluid=menu.fluidStack();g.renderTooltip(font,List.of(fluid.isEmpty()?r2("no_fluid"):fluid.getDisplayName(),
                    Component.translatable("gui.ultratech.fluid_tank.amount",String.format(Locale.ROOT,"%,d",menu.amount()),String.format(Locale.ROOT,"%,d",menu.capacity())),
                    Component.translatable("gui.ultratech.fluid_tank.transfer",menu.transferRate())),Optional.empty(),mouseX,mouseY);
        }
    }
    private Component faceName(Direction direction) {
        return r2("face",Component.translatable("direction.ultratech."+direction.getName()),FluidTankGuiLayout.axis(direction));
    }
    private Component modeName(int mode) {
        return Component.translatable("side_mode.ultratech."+switch(mode){case 1->"input";case 2->"output";case 3->"both";default->"disabled";});
    }
    private static int modeColor(int mode) {return switch(mode){case 1->IN;case 2->OUT;case 3->0xFFD1DDE2;default->0xFF75828B;};}
    private final class ConfigButton extends Button {
        ConfigButton() {
            super(leftPos+FluidTankGuiLayout.TAB.x(),topPos+FluidTankGuiLayout.TAB.y(),22,22,r2("sides"),button->toggleConfig(),Button.DEFAULT_NARRATION);
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partialTick) {
            int x=getX(),y=getY();g.fill(x,y,x+22,y+22,EDGE);g.fill(x+1,y+1,x+21,y+21,configOpen?0xFF466171:0xFF2E414E);
            g.fill(x+1,y+1,x+21,y+2,isHoveredOrFocused()?TEXT:0xFF8AA3B2);
            for(Direction direction:FluidTankGuiLayout.READING_ORDER) {
                int column=switch(direction){case WEST->0;case NORTH,SOUTH->1;default->2;};
                int row=switch(direction){case NORTH,UP->0;case WEST,EAST->1;default->2;};
                int px=x+4+column*4,py=y+5+row*4;int mode=menu.sideMode(direction.ordinal());
                g.fill(px,py,px+3,py+3,modeColor(mode==3?1:mode));
                if(mode==3)g.fill(px+2,py,px+3,py+3,modeColor(2));
            }
            g.fill(x+8,y+9,x+11,y+12,0xFFDBE5EC);
        }
    }
    private final class FaceButton extends Button {
        private final Direction direction;private int previous=-1;
        FaceButton(Direction direction) {
            super(leftPos+FluidTankGuiLayout.face(direction).x(),topPos+FluidTankGuiLayout.face(direction).y(),18,18,
                    Component.empty(),button->{if(minecraft!=null&&minecraft.gameMode!=null)
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId,direction.ordinal());},Button.DEFAULT_NARRATION);
            this.direction=direction;refresh();
        }
        void refresh() {
            int mode=menu.sideMode(direction.ordinal());if(mode==previous)return;previous=mode;
            Component description=r2("side_tooltip",faceName(direction),modeName(mode));setMessage(description);setTooltip(Tooltip.create(tr("cycle")));
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partialTick) {
            int x=getX(),y=getY(),mode=menu.sideMode(direction.ordinal());boolean hot=isHoveredOrFocused();
            g.fill(x,y,x+18,y+18,hot?TEXT:EDGE);
            g.fill(x+1,y+1,x+17,y+17,hot?0xFF4B6271:0xFF30424F);
            boolean vertical=direction.getAxis()==Direction.Axis.Y;
            g.fill(x+1,y+1,x+17,y+2,isHoveredOrFocused()?TEXT:vertical?0xFFB7A3CE:0xFF8AA3B2);
            int tint=modeColor(mode);
            g.fill(x+2,y+15,x+8,y+16,mode==3?IN:tint);
            g.fill(x+2,y+16,x+8,y+17,mode==3?OUT:tint);
            g.drawString(font,direction.getName().substring(0,1).toUpperCase(Locale.ROOT),x+3,y+3,mode==0?DIM:TEXT,false);int color=tint;
            if(mode==0) {
                for(int i=0;i<5;i++){g.fill(x+10+i,y+9+i,x+11+i,y+10+i,color);g.fill(x+14-i,y+9+i,x+15-i,y+10+i,color);}return;
            }
            boolean horizontal=direction==Direction.WEST||direction==Direction.EAST;
            boolean positive=direction==Direction.WEST||direction==Direction.NORTH||direction==Direction.UP;
            if(horizontal) {
                g.fill(x+9,y+12,x+16,y+13,color);
                if(mode==3||positive==(mode==1))head(g,x+15,y+12,1,0,mode==3?modeColor(positive?1:2):color);
                if(mode==3||positive!=(mode==1))head(g,x+9,y+12,-1,0,mode==3?modeColor(positive?2:1):color);
            } else {
                g.fill(x+12,y+8,x+13,y+15,color);
                if(mode==3||positive==(mode==1))head(g,x+12,y+14,0,1,mode==3?modeColor(positive?1:2):color);
                if(mode==3||positive!=(mode==1))head(g,x+12,y+8,0,-1,mode==3?modeColor(positive?2:1):color);
            }
        }
        private void head(GuiGraphics g,int x,int y,int dx,int dy,int color) {
            for(int i=1;i<=2;i++)for(int sign:new int[]{-1,1}) {
                int px=x-dx*i-dy*sign*i,py=y-dy*i+dx*sign*i;g.fill(px,py,px+1,py+1,color);
            }
        }
    }
}
