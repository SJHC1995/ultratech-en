package com.halfsword.ultratech.datagen;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UltraTech.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModDataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        generator.addProvider(event.includeClient(), new ModBlockStateProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new ModItemModelProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new ModEasterEggTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModStageOneTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModStageTwoTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModStageFourTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModStageMachineFaceTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModConduitMaterialTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModTankTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModProcessIndicatorProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModCreativePowerVisualProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModPlanetaryResourceTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModVenusTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModCeresTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModVestaTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModOuterPlanetTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModMultiblockTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModIndustrialProcessTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModStageFiveTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModStageSixTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModVisualOverhaulTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModRuinTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModMachineGuiTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModElectrolyzerGuiTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModSciFiMegastructureTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModConceptMachineTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModCosmicMegamachineTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModIntegrationVTextureProvider(packOutput));
        generator.addProvider(event.includeClient(), new ModLanguageProvider(packOutput, "en_us"));
        generator.addProvider(event.includeClient(), new ModLanguageProvider(packOutput, "zh_cn"));
        generator.addProvider(event.includeServer(), new ModRecipeProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModIntegrationVProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModRecipeManifestProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModRecipeArchetypeProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModEnergyLedgerProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModIndustrialIntegrationProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModExtendedAgricultureFusionProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModProgressionAuditProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModUltraResearchProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModPlantMultiblockStructureProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModElectrochemistryStructureProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModNanoCryogenicStructureProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModOpticsStructureProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModAdvancedIndustryStructureProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModSuperconductingFactoryStructureProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModSciFiMegastructureStructureProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModAdvancementProvider(packOutput, event.getLookupProvider()));
        generator.addProvider(event.includeServer(), new ModLootProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModGlobalLootModifierProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModRouteMaterialTagProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModElectromagneticItemTagProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModMechanicalItemTagProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModMaterialComponentItemTagProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModFutureIngredientTagProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModOreBlockTagProvider(packOutput));
        generator.addProvider(event.includeServer(), new ModOreWorldGenProvider(packOutput));
    }
}
