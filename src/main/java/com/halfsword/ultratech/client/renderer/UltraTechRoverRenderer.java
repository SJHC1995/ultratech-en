package com.halfsword.ultratech.client.renderer;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.entity.UltraTechRoverEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@SuppressWarnings({"deprecation", "removal"})

public class UltraTechRoverRenderer extends EntityRenderer<UltraTechRoverEntity> {
    private static final ResourceLocation TEXTURE = UltraTech.id("textures/entity/planetary_rover.png");

    public UltraTechRoverRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.9F;
    }

    @Override
    public void render(UltraTechRoverEntity rover, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.translate(0.0D, 0.18D, 0.0D);

        renderCuboid(poseStack, bufferSource, packedLight, Blocks.DEEPSLATE.defaultBlockState(), -0.92F, 0.22F, -0.52F, 1.84F, 0.24F, 1.04F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.IRON_BLOCK.defaultBlockState(), -0.72F, 0.46F, -0.42F, 1.44F, 0.34F, 0.84F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), -0.44F, 0.80F, -0.34F, 0.88F, 0.36F, 0.68F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.CYAN_STAINED_GLASS.defaultBlockState(), -0.32F, 1.02F, -0.38F, 0.64F, 0.18F, 0.04F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.CYAN_STAINED_GLASS.defaultBlockState(), -0.32F, 1.02F, 0.34F, 0.64F, 0.18F, 0.04F);

        float wheelAngle = rover.wheelSpin(partialTick) * 28.0F;
        renderWheel(poseStack, bufferSource, packedLight, -0.72F, 0.1F, -0.55F, wheelAngle);
        renderWheel(poseStack, bufferSource, packedLight, 0.72F, 0.1F, -0.55F, wheelAngle);
        renderWheel(poseStack, bufferSource, packedLight, -0.72F, 0.1F, 0.55F, wheelAngle);
        renderWheel(poseStack, bufferSource, packedLight, 0.72F, 0.1F, 0.55F, wheelAngle);

        renderCuboid(poseStack, bufferSource, packedLight, Blocks.CUT_COPPER.defaultBlockState(), -0.1F, 1.16F, -0.1F, 0.2F, 0.32F, 0.2F);
        poseStack.pushPose();
        poseStack.translate(0.0D, 1.48D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees((rover.tickCount + partialTick) * 5.0F));
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.DAYLIGHT_DETECTOR.defaultBlockState(), -0.42F, 0.0F, -0.08F, 0.84F, 0.08F, 0.16F);
        poseStack.popPose();

        poseStack.popPose();
        super.render(rover, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(UltraTechRoverEntity entity) {
        return TEXTURE;
    }

    private static void renderWheel(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                    float x, float y, float z, float angle) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(Axis.XP.rotationDegrees(angle));
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.BLACK_CONCRETE.defaultBlockState(), -0.18F, -0.18F, -0.08F, 0.36F, 0.36F, 0.16F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.IRON_BLOCK.defaultBlockState(), -0.07F, -0.07F, -0.09F, 0.14F, 0.14F, 0.18F);
        poseStack.popPose();
    }

    private static void renderCuboid(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                     BlockState state, float x, float y, float z, float sx, float sy, float sz) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.scale(sx, sy, sz);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
