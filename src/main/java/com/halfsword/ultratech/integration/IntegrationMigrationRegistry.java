package com.halfsword.ultratech.integration;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

import java.util.Map;
import java.util.Optional;

/**
 * Maps legacy UltraTech integration identifiers to Core equivalents. Unknown
 * data is never discarded: it becomes a sealed crate with original metadata.
 */
public final class IntegrationMigrationRegistry {
    private static final Map<ResourceLocation, ResourceLocation> CORE_REPLACEMENTS = Map.of(
            UltraTech.id("ae2_industrial_interface"), UltraTech.id("industrial_network_core"),
            UltraTech.id("draconic_energy_bridge"), UltraTech.id("controlled_energy_transformer"),
            UltraTech.id("avaritia_preform"), UltraTech.id("terminal_preform"));

    private IntegrationMigrationRegistry() {
    }

    public static Optional<ResourceLocation> replacementFor(ResourceLocation legacyId) {
        return Optional.ofNullable(CORE_REPLACEMENTS.get(legacyId));
    }

    public static ItemStack sealedRecoveryCrate(ResourceLocation originalId, CompoundTag originalTag, int count,
                                                String source) {
        ItemStack crate = new ItemStack(ModItems.SEALED_MIGRATION_RECOVERY_CRATE.get());
        CompoundTag tag = crate.getOrCreateTag();
        tag.putString("original_id", originalId.toString());
        tag.putInt("original_count", Math.max(1, count));
        tag.putString("source", source == null ? "" : source);
        if (originalTag != null && !originalTag.isEmpty()) {
            tag.put("original_nbt", originalTag.copy());
        }
        return crate;
    }

    @Mod.EventBusSubscriber(modid = UltraTech.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class LegacyMappings {
        private LegacyMappings() {
        }

        /**
         * Forge can remap renamed UltraTech IDs during load. External mod
         * namespace entries are intentionally not ignored here: when their
         * owner is absent Forge reports them before UltraTech can safely
         * deserialize their original NBT, so packs should migrate those stacks
         * into sealed recovery crates before removing the dependency.
         */
        @SubscribeEvent
        public static void onMissingMappings(MissingMappingsEvent event) {
            for (MissingMappingsEvent.Mapping<Item> mapping
                    : event.getMappings(ForgeRegistries.Keys.ITEMS, UltraTech.MODID)) {
                replacementFor(mapping.getKey()).ifPresent(replacementId -> {
                    Item replacement = ForgeRegistries.ITEMS.getValue(replacementId);
                    if (replacement != null) {
                        mapping.remap(replacement);
                    }
                });
            }
        }
    }
}
