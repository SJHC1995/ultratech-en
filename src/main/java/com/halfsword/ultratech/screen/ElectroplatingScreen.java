package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.IndustrialProcessMachineMenu;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.halfsword.ultratech.screen.IndustrialUi.*;

/** Show the three real baths separately, not a fictitious mixed fluid. */
public final class ElectroplatingScreen extends BaseMachineScreen<IndustrialProcessMachineMenu> implements ProcessPortPanel.Host {
    private final ProcessPortPanel ports = new ProcessPortPanel(menu);

    @Override public ProcessPortPanel portPanel() { return ports; }

    @Override protected void init() {
        super.init();
        ports.init(leftPos, topPos, this::addRenderableWidget);
    }

    @Override protected boolean hasClickedOutside(double x, double y, int left, int top, int button) {
        return !ports.contains(x, y) && super.hasClickedOutside(x, y, left, top, button);
    }

    private static final int INVENTORY = IndustrialProcessMachineMenu.PLATING_INVENTORY;
    private static final int FIRST = 46, PITCH = 32, BOTTOM = 63;

    public ElectroplatingScreen(IndustrialProcessMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = INVENTORY + 82;
        inventoryLabelY = INVENTORY - 14;
    }

    @Override protected boolean showsBaseMeters() { return false; }

    @Override
    protected void renderPanel(GuiGraphics g) {
        int x = leftPos, y = topPos;
        frame(g, x, y, imageWidth, imageHeight, 18, 93);
        slots(g, x, y, menu.slots, imageWidth/2, INVENTORY);
        g.fill(x+12+font.width(playerInventoryTitle), y+inventoryLabelY+4, x+168, y+inventoryLabelY+5, EDGE);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        header(g, font, title, menu.platingStatus(), titleLabelX, imageWidth-8, titleLabelY);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, DIM, false);
        for (int i = 0; i < 2; i++) {
            var tag = Component.translatable("gui.ultratech.electrolyzer." + (i == 0 ? "in_tag" : "out_tag"));
            g.drawString(font, tag, (i == 0 ? 20 : 156)-font.width(tag)/2, 22, i == 0 ? IN : OUT, false);
        }
    }

    @Override
    protected void renderCustomElements(GuiGraphics g, float partial, int mx, int my) {
        int x = leftPos, y = topPos;
        boolean running = menu.platingStatus().equals("running");
        // A fixed collector rail and a single process cursor. No idle animation.
        g.fill(x+40, y+24, x+136, y+28, 0xFF674631);
        g.fill(x+40, y+24, x+136, y+26, 0xFFC88C59);
        for (int i = 0; i < 3; i++) bath(g, i);
        if (running) {
            int cursor = x+40+menu.progressScaled(90);
            g.fill(cursor, y+23, cursor+6, y+27, 0xFFFFD596);
        }
        readout(g, font, label("cycle"), menu.progressPercent()+"%", x+37, y+69, 102, OUT);
        g.fill(x+37, y+81, x+139, y+85, EDGE);
        g.fill(x+37, y+81, x+37+menu.progressScaled(102), y+85, OUT);
        energy(g, font, x+9, y+99, imageWidth-18, menu.energy(), menu.maxEnergy());
    }

    private void bath(GuiGraphics g, int tank) {
        int x = leftPos+FIRST+tank*PITCH, y = topPos;
        var fluid = menu.processTank(tank);
        int height = pixels(fluid.getAmount(), menu.processTankCapacity(tank), 29);
        g.fill(x-1, y+31, x+21, y+66, EDGE);
        g.fill(x, y+32, x+20, y+65, 0xFF070F15);
        g.fill(x+2, y+34, x+18, y+BOTTOM, 0xFF1A2933);
        IndustrialUi.fluid(g, fluid, x+2, y+BOTTOM, height);
        if (height > 0) g.fill(x+2, y+BOTTOM-height, x+18, y+BOTTOM-height+1, 0xBDD4EFEE);
        for (int tick = 0; tick < 5; tick++) {
            int row = y+34+tick*7;
            g.fill(x+2, row, x+(tick%2 == 0 ? 6 : 4), row+1, 0xA4CADBE3);
        }
        g.fill(x+7, y+26, x+13, y+32, 0xFF82593C);
        g.fill(x+8, y+27, x+11, y+32, GOLD);
        g.fill(x+7, y+32, x+13, y+47, 0xA5364650);
        g.fill(x+8, y+32, x+12, y+46, 0xD0ABB8BF);
        g.fill(x+8, y+32, x+9, y+46, TEXT);
    }

    @Override
    protected void renderMachineTooltips(GuiGraphics g, int mx, int my) {
        if (hoveredSlot != null) return;
        for (int i = 0; i < 3; i++) {
            if (!isHovering(FIRST+i*PITCH-1, 31, 22, 35, mx, my)) continue;
            var fluid = menu.processTank(i);
            Component name = fluid.isEmpty() ? Component.translatable("gui.ultratech.electrolyzer.empty")
                    : fluid.getDisplayName();
            renderTooltipLines(g, List.of(label("tank", i+1, name),
                    label("amount", fluid.getAmount(), menu.processTankCapacity(i))), mx, my);
            return;
        }
        if (isHovering(8, 95, 160, 16, mx, my)) {
            renderTooltipLines(g, List.of(Component.translatable("gui.ultratech.machine.energy",
                    menu.energy(), menu.maxEnergy()), Component.translatable("gui.ultratech.electrolyzer.demand",
                    menu.energyPerTick())), mx, my);
        } else if (isHovering(8, 3, 160, 14, mx, my) || isHovering(36, 68, 104, 20, mx, my)) {
            renderTooltipLines(g, List.of(title, label(menu.platingStatus()+".detail", menu.energyPerTick()),
                    Component.translatable("gui.ultratech.machine.progress", menu.progressPercent())), mx, my);
        }
    }
}
