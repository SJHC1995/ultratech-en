package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.ResearchTerminalBlockEntity;
import com.halfsword.ultratech.content.ComputeTier;
import com.halfsword.ultratech.item.ResearchTerminalUpgradeModuleItem;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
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

@SuppressWarnings({"deprecation", "removal"})

public class ResearchTerminalBlock extends BaseEntityBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final ComputeTier tier;

    public ResearchTerminalBlock(Properties properties) {
        this(properties, ComputeTier.TIERS.get(0));
    }

    public ResearchTerminalBlock(Properties properties, ComputeTier tier) {
        super(properties);
        this.tier = tier;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public ComputeTier tier() {
        return tier;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ResearchTerminalBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.RESEARCH_TERMINAL.get(), ResearchTerminalBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof ResearchTerminalUpgradeModuleItem module) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                upgradeTerminal(state, level, pos, serverPlayer, held, module);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof ResearchTerminalBlockEntity terminal && player instanceof ServerPlayer serverPlayer) {
                NetworkHooks.openScreen(serverPlayer, terminal, pos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void upgradeTerminal(BlockState state, Level level, BlockPos pos, ServerPlayer player, ItemStack held, ResearchTerminalUpgradeModuleItem module) {
        int currentIndex = ComputeTier.indexOf(tier);
        int targetIndex = ComputeTier.indexOf(module.tier());
        if (targetIndex != currentIndex + 1) {
            player.displayClientMessage(Component.translatable(
                    "message.ultratech.research_terminal_upgrade.need_previous",
                    module.tier().zhName()).withStyle(ChatFormatting.YELLOW), true);
            return;
        }

        Block targetBlock = ModBlocks.RESEARCH_TERMINAL_BLOCKS.get(module.tier().id()).get();
        if (!(targetBlock instanceof ResearchTerminalBlock targetTerminal)) {
            return;
        }

        CompoundTag upgradeData = new CompoundTag();
        BlockEntity oldEntity = level.getBlockEntity(pos);
        if (oldEntity instanceof ResearchTerminalBlockEntity oldTerminal) {
            upgradeData = oldTerminal.createUpgradeData();
        }

        BlockState newState = targetTerminal.defaultBlockState().setValue(FACING, state.getValue(FACING));
        level.setBlock(pos, newState, 3);
        BlockEntity newEntity = level.getBlockEntity(pos);
        if (newEntity instanceof ResearchTerminalBlockEntity newTerminal) {
            newTerminal.applyUpgradeData(upgradeData);
        }

        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        player.displayClientMessage(Component.translatable(
                "message.ultratech.research_terminal_upgrade.success",
                Component.translatable("block.ultratech." + ModBlocks.RESEARCH_TERMINAL_BLOCKS.get(module.tier().id()).getId().getPath())),
                true);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !(newState.getBlock() instanceof ResearchTerminalBlock)) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof ResearchTerminalBlockEntity terminal) {
                terminal.dropContents();
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
