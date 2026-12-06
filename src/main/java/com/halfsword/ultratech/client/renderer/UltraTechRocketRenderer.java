package com.halfsword.ultratech.client.renderer;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.entity.UltraTechRocketEntity;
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

public class UltraTechRocketRenderer extends EntityRenderer<UltraTechRocketEntity> {
    private static final ResourceLocation TEXTURE = UltraTech.id("textures/entity/ultratech_rocket.png");

    public UltraTechRocketRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.7F;
    }

    @Override
    public void render(UltraTechRocketEntity rocket, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.translate(0.0D, 0.03D, 0.0D);

        renderCuboid(poseStack, bufferSource, packedLight, Blocks.IRON_BLOCK.defaultBlockState(), -0.42F, 0.15F, -0.42F, 0.84F, 0.24F, 0.84F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.WHITE_CONCRETE.defaultBlockState(), -0.34F, 0.38F, -0.34F, 0.68F, 2.45F, 0.68F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), -0.29F, 2.83F, -0.29F, 0.58F, 0.48F, 0.58F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.RED_CONCRETE.defaultBlockState(), -0.22F, 3.31F, -0.22F, 0.44F, 0.52F, 0.44F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.RED_CONCRETE.defaultBlockState(), -0.13F, 3.83F, -0.13F, 0.26F, 0.34F, 0.26F);

        renderCuboid(poseStack, bufferSource, packedLight, Blocks.CYAN_STAINED_GLASS.defaultBlockState(), -0.35F, 2.12F, -0.08F, 0.04F, 0.34F, 0.16F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.CYAN_STAINED_GLASS.defaultBlockState(), 0.31F, 2.12F, -0.08F, 0.04F, 0.34F, 0.16F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.CYAN_STAINED_GLASS.defaultBlockState(), -0.08F, 2.12F, -0.35F, 0.16F, 0.34F, 0.04F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.CYAN_STAINED_GLASS.defaultBlockState(), -0.08F, 2.12F, 0.31F, 0.16F, 0.34F, 0.04F);

        renderCuboid(poseStack, bufferSource, packedLight, Blocks.RED_CONCRETE.defaultBlockState(), -0.62F, 0.26F, -0.08F, 0.24F, 0.7F, 0.16F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.RED_CONCRETE.defaultBlockState(), 0.38F, 0.26F, -0.08F, 0.24F, 0.7F, 0.16F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.RED_CONCRETE.defaultBlockState(), -0.08F, 0.26F, -0.62F, 0.16F, 0.7F, 0.24F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.RED_CONCRETE.defaultBlockState(), -0.08F, 0.26F, 0.38F, 0.16F, 0.7F, 0.24F);

        renderCuboid(poseStack, bufferSource, packedLight, Blocks.DEEPSLATE.defaultBlockState(), -0.24F, -0.08F, -0.24F, 0.48F, 0.22F, 0.48F);
        if (rocket.engineGlow(partialTick) > 0.05F) {
            renderCuboid(poseStack, bufferSource, packedLight, Blocks.ORANGE_STAINED_GLASS.defaultBlockState(), -0.18F, -0.42F, -0.18F, 0.36F, 0.34F, 0.36F);
        }
        poseStack.popPose();
        super.render(rocket, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(UltraTechRocketEntity entity) {
        return TEXTURE;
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
