package com.halfsword.ultratech.client.gecko;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

public final class AssemblyClusterSceneRenderer {
    private static final AssemblyClusterSceneAnimatable SCENE = new AssemblyClusterSceneAnimatable();
    private static final GeoObjectRenderer<AssemblyClusterSceneAnimatable> RENDERER =
            new GeoObjectRenderer<>(new AssemblyClusterSceneModel()).withScale(1.0F);

    private AssemblyClusterSceneRenderer() {
    }

    public static void render(GuiGraphics graphics, int x, int y, int width, int height, float partialTick,
                              int body, int progress, int robotCount, boolean accelerated) {
        long gameTime = net.minecraft.client.Minecraft.getInstance().level == null
                ? System.currentTimeMillis() / 50L
                : net.minecraft.client.Minecraft.getInstance().level.getGameTime();
        double tick = gameTime + partialTick;
        SCENE.update(tick, body, progress, robotCount, accelerated);

        graphics.flush();
        graphics.enableScissor(x, y, x + width, y + height);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + width * 0.52D, y + height * 0.52D, 160.0D);
        pose.mulPose(Axis.XP.rotationDegrees(25.0F));
        pose.mulPose(Axis.YP.rotationDegrees((float) (tick * 0.7D + body * 16.0D)));
        pose.mulPose(Axis.ZP.rotationDegrees(-4.0F));
        float scale = Math.max(13.0F, Math.min(21.0F, width / 21.0F));
        pose.scale(scale, -scale, scale);
        RENDERER.render(pose, SCENE, graphics.bufferSource(), null, null, LightTexture.FULL_BRIGHT);
        pose.popPose();

        graphics.flush();
        RenderSystem.disableDepthTest();
        graphics.disableScissor();
    }
}
