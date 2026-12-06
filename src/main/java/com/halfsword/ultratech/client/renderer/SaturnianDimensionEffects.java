package com.halfsword.ultratech.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * Client-only sky for the Saturn observation orbit. The world itself is empty:
 * Saturn's cloud bands and seven ring bands are rendered as distant sky layers.
 */
public final class SaturnianDimensionEffects extends DimensionSpecialEffects {
    private static final int STAR_COUNT = 340;
    private static final int[] CLOUD_BANDS = {
            0xFFB5935D, 0xFFE2C895, 0xFF8E6B43, 0xFFF1D9A0,
            0xFFA88356, 0xFFD8B47C, 0xFF765638, 0xFFE8D19E
    };
    private static final int[] RING_BANDS = {
            0x54EAD6A4, 0x8ED9BE82, 0x68B49661, 0xBDEFD9A3,
            0x73A98B58, 0xA8E4C789, 0x4C826543
    };

    public SaturnianDimensionEffects() {
        super(Float.NaN, true, SkyType.NORMAL, false, false);
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, Camera camera,
                             Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {
        setupFog.run();
        if (isFoggy || isCameraInsideBlockingFog(camera)) {
            return true;
        }

        FogRenderer.levelFogColor();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        renderDeepSpace(builder, poseStack.last().pose());
        renderStars(builder, poseStack);
        renderSaturnCloudDeck(builder, poseStack, level.getTimeOfDay(partialTick));
        renderRingBands(builder, poseStack, level.getTimeOfDay(partialTick));

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        setupFog.run();
        return true;
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        return new Vec3(0.035D, 0.026D, 0.014D);
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return false;
    }

    @Nullable
    @Override
    public float[] getSunriseColor(float timeOfDay, float partialTicks) {
        return null;
    }

    private static boolean isCameraInsideBlockingFog(Camera camera) {
        FogType fogType = camera.getFluidInCamera();
        return fogType == FogType.POWDER_SNOW || fogType == FogType.LAVA;
    }

    private static void renderDeepSpace(BufferBuilder builder, Matrix4f matrix) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int color = 0xFF05070D;
        horizontalFace(builder, matrix, 100.0F, color);
        horizontalFace(builder, matrix, -100.0F, color);
        verticalFaceX(builder, matrix, -100.0F, color);
        verticalFaceX(builder, matrix, 100.0F, color);
        verticalFaceZ(builder, matrix, -100.0F, color);
        verticalFaceZ(builder, matrix, 100.0F, color);
        BufferUploader.drawWithShader(builder.end());
    }

    private static void renderStars(BufferBuilder builder, PoseStack poseStack) {
        RandomSource random = RandomSource.create(77_290_041L);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);

        Matrix4f matrix = poseStack.last().pose();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < STAR_COUNT; i++) {
            double x = random.nextDouble() * 2.0D - 1.0D;
            double y = random.nextDouble() * 2.0D - 1.0D;
            double z = random.nextDouble() * 2.0D - 1.0D;
            double length = Math.sqrt(x * x + y * y + z * z);
            if (length < 0.01D) {
                continue;
            }
            float cx = (float) (x / length * 96.0D);
            float cy = (float) (y / length * 96.0D);
            float cz = (float) (z / length * 96.0D);
            float size = random.nextFloat() < 0.10F ? 0.52F : 0.24F;
            int color = random.nextFloat() < 0.16F ? 0xD5BFD7FF : 0xDDF7F2E8;
            builder.vertex(matrix, cx - size, cy, cz - size).color(color).endVertex();
            builder.vertex(matrix, cx + size, cy, cz - size).color(color).endVertex();
            builder.vertex(matrix, cx + size, cy, cz + size).color(color).endVertex();
            builder.vertex(matrix, cx - size, cy, cz + size).color(color).endVertex();
        }
        BufferUploader.drawWithShader(builder.end());
        RenderSystem.defaultBlendFunc();
    }

    private static void renderSaturnCloudDeck(BufferBuilder builder, PoseStack poseStack, float timeOfDay) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(26.0F + timeOfDay * 8.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(16.0F));
        Matrix4f matrix = poseStack.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int index = 0; index < CLOUD_BANDS.length; index++) {
            float z = -86.0F + index * 6.2F;
            float halfDepth = 3.6F + (index % 3) * 0.7F;
            horizontalBand(builder, matrix, 82.0F, z, halfDepth, CLOUD_BANDS[index]);
        }
        BufferUploader.drawWithShader(builder.end());
        poseStack.popPose();
    }

    private static void renderRingBands(BufferBuilder builder, PoseStack poseStack, float timeOfDay) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-34.0F + timeOfDay * 12.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(13.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-8.0F));
        Matrix4f matrix = poseStack.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int index = 0; index < RING_BANDS.length; index++) {
            float radius = 34.0F + index * 9.0F;
            float thickness = index == 3 ? 2.9F : 1.45F + (index % 2) * 0.55F;
            ringBand(builder, matrix, radius, thickness, RING_BANDS[index]);
        }
        BufferUploader.drawWithShader(builder.end());
        poseStack.popPose();
    }

    private static void ringBand(BufferBuilder builder, Matrix4f matrix, float radius, float thickness, int color) {
        float inner = radius - thickness;
        float outer = radius + thickness;
        float flattening = 0.26F;
        float y = -91.0F;
        // Four strips retain the empty center of each projected ring band.
        quad(builder, matrix, -outer, -outer * flattening, outer, -outer * flattening,
                inner, -inner * flattening, -inner, -inner * flattening, y, color);
        quad(builder, matrix, outer, -outer * flattening, outer, outer * flattening,
                inner, inner * flattening, inner, -inner * flattening, y, color);
        quad(builder, matrix, outer, outer * flattening, -outer, outer * flattening,
                -inner, inner * flattening, inner, inner * flattening, y, color);
        quad(builder, matrix, -outer, outer * flattening, -outer, -outer * flattening,
                -inner, -inner * flattening, -inner, inner * flattening, y, color);
    }

    private static void quad(BufferBuilder builder, Matrix4f matrix,
                             float x1, float z1, float x2, float z2, float x3, float z3, float x4, float z4,
                             float y, int color) {
        builder.vertex(matrix, x1, y, z1).color(color).endVertex();
        builder.vertex(matrix, x2, y, z2).color(color).endVertex();
        builder.vertex(matrix, x3, y, z3).color(color).endVertex();
        builder.vertex(matrix, x4, y, z4).color(color).endVertex();
    }

    private static void horizontalBand(BufferBuilder builder, Matrix4f matrix, float halfWidth, float z, float halfDepth, int color) {
        builder.vertex(matrix, -halfWidth, -92.0F, z - halfDepth).color(color).endVertex();
        builder.vertex(matrix, halfWidth, -92.0F, z - halfDepth).color(color).endVertex();
        builder.vertex(matrix, halfWidth, -92.0F, z + halfDepth).color(color).endVertex();
        builder.vertex(matrix, -halfWidth, -92.0F, z + halfDepth).color(color).endVertex();
    }

    private static void horizontalFace(BufferBuilder builder, Matrix4f matrix, float y, int color) {
        builder.vertex(matrix, -100.0F, y, -100.0F).color(color).endVertex();
        builder.vertex(matrix, 100.0F, y, -100.0F).color(color).endVertex();
        builder.vertex(matrix, 100.0F, y, 100.0F).color(color).endVertex();
        builder.vertex(matrix, -100.0F, y, 100.0F).color(color).endVertex();
    }

    private static void verticalFaceX(BufferBuilder builder, Matrix4f matrix, float x, int color) {
        builder.vertex(matrix, x, -100.0F, -100.0F).color(color).endVertex();
        builder.vertex(matrix, x, 100.0F, -100.0F).color(color).endVertex();
        builder.vertex(matrix, x, 100.0F, 100.0F).color(color).endVertex();
        builder.vertex(matrix, x, -100.0F, 100.0F).color(color).endVertex();
    }

    private static void verticalFaceZ(BufferBuilder builder, Matrix4f matrix, float z, int color) {
        builder.vertex(matrix, -100.0F, -100.0F, z).color(color).endVertex();
        builder.vertex(matrix, -100.0F, 100.0F, z).color(color).endVertex();
        builder.vertex(matrix, 100.0F, 100.0F, z).color(color).endVertex();
        builder.vertex(matrix, 100.0F, -100.0F, z).color(color).endVertex();
    }
}
