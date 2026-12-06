package com.halfsword.ultratech.client.renderer;

import com.halfsword.ultratech.entity.EasterEggCreatureEntity;
import com.halfsword.ultratech.registry.ModEntityTypes;
import com.halfsword.ultratech.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@SuppressWarnings({"deprecation", "removal"})

public final class EasterEggCreatureRenderer extends EntityRenderer<EasterEggCreatureEntity> {
    private final net.minecraft.client.renderer.entity.ItemRenderer itemRenderer;

    public EasterEggCreatureRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        shadowRadius = 0.25F;
    }

    @Override
    public void render(EasterEggCreatureEntity entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.28D, 0.0D);
        poseStack.scale(0.72F, 0.72F, 0.72F);
        itemRenderer.renderStatic(displayStack(entity), ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY,
                poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
    }

    private static ItemStack displayStack(EasterEggCreatureEntity entity) {
        if (entity.getType() == ModEntityTypes.GEAR_MOUSE.get()) {
            return new ItemStack(ModItems.BASIC_GEAR.get());
        }
        if (entity.getType() == ModEntityTypes.INDUSTRIAL_CAT.get()) {
            return new ItemStack(ModItems.CAT_ORE.get());
        }
        return new ItemStack(ModItems.VOID_POTATO.get());
    }

    @Override
    public ResourceLocation getTextureLocation(EasterEggCreatureEntity entity) {
        return net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;
    }
}
