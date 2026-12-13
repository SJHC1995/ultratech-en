package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.blockentity.SideModeBlockEntity;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.util.ConduitBundleGeometry;
import com.halfsword.ultratech.util.ConduitVisualState;
import com.halfsword.ultratech.util.CopperCableGeometry;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("ultratech")
@PrefixGameTestTemplate(false)
public final class CopperProductionGameTests {
    private static final ConduitKind E=ConduitKind.ELECTRIC;
    private static final BlockPos POS=new BlockPos(3,3,3);

    private static ConduitVisualState state(int mask,int sockets) {
        int[] tiers=new int[8];Arrays.fill(tiers,-1);tiers[E.ordinal()]=1;
        int[] links=new int[8];links[E.ordinal()]=mask;
        int[] ends=new int[8];ends[E.ordinal()]=sockets;
        return new ConduitVisualState(tiers,new int[0],links,ends,0,0,0,0,sockets);
    }

    @GameTest(template="inventory_safety",batch="copper_production")
    public static void productionCopperAllMasksShareMeshAndSolidBounds(GameTestHelper h) {
        for(int mask=0;mask<64;mask++) for(int sockets:new int[]{0,mask}) {
            var visual=state(mask,sockets);
            h.assertTrue(CopperCableGeometry.supports(visual),"Production copper requires a development switch");
            var g=ConduitBundleGeometry.get(visual);
            h.assertTrue(!g.meshFaces().isEmpty()&&!g.shape().isEmpty()&&g.faces().isEmpty(),"Copper mesh/shape path missing or doubled");
            var limits=g.shape().bounds();
            h.assertTrue(limits.minX>=0&&limits.minY>=0&&limits.minZ>=0&&limits.maxX<=1&&limits.maxY<=1&&limits.maxZ<=1,"Copper shape leaves its cell");
            for(var face:g.meshFaces()) {
                h.assertTrue(!face.ambientOcclusion(),"Copper lost its reviewed per-quad lighting contract");
                h.assertTrue(Math.abs(face.normal().lengthSqr()-1)<1e-6,"Invalid copper normal");
                for(var p:face.vertices()) h.assertTrue(g.parts().stream().anyMatch(part-> {
                    var b=part.box();double e=1e-6;
                    return p.x>=b.minX-e&&p.x<=b.maxX+e&&p.y>=b.minY-e&&p.y<=b.maxY+e&&p.z>=b.minZ-e&&p.z<=b.maxZ+e;
                }),"Visible copper vertex is outside the authored collision envelope");
            }
        }
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="copper_production")
    public static void productionCopperAllSixSeatsAndTierFallback(GameTestHelper h) {
        for(Direction face:Direction.values()) {
            h.setBlock(POS,ModBlocks.CONDUIT_BUNDLE.get());
            var cable=(ConduitBundleBlockEntity)h.getBlockEntity(POS);cable.addConduit(E,ConduitTier.TIERS.get(1));
            h.setBlock(POS.relative(face),ModBlocks.CREATIVE_ENERGY_CORE.get());cable.refreshVisualState();
            int bit=ConduitVisualState.bit(face);var visual=cable.visualState();
            h.assertTrue(visual.electricMachineFaces()==bit&&CopperCableGeometry.supports(visual),"Real supply face does not use a production terminal");
            var linked=ConduitBundleGeometry.get(visual);
            h.assertTrue(linked.meshFaces().size()>ConduitBundleGeometry.get(state(bit,0)).meshFaces().size(),"External terminal was not added");
            h.setBlock(POS.relative(face),ModBlocks.CONDUIT_BUNDLE.get());
            var other=(ConduitBundleBlockEntity)h.getBlockEntity(POS.relative(face));other.addConduit(E,ConduitTier.TIERS.get(2));
            cable.refreshVisualState();
            h.assertTrue(cable.visualState().electricMachineFaces()==0&&!CopperCableGeometry.supports(cable.visualState()),"Tier reducer was mistaken for a machine socket");
            h.setBlock(POS.relative(face),Blocks.AIR);
        }
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="copper_production")
    public static void productionCopperMetadataRoundTripAndDisable(GameTestHelper h) {
        var visual=state(63,63);var copy=ConduitVisualState.read(visual.write());
        h.assertTrue(visual.equals(copy)&&visual.hashCode()==copy.hashCode(),"Copper machine face metadata did not round-trip");
        h.assertTrue(ConduitBundleGeometry.get(visual)==ConduitBundleGeometry.get(copy),"Equivalent copper snapshot bypassed geometry cache");
        var legacy=visual.write();legacy.remove("visual_electric_machine_faces");
        h.assertTrue(!CopperCableGeometry.supports(ConduitVisualState.read(legacy)),"Unknown legacy endpoints were invented as machine sockets");
        int[] modes=new int[6];Arrays.fill(modes,SideModeBlockEntity.MODE_DISABLED);
        int[] tiers=new int[8];Arrays.fill(tiers,-1);tiers[E.ordinal()]=1;
        int[] links=new int[8];links[E.ordinal()]=63;
        var disabled=new ConduitVisualState(tiers,modes,links,links,0,0,0,0,63);
        h.assertTrue(disabled.links(E)==0&&disabled.electricMachineFaces()==0,"Disabled face retained a copper terminal");
        h.succeed();
    }
}
