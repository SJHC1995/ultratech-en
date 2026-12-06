package com.halfsword.ultratech.block;

import com.halfsword.ultratech.item.WrenchItem;

import com.halfsword.ultratech.blockentity.StageMachineBlockEntity;
import com.halfsword.ultratech.blockentity.MaintainableMachine;
import com.halfsword.ultratech.blockentity.AbstractMachineBlockEntity;
import com.halfsword.ultratech.blockentity.AbstractElectricMachineBlockEntity;
import com.halfsword.ultratech.blockentity.AcSubstationTowerBlockEntity;
import com.halfsword.ultratech.blockentity.AntimatterCollectorBlockEntity;
import com.halfsword.ultratech.blockentity.BreederReactorBlockEntity;
import com.halfsword.ultratech.blockentity.CasimirExtractorBlockEntity;
import com.halfsword.ultratech.blockentity.CosmicGateBlockEntity;
import com.halfsword.ultratech.blockentity.DegenerateMatterGeneratorBlockEntity;
import com.halfsword.ultratech.blockentity.DcConverterStationBlockEntity;
import com.halfsword.ultratech.blockentity.FissionReactorBlockEntity;
import com.halfsword.ultratech.blockentity.GasTurbineBlockEntity;
import com.halfsword.ultratech.blockentity.GenesisCoreBlockEntity;
import com.halfsword.ultratech.blockentity.DeuteriumFusionReactorBlockEntity;
import com.halfsword.ultratech.blockentity.HeliumFusionReactorBlockEntity;
import com.halfsword.ultratech.blockentity.LaserFusionChamberBlockEntity;
import com.halfsword.ultratech.blockentity.MoltenSaltReactorBlockEntity;
import com.halfsword.ultratech.blockentity.MuonGeneratorBlockEntity;
import com.halfsword.ultratech.blockentity.NihilityEngineBlockEntity;
import com.halfsword.ultratech.blockentity.PistonCombustionEngineBlockEntity;
import com.halfsword.ultratech.blockentity.PhotovoltaicMatrixBlockEntity;
import com.halfsword.ultratech.blockentity.ProtonAcceleratorBlockEntity;
import com.halfsword.ultratech.blockentity.SolarThermalCollectorBlockEntity;
import com.halfsword.ultratech.blockentity.SingularityGeneratorBlockEntity;
import com.halfsword.ultratech.blockentity.StirlingEngineBlockEntity;
import com.halfsword.ultratech.blockentity.SteamTurbineBlockEntity;
import com.halfsword.ultratech.blockentity.StrangeMatterCompressorBlockEntity;
import com.halfsword.ultratech.blockentity.ThermoelectricGeneratorBlockEntity;
import com.halfsword.ultratech.blockentity.TokamakRingBlockEntity;
import com.halfsword.ultratech.blockentity.TurboCombustionEngineBlockEntity;
import com.halfsword.ultratech.blockentity.VoidEnergySiphonBlockEntity;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.content.SteamTurbineTier;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.util.FluidContainerTransferHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class StageMachineBlock extends BaseEntityBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final StageMachine machine;

    public StageMachineBlock(Properties properties, StageMachine machine) {
        super(properties);
        this.machine = machine;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public StageMachine machine() {
        return machine;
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

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (machine.id()) {
            case "steam_turbine" -> new SteamTurbineBlockEntity(pos, state, SteamTurbineTier.STAGE_L3);
            case "stirling_engine" -> new StirlingEngineBlockEntity(pos, state);
            case "piston_combustion_engine" -> new PistonCombustionEngineBlockEntity(pos, state);
            case "turbo_combustion_engine" -> new TurboCombustionEngineBlockEntity(pos, state);
            case "gas_turbine" -> new GasTurbineBlockEntity(pos, state);
            case "thermoelectric_generator" -> new ThermoelectricGeneratorBlockEntity(pos, state);
            case "dc_converter_station" -> new DcConverterStationBlockEntity(pos, state);
            case "ac_substation_tower" -> new AcSubstationTowerBlockEntity(pos, state);
            case "photovoltaic_matrix" -> new PhotovoltaicMatrixBlockEntity(pos, state);
            case "solar_thermal_collector" -> new SolarThermalCollectorBlockEntity(pos, state);
            case "fission_reactor" -> new FissionReactorBlockEntity(pos, state);
            case "breeder_reactor" -> new BreederReactorBlockEntity(pos, state);
            case "molten_salt_reactor" -> new MoltenSaltReactorBlockEntity(pos, state);
            case "deuterium_fusion_reactor" -> new DeuteriumFusionReactorBlockEntity(pos, state);
            case "helium_fusion_reactor" -> new HeliumFusionReactorBlockEntity(pos, state);
            case "proton_accelerator" -> new ProtonAcceleratorBlockEntity(pos, state);
            case "tokamak_ring" -> new TokamakRingBlockEntity(pos, state);
            case "laser_fusion_chamber" -> new LaserFusionChamberBlockEntity(pos, state);
            case "muon_generator" -> new MuonGeneratorBlockEntity(pos, state);
            case "strange_matter_compressor" -> new StrangeMatterCompressorBlockEntity(pos, state);
            case "degenerate_matter_generator" -> new DegenerateMatterGeneratorBlockEntity(pos, state);
            case "antimatter_collector" -> new AntimatterCollectorBlockEntity(pos, state);
            case "casimir_extractor" -> new CasimirExtractorBlockEntity(pos, state);
            case "singularity_generator" -> new SingularityGeneratorBlockEntity(pos, state);
            case "void_energy_siphon" -> new VoidEnergySiphonBlockEntity(pos, state);
            case "cosmic_gate" -> new CosmicGateBlockEntity(pos, state);
            case "nihility_engine" -> new NihilityEngineBlockEntity(pos, state);
            case "genesis_core" -> new GenesisCoreBlockEntity(pos, state);
            default -> new StageMachineBlockEntity(pos, state, machine);
        };
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof SteamTurbineBlockEntity turbine) {
                SteamTurbineBlockEntity.serverTick(tickLevel, tickPos, tickState, turbine);
            } else if (blockEntity instanceof AbstractElectricMachineBlockEntity machine) {
                AbstractElectricMachineBlockEntity.serverTick(tickLevel, tickPos, tickState, machine);
            } else if (blockEntity instanceof AbstractMachineBlockEntity machine) {
                AbstractMachineBlockEntity.serverTick(tickLevel, tickPos, tickState, machine);
            } else if (blockEntity instanceof StageMachineBlockEntity machine) {
                StageMachineBlockEntity.serverTick(tickLevel, tickPos, tickState, machine);
            }
        };
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!level.isClientSide && FluidContainerTransferHelper.isFluidContainer(player.getItemInHand(hand)) && blockEntity != null) {
            boolean transferred = blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, hit.getDirection())
                    .map(handler -> FluidContainerTransferHelper.transferHeldItem(player, hand, handler))
                    .orElse(false);
            if (transferred) {
                blockEntity.setChanged();
                return InteractionResult.CONSUME;
            }
        }
        if (!level.isClientSide && WrenchItem.isMaintenanceWrench(player.getItemInHand(hand)) && blockEntity instanceof MaintainableMachine maintainable) {
            return maintainable.repairWithWrench(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            if (blockEntity instanceof StageMachineBlockEntity machineBlockEntity && player instanceof ServerPlayer serverPlayer) {
                if (blockEntity instanceof GenesisCoreBlockEntity genesisCore) {
                    genesisCore.authorize(serverPlayer);
                }
                NetworkHooks.openScreen(serverPlayer, machineBlockEntity, pos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

