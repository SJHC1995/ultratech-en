package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.IndustrialProcessMachineMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import static com.halfsword.ultratech.blockentity.ProcessPorts.*;
import static com.halfsword.ultratech.screen.IndustrialUi.*;

/** A local view of the menu data. Only the server advances a setting. */
public final class ProcessPortPanel {
    public interface Host { ProcessPortPanel portPanel(); }
    private static final int WIDTH = 104, HEIGHT = 194;
    private static final int TAB = -1, ITEM_TAB = -2, FLUID_TAB = -3;
    private static final Direction[] ORDER = {
        Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };
    private final List<Row> rows = new ArrayList<>();
    private final IndustrialProcessMachineMenu menu;
    private int left, top;
    private boolean open, fluid;

    ProcessPortPanel(IndustrialProcessMachineMenu menu) { this.menu = menu; }

    void init(int x, int y, Consumer<Button> add) {
        left = x;
        top = y;
        rows.clear();
        if (!menu.hasPorts()) return;
        if (left < WIDTH) open = false;
        add.accept(new Row(TAB, WIDTH-29, 0, 28, 19));
        rows.add(new Row(ITEM_TAB, 5, 21, 45, 16));
        rows.add(new Row(FLUID_TAB, 51, 21, 46, 16));
        for (int i = 0; i < ORDER.length; i++) rows.add(new Row(ORDER[i].ordinal(), 5, 40+i*16, 92, 15));
        rows.add(new Row(PULL_ITEMS, 5, 140, 92, 15));
        rows.add(new Row(PUSH_ITEMS, 5, 156, 92, 15));
        rows.add(new Row(SIGNAL, 5, 174, 92, 15));
        rows.forEach(add);
        refresh();
    }

    private void refresh() {
        for (var row : rows) {
            row.visible = open && !(fluid && menu.machine().outputTankCapacity() == 0 && row.key == PUSH_ITEMS);
            row.update();
        }
    }

    public List<Rect2i> areas() {
        if (!menu.hasPorts()) return List.of();
        return List.of(open ? new Rect2i(left-WIDTH, top, WIDTH, HEIGHT) : new Rect2i(left-29, top, 29, 19));
    }

    boolean contains(double x, double y) {
        return menu.hasPorts() && x >= left-(open ? WIDTH : 29) && x < left
                && y >= top && y < top+(open ? HEIGHT : 19);
    }

    private void click(int key) {
        if (key == TAB) open = !open;
        else if (key < 0) fluid = key == FLUID_TAB;
        else {
            var client = Minecraft.getInstance();
            if (client.gameMode != null) client.gameMode.handleInventoryButtonClick(menu.containerId, index(key));
        }
        refresh();
    }

    private int index(int key) {
        if (!fluid || key == SIGNAL) return key;
        return key < 6 ? key + FLUIDS : key + PULL_FLUID - PULL_ITEMS;
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("gui.ultratech.ports." + key, args);
    }

    private final class Row extends Button {
        private final int key;
        private int previous = -1;
        private Component name, value;
        private int ink;
        Row(int key, int x, int y, int w, int h) {
            super(left-WIDTH+x, top+y, w, h, Component.empty(),
                    b -> ProcessPortPanel.this.click(key), Button.DEFAULT_NARRATION);
            this.key = key;
            active = key != TAB || left >= WIDTH;
            update();
        }

        private void update() {
            int n = key < 0 ? 0 : menu.port(index(key));
            int stamp = n + (fluid ? 8 : 0) + (open ? 16 : 0) + (menu.signalPaused() ? 32 : 0);
            if (previous == stamp) return;
            previous = stamp;
            Component help;
            value = null;
            if (key < 0) {
                name = tr(key == TAB ? "tab" : key == ITEM_TAB ? "items" : "fluids");
                ink = (key == TAB ? open : fluid == (key == FLUID_TAB)) ? OUT : TEXT;
                help = active ? tr("help") : Component.translatable("gui.ultratech.tank_r2.narrow");
            } else if (key < 6) {
                name = tr(Direction.from3DDataValue(key).getName());
                value = tr(switch (n) { case INPUT -> "input"; case OUTPUT -> "output"; case CLOSED -> "closed"; default -> "default"; });
                ink = switch (n) { case INPUT -> IN; case OUTPUT -> OUT; case CLOSED -> 0xffed927d; default -> DIM; };
                help = tr("face", name, value);
            } else if (key == SIGNAL) {
                name = tr("signal");
                value = tr(n == HIGH ? "high" : n == LOW ? "low" : "ignore");
                ink = menu.signalPaused() ? GOLD : n == IGNORE ? DIM : OUT;
                help = tr("signal_help");
            } else {
                name = tr(key == PULL_ITEMS ? "pull" : "push");
                value = tr(n == 0 ? "off" : "on");
                ink = n == 0 ? DIM : OUT;
                help = tr(key == PULL_ITEMS ? "pull_help" : "push_help");
            }
            setMessage(value == null ? name : name.copy().append(": ").append(value));
            setTooltip(Tooltip.create(help));
        }

        @Override protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            update();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            var font = Minecraft.getInstance().font;
            if (key == TAB && open) {
                frame(g, left-WIDTH, top, WIDTH-1, HEIGHT, 38, 137);
                g.drawString(font, tr("title"), left-WIDTH+8, top+6, TEXT, false);
            }
            boolean hot = isHoveredOrFocused();
            g.fill(x,y,x+w,y+h,hot ? 0xff3c5361 : key < 0 ? 0xff293d49 : WELL);
            g.fill(x,y,x+2,y+h,ink);
            int textY = y+(h-font.lineHeight)/2;
            if (value == null) {
                g.drawString(font, name, x+(w-font.width(name))/2, textY, active ? ink : DIM, false);
            } else {
                int right = x+w-4-font.width(value);
                g.drawString(font, fit(font,name.getString(),right-x-8),x+5,textY,TEXT,false);
                g.drawString(font,value,right,textY,ink,false);
            }
        }
    }
}
