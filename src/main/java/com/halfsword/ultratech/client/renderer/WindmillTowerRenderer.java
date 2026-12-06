package com.halfsword.ultratech.client.renderer;

import com.halfsword.ultratech.block.StageMachineBlock;
import com.halfsword.ultratech.blockentity.WindmillTowerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@SuppressWarnings({"deprecation", "removal"})

public class WindmillTowerRenderer implements BlockEntityRenderer<WindmillTowerBlockEntity> {
    public WindmillTowerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WindmillTowerBlockEntity windmill, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = windmill.getBlockState();
        Direction facing = state.hasProperty(StageMachineBlock.FACING) ? state.getValue(StageMachineBlock.FACING) : Direction.NORTH;
        Level level = windmill.getLevel();
        float angle = level != null ? -((level.getGameTime() + partialTick) * 2.2F) % 360.0F : 0.0F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 27.0D / 16.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(((int) facing.toYRot() + 180) % 360));
        poseStack.translate(0.0D, 0.0D, -13.0D / 16.0D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));

        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(i * 90.0F));
            renderCuboid(poseStack, bufferSource, packedLight, Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState(),
                    -0.08F, -0.055F, -0.075F, 1.76F, 0.11F, 0.15F);
            renderCuboid(poseStack, bufferSource, packedLight, Blocks.WHITE_WOOL.defaultBlockState(),
                    0.34F, -0.18F, -0.092F, 1.18F, 0.32F, 0.10F);
            renderCuboid(poseStack, bufferSource, packedLight, Blocks.LIGHT_GRAY_WOOL.defaultBlockState(),
                    0.68F, -0.42F, -0.088F, 0.78F, 0.26F, 0.095F);
            renderCuboid(poseStack, bufferSource, packedLight, Blocks.OAK_PLANKS.defaultBlockState(),
                    0.28F, -0.07F, -0.105F, 1.32F, 0.045F, 0.05F);
            renderCuboid(poseStack, bufferSource, packedLight, Blocks.OAK_PLANKS.defaultBlockState(),
                    0.28F, 0.045F, -0.105F, 1.32F, 0.045F, 0.05F);
            poseStack.popPose();
        }

        renderCuboid(poseStack, bufferSource, packedLight, Blocks.IRON_BLOCK.defaultBlockState(),
                -0.19F, -0.19F, -0.18F, 0.38F, 0.38F, 0.36F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState(),
                -0.10F, -0.10F, -0.34F, 0.20F, 0.20F, 0.70F);
        poseStack.popPose();
    }

    private static void renderCuboid(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, BlockState state,
                                     float x, float y, float z, float sx, float sy, float sz) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.scale(sx, sy, sz);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
