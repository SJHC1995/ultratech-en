package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.FusionAssemblyWorkbenchBlockEntity;
import com.halfsword.ultratech.content.FusionFacility;
import com.halfsword.ultratech.item.MultiblockAssemblyWrenchItem;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * L2-L8 assembly decks plus the terminal assembly structures are UltraTech controllers.  They use the verified
 * Extended Crafting frame block as their physical structure but never claim
 * to extend Extended Crafting's 9x9 table API.
 */
@SuppressWarnings({"deprecation", "removal"})
public final class FusionAssemblyWorkbenchBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final FusionFacility facility;

    public FusionAssemblyWorkbenchBlock(Properties properties, FusionFacility facility) {
        super(properties);
        if (facility.gridSize() < 4) {
            throw new IllegalArgumentException("Fusion assembly workbench requires a bounded assembly facility");
        }
        this.facility = facility;
        registerDefaultState(stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    public FusionFacility facility() {
        return facility;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof FusionAssemblyWorkbenchBlockEntity workbench) {
            if (player.getItemInHand(hand).getItem() instanceof MultiblockAssemblyWrenchItem) {
                workbench.attemptForm();
                return InteractionResult.CONSUME;
            }
            int unlockedStage = PlayerResearchSavedData.get(serverPlayer.server)
                    .getOrCreate(serverPlayer.getUUID()).unlockedStage();
            if (unlockedStage < facility.requiredStage()) {
                serverPlayer.displayClientMessage(Component.translatable(
                        "message.ultratech.fusion_workbench.stage_locked",
                        facility.requiredStage(), unlockedStage), true);
                return InteractionResult.CONSUME;
            }
            NetworkHooks.openScreen(serverPlayer, workbench, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FusionAssemblyWorkbenchBlockEntity(pos, state, facility);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide
                && placer instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof FusionAssemblyWorkbenchBlockEntity workbench) {
            workbench.bindResearchOwner(serverPlayer);
        }
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                              BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.FUSION_ASSEMBLY_WORKBENCH.get(),
                FusionAssemblyWorkbenchBlockEntity::serverTick);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock())
                && level.getBlockEntity(pos) instanceof FusionAssemblyWorkbenchBlockEntity workbench) {
            workbench.dropContents();
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.fusion_workbench.facility",
                facility.dimensions(), facility.requiredStage()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.fusion_workbench.structure")
                .withStyle(ChatFormatting.GRAY));
    }
}
