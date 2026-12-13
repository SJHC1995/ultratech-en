package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.menu.FluidTankGuiLayout;
import com.halfsword.ultratech.menu.FluidTankGuiLayout.Area;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("ultratech")
@PrefixGameTestTemplate(false)
public final class FluidTankR2GameTests {
    @GameTest(template="inventory_safety",batch="fluid_tank_r2")
    public static void r2PanelGapsAreInsideOnlyWhileVisible(GameTestHelper h) {
        h.assertTrue(FluidTankGuiLayout.ownsExternalPoint(-10,10,false),"Closed tab can drop a carried stack");
        for(int y=8;y<118;y++)for(int x=-72;x<0;x++)
            h.assertTrue(FluidTankGuiLayout.ownsExternalPoint(x+0.5,y+0.5,true),"A visible panel gap is outside the container");
        h.assertTrue(!FluidTankGuiLayout.ownsExternalPoint(-70,110,false),"Hidden panel still captures clicks");
        h.assertTrue(!FluidTankGuiLayout.ownsExternalPoint(-72.01,50,true),"Area outside the frame captures clicks");
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="fluid_tank_r2")
    public static void r2CompassRetainsAllSixServerIds(GameTestHelper h) {
        h.assertTrue(FluidTankGuiLayout.READING_ORDER.size()==6,"Incomplete keyboard order");
        h.assertTrue(Direction.DOWN.ordinal()==0&&Direction.UP.ordinal()==1&&Direction.NORTH.ordinal()==2
                &&Direction.SOUTH.ordinal()==3&&Direction.WEST.ordinal()==4&&Direction.EAST.ordinal()==5,"Server face IDs changed");
        for(Direction first:Direction.values()) {
            Area a=FluidTankGuiLayout.face(first);
            h.assertTrue(a.width()==18&&a.height()==18,"A face target was shrunk");
            h.assertTrue(FluidTankGuiLayout.PANEL.contains(a.x(),a.y())
                    &&FluidTankGuiLayout.PANEL.contains(a.x()+17,a.y()+17),"Face target outside panel");
            for(Direction second:Direction.values())if(first!=second) {
                Area b=FluidTankGuiLayout.face(second);
                h.assertTrue(!(a.x()<b.x()+18&&a.x()+18>b.x()&&a.y()<b.y()+18&&a.y()+18>b.y()),"Face targets overlap");
            }
        }
        h.assertTrue(FluidTankGuiLayout.axis(Direction.NORTH).equals("-Z")
                &&FluidTankGuiLayout.axis(Direction.UP).equals("+Y"),"Absolute compass became relative facing");
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="fluid_tank_r2")
    public static void r2PanelFitsNormalMinimumLogicalWindow(GameTestHelper h) {
        for(int width:new int[]{320,480,640,960}) {
            int left=(width-FluidTankGuiLayout.WIDTH)/2;
            h.assertTrue(left+FluidTankGuiLayout.PANEL.x()>=0,"Panel leaves logical screen");
        }
        h.assertTrue(FluidTankGuiLayout.HEIGHT==174&&8+150+16<=174,"Inventory or main screen size changed");
        h.succeed();
    }
}
