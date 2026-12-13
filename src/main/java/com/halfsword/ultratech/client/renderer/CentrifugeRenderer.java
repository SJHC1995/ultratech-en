package com.halfsword.ultratech.client.renderer;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.CentrifugeBlock;
import com.halfsword.ultratech.block.IndustrialProcessMachineBlock;
import com.halfsword.ultratech.blockentity.RadiologicalProcessMachineBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.RenderTypeHelper;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UltraTech.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CentrifugeRenderer implements BlockEntityRenderer<RadiologicalProcessMachineBlockEntity> {
    private static final ResourceLocation ROTOR = UltraTech.id("block/" + CentrifugeBlock.ROTOR);
    private final ModelBlockRenderer renderer;

    public CentrifugeRenderer(BlockEntityRendererProvider.Context context) {
        renderer = context.getBlockRenderDispatcher().getModelRenderer();
    }

    @SubscribeEvent
    public static void registerRotor(ModelEvent.RegisterAdditional event) {
        event.register(ROTOR);
    }

    @Override
    public boolean shouldRender(RadiologicalProcessMachineBlockEntity machine, Vec3 camera) {
        return machine.getBlockState().getBlock() instanceof CentrifugeBlock
                && BlockEntityRenderer.super.shouldRender(machine, camera);
    }

    @Override
    public void render(RadiologicalProcessMachineBlockEntity machine, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        var state = machine.getBlockState();
        if (!(state.getBlock() instanceof CentrifugeBlock)) return;
        var rotor = Minecraft.getInstance().getModelManager().getModel(ROTOR);
        var layer = RenderType.solid();
        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose(Axis.YP.rotationDegrees(machine.rotorAngle(partialTick)
                - state.getValue(IndustrialProcessMachineBlock.FACING).toYRot() - 180F));
        pose.translate(-.5, 0, -.5);
        renderer.renderModel(pose.last(), buffers.getBuffer(RenderTypeHelper.getEntityRenderType(layer, false)),
                state, rotor, 1, 1, 1, light, overlay, ModelData.EMPTY, layer);
        // Keep legacy single-block installations clear of any existing ceiling.
        var level = machine.getLevel();
        var upper = machine.getBlockPos().above();
        if (level != null && level.getBlockState(upper).is(ModBlocks.CENTRIFUGE_HEAD.get())) {
            pose.translate(0, .75, 0);
            renderer.renderModel(pose.last(), buffers.getBuffer(RenderTypeHelper.getEntityRenderType(layer, false)),
                    state, rotor, 1, 1, 1, net.minecraft.client.renderer.LevelRenderer.getLightColor(level, upper),
                    overlay, ModelData.EMPTY, layer);
        }
        pose.popPose();
    }
}
