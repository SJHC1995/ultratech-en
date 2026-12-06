package com.halfsword.ultratech.event;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import com.halfsword.ultratech.content.IndustrialRoute;
import com.halfsword.ultratech.content.RouteVariant;
import com.halfsword.ultratech.content.CoreFacilityProfile;
import com.halfsword.ultratech.content.ProgressionMilestone;
import com.halfsword.ultratech.item.TechTooltip;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Adds non-invasive chain navigation to all materials participating in a
 * cross-system handoff. Existing item-specific technical tooltips stay intact.
 */
@Mod.EventBusSubscriber(modid = UltraTech.MODID)
@SuppressWarnings({"deprecation", "removal"})
public final class IndustrialIntegrationTooltipEvents {
    private IndustrialIntegrationTooltipEvents() {
    }

    @SubscribeEvent
    public static void addIndustrialLinkTooltip(ItemTooltipEvent event) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        java.util.List<IndustrialIntegrationLink.Link> matches = new java.util.ArrayList<>(
                IndustrialIntegrationLink.forEndpoint(itemId, false));

        if (itemId.getNamespace().equals(UltraTech.MODID) && itemId.getPath().endsWith("_bucket")) {
            String fluidPath = itemId.getPath().substring(0, itemId.getPath().length() - "_bucket".length());
            matches.addAll(IndustrialIntegrationLink.forEndpoint(UltraTech.id(fluidPath), true));
        }

        matches.stream().distinct().limit(2).forEach(link ->
                TechTooltip.info(event.getToolTip(), "tooltip.ultratech.industrial_link",
                        net.minecraft.network.chat.Component.translatable(link.sourceKey()),
                        net.minecraft.network.chat.Component.translatable(link.destinationKey())));
        matches.stream().distinct()
                .map(link -> ProgressionMilestone.forStage(link.unlockStage()))
                .distinct()
                .limit(1)
                .forEach(milestone -> TechTooltip.note(event.getToolTip(),
                        "tooltip.ultratech.progression_milestone",
                        net.minecraft.network.chat.Component.translatable(
                                "progression.ultratech.milestone." + milestone.id() + ".capability")));
        matches.stream().distinct()
                .map(IndustrialIntegrationLink.Link::id)
                .map(IndustrialRoute::forIntegrationLink)
                .flatMap(java.util.Optional::stream)
                .flatMap(route -> RouteVariant.forRoute(route.id()).stream())
                .distinct()
                .limit(2)
                .forEach(variant -> TechTooltip.note(event.getToolTip(), "tooltip.ultratech.route_variant",
                        net.minecraft.network.chat.Component.translatable("route_variant.ultratech." + variant.id())));
        matches.stream().distinct()
                .map(IndustrialIntegrationLink.Link::id)
                .map(IndustrialRoute::forIntegrationLink)
                .flatMap(java.util.Optional::stream)
                .distinct()
                .limit(1)
                .forEach(route -> {
                    TechTooltip.note(event.getToolTip(), "tooltip.ultratech.route_fallback",
                            net.minecraft.network.chat.Component.translatable(route.fallbackKey()));
                    TechTooltip.note(event.getToolTip(), "tooltip.ultratech.route_recovery",
                            net.minecraft.network.chat.Component.translatable(route.recoveryKey()));
                });
        matches.stream().distinct()
                .mapToInt(IndustrialIntegrationLink.Link::unlockStage)
                .max()
                .ifPresent(stage -> {
                    CoreFacilityProfile facility = CoreFacilityProfile.forStage(stage);
                    TechTooltip.note(event.getToolTip(), "tooltip.ultratech.core_facility",
                            net.minecraft.network.chat.Component.translatable(facility.translationKey()));
                    TechTooltip.note(event.getToolTip(), "tooltip.ultratech.core_facility.role",
                            net.minecraft.network.chat.Component.translatable(facility.primaryRoleKey()));
                });
    }
}
