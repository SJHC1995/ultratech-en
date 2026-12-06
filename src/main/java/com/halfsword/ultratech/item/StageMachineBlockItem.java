package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.content.StageEnergyBudget;
import com.halfsword.ultratech.content.CoreFacilityProfile;
import com.halfsword.ultratech.UltraTech;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StageMachineBlockItem extends BlockItem {
    private final StageMachine machine;

    public StageMachineBlockItem(Block block, Properties properties, StageMachine machine) {
        super(block, properties);
        this.machine = machine;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, machine.stage());
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.power_system", Component.translatable(machine.powerSystemKey()), "", TechTooltip.PRIMARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.rated_output", machine.managedPowerRateText(), machine.powerRateUnit(), TechTooltip.ENERGY);
        if (machine.stage() <= 3) {
            TechTooltip.parameter(tooltip, "tooltip.ultratech.param.energy_buffer", "0", "SU", TechTooltip.SECONDARY);
            TechTooltip.parameter(tooltip, "tooltip.ultratech.param.realtime_output", Component.translatable("tooltip.ultratech.realtime_zero_buffer"), "", TechTooltip.INFO);
        } else {
            TechTooltip.parameter(tooltip, "tooltip.ultratech.param.energy_buffer", machine.managedEnergyCapacityText(), "FE", TechTooltip.SECONDARY);
        }
        StageEnergyBudget.PlayerFacingSupply supply = StageEnergyBudget.forStage(machine.stage())
                .playerFacingSupply(machine.stage());
        TechTooltip.info(tooltip, "tooltip.ultratech.energy_budget.recommended",
                supply.continuousRateDisplay(), Component.translatable(supply.unitKey()));
        TechTooltip.note(tooltip, "tooltip.ultratech.energy_budget.buffer",
                supply.bufferAmountDisplay(), Component.translatable(supply.unitKey()));
        CoreFacilityProfile facility = CoreFacilityProfile.forStage(machine.stage());
        TechTooltip.info(tooltip, "tooltip.ultratech.core_facility",
                Component.translatable(facility.translationKey()));
        TechTooltip.note(tooltip, "tooltip.ultratech.core_facility.controller",
                itemName(facility.representativeController()));
        TechTooltip.note(tooltip, "tooltip.ultratech.core_facility.role",
                Component.translatable(facility.primaryRoleKey()));
        TechTooltip.note(tooltip, "tooltip.ultratech.core_facility.legacy",
                itemName(facility.legacyComponentA()), itemName(facility.legacyComponentB()));
        TechTooltip.note(tooltip, "tooltip.ultratech.core_facility.bottleneck",
                Component.translatable(facility.bottleneckKey()));
        TechTooltip.note(tooltip, "tooltip.ultratech.core_facility.startup",
                Component.translatable(facility.startupKey()));
        TechTooltip.note(tooltip, "tooltip.ultratech.core_facility.operating",
                Component.translatable(facility.operatingConstraintKey()));
        TechTooltip.note(tooltip, "tooltip.ultratech.core_facility.benefit",
                Component.translatable(facility.secondaryBenefitKey()));
        TechTooltip.note(tooltip, "tooltip.ultratech.core_facility.recovery",
                Component.translatable(facility.recoveryKey()));
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.required_research", machine.requiredResearch(), "Research Data", TechTooltip.TIER);
        TechTooltip.parameter(tooltip, machine.primaryMetricKey(), machine.primaryMetricText(), machine.primaryMetricUnit(), TechTooltip.PRIMARY);
        TechTooltip.parameter(tooltip, machine.secondaryMetricKey(), machine.secondaryMetricText(), machine.secondaryMetricUnit(), TechTooltip.INFO);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.compute_requirement", machine.computeRequirement(), "FloPS", TechTooltip.TIER);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.model_size", machine.modelWidth() + "x" + machine.modelHeight() + "x" + machine.modelDepth(), "px", TechTooltip.INFO);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.symmetry", machine.symmetry(), "", TechTooltip.MUTED);
    }

    private static Component itemName(String id) {
        net.minecraft.world.item.Item item = ForgeRegistries.ITEMS.getValue(UltraTech.id(id));
        return item == null ? Component.literal(id.replace('_', ' ')) : new ItemStack(item).getHoverName();
    }
}
