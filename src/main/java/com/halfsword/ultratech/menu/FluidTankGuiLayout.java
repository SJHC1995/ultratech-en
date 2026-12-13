package com.halfsword.ultratech.menu;

import java.util.List;
import net.minecraft.core.Direction;

/** Basic tank R2 layout in logical pixels, independent of client-only classes. */
public final class FluidTankGuiLayout {
    public static final int WIDTH=176, HEIGHT=174;
    public static final Area TAB=new Area(-22,8,22,22);
    public static final Area PANEL=new Area(-72,8,72,110);
    public static final Area CENTER=new Area(-45,52,18,18);
    public static final List<Direction> READING_ORDER=List.of(
            Direction.NORTH,Direction.UP,Direction.WEST,Direction.EAST,Direction.SOUTH,Direction.DOWN);
    public record Area(int x,int y,int width,int height) {
        public boolean contains(double px,double py) {
            return px>=x&&py>=y&&px<x+width&&py<y+height;
        }
    }
    private FluidTankGuiLayout() {}
    public static Area face(Direction direction) {
        return switch(direction) {
            case NORTH -> new Area(-45,32,18,18); case UP -> new Area(-25,32,18,18);
            case WEST -> new Area(-65,52,18,18); case EAST -> new Area(-25,52,18,18);
            case SOUTH -> new Area(-45,72,18,18); case DOWN -> new Area(-25,72,18,18);
        };
    }
    public static String axis(Direction direction) {
        return switch(direction) {
            case NORTH -> "-Z"; case SOUTH -> "+Z"; case WEST -> "-X";
            case EAST -> "+X"; case UP -> "+Y"; case DOWN -> "-Y";
        };
    }
    public static boolean ownsExternalPoint(double x,double y,boolean open) {
        return TAB.contains(x,y)||(open&&PANEL.contains(x,y));
    }
}
