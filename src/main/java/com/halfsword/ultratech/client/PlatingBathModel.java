package com.halfsword.ultratech.client;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.IndustrialProcessMachineBlock;
import com.halfsword.ultratech.block.InstrumentedProcessMachineBlock;
import com.halfsword.ultratech.blockentity.ElectroplatingTankBlockEntity;
import com.halfsword.ultratech.util.PlatingBathGeometry;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fluids.FluidStack;
import org.joml.Vector3f;

/** Add only the exposed surface and front sight strip of each occupied cell at chunk bake time. */
@Mod.EventBusSubscriber(modid = UltraTech.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PlatingBathModel extends BakedModelWrapper<BakedModel> {
    private PlatingBathModel(BakedModel body) { super(body); }

    @SubscribeEvent
    public static void bake(ModelEvent.ModifyBakingResult event) {
        for (var entry : event.getModels().entrySet()) {
            if (entry.getKey() instanceof ModelResourceLocation id && id.getNamespace().equals(UltraTech.MODID)
                    && id.getPath().equals(InstrumentedProcessMachineBlock.PLATING_TANK)
                    && !id.getVariant().equals("inventory")) {
                entry.setValue(new PlatingBathModel(entry.getValue()));
            }
        }
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random,
                                    ModelData data, RenderType type) {
        var body = originalModel.getQuads(state, side, random, data, type);
        var baths = data.get(ElectroplatingTankBlockEntity.BATHS);
        if (state == null || side != null || baths == null || (type != null && type != RenderType.solid())) {
            return body;
        }
        var rotation = switch (state.getValue(IndustrialProcessMachineBlock.FACING)) {
            case EAST -> BlockModelRotation.X0_Y90;
            case SOUTH -> BlockModelRotation.X0_Y180;
            case WEST -> BlockModelRotation.X0_Y270;
            default -> BlockModelRotation.X0_Y0;
        };
        var result = new ArrayList<>(body);
        for (int slot = 0; slot < baths.size(); slot++) {
            var bath = baths.get(slot);
            if (bath.step() == 0) continue;
            var stack = new FluidStack(bath.fluid(), 1);
            var extension = IClientFluidTypeExtensions.of(bath.fluid());
            var texture = extension.getStillTexture(stack);
            if (texture == null) continue;
            var sprite = new Material(TextureAtlas.LOCATION_BLOCKS, texture).sprite();
            int rgb = extension.getTintColor(stack);
            float left = PlatingBathGeometry.left(slot), bed = PlatingBathGeometry.BED;
            float top = bed + (PlatingBathGeometry.RIM - bed) * bath.step() / ElectroplatingTankBlockEntity.STEPS;
            var start = new Vector3f(left, bed, PlatingBathGeometry.FRONT);
            var end = new Vector3f(left + PlatingBathGeometry.WIDTH, top, PlatingBathGeometry.BACK);
            result.add(face(start, end, Direction.UP, rotation, sprite, rgb));
            result.add(face(start, end, Direction.NORTH, rotation, sprite, rgb));
        }
        return result;
    }

    private static BakedQuad face(Vector3f start, Vector3f end, Direction direction,
                                  BlockModelRotation rotation, TextureAtlasSprite sprite, int rgb) {
        float[] uv = direction == Direction.UP ? new float[]{start.x, start.z, end.x, end.z}
                : new float[]{start.x, 16 - end.y, end.x, 16 - start.y};
        var element = new BlockElementFace(null, -1, "", new BlockFaceUV(uv, 0));
        var quad = new FaceBakery().bakeQuad(start, end, element, sprite, direction, rotation, null,
                true, UltraTech.id(InstrumentedProcessMachineBlock.PLATING_TANK));
        int abgr = 0xFF000000 | ((rgb & 255) << 16) | (rgb & 0xFF00) | ((rgb >>> 16) & 255);
        for (int i = 0; i < 4; i++) quad.getVertices()[i * DefaultVertexFormat.BLOCK.getIntegerSize() + 3] = abgr;
        return quad;
    }
}
