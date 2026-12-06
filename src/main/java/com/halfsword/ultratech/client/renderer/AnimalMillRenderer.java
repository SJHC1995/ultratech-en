package com.halfsword.ultratech.client.renderer;

import com.halfsword.ultratech.block.AnimalMillBlock;
import com.halfsword.ultratech.blockentity.AnimalMillBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.Optional;
import java.util.UUID;

@SuppressWarnings({"deprecation", "removal"})

public class AnimalMillRenderer implements BlockEntityRenderer<AnimalMillBlockEntity> {
    private static final float PIVOT_X = 10.5F / 16.0F;
    private static final float PIVOT_Y = 22.5F / 16.0F;
    private static final float PIVOT_Z = 10.5F / 16.0F;
    private static final float ROD_LENGTH = 1.08F;

    public AnimalMillRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(AnimalMillBlockEntity mill, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = mill.getBlockState();
        boolean active = state.hasProperty(AnimalMillBlock.ACTIVE) && state.getValue(AnimalMillBlock.ACTIVE);
        Direction facing = state.hasProperty(AnimalMillBlock.FACING) ? state.getValue(AnimalMillBlock.FACING) : Direction.NORTH;
        Level level = mill.getLevel();
        float baseYaw = ((int) facing.toYRot() + 180) % 360;
        float angle = yokeAngle(mill, level, active, partialTick, baseYaw);

        // Dynamic leather drive yoke. The static yoke was removed from the model, so this is the only horizontal pull rod.
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(baseYaw));
        poseStack.translate(-0.5D, 0.0D, -0.5D);
        poseStack.translate(PIVOT_X, PIVOT_Y, PIVOT_Z);
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));

        renderCuboid(poseStack, bufferSource, packedLight, Blocks.BROWN_TERRACOTTA.defaultBlockState(), -0.065F, -0.055F, 0.0F, 0.13F, 0.11F, ROD_LENGTH);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.IRON_BLOCK.defaultBlockState(), -0.095F, -0.085F, 0.92F, 0.19F, 0.17F, 0.08F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.PURPLE_CONCRETE.defaultBlockState(), -0.075F, -0.07F, 1.01F, 0.15F, 0.14F, 0.05F);
        renderCuboid(poseStack, bufferSource, packedLight, Blocks.DARK_OAK_FENCE.defaultBlockState(), -0.04F, -0.04F, -0.34F, 0.08F, 0.08F, 0.34F);
        poseStack.popPose();

        renderDynamicLeashes(mill, level, partialTick, poseStack, bufferSource, baseYaw, angle);
    }

    private static float yokeAngle(AnimalMillBlockEntity mill, Level level, boolean active, float partialTick, float baseYaw) {
        if (level == null) {
            return 0.0F;
        }
        if (active) {
            return ((level.getGameTime() + partialTick) * 3.0F) % 360.0F;
        }
        Optional<Entity> firstAnimal = firstBoundAnimal(mill, level);
        if (firstAnimal.isPresent()) {
            Entity entity = firstAnimal.get();
            double dx = entity.getX() - (mill.getBlockPos().getX() + 0.5D);
            double dz = entity.getZ() - (mill.getBlockPos().getZ() + 0.5D);
            return Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(dx, dz)) - baseYaw);
        }
        return 0.0F;
    }

    private static Optional<Entity> firstBoundAnimal(AnimalMillBlockEntity mill, Level level) {
        AABB area = new AABB(mill.getBlockPos()).inflate(8.0D);
        for (UUID uuid : mill.getBoundAnimalIds()) {
            for (Entity entity : level.getEntitiesOfClass(Entity.class, area, candidate -> candidate.getUUID().equals(uuid))) {
                return Optional.of(entity);
            }
        }
        return Optional.empty();
    }

    private static void renderDynamicLeashes(AnimalMillBlockEntity mill, Level level, float partialTick, PoseStack poseStack,
                                             MultiBufferSource bufferSource, float baseYaw, float angle) {
        if (level == null || mill.getBoundAnimalIds().isEmpty()) {
            return;
        }
        BlockPos pos = mill.getBlockPos();
        AABB area = new AABB(pos).inflate(8.0D);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        Matrix3f normal = pose.normal();
        int index = 0;
        for (UUID uuid : mill.getBoundAnimalIds()) {
            for (Entity entity : level.getEntitiesOfClass(Entity.class, area, candidate -> candidate.getUUID().equals(uuid))) {
                float[] anchor = trackingRodAnchor(baseYaw, angle, index);
                float startX = anchor[0];
                float startY = anchor[1];
                float startZ = anchor[2];
                float endX = (float) (Mth.lerp(partialTick, entity.xOld, entity.getX()) - pos.getX());
                float endY = (float) (Mth.lerp(partialTick, entity.yOld, entity.getY()) - pos.getY() + entity.getBbHeight() * 0.72F);
                float endZ = (float) (Mth.lerp(partialTick, entity.zOld, entity.getZ()) - pos.getZ());
                float sag = 0.08F + index * 0.02F;
                line(consumer, matrix, normal, startX, startY, startZ, (startX + endX) * 0.5F, Math.min(startY, endY) - sag, (startZ + endZ) * 0.5F);
                line(consumer, matrix, normal, (startX + endX) * 0.5F, Math.min(startY, endY) - sag, (startZ + endZ) * 0.5F, endX, endY, endZ);
                index++;
                break;
            }
        }
    }

    private static float[] trackingRodAnchor(float baseYaw, float angle, int index) {
        double baseRadians = Math.toRadians(baseYaw);
        double rodRadians = Math.toRadians(baseYaw + angle);
        double pivotOffsetX = PIVOT_X - 0.5D;
        double pivotOffsetZ = PIVOT_Z - 0.5D;
        float pivotX = (float) (0.5D + pivotOffsetX * Math.cos(baseRadians) + pivotOffsetZ * Math.sin(baseRadians));
        float pivotZ = (float) (0.5D + pivotOffsetZ * Math.cos(baseRadians) - pivotOffsetX * Math.sin(baseRadians));
        float sideOffset = index == 0 ? -0.055F : 0.055F;
        float forward = 1.045F;
        float startX = pivotX + (float) Math.sin(rodRadians) * forward + (float) Math.cos(rodRadians) * sideOffset;
        float startY = PIVOT_Y + 0.015F;
        float startZ = pivotZ + (float) Math.cos(rodRadians) * forward - (float) Math.sin(rodRadians) * sideOffset;
        return new float[]{startX, startY, startZ};
    }

    private static void line(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal, float x1, float y1, float z1, float x2, float y2, float z2) {
        consumer.vertex(matrix, x1, y1, z1).color(92, 55, 28, 255).normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix, x2, y2, z2).color(175, 116, 59, 255).normal(normal, 0.0F, 1.0F, 0.0F).endVertex();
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
