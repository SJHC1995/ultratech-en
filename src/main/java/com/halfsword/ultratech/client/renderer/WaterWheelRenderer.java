package com.halfsword.ultratech.client.renderer;

import com.halfsword.ultratech.block.WaterWheelBlock;
import com.halfsword.ultratech.blockentity.WaterWheelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@SuppressWarnings({"deprecation", "removal"})

public class WaterWheelRenderer implements BlockEntityRenderer<WaterWheelBlockEntity> {
    private static final float RIM_RADIUS = 2.04F;
    private static final float PADDLE_RADIUS = 2.34F;

    public WaterWheelRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WaterWheelBlockEntity wheel, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = wheel.getBlockState();
        Direction facing = state.hasProperty(WaterWheelBlock.FACING) ? state.getValue(WaterWheelBlock.FACING) : Direction.NORTH;
        float angle = wheel.getRenderAngle(partialTick);

        poseStack.pushPose();
        poseStack.translate(0.5D, 2.5D, 0.5D);
        if (facing.getAxis() == Direction.Axis.X) {
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        }
        if (facing == Direction.SOUTH || facing == Direction.WEST) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        }
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        renderWheel(poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    private static void renderWheel(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        BlockState rim = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        BlockState wetOak = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState spoke = Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState();
        BlockState hub = Blocks.STRIPPED_OAK_WOOD.defaultBlockState();
        BlockState metal = Blocks.IRON_BLOCK.defaultBlockState();

        for (float sideZ : new float[]{-0.43F, 0.25F}) {
            for (int i = 0; i < 16; i++) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.ZP.rotationDegrees(i * 22.5F));
                renderCuboid(poseStack, bufferSource, packedLight, rim,
                        RIM_RADIUS - 0.12F, -0.34F, sideZ, 0.24F, 0.68F, 0.18F);
                poseStack.popPose();
            }
        }

        for (int i = 0; i < 16; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(i * 22.5F));
            renderCuboid(poseStack, bufferSource, packedLight, wetOak,
                    PADDLE_RADIUS - 0.10F, -0.42F, -0.50F, 0.20F, 0.84F, 1.00F);
            poseStack.popPose();
        }

        for (int i = 0; i < 8; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(i * 45.0F));
            renderCuboid(poseStack, bufferSource, packedLight, spoke,
                    0.10F, -0.075F, -0.11F, 1.82F, 0.15F, 0.22F);
            poseStack.popPose();
        }

        renderCuboid(poseStack, bufferSource, packedLight, hub,
                -0.30F, -0.30F, -0.30F, 0.60F, 0.60F, 0.60F);
        renderCuboid(poseStack, bufferSource, packedLight, metal,
                -0.20F, -0.20F, -0.62F, 0.40F, 0.40F, 1.24F);
    }

    private static void renderCuboid(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, BlockState state,
                                     float x, float y, float z, float sx, float sy, float sz) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.scale(sx, sy, sz);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(WaterWheelBlockEntity blockEntity) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
