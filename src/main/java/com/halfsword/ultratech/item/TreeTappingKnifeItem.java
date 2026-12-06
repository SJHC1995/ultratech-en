package com.halfsword.ultratech.item;

import com.halfsword.ultratech.blockentity.IndustrialProcessMachineBlockEntity;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;

/**
 * Shared implementation for the tree industries' intentionally different tapping tools.
 * The plantation keeps harvested fluids/items in its normal industrial output inventory.
 */
public class TreeTappingKnifeItem extends Item {
    private final String plantationId;
    private final String fluidId;
    private final String itemId;
    private final int minimumYield;
    private final int maximumYield;
    private final int recoveryTicks;

    public TreeTappingKnifeItem(Properties properties, String plantationId, String fluidId, String itemId,
                                int minimumYield, int maximumYield, int recoveryTicks) {
        super(properties);
        this.plantationId = plantationId;
        this.fluidId = fluidId;
        this.itemId = itemId;
        this.minimumYield = minimumYield;
        this.maximumYield = maximumYield;
        this.recoveryTicks = recoveryTicks;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof IndustrialProcessMachineBlockEntity machine)) {
            return InteractionResult.PASS;
        }

        if (level instanceof ServerLevel serverLevel) {
            int amount = minimumYield + serverLevel.random.nextInt(maximumYield - minimumYield + 1);
            Fluid fluid = fluidId == null ? null : ModFluids.FLUID_SETS.get(fluidId).source.get();
            ItemStack item = itemId == null ? ItemStack.EMPTY
                    : new ItemStack(ModItems.EUCOMMIA_TREE_ITEMS.get(itemId).get(), amount);
            if (!machine.harvestTreeResource(plantationId, fluid, item, amount, recoveryTicks, context.getPlayer())) {
                return InteractionResult.FAIL;
            }
            level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 0.65F, 1.15F);
            damageKnife(context);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void damageKnife(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null) {
            context.getItemInHand().hurtAndBreak(1, player,
                    broken -> broken.broadcastBreakEvent(context.getHand()));
        }
    }
}
