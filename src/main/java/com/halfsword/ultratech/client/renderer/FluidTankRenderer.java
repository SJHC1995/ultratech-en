package com.halfsword.ultratech.client.renderer;

import com.halfsword.ultratech.UltraTech;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import com.halfsword.ultratech.blockentity.FluidTankBlockEntity;
import com.halfsword.ultratech.util.FluidTankGauge;
import com.halfsword.ultratech.util.FluidTankGeometry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;

/** Recessed liquid gauges and sided mode decals; no translucent volume or global render state. */
@SuppressWarnings("deprecation")
public final class FluidTankRenderer implements BlockEntityRenderer<FluidTankBlockEntity> {
    private static final ResourceLocation[] MODES = {
            tile("closed"), tile("intake"), tile("outlet"), tile("duplex")
    };
    private static final ResourceLocation SCALE = tile("scale");
    private static final Direction[] FACES = Direction.values();
    // Weak keys keep independent animation across chunks without retaining discarded block entities.
    private final WeakHashMap<FluidTankBlockEntity, FluidTankGauge.Motion> motions = new WeakHashMap<>();

    private static ResourceLocation tile(String name) {
        return UltraTech.id("block/tank_r1/" + name);
    }

    public FluidTankRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(FluidTankBlockEntity tank, float partialTick, PoseStack stack,
                       MultiBufferSource buffers, int packedLight, int overlay) {
        var level = tank.getLevel();
        var geometry = FluidTankGeometry.forTier(tank.tier().id());
        if (level == null || !geometry.instrumented()) return;
        var atlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        var fluid = tank.getFluidStack();
        TextureAtlasSprite sprite = null;
        int tint = 0, emission = 0;
        double top = 0;
        if (fluid.isEmpty()) {
            motions.remove(tank);
        } else {
            var extension = IClientFluidTypeExtensions.of(fluid.getFluid());
            var texture = extension.getStillTexture(fluid);
            if (texture != null) {
                sprite = atlas.apply(texture);
                tint = extension.getTintColor(fluid);
                emission = Math.max(0, Math.min(15, fluid.getFluid().getFluidType().getLightLevel(fluid)));
                var motion = motions.computeIfAbsent(tank, ignored -> new FluidTankGauge.Motion());
                top = FluidTankGauge.topPx(motion.sample(fluid, tank.tier().capacityMb(),
                        level.getGameTime() + (double) partialTick));
            }
        }
        VertexConsumer out = buffers.getBuffer(Sheets.cutoutBlockSheet());
        var pose = stack.last();
        var scale = atlas.apply(SCALE);
        for (Direction face : FACES) {
            int light = LevelRenderer.getLightColor(level, tank.getBlockPos().relative(face));
            port(out, pose, face, atlas.apply(MODES[tank.getSideMode(face)]), light);
            if (sprite == null || !face.getAxis().isHorizontal()) continue;
            int lit = LightTexture.pack(Math.max(LightTexture.block(light), emission), LightTexture.sky(light));
            var gauge = geometry.gauges().get(face);
            // Split the top lip from the liquid, rather than drawing coplanar quads.
            double lip = top >= FluidTankGauge.BOTTOM + FluidTankGauge.HEIGHT ? top : top - .12;
            strip(out, pose, gauge, FluidTankGauge.bottomPx(), lip, sprite, tint, lit);
            if (lip < top) strip(out, pose, gauge, lip, top, scale, 0xBED4DC, lit);
        }
    }

    private static void strip(VertexConsumer out, PoseStack.Pose pose, FluidTankGauge.Gauge g,
                              double low, double high, TextureAtlasSprite sprite, int tint, int light) {
        float u0 = sprite.getU(FluidTankGauge.LEFT_U), u1 = sprite.getU(FluidTankGauge.RIGHT_U);
        float v0 = sprite.getV(16 - low), v1 = sprite.getV(16 - high);
        vertex(out, pose, g.leftX(), low, g.leftZ(), u0, v0, tint, light, g.facing());
        vertex(out, pose, g.rightX(), low, g.rightZ(), u1, v0, tint, light, g.facing());
        vertex(out, pose, g.rightX(), high, g.rightZ(), u1, v1, tint, light, g.facing());
        vertex(out, pose, g.leftX(), high, g.leftZ(), u0, v1, tint, light, g.facing());
    }

    private static void port(VertexConsumer out, PoseStack.Pose pose, Direction face,
                             TextureAtlasSprite sprite, int light) {
        // Local right x up points along the face normal, including the lid and underside.
        double nx = face.getStepX(), ny = face.getStepY(), nz = face.getStepZ();
        double x = 8 + nx * 8.025, y = 8 + ny * 8.025, z = 8 + nz * 8.025;
        double rx = ny == 0 ? 3.5 * nz : 3.5, rz = -3.5 * nx;
        double uy = ny == 0 ? 3.5 : 0, uz = -3.5 * ny;
        vertex(out, pose, x-rx, y-uy, z-rz-uz, sprite.getU0(), sprite.getV1(), -1, light, face);
        vertex(out, pose, x+rx, y-uy, z+rz-uz, sprite.getU1(), sprite.getV1(), -1, light, face);
        vertex(out, pose, x+rx, y+uy, z+rz+uz, sprite.getU1(), sprite.getV0(), -1, light, face);
        vertex(out, pose, x-rx, y+uy, z-rz+uz, sprite.getU0(), sprite.getV0(), -1, light, face);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, double x, double y, double z,
                               float u, float v, int tint, int light, Direction normal) {
        out.vertex(pose.pose(), (float) (x / 16), (float) (y / 16), (float) (z / 16))
                .color((tint >> 16) & 255, (tint >> 8) & 255, tint & 255, 255)
                .uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.normal(), normal.getStepX(), normal.getStepY(), normal.getStepZ()).endVertex();
    }
}
