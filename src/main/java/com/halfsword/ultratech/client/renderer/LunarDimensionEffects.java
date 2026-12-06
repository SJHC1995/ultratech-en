package com.halfsword.ultratech.client.renderer;

import com.halfsword.ultratech.UltraTech;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class LunarDimensionEffects extends DimensionSpecialEffects {
    private static final ResourceLocation EARTH = UltraTech.id("textures/gui/planet_earth.png");
    private static final int STAR_COUNT = 260;

    public LunarDimensionEffects() {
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
        renderDarkSkyBox(builder, poseStack.last().pose());
        renderStars(builder, poseStack, projectionMatrix);
        renderEarthMarker(builder, poseStack, level, partialTick);

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        setupFog.run();
        return true;
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        return new Vec3(0.006D, 0.009D, 0.018D);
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

    private static void renderDarkSkyBox(BufferBuilder builder, Matrix4f matrix) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        int deepSpace = 0xFF01030A;
        horizontalFace(builder, matrix, 100.0F, deepSpace);
        horizontalFace(builder, matrix, -100.0F, deepSpace);
        verticalFaceX(builder, matrix, -100.0F, deepSpace);
        verticalFaceX(builder, matrix, 100.0F, deepSpace);
        verticalFaceZ(builder, matrix, -100.0F, deepSpace);
        verticalFaceZ(builder, matrix, 100.0F, deepSpace);

        BufferUploader.drawWithShader(builder.end());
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

    private static void renderStars(BufferBuilder builder, PoseStack poseStack, Matrix4f projectionMatrix) {
        RandomSource random = RandomSource.create(741926L);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);

        Matrix4f matrix = poseStack.last().pose();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < STAR_COUNT; i++) {
            double x = random.nextDouble() * 2.0D - 1.0D;
            double y = random.nextDouble() * 2.0D - 0.35D;
            double z = random.nextDouble() * 2.0D - 1.0D;
            double length = Math.sqrt(x * x + y * y + z * z);
            if (length < 0.01D) {
                continue;
            }
            x /= length;
            y /= length;
            z /= length;
            float cx = (float) (x * 96.0D);
            float cy = (float) (y * 96.0D);
            float cz = (float) (z * 96.0D);
            float size = random.nextFloat() < 0.12F ? 0.55F : 0.28F;
            int color = random.nextFloat() < 0.18F ? 0xCC9FC9FF : 0xDDECF6FF;
            builder.vertex(matrix, cx - size, cy, cz - size).color(color).endVertex();
            builder.vertex(matrix, cx + size, cy, cz - size).color(color).endVertex();
            builder.vertex(matrix, cx + size, cy, cz + size).color(color).endVertex();
            builder.vertex(matrix, cx - size, cy, cz + size).color(color).endVertex();
        }
        BufferUploader.drawWithShader(builder.end());
        RenderSystem.defaultBlendFunc();
    }

    private static void renderEarthMarker(BufferBuilder builder, PoseStack poseStack, ClientLevel level, float partialTick) {
        float size = 28.0F;
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(level.getTimeOfDay(partialTick) * 360.0F));

        Matrix4f matrix = poseStack.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, EARTH);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.vertex(matrix, -size, -100.0F, size).uv(1.0F, 1.0F).endVertex();
        builder.vertex(matrix, size, -100.0F, size).uv(0.0F, 1.0F).endVertex();
        builder.vertex(matrix, size, -100.0F, -size).uv(0.0F, 0.0F).endVertex();
        builder.vertex(matrix, -size, -100.0F, -size).uv(1.0F, 0.0F).endVertex();
        BufferUploader.drawWithShader(builder.end());
        poseStack.popPose();
    }
}
