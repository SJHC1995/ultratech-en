package com.halfsword.ultratech.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The model, hit shape and sight plane must always come from the same profile. */
public enum FluidTankGeometry {
    BASIC(2.70, false),
    ADVANCED(2.40, true),
    LEGACY;

    private final List<Cube> cubes;
    private final VoxelShape shape;
    private final Map<Direction, FluidTankGauge.Gauge> gauges;

    FluidTankGeometry(double plane, boolean reinforced) {
        cubes = build(plane, reinforced);
        shape = shape(cubes);
        gauges = FluidTankGauge.build(plane);
    }

    FluidTankGeometry() {
        cubes = List.of();
        shape = Block.box(2, 0, 2, 14, 16, 14);
        gauges = Map.of();
    }

    public static FluidTankGeometry forTier(String id) {
        return switch (id) {
            case "basic" -> BASIC;
            case "advanced" -> ADVANCED;
            default -> LEGACY;
        };
    }

    public boolean instrumented() { return this != LEGACY; }
    public List<Cube> cubes() { return cubes; }
    public VoxelShape shape() { return shape; }
    public Map<Direction, FluidTankGauge.Gauge> gauges() { return gauges; }

    public record Cube(String name, String material, double x0, double y0, double z0,
                       double x1, double y1, double z1, Direction rimSide) {
        public boolean overhang() { return rimSide != null; }
    }
    private static List<Cube> build(double front, boolean reinforced) {
        List<Cube> c = new ArrayList<>();
        if (reinforced) {
            frame(c);
        } else {
            add(c,"skid","deck",0,0,0,16,1,16);
            add(c,"skid_isolator","metal",0.5,1,0.5,15.5,1.5,15.5);
            add(c,"skid_seat","deck",0,1.5,0,16,2,16);
            add(c,"top_deck","deck",0,14,0,16,15,16);
            add(c,"rim_n","metal",0,15,0,16,16,2);
            add(c,"rim_s","metal",0,15,14,16,16,16);
            add(c,"rim_w","metal",0,15,2,2,16,14);
            add(c,"rim_e","metal",14,15,2,16,16,14);
            add(c,"service_lid","lid",3,15,3,13,16,13);
        }
        double floor = reinforced ? FluidTankGauge.BOTTOM : 2;
        // Cross-section of a cut-corner vessel; every cuboid is collision-exact.
        double[][] bands = reinforced
                ? new double[][]{{6,3,10,4},{5,4,11,5},{4,5,12,6},{3,6,13,10},
                                 {4,10,12,11},{5,11,11,12},{6,12,10,13}}
                : new double[][]{{5,2,11,3},{4,3,12,4},{3,4,13,5},{2,5,14,11},
                          {3,11,13,12},{4,12,12,13},{5,13,11,14}};
        for(int i=0;i<bands.length;i++) {
            double[] b=bands[i];
            add(c,"vessel_"+i,reinforced ? "titanium" : "vessel",b[0],floor,b[1],b[2],16-floor,b[3]);
        }
        for(int side=0;side<4;side++) {
            if (reinforced) {
                // Preserve the seven-pixel mating face and the decal footprint.
                rotated(c,"flange_"+side,"socket",side,4.5,4.5,0,11.5,11.5,1.125);
                rotated(c,"gasket_"+side,"deck",side,4.75,4.75,1.125,11.25,11.25,1.5);
                rotated(c,"neck_"+side,"collar",side,5.5,5.5,1.5,10.5,10.5,3);
            } else {
                rotated(c,"flange_"+side,"port",side,4.5,4.5,0,11.5,11.5,0.75);
                rotated(c,"neck_"+side,"metal",side,5.5,5.5,0.75,10.5,10.5,2);
            }
            // Move the glass ahead of the vessel step so the full aperture is visible.
            double a=FluidTankGauge.INNER, b=FluidTankGauge.OUTER;
            double y=FluidTankGauge.BOTTOM;
            double top=y+FluidTankGauge.HEIGHT;
            double rear = reinforced ? 3.0 : 4.25;
            rotated(c,"gauge_back_"+side,"glass",side,a,y,front+.10,b,top,rear);
            double guard = front - (reinforced ? .55 : .20);
            String rail = reinforced ? "stay" : "metal";
            rotated(c,"rail_l_"+side,rail,side,a-.375,y,guard,a,top,rear);
            rotated(c,"rail_r_"+side,rail,side,b,y,guard,b+.375,top,rear);
            if (!reinforced) {
                rotated(c,"gauge_cap_"+side,"deck",side,a-.375,top,guard,b+.375,14,4.25);
                rotated(c,"gauge_sill_"+side,"deck",side,a-.375,2,guard,b+.375,y,4.25);
            }
            for (int i=1;i<=3;i++) {
                double mark=y+FluidTankGauge.HEIGHT*i/4;
                rotated(c,"scale_"+side+"_"+i,"scale",side,b-(i==2?.875:.50),mark-.085,
                        guard-.07,b+.25,mark+.085,front-.10);
            }
        }
        return List.copyOf(c);
    }
    private static void frame(List<Cube> c) {
        // The waist is a ten-unit cut-corner barrel. The feet and cap stay
        // one block wide structurally; only their exposed edge trim projects.
        add(c,"foot","deck",0,0,0,16,1.5,16);
        add(c,"foot_seal","collar",0,1.5,0,16,2,16);
        add(c,"lower_ring","collar",0,2,0,16,2.625,16);
        add(c,"upper_ring","collar",0,13.375,0,16,14,16);
        add(c,"crown","deck",0,14,0,16,15,16);
        add(c,"service_lid","lid",3,15,3,13,16,13);
        for (int band = 0; band < 2; band++) {
            double y = band == 0 ? 2.625 : 12.5;
            add(c,"seat_"+band,"titanium",4,y,2.5,12,y+.875,13.5);
            add(c,"seat_w_"+band,"titanium",2.5,y,4,4,y+.875,12);
            add(c,"seat_e_"+band,"titanium",12,y,4,13.5,y+.875,12);
        }
        Direction face = Direction.NORTH;
        for (int side=0; side<4; side++, face=face.getClockWise()) {
            // Move the stays inboard, off the corners. Leave the gauge
            // on the adjacent face a clear path past the back of each stay.
            rotated(c,"stay_"+side,"stay",side,3.25,3.5,1.75,4.25,12.5,2.75);
            rotated(c,"shoe_"+side,"brass",side,3,2.625,1.5,4.5,3.5,2.5);
            rotated(c,"lock_"+side,"brass",side,3,12.5,1.5,4.5,13.375,2.5);
            rotated(c,"sill_"+side,"deck",side,11.25,2.625,1.75,14.5,3.5,2.5);
            rotated(c,"hood_"+side,"deck",side,11.25,12.5,1.75,14.5,13.375,2.5);
            rotated(c,"sill_back_"+side,"deck",side,12,2.625,2.5,14.5,3.5,3.0);
            rotated(c,"hood_back_"+side,"deck",side,12,12.5,2.5,14.5,13.375,3.0);
            rotated(c,"bridge_"+side,"collar",side,2,15,0,14,16,2);
            rotated(c,"anchor_"+side,"brass",side,0,15,0,2,16,2);
            // One-unit chamfers leave diagonal neighbors disjoint. Cull the
            // entire wing as one group, not only its outward-facing quad.
            wing(c,face,"skid_edge","deck",.125,1.5);
            wing(c,face,"skid_band","collar",1.5,2);
            wing(c,face,"cap_edge","deck",14,15);
            wing(c,face,"cap_band","collar",15,15.875);
        }
    }

    private static void wing(List<Cube> c, Direction face, String name, String tile, double y0, double y1) {
        int x=face.getStepX(), z=face.getStepZ();
        int x0=x==0 ? 1 : x<0 ? -1 : 16;
        int z0=z==0 ? 1 : z<0 ? -1 : 16;
        c.add(new Cube(name+"_"+face.getName(),tile,x0,y0,z0,
                x0+(x==0 ? 14 : 1),y1,z0+(z==0 ? 14 : 1),face));
    }

    private static void add(List<Cube> c,String name,String material,double x0,double y0,double z0,
                            double x1,double y1,double z1) {
        c.add(new Cube(name,material,x0,y0,z0,x1,y1,z1,null));
    }
    private static void rotated(List<Cube> c,String name,String material,int turns,
                                double x0,double y0,double z0,double x1,double y1,double z1) {
        for(int i=0;i<turns;i++) {double a=x0,b=x1;x0=16-z1;x1=16-z0;z0=a;z1=b;}
        add(c,name,material,x0,y0,z0,x1,y1,z1);
    }
    private static VoxelShape shape(List<Cube> cubes) {
        VoxelShape shape=Shapes.empty();
        for (Cube c : cubes) {
            if (!c.overhang()) shape=Shapes.or(shape,Block.box(c.x0,c.y0,c.z0,c.x1,c.y1,c.z1));
        }
        return shape.optimize();
    }
}
