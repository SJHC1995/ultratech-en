package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.WirelessPowerBlockEntity;
import com.halfsword.ultratech.content.WirelessPowerComponent;
import com.halfsword.ultratech.item.IdentityCardItem;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.EntityBlock;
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

@SuppressWarnings({"deprecation", "removal"})

public class WirelessPowerBlock extends BaseEntityBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final WirelessPowerComponent component;

    public WirelessPowerBlock(Properties properties, WirelessPowerComponent component) {
        super(properties);
        this.component = component;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public WirelessPowerComponent component() { return component; }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WirelessPowerBlockEntity(pos, state, component);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof WirelessPowerBlockEntity wireless) {
            wireless.setOwner(serverPlayer);
        }
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.WIRELESS_POWER.get(), WirelessPowerBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof WirelessPowerBlockEntity wireless)) return InteractionResult.PASS;
        if (!level.isClientSide && !wireless.canConfigure(player)) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "container.isLocked", wireless.getDisplayName()), true);
            return InteractionResult.FAIL;
        }
        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide && held.getItem() instanceof IdentityCardItem && component == WirelessPowerComponent.HUB) {
            if (IdentityCardItem.isBound(held)) {
                if (!wireless.bindCard(player, held)) return InteractionResult.FAIL;
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.ultratech.wireless_hub.bound"), true);
                return InteractionResult.CONSUME;
            }
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, wireless, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return component == WirelessPowerComponent.CARD_READER;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof WirelessPowerBlockEntity wireless && wireless.hasCard() ? 15 : 0;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return component == WirelessPowerComponent.CARD_READER;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (component != WirelessPowerComponent.CARD_READER || !(level instanceof Level realLevel)) return 0;
        BlockEntity be = realLevel.getBlockEntity(pos);
        return be instanceof WirelessPowerBlockEntity wireless && wireless.hasCard() ? 15 : 0;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof WirelessPowerBlockEntity wireless) {
                wireless.removeNetworkRegistrations();
                wireless.dropContents();
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

}
