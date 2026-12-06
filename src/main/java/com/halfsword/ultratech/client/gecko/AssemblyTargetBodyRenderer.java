package com.halfsword.ultratech.client.gecko;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

public final class AssemblyTargetBodyRenderer {
    private static final AssemblyTargetBodyAnimatable BODY = new AssemblyTargetBodyAnimatable();
    private static final GeoObjectRenderer<AssemblyTargetBodyAnimatable> RENDERER =
            new GeoObjectRenderer<>(new AssemblyTargetBodyModel()).withScale(1.0F);

    private AssemblyTargetBodyRenderer() {
    }

    public static void render(GuiGraphics graphics, int x, int y, int width, int height, float partialTick,
                              int body, int progress) {
        Minecraft minecraft = Minecraft.getInstance();
        long gameTime = minecraft.level == null ? System.currentTimeMillis() / 50L : minecraft.level.getGameTime();
        double tick = gameTime + partialTick;
        BODY.update(tick, body, progress);

        graphics.flush();
        graphics.enableScissor(x, y, x + width, y + height);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + width * 0.50D, y + height * 0.52D, 150.0D);
        pose.mulPose(Axis.XP.rotationDegrees(22.0F));
        pose.mulPose(Axis.YP.rotationDegrees((float) (tick * (1.55D + body * 0.12D) + body * 27.0D)));
        pose.mulPose(Axis.ZP.rotationDegrees((float) Math.sin(tick / 36.0D + body) * 5.0F));
        float scale = Math.max(12.0F, Math.min(19.0F, width / 7.5F));
        pose.scale(scale, -scale, scale);
        RENDERER.render(pose, BODY, graphics.bufferSource(), null, null, LightTexture.FULL_BRIGHT);
        pose.popPose();

        graphics.flush();
        RenderSystem.disableDepthTest();
        graphics.disableScissor();
    }
}
