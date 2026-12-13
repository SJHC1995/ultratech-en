package com.halfsword.ultratech.item;

import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ConduitItem extends Item {
    private final ConduitKind kind;
    private final ConduitTier tier;

    public ConduitItem(Properties properties, ConduitKind kind, ConduitTier tier) {
        super(properties);
        this.kind = kind;
        this.tier = tier;
    }

    public ConduitKind kind() {
        return kind;
    }

    public ConduitTier tier() {
        return tier;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        InteractionResult bundleResult = tryAddToBundle(level, clickedPos, context);
        if (bundleResult != null) {
            return bundleResult;
        }
        BlockPlaceContext placeContext = new BlockPlaceContext(context);
        BlockPos placePos = level.getBlockState(clickedPos).canBeReplaced(placeContext) ? clickedPos : clickedPos.relative(context.getClickedFace());
        if (!level.getBlockState(placePos).canBeReplaced(placeContext)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            BlockState state = ModBlocks.CONDUIT_BUNDLE.get().defaultBlockState();
            level.setBlock(placePos, state, 3);
            if (level.getBlockEntity(placePos) instanceof ConduitBundleBlockEntity bundle) {
                bundle.addConduit(kind, tier);
            }
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private @Nullable InteractionResult tryAddToBundle(Level level, BlockPos pos, UseOnContext context) {
        if (!(level.getBlockEntity(pos) instanceof ConduitBundleBlockEntity bundle)) {
            return null;
        }
        if (!bundle.canAddConduit(kind)) {
            if (!level.isClientSide && context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("message.ultratech.conduit_bundle_full"), true);
            }
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            if (!bundle.addConduit(kind, tier)) {
                return InteractionResult.FAIL;
            }
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("message.ultratech.conduit_added",
                        Component.translatable("conduit_kind.ultratech." + kind.id())), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, tier.stage());
        TechTooltip.info(tooltip, "tooltip.ultratech.conduit.enderio_bundle");
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.transfer_rate", kind.rate(tier), kind.unit(), TechTooltip.ENERGY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.tier", Component.translatable("conduit_tier.ultratech." + tier.id()), "", TechTooltip.PRIMARY);
    }
}
