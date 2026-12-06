package com.halfsword.ultratech.event;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.IndustrialArchiveCatalog;
import com.halfsword.ultratech.content.UltraResearchCatalog;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Client-only Nova Engineering tooltip layout for catalogued machines. */
@Mod.EventBusSubscriber(modid = UltraTech.MODID, value = Dist.CLIENT)
@SuppressWarnings({"deprecation", "removal"})
public final class NovaMachineTooltipEvents {
    private NovaMachineTooltipEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void formatMachineTooltip(ItemTooltipEvent event) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        IndustrialArchiveCatalog.Entry archiveEntry = IndustrialArchiveCatalog.forItem(itemId).orElse(null);
        UltraResearchCatalog.forItem(itemId).ifPresentOrElse(profile -> {
            List<Component> lines = event.getToolTip();
            if (lines.isEmpty()) {
                return;
            }
            Component title = lines.get(0);
            lines.set(0, Component.empty().append(title)
                    .append(Component.literal(" [L" + profile.stage() + "]").withStyle(ChatFormatting.LIGHT_PURPLE)));
            lines.subList(1, lines.size()).clear();
            lines.add(Component.translatable(profile.descriptionKey()).withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("--------------------------------").withStyle(ChatFormatting.DARK_GRAY));
            lines.add(Component.translatable(profile.inputKey()).withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable(profile.outputKey()).withStyle(ChatFormatting.GREEN));
            lines.add(Component.translatable(profile.rateKey()).withStyle(ChatFormatting.AQUA));
            if (profile.hazardous()) {
                lines.add(Component.translatable(profile.riskKey()).withStyle(ChatFormatting.RED));
            }
            lines.add(Component.literal("--------------------------------").withStyle(ChatFormatting.DARK_GRAY));
            if (Screen.hasAltDown()) {
                lines.add(Component.translatable("tooltip.ultratech.nova.compute",
                        UltraResearchCatalog.computeDisplay(profile.minimumComputePerTick())).withStyle(ChatFormatting.AQUA));
                lines.add(Component.translatable(profile.recommendationKey()).withStyle(ChatFormatting.YELLOW));
                lines.add(Component.translatable(profile.alternativeKey()).withStyle(ChatFormatting.DARK_GRAY));
                appendArchiveDetails(lines, archiveEntry);
            } else {
                lines.add(Component.translatable("tooltip.ultratech.nova.alt_details").withStyle(ChatFormatting.DARK_GRAY));
                if (archiveEntry != null && archiveEntry.hasDossier()) {
                    lines.add(Component.literal("<" + archiveEntry.headline() + ">")
                            .withStyle(ChatFormatting.DARK_AQUA).withStyle(ChatFormatting.ITALIC));
                } else {
                    lines.add(Component.translatable(profile.quoteKey()).withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC));
                }
            }
        }, () -> appendGeneralArchiveTooltip(event.getToolTip(), archiveEntry));
    }

    private static void appendGeneralArchiveTooltip(List<Component> lines, IndustrialArchiveCatalog.Entry entry) {
        if (entry == null || lines.isEmpty()) {
            return;
        }
        lines.add(Component.literal("--------------------------------").withStyle(ChatFormatting.DARK_GRAY));
        String heading = entry.hasDossier()
                ? entry.dossierLabel() + "  /  " + entry.headline()
                : "Industrial Archive  /  " + entry.title();
        lines.add(Component.literal(heading).withStyle(ChatFormatting.DARK_AQUA));
        if (Screen.hasAltDown()) {
            appendArchiveDetails(lines, entry);
        } else {
            lines.add(Component.translatable("tooltip.ultratech.nova.alt_details").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static void appendArchiveDetails(List<Component> lines, IndustrialArchiveCatalog.Entry entry) {
        if (entry == null) {
            return;
        }
        if (!entry.scale().isBlank()) {
            lines.add(Component.literal("Construction scale: " + entry.scale()).withStyle(ChatFormatting.AQUA));
        }
        if (!entry.body().isBlank()) {
            lines.add(Component.literal(entry.body()).withStyle(ChatFormatting.GRAY));
        }
    }
}
