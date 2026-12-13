package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.IndustrialProcessMachineMenu;
import static com.halfsword.ultratech.screen.IndustrialUi.*;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The dial is a top view of the world rotor, not an independent animation clock. */
public final class CentrifugeScreen extends BaseMachineScreen<IndustrialProcessMachineMenu> implements ProcessPortPanel.Host {
    private final ProcessPortPanel ports = new ProcessPortPanel(menu);

    @Override public ProcessPortPanel portPanel() { return ports; }

    @Override protected void init() {
        super.init();
        ports.init(leftPos, topPos, this::addRenderableWidget);
    }

    @Override protected boolean hasClickedOutside(double x, double y, int left, int top, int button) {
        return !ports.contains(x, y) && super.hasClickedOutside(x, y, left, top, button);
    }

    private static final int CENTER = IndustrialProcessMachineMenu.CENTRIFUGE_WIDTH / 2;

    public CentrifugeScreen(IndustrialProcessMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = IndustrialProcessMachineMenu.CENTRIFUGE_WIDTH;
        imageHeight = IndustrialProcessMachineMenu.CENTRIFUGE_INVENTORY + 82;
        titleLabelX = 10;
        titleLabelY = 6;
        inventoryLabelX = 27;
        inventoryLabelY = IndustrialProcessMachineMenu.CENTRIFUGE_INVENTORY - 13;
    }

    @Override protected boolean showsBaseMeters() { return false; }

    @Override
    protected void renderPanel(GuiGraphics g) {
        int x = leftPos, y = topPos;
        frame(g, x, y, imageWidth, imageHeight, 20, 105);
        g.fill(x+inventoryLabelX+font.width(playerInventoryTitle)+6, y+inventoryLabelY+4,
                x+imageWidth-inventoryLabelX, y+inventoryLabelY+5, EDGE);
        slots(g, x, y, menu.slots, CENTER, IndustrialProcessMachineMenu.CENTRIFUGE_INVENTORY);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        header(g, font, title, menu.centrifugeStatus(), titleLabelX, imageWidth-10, titleLabelY);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, DIM, false);
    }

    private void centered(GuiGraphics g, String value, int cx, int y, int color) {
        g.drawString(font, value, leftPos+cx-font.width(value)/2, topPos+y, color, false);
    }

    @Override
    protected void renderCustomElements(GuiGraphics g, float partial, int mx, int my) {
        int x = leftPos, y = topPos;
        bank(g, true);
        bank(g, false);
        dial(g, menu.centrifugeAngle(partial));
        centered(g, label("cycle").getString() + "  " + menu.progressPercent() + "%", CENTER, 84, TEXT);
        g.fill(x+78, y+96, x+136, y+99, EDGE);
        g.fill(x+78, y+96, x+78+menu.progressScaled(58), y+99, OUT);

        energy(g, font, x+12, y+109, imageWidth-24, menu.energy(), menu.maxEnergy());
        g.drawString(font, Component.translatable("gui.ultratech.centrifuge.dose").getString()+"  "+menu.machineStatusPrimary()+" RU", x+12, y+122, DIM, false);
        String shield = Component.translatable("gui.ultratech.centrifuge.shield").getString()+"  "+menu.machineStatusSecondary()+"%";
        g.drawString(font, shield, x+202-font.width(shield), y+122, DIM, false);
    }

    private void bank(GuiGraphics g, boolean input) {
        int color = input ? IN : OUT;
        int cx = input ? 52 : 162;
        int amount = input ? menu.inputFluid() : menu.outputFluid();
        int fill = input ? menu.inputFluidScaled(50) : menu.outputFluidScaled(50);
        int x = leftPos+cx, y = topPos+42;
        String tag = Component.translatable("gui.ultratech.electrolyzer." + (input ? "in_tag" : "out_tag")).getString();
        int tagX = (input ? 20 : 194) - font.width(tag) / 2;
        g.drawString(font, tag, leftPos+tagX, topPos+27, color, false);
        String value = amount + " mB";
        int valueWidth = font.width(value);
        // Keep a six-unit gutter even when all three tanks contain five digits in total.
        int preferred = cx - valueWidth / 2;
        int valueX = input ? Math.max(preferred, tagX + font.width(tag) + 6)
                : Math.min(preferred, tagX - 6 - valueWidth);
        g.drawString(font, value, leftPos+valueX, topPos+27, TEXT, false);
        g.fill(x-8, y-2, x+8, y+52, EDGE);
        g.fill(x-7, y-1, x+7, y+51, 0xFF080F14);
        if (amount > 0) {
            int top = y + 50 - Math.max(1, Math.min(50, fill));
            g.fill(x-6, top, x+6, y+50, input ? 0xFF356E8D : 0xFF347365);
            g.fill(x-6, top, x+6, top+1, color);
        }
        for (int i = 0; i <= 10; i++) g.fill(x-6, y+5*i, x-(i%5==0 ? 1 : 3), y+5*i+1, color);
        int arrow = leftPos + (input ? 68 : 139);
        for (int i = -3; i <= 3; i++) {
            int tip = arrow + 4 - Math.abs(i);
            g.fill(tip, y+17+i, tip+2, y+18+i, color);
        }
    }

    private void dial(GuiGraphics g, float angle) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(leftPos+CENTER, topPos+56, 0);
        octagon(g, 25, EDGE);
        octagon(g, 24, 0xFF22303A);
        octagon(g, 21, 0xFF091116);
        g.fill(-1, -25, 1, -21, GOLD);
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        for (int i = 0; i < 8; i++) {
            g.fill(-6, -18, 6, -10, i%2 == 0 ? 0xFF7C8A92 : 0xFF364650);
            g.fill(-5, -19, 5, -17, i == 0 ? GOLD : i%2 == 0 ? 0xFFBCC9D0 : 0xFF627783);
            g.fill(-3, -16, 3, -12, WELL);
            g.fill(-2, -10, 2, -6, 0xFF7C8A92);
            pose.mulPose(Axis.ZP.rotationDegrees(45));
        }
        pose.popPose();
        octagon(g, 8, 0xFF726F6A);
        octagon(g, 6, 0xFFBDB9B2);
        octagon(g, 4, WELL);
        pose.popPose();
    }

    private static void octagon(GuiGraphics g, int r, int color) {
        int cut = Math.round(r * .58F);
        g.fill(-r, cut-r, r, r-cut, color);
        for (int i = 0; i < cut; i++) {
            int w = r - cut + i;
            g.fill(-w, i-r, w, i-r+1, color);
            g.fill(-w, r-i-1, w, r-i, color);
        }
    }

    @Override
    protected void renderMachineTooltips(GuiGraphics g, int mx, int my) {
        int x = mx-leftPos, y = my-topPos;
        if (hoveredSlot != null || x < 6 || x >= imageWidth-6 || y < 3 || y >= 133) return;
        if (y < 20 || (x >= 77 && x < 137 && y < 105)) {
            renderTooltipLines(g, List.of(title, label(menu.centrifugeStatus()+".detail", menu.energyPerTick()),
                    Component.translatable("gui.ultratech.machine.progress", menu.progressPercent())), mx, my);
        } else if (y >= 121) {
            renderTooltipLines(g, List.of(Component.translatable("gui.ultratech.nuclear_fuel.radiation_detail",
                    menu.machineStatusPrimary(), Component.translatable("gui.ultratech.nuclear_fuel.status." +
                            (menu.machineStatusPrimary() >= 700 ? "danger" : menu.machineStatusPrimary() >= 450 ? "warning" : "safe"))),
                    Component.translatable("gui.ultratech.nuclear_fuel.containment", menu.machineStatusSecondary())), mx, my);
        } else if (y >= 105) {
            g.renderTooltip(font, Component.translatable("gui.ultratech.machine.energy",
                    menu.energy(), menu.maxEnergy()), mx, my);
        } else if (Math.abs(x-52) <= 20 || Math.abs(x-162) <= 20) {
            boolean input = x < CENTER;
            var lines = new ArrayList<Component>();
            lines.add(Component.translatable("gui.ultratech.industrial_process." + (input ? "input_fluid" : "output_fluid")));
            for (int i = 0; i < 3; i++) {
                int tank = (input ? 0 : 3) + i;
                var fluid = menu.processTank(tank);
                lines.add(Component.translatable("gui.ultratech.electrolyzer.tank", i+1,
                        fluid.isEmpty() ? Component.translatable("gui.ultratech.electrolyzer.empty") : fluid.getDisplayName(),
                        fluid.getAmount(), menu.processTankCapacity(tank)));
            }
            renderTooltipLines(g, lines, mx, my);
        }
    }
}
