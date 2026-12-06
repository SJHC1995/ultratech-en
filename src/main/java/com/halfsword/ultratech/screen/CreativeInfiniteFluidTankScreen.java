package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.CreativeInfiniteFluidTankMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class CreativeInfiniteFluidTankScreen extends AbstractContainerScreen<CreativeInfiniteFluidTankMenu> {
    public CreativeInfiniteFluidTankScreen(CreativeInfiniteFluidTankMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = 174;
        titleLabelX = 10;
        titleLabelY = 8;
        inventoryLabelY = 81;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) { renderBackground(g); super.render(g,mx,my,pt); renderTooltip(g,mx,my); if (isHovering(70,22,36,58,mx,my)) g.renderTooltip(font, List.of(menu.fluidStack().getDisplayName(), Component.translatable("gui.ultratech.creative_tank.infinite")), Optional.empty(), mx,my); }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x=leftPos,y=topPos;
        g.fillGradient(x,y,x+imageWidth,y+imageHeight,0xFF160D22,0xFF242B35);
        g.fill(x+4,y+4,x+imageWidth-4,y+imageHeight-4,0xCC080A0C);
        g.fill(x+70,y+22,x+106,y+80,0xFF05080C);
        g.fillGradient(x+73,y+25,x+103,y+77,0xFF46A8FF,0xFFFFFFFF);
        g.fill(x+76,y+28,x+80,y+74,0x66FFFFFF);
        g.fill(x+150,y+18,x+160,y+28,0xFFB879FF);
        g.fill(x+153,y+21,x+157,y+25,0xFFFFFFFF);
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) { g.drawString(font, title, titleLabelX, titleLabelY, 0xFFE8EDF2, false); }
}
