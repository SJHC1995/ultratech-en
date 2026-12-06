package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.content.FluidContainerMaterial;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.content.IndustrialProcessMaterial;
import com.halfsword.ultratech.content.IndustrialProcessModule;
import com.halfsword.ultratech.content.HydraulicDeviceSpec;
import com.halfsword.ultratech.content.HydraulicPipeSpec;
import com.halfsword.ultratech.content.PneumaticPipeSpec;
import com.halfsword.ultratech.content.HydraulicFitting;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"deprecation", "removal"})

public class ModIndustrialProcessTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModIndustrialProcessTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (IndustrialProcessMaterial material : IndustrialProcessMaterial.MATERIALS) {
                    if (isPlantIndustry(material.module())) {
                        // Plant-industry assets used to be skipped whenever a 16px legacy file
                        // existed in main resources. Always emit the authored 64px version.
                        saveItem64Override(cachedOutput, material.id(), image -> materialTexture64(image, material));
                    } else {
                        saveItem64(cachedOutput, material.id(), image -> materialTexture64(image, material));
                    }
                }
                for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
                    if (isPlantIndustry(machine.module())) {
                        saveBlock64(cachedOutput, machine.id(), image -> plantMachineSide64(image, machine));
                        saveBlock64(cachedOutput, machine.id() + "_top", image -> plantMachineTop64(image, machine));
                        saveBlock64(cachedOutput, machine.id() + "_bottom", image -> plantMachineBottom64(image, machine));
                    } else {
                        saveBlock32(cachedOutput, machine.id(), image -> machineSide(image, machine));
                        saveBlock32(cachedOutput, machine.id() + "_top", image -> machineTop(image, machine));
                        saveBlock32(cachedOutput, machine.id() + "_bottom", image -> machineBottom(image, machine));
                    }
                }
                for (HydraulicPipeSpec pipe : HydraulicPipeSpec.SPECS) {
                    saveBlock(cachedOutput, pipe.id() + "_side", image -> hydraulicPipeTexture(image, pipe, false));
                    saveBlock(cachedOutput, pipe.id() + "_end", image -> hydraulicPipeTexture(image, pipe, true));
                }
                for (PneumaticPipeSpec pipe : PneumaticPipeSpec.SPECS) {
                    saveBlock(cachedOutput, pipe.id() + "_side",
                            image -> pneumaticPipeTexture(image, pipe, false));
                    saveBlock(cachedOutput, pipe.id() + "_end",
                            image -> pneumaticPipeTexture(image, pipe, true));
                }
                for (HydraulicDeviceSpec device : HydraulicDeviceSpec.SPECS) {
                    saveBlock(cachedOutput, device.id(), image -> hydraulicDeviceTexture(image, device, 0));
                    saveBlock(cachedOutput, device.id() + "_left", image -> hydraulicDeviceTexture(image, device, 1));
                    saveBlock(cachedOutput, device.id() + "_right", image -> hydraulicDeviceTexture(image, device, 2));
                    saveBlock(cachedOutput, device.id() + "_back", image -> hydraulicDeviceTexture(image, device, 3));
                    saveBlock(cachedOutput, device.id() + "_top", image -> hydraulicDeviceTexture(image, device, 4));
                    saveBlock(cachedOutput, device.id() + "_bottom", image -> hydraulicDeviceTexture(image, device, 5));
                }
                for (HydraulicFitting fitting : HydraulicFitting.FITTINGS) {
                    saveItem(cachedOutput, fitting.id(), image -> hydraulicFittingTexture(image, fitting));
                }
                for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
                    boolean plantFluid = isPlantFluid(fluid);
                    saveBlockFluid(cachedOutput, fluid.id() + "_still", plantFluid, image -> fluidStill(image, fluid));
                    saveBlockFluid(cachedOutput, fluid.id() + "_flow", plantFluid, image -> fluidFlow(image, fluid));
                    saveItem64Override(cachedOutput, fluid.id() + "_bucket", image -> bucketTexture(image, fluid));
                    for (FluidContainerMaterial material : FluidContainerMaterial.MATERIALS) {
                        saveItem64Override(cachedOutput, material.itemName(fluid), image -> filledContainerTexture(image, material, fluid));
                    }
                }
                for (FluidContainerMaterial material : FluidContainerMaterial.MATERIALS) {
                    saveItem64Override(cachedOutput, material.emptyItemName(), image -> emptyContainerTexture(image, material));
                }
                saveBlock(cachedOutput, "oil_sand_ore", image -> petroleumOreTexture(image, 0xFFD3B06D, 0xFF1A1009));
                saveBlock(cachedOutput, "oil_shale_ore", image -> petroleumOreTexture(image, 0xFF555A5C, 0xFF120D0B));
                saveBlock64(cachedOutput, "rubber_log", this::rubberLogTexture);
                saveBlock64(cachedOutput, "rubber_log_top", this::rubberLogTopTexture);
                saveBlock64(cachedOutput, "rubber_log_wet", this::rubberLogWetTexture);
                saveBlock64(cachedOutput, "rubber_log_dry", this::rubberLogDryTexture);
                saveBlock64(cachedOutput, "rubber_leaves", this::rubberLeavesTexture);
                saveBlock64(cachedOutput, "rubber_tree_sapling", this::rubberSaplingTexture);
                saveItem64Override(cachedOutput, "rubber_tapping_knife", image -> treeKnifeTexture(image, 0xFFB7D48B));
                saveItem64Override(cachedOutput, "pine_tapping_knife", image -> treeKnifeTexture(image, 0xFFD79C37));
                saveItem64Override(cachedOutput, "eucommia_bark_knife", image -> treeKnifeTexture(image, 0xFFE2C56D));
                saveItem64Override(cachedOutput, "lacquer_tapping_knife", image -> treeKnifeTexture(image, 0xFFB84B30));
                saveItem(cachedOutput, "geological_prospector", image -> geologicalProspectorTexture(image));
                saveItem64Override(cachedOutput, "rubber_tree_fruit", image -> botanicalFruitTexture(image, 0xFF597A2D, 0xFFF4F0D2));
                saveItem64Override(cachedOutput, "oil_palm_fruit", image -> botanicalFruitTexture(image, 0xFFA85F20, 0xFFE29B25));
                saveItem64Override(cachedOutput, "castor_bean", image -> botanicalFruitTexture(image, 0xFF8C6A35, 0xFFD8C079));
                saveItem64Override(cachedOutput, "jojoba_bean", image -> botanicalFruitTexture(image, 0xFF9D8A4A, 0xFFE6D275));
                saveItem64Override(cachedOutput, "sisal_bundle", image -> sisalBundleTexture(image));
                plantTextures(cachedOutput, "sorghum", 0xFFB8A246, true);
                plantTextures(cachedOutput, "rubber_tree", 0xFF5F963E, true);
                plantTextures(cachedOutput, "oil_palm", 0xFF8EA94A, true);
                plantTextures(cachedOutput, "castor", 0xFF78954A, false);
                plantTextures(cachedOutput, "sisal", 0xFFB5B35C, true);
                plantTextures(cachedOutput, "jojoba", 0xFF9EAB59, false);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate industrial process textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Industrial Process Textures";
    }

    private void materialTexture(BufferedImage image, IndustrialProcessMaterial material) {
        fill(image, 0x00000000);
        int base = materialColor(material);
        int dark = shade(base, 0.55F);
        int light = shade(base, 1.35F);
        int index = IndustrialProcessMaterial.MATERIALS.indexOf(material);
        switch (materialVisual(material.id())) {
            case ORE -> oreTexture(image, base, dark, light, index);
            case POWDER -> powderTexture(image, base, dark, light, index);
            case INGOT -> ingotTexture(image, base, dark, light, index);
            case CRYSTAL -> crystalTexture(image, base, dark, light, index);
            case PELLET -> pelletTexture(image, base, dark, light, index);
            case SHEET -> sheetTexture(image, base, dark, light, index);
            case FIBER -> fiberTexture(image, base, dark, light, index);
            case ORGANIC -> organicTexture(image, base, dark, light, index);
            case LIQUID -> liquidTexture(image, base, dark, light, index);
            case VESSEL -> vesselTexture(image, base, dark, light, index);
            case BRICK -> brickTexture(image, base, dark, light, index);
            case RUBBER -> rubberTexture(image, base, dark, light, index);
            case RING -> ringTexture(image, base, dark, light, index);
            case ROD -> rodTexture(image, base, dark, light, index);
            case WAFER -> waferTexture(image, base, dark, light, index);
            case COMPONENT -> componentTexture(image, base, dark, light, index);
            case SPECIMEN -> specimenTexture(image, base, dark, light, index);
        }
        materialIdentityMark(image, index, base, dark, light);
    }

    private void materialTexture64(BufferedImage image, IndustrialProcessMaterial material) {
        int index = IndustrialProcessMaterial.MATERIALS.indexOf(material);
        int base = materialColor(material);
        int dark = shade(base, 0.42F);
        int light = shade(base, 1.58F);
        int deep = shade(base, 0.24F);
        fill(image, 0x00000000);
        if (isPlantIndustry(material.module())) {
            plantMaterialTexture64(image, material, index, base, dark, light, deep);
            outlineOpaquePixels(image, deep);
            materialSignature64(image, index, base, dark, light);
            return;
        }
        renderMaterial64(image, material.id(), materialVisual(material.id()), index, base, dark, light, deep);
        outlineOpaquePixels(image, deep);
        materialSignature64(image, index, base, dark, light);
    }

    private static boolean isPlantIndustry(IndustrialProcessModule module) {
        return switch (module) {
            case SORGHUM_BIOPLASTIC, RUBBER_TREE, OIL_PALM, PINE_TREE, EUCALYPTUS_TREE,
                    EUCOMMIA_TREE, LACQUER_TREE, CASTOR, SISAL, JOJOBA -> true;
            default -> false;
        };
    }

    private static boolean isPlantFluid(IndustrialFluid fluid) {
        return switch (fluid.family()) {
            case "bio_chemical", "botanical_industry", "pine_tree", "eucalyptus_tree", "eucommia_tree", "lacquer_tree" -> true;
            default -> false;
        };
    }

    private void plantMaterialTexture64(BufferedImage image, IndustrialProcessMaterial material, int index,
                                        int base, int dark, int light, int deep) {
        String id = material.id();
        if (id.contains("sapling")) {
            saplingMaterial64(image, material.module(), base, dark, light, deep);
        } else if (id.contains("log") || id.contains("wood") || id.contains("plank") || id.contains("beam")
                || id.contains("bark") || id.contains("chip") || id.contains("husk")) {
            botanicalWood64(image, material.module(), id, base, dark, light, deep);
        } else if (id.contains("fruit") || id.contains("capsule") || id.contains("seed") || id.contains("bean")
                || id.contains("kernel") || id.contains("bunch") || id.contains("leaf") || id.contains("stalk")) {
            botanicalProduce64(image, material.module(), id, base, dark, light, deep);
        } else if (id.contains("fiber") || id.contains("sliver") || id.contains("yarn") || id.contains("rope")
                || id.contains("cloth") || id.contains("paper") || id.contains("residue") || id.contains("meal")) {
            plantFiber64(image, material.module(), id, base, dark, light, deep);
        } else if (id.contains("oil") || id.contains("glycerol") || id.contains("lacquer") || id.contains("resin")
                || id.contains("rosin") || id.contains("turpentine") || id.contains("lubricant") || id.contains("hydraulic")
                || id.contains("antifreeze") || id.contains("acid") || id.contains("reagent") || id.contains("additive")
                || id.contains("catalyst") || id.contains("yeast") || id.contains("enzyme")) {
            plantFluidVessel64(image, material.module(), id, base, dark, light, deep);
        } else if (id.contains("rubber") || id.contains("seal") || id.contains("tire") || id.contains("belt")) {
            plantRubber64(image, material.module(), id, base, dark, light, deep);
        } else if (id.contains("pellet") || id.contains("char") || id.contains("carbon") || id.contains("bran")
                || id.contains("powder") || id.contains("starch") || id.contains("lignin") || id.contains("salt")) {
            plantGranulate64(image, material.module(), id, base, dark, light, deep);
        } else {
            organicTexture64(image, id, index, base, dark, light, deep);
        }
        plantModuleMark64(image, material.module(), light, dark);
    }

    private void saplingMaterial64(BufferedImage image, IndustrialProcessModule module, int base, int dark, int light, int deep) {
        polygon(image, new int[]{29, 35, 39, 36, 31, 26}, new int[]{51, 51, 56, 60, 59, 55}, deep);
        polygon(image, new int[]{30, 34, 37, 34, 30, 28}, new int[]{51, 53, 56, 58, 57, 54}, 0xFF744826);
        line(image, 32, 19, 32, 53, dark);
        line(image, 34, 25, 34, 53, shade(base, 0.72F));
        for (int leaf = 0; leaf < 6; leaf++) {
            int x = 18 + Math.floorMod(leaf * 9 + module.ordinal() * 3, 27);
            int y = 14 + Math.floorMod(leaf * 7 + module.ordinal() * 5, 22);
            oval(image, x, y, 17, 12, deep);
            oval(image, x + 2, y + 1, 13, 9, leaf % 2 == 0 ? base : shade(base, 0.78F));
            point(image, x + 5, y + 3, light);
        }
    }

    private void botanicalWood64(BufferedImage image, IndustrialProcessModule module, String id,
                                 int base, int dark, int light, int deep) {
        int heartwood = plantHeartwood(module, base);
        int bark = shade(heartwood, 0.58F);
        int sapwood = shade(heartwood, 1.34F);
        polygon(image, new int[]{10, 22, 50, 55, 41, 15}, new int[]{37, 18, 22, 39, 50, 47}, deep);
        polygon(image, new int[]{13, 23, 48, 52, 40, 18}, new int[]{35, 21, 25, 38, 47, 44}, heartwood);
        polygon(image, new int[]{23, 48, 52, 41, 19}, new int[]{21, 25, 38, 42, 35}, sapwood);
        line(image, 18, 37, 42, 28, bark);
        line(image, 23, 43, 47, 34, shade(heartwood, 0.72F));
        if (id.contains("log") || id.contains("beam")) {
            oval(image, 18, 27, 17, 17, bark);
            oval(image, 20, 29, 13, 13, sapwood);
            oval(image, 23, 32, 7, 7, shade(sapwood, 0.62F));
            line(image, 22, 31, 31, 39, bark);
        }
        if (id.contains("bark") || id.contains("husk")) {
            for (int crack = 0; crack < 5; crack++) {
                line(image, 19 + crack * 6, 25 + (crack & 1) * 4, 16 + crack * 6, 42 + (crack & 1) * 2, bark);
            }
        } else if (id.contains("chip")) {
            for (int chip = 0; chip < 5; chip++) {
                polygon(image, new int[]{14 + chip * 7, 22 + chip * 7, 20 + chip * 7},
                        new int[]{43 - (chip & 1) * 6, 36 - (chip & 1) * 6, 48 - (chip & 1) * 6},
                        chip % 2 == 0 ? sapwood : bark);
            }
        }
        switch (module) {
            case PINE_TREE -> {
                for (int needle = 0; needle < 5; needle++) {
                    line(image, 16 + needle * 6, 19, 12 + needle * 7, 13, 0xFF3E7543);
                }
                if (id.contains("bark") || id.contains("log")) {
                    oval(image, 37, 30, 7, 9, 0xFFDA8A24);
                    point(image, 39, 32, 0xFFFFE3A1);
                }
            }
            case EUCALYPTUS_TREE -> {
                for (int stripe = 0; stripe < 4; stripe++) {
                    line(image, 18 + stripe * 7, 23, 15 + stripe * 7, 41, 0xFFD9E1CF);
                }
            }
            case EUCOMMIA_TREE -> {
                line(image, 19, 26, 39, 43, 0xFFE4D66C);
                line(image, 21, 24, 41, 41, 0xFF5A733C);
            }
            case LACQUER_TREE -> {
                line(image, 23, 23, 21, 42, 0xFF8B231E);
                oval(image, 18, 38, 7, 8, 0xFFCB422E);
                point(image, 20, 39, 0xFFFFB277);
            }
            default -> {
            }
        }
    }

    private void botanicalProduce64(BufferedImage image, IndustrialProcessModule module, String id,
                                    int base, int dark, int light, int deep) {
        if (id.contains("bunch")) {
            line(image, 31, 10, 31, 29, dark);
            line(image, 33, 11, 33, 29, light);
            for (int fruit = 0; fruit < 12; fruit++) {
                int x = 14 + Math.floorMod(fruit * 11 + module.ordinal() * 3, 35);
                int y = 24 + Math.floorMod(fruit * 7, 24);
                oval(image, x, y, 14, 13, deep);
                oval(image, x + 2, y + 1, 10, 10, fruit % 3 == 0 ? light : base);
                point(image, x + 4, y + 3, 0xFFFFDC78);
            }
            return;
        }
        if (id.contains("leaf") || id.contains("stalk")) {
            if (module == IndustrialProcessModule.EUCALYPTUS_TREE) {
                line(image, 31, 13, 31, 54, 0xFF385B4D);
                for (int leaf = 0; leaf < 6; leaf++) {
                    int y = 18 + leaf * 6;
                    polygon(image, new int[]{31, 15, 28, 31}, new int[]{y, y - 4, y - 13, y - 7}, 0xFF75B99A);
                    polygon(image, new int[]{33, 48, 36, 33}, new int[]{y + 1, y - 3, y - 12, y - 6}, 0xFF9BD7B0);
                }
                return;
            }
            if (module == IndustrialProcessModule.EUCOMMIA_TREE) {
                for (int leaf = 0; leaf < 5; leaf++) {
                    int x = 15 + leaf * 7;
                    polygon(image, new int[]{x + 5, x, x + 4, x + 9, x + 11},
                            new int[]{47, 30, 15, 21, 36}, 0xFF8FAE4D);
                    line(image, x + 5, 19, x + 5, 44, 0xFFD8E57B);
                }
                return;
            }
            if (module == IndustrialProcessModule.SISAL) {
                for (int blade = 0; blade < 8; blade++) {
                    line(image, 31, 54, 10 + blade * 6, 13 + (blade & 1) * 7, 0xFF6C8B43);
                    line(image, 33, 54, 13 + blade * 6, 17 + (blade & 1) * 7, 0xFFBED46D);
                }
                return;
            }
            if (module == IndustrialProcessModule.SORGHUM_BIOPLASTIC) {
                line(image, 31, 12, 31, 55, 0xFF8B7040);
                for (int grain = 0; grain < 12; grain++) {
                    int x = 22 + Math.floorMod(grain * 7, 18);
                    int y = 13 + Math.floorMod(grain * 5, 25);
                    oval(image, x, y, 6, 6, 0xFFE6C355);
                    point(image, x + 2, y + 1, 0xFFFFEFA0);
                }
                return;
            }
            for (int leaf = 0; leaf < 5; leaf++) {
                polygon(image, new int[]{31, 16 + leaf * 4, 30, 46 - leaf * 4},
                        new int[]{51, 20 + (leaf & 1) * 6, 11, 35 + (leaf & 1) * 6}, deep);
                polygon(image, new int[]{31, 19 + leaf * 4, 30, 43 - leaf * 4},
                        new int[]{48, 22 + (leaf & 1) * 6, 15, 35 + (leaf & 1) * 5}, leaf % 2 == 0 ? base : shade(base, 0.82F));
            }
            line(image, 31, 12, 31, 54, dark);
            return;
        }
        if (module == IndustrialProcessModule.RUBBER_TREE) {
            for (int lobe = 0; lobe < 3; lobe++) {
                oval(image, 20 + lobe * 7, 26 + (lobe & 1) * 7, 16, 16, 0xFF6A9240);
                oval(image, 23 + lobe * 7, 28 + (lobe & 1) * 7, 10, 10, 0xFFB5D369);
            }
            point(image, 30, 22, 0xFFF4E7A6);
            return;
        }
        if (module == IndustrialProcessModule.CASTOR) {
            oval(image, 18, 20, 28, 29, 0xFF728A42);
            for (int spike = 0; spike < 8; spike++) {
                int x = 20 + Math.floorMod(spike * 9, 24);
                int y = 22 + Math.floorMod(spike * 7, 22);
                line(image, x, y, x + 3, y - 5, 0xFFD1B865);
            }
            oval(image, 26, 28, 12, 13, 0xFF6C4D30);
            return;
        }
        if (module == IndustrialProcessModule.JOJOBA) {
            for (int bean = 0; bean < 4; bean++) {
                int x = 18 + bean * 8;
                oval(image, x, 25 + (bean & 1) * 8, 15, 12, 0xFF9A8244);
                line(image, x + 7, 27 + (bean & 1) * 8, x + 7, 34 + (bean & 1) * 8, 0xFFE5D27B);
            }
            return;
        }
        for (int produce = 0; produce < 5; produce++) {
            int x = 15 + Math.floorMod(produce * 11 + module.ordinal() * 2, 30);
            int y = 21 + Math.floorMod(produce * 7, 22);
            oval(image, x, y, 18, 17, deep);
            oval(image, x + 2, y + 2, 14, 13, produce % 2 == 0 ? base : shade(base, 0.78F));
            point(image, x + 5, y + 4, light);
            if (id.contains("seed") || id.contains("bean") || id.contains("kernel")) {
                line(image, x + 8, y + 4, x + 8, y + 12, dark);
            }
        }
    }

    private void plantFiber64(BufferedImage image, IndustrialProcessModule module, String id,
                               int base, int dark, int light, int deep) {
        if (id.contains("rope") || id.contains("yarn")) {
            for (int strand = 0; strand < 4; strand++) {
                line(image, 13, 18 + strand * 7, 51, 28 + strand * 7, deep);
                line(image, 14, 16 + strand * 7, 50, 26 + strand * 7, strand % 2 == 0 ? base : light);
            }
            for (int knot = 0; knot < 4; knot++) oval(image, 18 + knot * 9, 23 + knot * 2, 7, 7, dark);
        } else if (id.contains("paper") || id.contains("cloth")) {
            polygon(image, new int[]{15, 45, 52, 23}, new int[]{24, 15, 37, 51}, deep);
            polygon(image, new int[]{18, 45, 49, 23}, new int[]{24, 18, 37, 48}, base);
            for (int thread = 0; thread < 5; thread++) {
                line(image, 21 + thread * 5, 24, 29 + thread * 4, 44, thread % 2 == 0 ? light : dark);
                line(image, 20, 27 + thread * 4, 46, 21 + thread * 4, shade(base, 0.72F));
            }
        } else {
            for (int fiber = 0; fiber < 12; fiber++) {
                int x = 12 + Math.floorMod(fiber * 13, 38);
                int y = 18 + Math.floorMod(fiber * 7, 27);
                line(image, x, y, x + 17 - (fiber & 3), y + 9, deep);
                line(image, x + 1, y, x + 16 - (fiber & 3), y + 7, fiber % 3 == 0 ? light : base);
            }
        }
        if (module == IndustrialProcessModule.SISAL) {
            rect(image, 11, 46, 52, 50, 0xFF80613C);
            line(image, 13, 47, 49, 47, 0xFFE3D07B);
        } else if (module == IndustrialProcessModule.PINE_TREE && id.contains("paper")) {
            line(image, 18, 18, 47, 45, 0xFFB9894C);
            line(image, 18, 22, 43, 49, 0xFFDBC477);
        }
    }

    private void plantFluidVessel64(BufferedImage image, IndustrialProcessModule module, String id,
                                    int base, int dark, int light, int deep) {
        rect(image, 20, 14, 43, 52, deep);
        rect(image, 22, 12, 41, 50, dark);
        rect(image, 25, 16, 38, 47, 0xFF182129);
        rect(image, 26, 30, 37, 46, base);
        line(image, 26, 30, 37, 30, light);
        rect(image, 27, 8, 36, 15, shade(base, 0.58F));
        rect(image, 29, 6, 34, 10, 0xFFB9C5CB);
        line(image, 21, 19, 42, 19, light);
        line(image, 21, 48, 42, 48, deep);
        if (module == IndustrialProcessModule.PINE_TREE) {
            oval(image, 27, 33, 9, 12, 0xFFE0922E);
            oval(image, 29, 35, 5, 7, 0xFFFFD978);
            line(image, 23, 25, 40, 25, 0xFF6D4A26);
        } else if (module == IndustrialProcessModule.EUCALYPTUS_TREE) {
            polygon(image, new int[]{32, 25, 31, 39}, new int[]{43, 35, 28, 35}, 0xFF9FE4BC);
            line(image, 32, 29, 32, 42, 0xFFE4F7D1);
        } else if (module == IndustrialProcessModule.EUCOMMIA_TREE) {
            for (int strand = 0; strand < 3; strand++) {
                line(image, 26, 33 + strand * 4, 38, 38 + strand * 2, 0xFFB7C86F);
            }
        } else if (module == IndustrialProcessModule.LACQUER_TREE) {
            oval(image, 27, 32, 10, 13, 0xFFAA2E25);
            point(image, 30, 34, 0xFFFFA965);
            line(image, 26, 45, 38, 45, 0xFF581815);
        } else if (id.contains("oil") || id.contains("resin") || id.contains("lacquer")) {
            for (int drop = 0; drop < 3; drop++) oval(image, 27 + drop * 4, 33 + (drop & 1) * 5, 5, 7, light);
        } else {
            for (int bubble = 0; bubble < 4; bubble++) oval(image, 27 + bubble * 3, 33 + Math.floorMod(module.ordinal() + bubble * 5, 10), 3, 3, light);
        }
    }

    private void plantRubber64(BufferedImage image, IndustrialProcessModule module, String id,
                                int base, int dark, int light, int deep) {
        if (id.contains("ring") || id.contains("seal") || id.contains("tire")) {
            oval(image, 12, 12, 41, 41, deep);
            oval(image, 16, 16, 33, 33, base);
            oval(image, 24, 24, 17, 17, 0x00000000);
            for (int tread = 0; tread < 8; tread++) {
                int x = 17 + Math.floorMod(tread * 9, 28);
                int y = 17 + Math.floorMod(tread * 13, 28);
                rect(image, x, y, x + 4, y + 2, light);
            }
        } else {
            polygon(image, new int[]{12, 26, 51, 45, 20}, new int[]{33, 18, 27, 47, 48}, deep);
            polygon(image, new int[]{15, 27, 48, 42, 21}, new int[]{32, 22, 29, 44, 45}, base);
            line(image, 21, 31, 44, 35, light);
            line(image, 19, 39, 41, 43, dark);
        }
        if (module == IndustrialProcessModule.EUCOMMIA_TREE) {
            line(image, 15, 24, 47, 45, 0xFFD0DE78);
            line(image, 17, 22, 49, 43, 0xFF64783E);
        }
    }

    private void plantGranulate64(BufferedImage image, IndustrialProcessModule module, String id,
                                  int base, int dark, int light, int deep) {
        polygon(image, new int[]{13, 24, 44, 52, 47, 21}, new int[]{40, 20, 20, 33, 50, 52}, deep);
        polygon(image, new int[]{16, 25, 42, 49, 44, 23}, new int[]{38, 23, 23, 34, 47, 49}, dark);
        for (int pellet = 0; pellet < 14; pellet++) {
            int x = 19 + Math.floorMod(pellet * 11, 28);
            int y = 26 + Math.floorMod(pellet * 7, 19);
            oval(image, x, y, 7, 6, pellet % 3 == 0 ? light : base);
            point(image, x + 2, y + 1, 0xCCFFFFFF);
        }
        if (id.contains("char") || id.contains("carbon")) {
            for (int crack = 0; crack < 5; crack++) line(image, 21 + crack * 5, 32, 18 + crack * 6, 41, deep);
        }
        if (module == IndustrialProcessModule.EUCALYPTUS_TREE && id.contains("tannin")) {
            for (int fleck = 0; fleck < 7; fleck++) {
                int x = 20 + Math.floorMod(fleck * 9, 27);
                int y = 28 + Math.floorMod(fleck * 11, 16);
                point(image, x, y, 0xFFF1B667);
            }
        }
    }

    private static int plantHeartwood(IndustrialProcessModule module, int fallback) {
        return switch (module) {
            case PINE_TREE -> 0xFF9A6238;
            case EUCALYPTUS_TREE -> 0xFFB5A37F;
            case EUCOMMIA_TREE -> 0xFF8B7042;
            case LACQUER_TREE -> 0xFF7A3E2B;
            case RUBBER_TREE -> 0xFFB88B5A;
            case OIL_PALM -> 0xFF9A6132;
            default -> fallback;
        };
    }

    private void plantModuleMark64(BufferedImage image, IndustrialProcessModule module, int light, int dark) {
        int mark = switch (module) {
            case SORGHUM_BIOPLASTIC -> 0xFFC7A84B;
            case RUBBER_TREE -> 0xFF6D9B45;
            case OIL_PALM -> 0xFFE09B27;
            case PINE_TREE -> 0xFFB86E36;
            case EUCALYPTUS_TREE -> 0xFF75B498;
            case EUCOMMIA_TREE -> 0xFFA1B960;
            case LACQUER_TREE -> 0xFFC44831;
            case CASTOR -> 0xFFB99B50;
            case SISAL -> 0xFFB8B065;
            case JOJOBA -> 0xFFD8B660;
            default -> light;
        };
        rect(image, 6, 51, 13, 55, dark);
        rect(image, 7, 52, 12, 54, mark);
        point(image, 8, 52, light);
    }

    private void plantMachineSide64(BufferedImage image, IndustrialProcessMachine machine) {
        BufferedImage base = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        machineSide(base, machine);
        scaleNearest(base, image);
        PlantPalette palette = plantPalette(machine.module());
        int shell = palette.shell();
        int panel = palette.panel();
        int accent = palette.accent();
        int secondary = palette.secondary();
        String id = machine.id();

        rect(image, 5, 5, 58, 58, shade(shell, 0.42F));
        rect(image, 7, 7, 56, 56, shell);
        line(image, 8, 8, 55, 8, shade(shell, 1.34F));
        line(image, 8, 55, 55, 55, shade(shell, 0.33F));
        rect(image, 11, 11, 52, 52, panel);
        rect(image, 13, 44, 50, 50, shade(shell, 0.34F));
        for (int bolt = 0; bolt < 4; bolt++) {
            int x = 15 + bolt * 11;
            oval(image, x, 46, 4, 4, bolt % 2 == 0 ? secondary : accent);
            point(image, x + 1, 46, 0xFFE8F3F0);
        }

        plantMachineOperation64(image, machine, palette);

        rect(image, 14, 13, 49, 16, shade(accent, 0.44F));
        line(image, 15, 13, 48, 13, shade(accent, 1.45F));
        rect(image, 15, 17, 19, 22, secondary);
        rect(image, 21, 17, 24, 22, accent);
        rect(image, 26, 17, 29, 22, secondary);
        point(image, 16, 18, 0xFFFFFFFF);
        point(image, 22, 18, 0xFFFFFFFF);
    }

    /**
     * Keep one durable chassis language, but make the working chamber identify
     * the actual process rather than just the word "tank" or "tower".
     */
    private void plantMachineOperation64(BufferedImage image, IndustrialProcessMachine machine, PlantPalette palette) {
        String id = machine.id();
        if (id.contains("resin_distiller") || id.contains("leaf_distillation")) {
            distillationFace64(image, palette, id.contains("resin"));
        } else if (id.contains("rectifier") || id.contains("refining_tower") || id.contains("synthesis_tower")
                || id.contains("dehydration_tower")) {
            rectifierFace64(image, palette);
        } else if (id.contains("screw_press")) {
            screwPressFace64(image, palette);
        } else if (id.contains("fractionation") || id.contains("crystallizer") || id.contains("winterization")) {
            crystallizerFace64(image, palette);
        } else if (id.contains("extract") || id.contains("tannin")) {
            extractionLoopFace64(image, palette, machine.module() == IndustrialProcessModule.EUCALYPTUS_TREE);
        } else if (id.contains("lacquer_refining")) {
            steppedRefineryFace64(image, palette);
        } else if (id.contains("digester") || id.contains("liquefaction") || id.contains("saccharification")
                || id.contains("fermentation") || id.contains("esterification") || id.contains("transesterification")
                || id.contains("saponification") || id.contains("polymerization") || id.contains("hydrolysis")
                || id.contains("cracking") || id.contains("modifier")) {
            agitatedReactorFace64(image, palette);
        } else if (id.contains("press") || id.contains("roller") || id.contains("molder") || id.contains("pelletizer")
                || id.contains("board")) {
            pressFace64(image, palette);
        } else if (id.contains("plantation")) {
            plantationFace64(image, palette);
        } else if (id.contains("harvester") || id.contains("collector") || id.contains("thresher")
                || id.contains("dehuller") || id.contains("decorticator") || id.contains("chipper")) {
            harvestFace64(image, palette);
        } else if (id.contains("dryer") || id.contains("kiln") || id.contains("furnace") || id.contains("smokehouse")) {
            thermalFace64(image, palette);
        } else if (id.contains("filter") || id.contains("separator") || id.contains("washing") || id.contains("former")
                || id.contains("clarification") || id.contains("deaerator")) {
            separationFace64(image, palette);
        } else if (id.contains("loom") || id.contains("spinning") || id.contains("carding") || id.contains("rope")) {
            textileFace64(image, palette);
        } else {
            controlPlantFace64(image, palette);
        }
        processIndexMark64(image, id, palette);
    }

    private void distillationFace64(BufferedImage image, PlantPalette palette, boolean resin) {
        int liquid = resin ? 0xFFE39A37 : palette.accent();
        rect(image, 27, 20, 38, 43, shade(palette.shell(), 0.18F));
        rect(image, 29, 21, 36, 42, liquid);
        for (int tray = 0; tray < 4; tray++) {
            line(image, 28, 25 + tray * 4, 37, 25 + tray * 4, palette.secondary());
        }
        line(image, 36, 23, 47, 23, 0xFFB9D2D1);
        line(image, 47, 23, 47, 34, 0xFFB9D2D1);
        line(image, 47, 34, 41, 34, 0xFFB9D2D1);
        line(image, 41, 34, 41, 41, 0xFFB9D2D1);
        rect(image, 39, 41, 47, 45, shade(liquid, 0.48F));
        rect(image, 17, 35, 27, 41, palette.secondary());
        line(image, 21, 22, 21, 42, shade(palette.shell(), 1.25F));
        for (int rung = 0; rung < 4; rung++) line(image, 19, 25 + rung * 4, 23, 25 + rung * 4, 0xFFD8E8E6);
    }

    private void rectifierFace64(BufferedImage image, PlantPalette palette) {
        rect(image, 25, 19, 39, 45, shade(palette.shell(), 0.16F));
        rect(image, 28, 20, 36, 44, palette.accent());
        for (int tray = 0; tray < 6; tray++) {
            line(image, 26, 23 + tray * 3, 38, 23 + tray * 3, palette.secondary());
        }
        line(image, 38, 24, 47, 24, palette.secondary());
        line(image, 47, 24, 47, 37, palette.secondary());
        rect(image, 40, 37, 49, 42, shade(palette.accent(), 0.40F));
        rect(image, 16, 35, 25, 42, shade(palette.secondary(), 0.48F));
        line(image, 16, 42, 49, 42, shade(palette.accent(), 1.28F));
    }

    private void screwPressFace64(BufferedImage image, PlantPalette palette) {
        rect(image, 15, 28, 49, 42, shade(palette.shell(), 0.20F));
        rect(image, 18, 30, 45, 39, 0xFF111719);
        for (int turn = 0; turn < 5; turn++) {
            int x = 19 + turn * 5;
            line(image, x, 31, x + 6, 38, palette.accent());
            line(image, x, 38, x + 6, 31, palette.secondary());
        }
        oval(image, 14, 28, 11, 13, palette.secondary());
        rect(image, 43, 25, 49, 44, shade(palette.shell(), 0.22F));
        oval(image, 45, 36, 6, 8, palette.accent());
        point(image, 47, 37, 0xFFFFFFFF);
    }

    private void crystallizerFace64(BufferedImage image, PlantPalette palette) {
        rect(image, 18, 25, 46, 44, shade(palette.shell(), 0.20F));
        for (int tray = 0; tray < 4; tray++) {
            rect(image, 21, 28 + tray * 4, 43, 30 + tray * 4, shade(palette.secondary(), 0.52F));
            for (int crystal = 0; crystal < 3; crystal++) {
                polygon(image, new int[]{24 + crystal * 6, 27 + crystal * 6, 30 + crystal * 6},
                        new int[]{29 + tray * 4, 25 + tray * 4, 29 + tray * 4}, palette.accent());
            }
        }
        line(image, 16, 22, 48, 22, shade(palette.accent(), 1.42F));
        rect(image, 28, 16, 35, 25, palette.secondary());
    }

    private void extractionLoopFace64(BufferedImage image, PlantPalette palette, boolean tannin) {
        int liquor = tannin ? 0xFF9E643B : palette.accent();
        rect(image, 18, 28, 30, 43, shade(palette.shell(), 0.20F));
        rect(image, 34, 28, 46, 43, shade(palette.shell(), 0.20F));
        rect(image, 20, 32, 28, 41, liquor);
        rect(image, 36, 32, 44, 41, liquor);
        line(image, 24, 29, 24, 24, palette.secondary());
        line(image, 24, 24, 40, 24, palette.secondary());
        line(image, 40, 24, 40, 29, palette.secondary());
        line(image, 40, 43, 40, 47, palette.secondary());
        line(image, 40, 47, 24, 47, palette.secondary());
        line(image, 24, 47, 24, 43, palette.secondary());
        oval(image, 28, 34, 8, 8, shade(liquor, 1.45F));
        point(image, 31, 35, 0xFFFFFFFF);
    }

    private void steppedRefineryFace64(BufferedImage image, PlantPalette palette) {
        rect(image, 17, 38, 28, 44, shade(palette.accent(), 0.44F));
        rect(image, 27, 31, 38, 44, shade(palette.accent(), 0.58F));
        rect(image, 37, 24, 47, 44, palette.accent());
        line(image, 18, 37, 27, 37, palette.secondary());
        line(image, 28, 30, 37, 30, palette.secondary());
        line(image, 38, 23, 47, 23, palette.secondary());
        for (int drip = 0; drip < 3; drip++) {
            oval(image, 20 + drip * 9, 39 - drip * 7, 4, 6, 0xFFDB5234);
        }
        line(image, 19, 45, 48, 45, shade(palette.accent(), 1.34F));
    }

    private void agitatedReactorFace64(BufferedImage image, PlantPalette palette) {
        oval(image, 18, 23, 28, 23, shade(palette.shell(), 0.18F));
        rect(image, 20, 31, 44, 43, shade(palette.accent(), 0.38F));
        oval(image, 20, 21, 24, 13, palette.secondary());
        line(image, 32, 15, 32, 40, 0xFFB8C8C6);
        oval(image, 27, 33, 10, 4, palette.secondary());
        line(image, 25, 36, 39, 36, palette.secondary());
        for (int bubble = 0; bubble < 4; bubble++) {
            oval(image, 23 + bubble * 5, 30 + (bubble & 1) * 5, 3, 3, shade(palette.accent(), 1.55F));
        }
        rect(image, 29, 12, 35, 22, shade(palette.shell(), 1.20F));
    }

    private void processIndexMark64(BufferedImage image, String id, PlantPalette palette) {
        int code = Math.floorMod(id.hashCode(), 64);
        rect(image, 43, 17, 49, 22, shade(palette.shell(), 0.18F));
        for (int bit = 0; bit < 6; bit++) {
            if ((code & 1 << bit) != 0) {
                point(image, 44 + bit % 3 * 2, 18 + bit / 3 * 2, bit % 2 == 0 ? palette.accent() : palette.secondary());
            }
        }
    }

    private void plantMachineTop64(BufferedImage image, IndustrialProcessMachine machine) {
        BufferedImage base = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        machineTop(base, machine);
        scaleNearest(base, image);
        PlantPalette palette = plantPalette(machine.module());
        int shell = palette.shell();
        int accent = palette.accent();
        int secondary = palette.secondary();
        fill(image, shade(shell, 0.30F));
        rect(image, 4, 4, 59, 59, shade(shell, 0.52F));
        rect(image, 7, 7, 56, 56, shell);
        rect(image, 11, 11, 52, 52, shade(shell, 0.35F));
        line(image, 8, 8, 55, 8, shade(shell, 1.36F));
        line(image, 8, 55, 55, 55, shade(shell, 0.28F));
        if (machine.id().contains("tower") || machine.id().contains("rectifier") || machine.id().contains("distiller")) {
            oval(image, 19, 19, 26, 26, shade(accent, 0.35F));
            oval(image, 23, 23, 18, 18, accent);
            oval(image, 27, 27, 10, 10, shade(accent, 1.45F));
            rect(image, 29, 7, 34, 25, secondary);
        } else if (machine.id().contains("press") || machine.id().contains("roller")) {
            oval(image, 13, 25, 16, 18, secondary);
            oval(image, 35, 25, 16, 18, accent);
            rect(image, 17, 20, 47, 25, shade(shell, 0.20F));
            line(image, 15, 39, 49, 39, shade(accent, 1.35F));
        } else {
            rect(image, 19, 19, 44, 44, shade(accent, 0.30F));
            oval(image, 23, 23, 18, 18, accent);
            rect(image, 29, 12, 35, 23, secondary);
            for (int pipe = 0; pipe < 3; pipe++) {
                line(image, 13 + pipe * 14, 47, 19 + pipe * 14, 42, secondary);
            }
        }
        point(image, 10, 10, 0xFFF3FBFF);
    }

    private void plantMachineBottom64(BufferedImage image, IndustrialProcessMachine machine) {
        BufferedImage base = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        machineBottom(base, machine);
        scaleNearest(base, image);
        PlantPalette palette = plantPalette(machine.module());
        int shell = palette.shell();
        int accent = palette.accent();
        fill(image, shade(shell, 0.18F));
        rect(image, 4, 4, 59, 59, shade(shell, 0.35F));
        rect(image, 8, 8, 55, 55, shade(shell, 0.58F));
        rect(image, 13, 13, 50, 50, shade(shell, 0.25F));
        rect(image, 20, 20, 43, 43, shade(accent, 0.25F));
        line(image, 18, 32, 45, 32, 0xFF070A0B);
        line(image, 32, 18, 32, 45, 0xFF070A0B);
        for (int foot = 0; foot < 4; foot++) {
            int x = foot < 2 ? 12 : 47;
            int y = foot % 2 == 0 ? 12 : 47;
            rect(image, x, y, x + 5, y + 5, shade(shell, 0.14F));
            point(image, x + 1, y + 1, accent);
        }
    }

    private void plantationFace64(BufferedImage image, PlantPalette palette) {
        for (int tree = 0; tree < 3; tree++) {
            int x = 17 + tree * 12;
            rect(image, x + 4, 28, x + 7, 43, 0xFF704326);
            oval(image, x, 20 + (tree & 1) * 3, 13, 15, shade(palette.accent(), 0.42F));
            oval(image, x + 2, 19 + (tree & 1) * 3, 10, 12, palette.accent());
            point(image, x + 4, 22 + (tree & 1) * 3, palette.secondary());
        }
        line(image, 15, 43, 50, 43, palette.secondary());
    }

    private void pressFace64(BufferedImage image, PlantPalette palette) {
        rect(image, 15, 27, 49, 42, shade(palette.shell(), 0.22F));
        oval(image, 18, 25, 14, 16, palette.secondary());
        oval(image, 34, 25, 14, 16, palette.accent());
        oval(image, 21, 28, 8, 10, shade(palette.secondary(), 0.42F));
        oval(image, 37, 28, 8, 10, shade(palette.accent(), 0.42F));
        rect(image, 26, 22, 40, 27, shade(palette.shell(), 0.16F));
        rect(image, 30, 18, 36, 27, palette.accent());
        line(image, 18, 40, 48, 40, shade(palette.accent(), 1.38F));
    }

    private void towerFace64(BufferedImage image, PlantPalette palette) {
        rect(image, 26, 19, 39, 45, shade(palette.shell(), 0.20F));
        rect(image, 29, 20, 36, 44, palette.accent());
        for (int tray = 0; tray < 5; tray++) {
            line(image, 27, 23 + tray * 4, 38, 23 + tray * 4, palette.secondary());
        }
        rect(image, 18, 35, 27, 40, palette.secondary());
        rect(image, 38, 27, 47, 32, palette.secondary());
        line(image, 24, 20, 24, 45, shade(palette.shell(), 1.18F));
        for (int rung = 0; rung < 5; rung++) line(image, 22, 23 + rung * 4, 26, 23 + rung * 4, 0xFFB7C6C8);
    }

    private void vesselFace64(BufferedImage image, PlantPalette palette, String id) {
        oval(image, 18, 22, 28, 26, shade(palette.shell(), 0.18F));
        rect(image, 20, 27, 43, 43, shade(palette.shell(), 0.18F));
        oval(image, 20, 20, 24, 13, palette.secondary());
        rect(image, 23, 31, 40, 42, shade(palette.accent(), 0.36F));
        rect(image, 24, 35, 39, 41, palette.accent());
        line(image, 24, 35, 39, 35, shade(palette.accent(), 1.55F));
        rect(image, 29, 15, 35, 23, shade(palette.shell(), 1.16F));
        if (id.contains("reactor") || id.contains("kettle")) {
            for (int bubble = 0; bubble < 4; bubble++) {
                oval(image, 26 + bubble * 4, 31 + (bubble & 1) * 3, 3, 3, shade(palette.accent(), 1.65F));
            }
        }
    }

    private void harvestFace64(BufferedImage image, PlantPalette palette) {
        rect(image, 16, 27, 48, 41, shade(palette.shell(), 0.20F));
        rect(image, 19, 22, 42, 30, palette.accent());
        rect(image, 39, 19, 46, 38, palette.secondary());
        for (int tooth = 0; tooth < 7; tooth++) {
            polygon(image, new int[]{16 + tooth * 5, 20 + tooth * 5, 18 + tooth * 5},
                    new int[]{42, 42, 47}, palette.secondary());
        }
        line(image, 21, 25, 39, 25, shade(palette.accent(), 1.52F));
    }

    private void thermalFace64(BufferedImage image, PlantPalette palette) {
        rect(image, 20, 23, 44, 45, shade(palette.shell(), 0.18F));
        rect(image, 23, 26, 41, 43, shade(palette.accent(), 0.24F));
        oval(image, 25, 31, 14, 10, palette.accent());
        polygon(image, new int[]{32, 26, 37, 35, 29, 34}, new int[]{39, 33, 42, 42, 47, 43}, 0xFFFFC34F);
        rect(image, 30, 15, 36, 27, palette.secondary());
        line(image, 24, 44, 40, 44, shade(palette.accent(), 1.38F));
    }

    private void separationFace64(BufferedImage image, PlantPalette palette) {
        rect(image, 19, 23, 45, 43, shade(palette.shell(), 0.22F));
        rect(image, 22, 27, 42, 39, shade(palette.secondary(), 0.42F));
        for (int slit = 0; slit < 5; slit++) {
            line(image, 24 + slit * 4, 28, 24 + slit * 4, 38, palette.accent());
        }
        rect(image, 16, 29, 22, 37, palette.secondary());
        rect(image, 42, 28, 48, 36, palette.accent());
    }

    private void textileFace64(BufferedImage image, PlantPalette palette) {
        oval(image, 17, 26, 13, 14, palette.secondary());
        oval(image, 36, 26, 13, 14, palette.accent());
        oval(image, 21, 30, 5, 6, shade(palette.secondary(), 0.35F));
        oval(image, 40, 30, 5, 6, shade(palette.accent(), 0.35F));
        line(image, 28, 29, 39, 29, 0xFFE9E3C3);
        line(image, 28, 34, 39, 34, shade(palette.accent(), 1.35F));
        line(image, 28, 39, 39, 39, 0xFFE9E3C3);
    }

    private void controlPlantFace64(BufferedImage image, PlantPalette palette) {
        rect(image, 19, 22, 46, 43, shade(palette.shell(), 0.22F));
        rect(image, 22, 25, 43, 33, shade(palette.accent(), 0.34F));
        for (int led = 0; led < 5; led++) {
            oval(image, 24 + led * 3, 28, 2, 2, led % 2 == 0 ? palette.accent() : palette.secondary());
        }
        rect(image, 23, 36, 29, 40, palette.secondary());
        rect(image, 32, 36, 38, 40, palette.accent());
        rect(image, 41, 36, 43, 40, palette.secondary());
    }

    private void scaleNearest(BufferedImage source, BufferedImage target) {
        for (int y = 0; y < target.getHeight(); y++) {
            for (int x = 0; x < target.getWidth(); x++) {
                target.setRGB(x, y, source.getRGB(x / 2, y / 2));
            }
        }
    }

    private static PlantPalette plantPalette(IndustrialProcessModule module) {
        return switch (module) {
            case SORGHUM_BIOPLASTIC -> new PlantPalette(0xFF6C5634, 0xFF17231B, 0xFFE2B84F, 0xFF78B85A);
            case RUBBER_TREE -> new PlantPalette(0xFF456044, 0xFF14231D, 0xFFB8DE91, 0xFFF1E4B3);
            case OIL_PALM -> new PlantPalette(0xFF684C2B, 0xFF211B13, 0xFFF19B31, 0xFF6CBE63);
            case PINE_TREE -> new PlantPalette(0xFF5B4635, 0xFF1D2822, 0xFFDB9D42, 0xFF5F9B5F);
            case EUCALYPTUS_TREE -> new PlantPalette(0xFF496460, 0xFF17292A, 0xFF83C8A1, 0xFFE1B576);
            case EUCOMMIA_TREE -> new PlantPalette(0xFF526042, 0xFF1A2519, 0xFFB2CD68, 0xFFE2CA79);
            case LACQUER_TREE -> new PlantPalette(0xFF613D34, 0xFF241613, 0xFFE06A3E, 0xFFE6B25E);
            case CASTOR -> new PlantPalette(0xFF63553B, 0xFF241F17, 0xFFD9B466, 0xFF8AA85C);
            case SISAL -> new PlantPalette(0xFF5B5B42, 0xFF21241A, 0xFFD9CF7B, 0xFF79A86A);
            case JOJOBA -> new PlantPalette(0xFF5D5A3A, 0xFF201F16, 0xFFE4C45E, 0xFF8EBE8A);
            default -> new PlantPalette(0xFF495661, 0xFF11181D, 0xFF76C6E8, 0xFFA2B6C1);
        };
    }

    private record PlantPalette(int shell, int panel, int accent, int secondary) {
    }

    /**
     * These are intentionally drawn directly at the final resolution. The old implementation
     * enlarged a 16px icon first, which made the material family readable but left too much empty
     * space and looked like an enlarged placeholder in the creative inventory.
     */
    private void renderMaterial64(BufferedImage image, String id, MaterialVisual visual, int index,
                                  int base, int dark, int light, int deep) {
        switch (visual) {
            case ORE -> oreTexture64(image, index, base, dark, light, deep);
            case POWDER -> powderTexture64(image, index, base, dark, light, deep);
            case INGOT -> ingotTexture64(image, index, base, dark, light, deep);
            case CRYSTAL -> crystalTexture64(image, index, base, dark, light, deep);
            case PELLET -> pelletTexture64(image, index, base, dark, light, deep);
            case SHEET -> sheetTexture64(image, index, base, dark, light, deep);
            case FIBER -> fiberTexture64(image, index, base, dark, light, deep);
            case ORGANIC -> organicTexture64(image, id, index, base, dark, light, deep);
            case LIQUID -> liquidTexture64(image, index, base, dark, light, deep);
            case VESSEL -> vesselTexture64(image, id, index, base, dark, light, deep);
            case BRICK -> brickTexture64(image, index, base, dark, light, deep);
            case RUBBER -> rubberTexture64(image, id, index, base, dark, light, deep);
            case RING -> ringTexture64(image, index, base, dark, light, deep);
            case ROD -> rodTexture64(image, index, base, dark, light, deep);
            case WAFER -> waferTexture64(image, index, base, dark, light, deep);
            case COMPONENT -> componentTexture64(image, index, base, dark, light, deep);
            case SPECIMEN -> specimenTexture64(image, index, base, dark, light, deep);
        }
    }

    private void oreTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        polygon(image, new int[]{12, 24, 38, 52, 46, 25, 9},
                new int[]{42, 15, 12, 28, 48, 52, 47}, deep);
        polygon(image, new int[]{14, 25, 37, 49, 43, 26, 12},
                new int[]{40, 18, 16, 29, 45, 48, 45}, base);
        polygon(image, new int[]{25, 37, 49, 43, 28}, new int[]{18, 16, 29, 34, 34}, light);
        polygon(image, new int[]{14, 25, 28, 26, 12}, new int[]{40, 18, 34, 48, 45}, dark);
        line(image, 16, 41, 26, 32, shade(base, 0.66F));
        line(image, 28, 35, 43, 44, shade(base, 0.62F));
        mineralSpecks(image, index, base, light, 21);
    }

    private void powderTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        oval(image, 12, 35, 41, 16, deep);
        oval(image, 16, 24, 34, 25, dark);
        oval(image, 18, 22, 30, 23, base);
        oval(image, 23, 19, 19, 15, shade(base, 1.13F));
        powderGrains(image, index, base, dark, light);
        for (int grain = 0; grain < 9; grain++) {
            int x = 12 + Math.floorMod(index * 11 + grain * 13, 39);
            int y = 43 + Math.floorMod(index * 5 + grain * 7, 9);
            oval(image, x, y, 3, 2, grain % 3 == 0 ? light : shade(base, 0.72F));
        }
    }

    private void ingotTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        polygon(image, new int[]{12, 21, 47, 55, 42, 18}, new int[]{36, 18, 18, 34, 47, 47}, deep);
        polygon(image, new int[]{15, 23, 45, 52, 40, 20}, new int[]{34, 21, 21, 34, 43, 43}, base);
        polygon(image, new int[]{23, 45, 52, 42, 20}, new int[]{21, 21, 34, 37, 34}, light);
        polygon(image, new int[]{20, 42, 52, 40, 20}, new int[]{34, 37, 34, 43, 43}, dark);
        line(image, 25, 25, 43, 25, 0xCCFFFFFF);
        line(image, 23, 40, 39, 40, shade(base, 0.53F));
        rect(image, 31, 30, 39, 33, shade(base, 0.68F));
        materialCode(image, 32, 31, index, light);
    }

    private void crystalTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        polygon(image, new int[]{18, 27, 32, 28, 19, 14}, new int[]{42, 11, 25, 49, 51, 34}, deep);
        polygon(image, new int[]{20, 27, 30, 26, 20, 17}, new int[]{41, 15, 26, 45, 47, 34}, base);
        polygon(image, new int[]{27, 30, 26, 20}, new int[]{15, 26, 45, 41}, light);
        polygon(image, new int[]{31, 42, 48, 43, 34}, new int[]{45, 20, 31, 49, 51}, dark);
        polygon(image, new int[]{34, 42, 46, 41, 35}, new int[]{43, 24, 32, 46, 48}, shade(base, 0.83F));
        polygon(image, new int[]{11, 18, 22, 20, 14}, new int[]{47, 29, 39, 51, 53}, dark);
        polygon(image, new int[]{13, 18, 20, 18, 15}, new int[]{46, 33, 40, 48, 50}, shade(base, 0.73F));
        line(image, 27, 15, 27, 43, 0xEEFFFFFF);
        point(image, 24 + (index & 3), 26, 0xFFFFFFFF);
    }

    private void pelletTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        for (int pellet = 0; pellet < 9; pellet++) {
            int x = 16 + Math.floorMod(index * 3 + pellet * 11, 27);
            int y = 20 + Math.floorMod(index * 5 + pellet * 7, 25);
            oval(image, x, y, 10, 9, pellet % 3 == 0 ? deep : dark);
            oval(image, x + 1, y, 8, 7, pellet % 2 == 0 ? base : shade(base, 0.82F));
            point(image, x + 3, y + 2, light);
        }
    }

    private void sheetTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        polygon(image, new int[]{13, 42, 54, 25}, new int[]{27, 16, 35, 48}, deep);
        polygon(image, new int[]{16, 42, 51, 25}, new int[]{27, 19, 35, 45}, base);
        polygon(image, new int[]{42, 51, 43, 38}, new int[]{19, 35, 39, 26}, light);
        line(image, 21, 31, 45, 24, shade(base, 0.66F));
        line(image, 24, 39, 47, 31, shade(base, 0.71F));
        line(image, 17, 27, 42, 19, 0xCCFFFFFF);
        if ((index & 1) != 0) line(image, 34, 22, 31, 42, dark);
    }

    private void fiberTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        for (int strand = 0; strand < 9; strand++) {
            int x = 16 + strand * 4;
            int end = x + Math.floorMod(index + strand * 3, 9) - 4;
            line(image, x, 50, end, 13, strand % 3 == 0 ? light : (strand % 2 == 0 ? base : dark));
            line(image, x + 1, 50, end + 1, 13, shade(base, 0.63F));
        }
        polygon(image, new int[]{13, 49, 46, 51, 17}, new int[]{35, 29, 36, 42, 45}, deep);
        polygon(image, new int[]{14, 48, 46, 50, 18}, new int[]{34, 30, 37, 40, 43}, shade(base, 0.72F));
        line(image, 16, 35, 48, 31, light);
    }

    private void organicTexture64(BufferedImage image, String id, int index, int base, int dark, int light, int deep) {
        if (containsAny(id, "stalk", "leaf", "bunch", "fiber")) {
            line(image, 31, 50, 31, 15, 0xFF477A32);
            line(image, 30, 33, 17, 23, 0xFF5D913A);
            line(image, 32, 29, 46, 19, 0xFF5D913A);
            line(image, 30, 42, 18, 37, 0xFF3C672E);
            if (id.contains("bunch")) {
                for (int fruit = 0; fruit < 8; fruit++) {
                    int x = 21 + Math.floorMod(index + fruit * 7, 21);
                    int y = 25 + Math.floorMod(index * 3 + fruit * 5, 19);
                    oval(image, x, y, 9, 9, dark);
                    oval(image, x + 1, y, 7, 7, base);
                    point(image, x + 3, y + 2, light);
                }
            } else {
                polygon(image, new int[]{29, 20, 14, 25}, new int[]{31, 15, 21, 35}, base);
                polygon(image, new int[]{33, 45, 51, 39}, new int[]{28, 14, 21, 36}, shade(base, 0.84F));
            }
            return;
        }
        for (int seed = 0; seed < 4; seed++) {
            int x = 18 + Math.floorMod(index + seed * 11, 23);
            int y = 24 + Math.floorMod(index * 3 + seed * 9, 19);
            oval(image, x, y, 16, 13, dark);
            oval(image, x + 2, y + 1, 12, 10, base);
            line(image, x + 5, y + 2, x + 9, y + 9, light);
        }
        line(image, 35, 23, 31, 11, 0xFF467A32);
    }

    private void liquidTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        rect(image, 27, 10, 39, 17, deep);
        rect(image, 29, 8, 37, 12, dark);
        rect(image, 21, 16, 45, 51, deep);
        rect(image, 24, 17, 42, 49, shade(0xFFCBD7DE, 0.46F));
        rect(image, 26, 29, 40, 47, shade(base, 0.70F));
        rect(image, 27, 27, 39, 46, base);
        line(image, 27, 27, 39, 27, light);
        line(image, 27, 28, 27, 44, 0xBBFFFFFF);
        rect(image, 23, 20, 25, 47, dark);
        rect(image, 41, 20, 43, 47, shade(0xFFCBD7DE, 0.32F));
        rect(image, 25, 48, 41, 51, deep);
        point(image, 31 + (index & 5), 32, 0xDDFFFFFF);
    }

    private void vesselTexture64(BufferedImage image, String id, int index, int base, int dark, int light, int deep) {
        if (id.contains("mold")) {
            polygon(image, new int[]{14, 22, 48, 54, 43, 19}, new int[]{28, 19, 22, 36, 47, 44}, deep);
            polygon(image, new int[]{17, 24, 46, 51, 41, 21}, new int[]{28, 22, 25, 36, 44, 41}, base);
            polygon(image, new int[]{25, 31, 43, 39, 27}, new int[]{28, 25, 28, 34, 36}, dark);
            line(image, 21, 27, 46, 25, light);
            return;
        }
        rect(image, 20, 18, 44, 48, deep);
        rect(image, 23, 20, 41, 46, base);
        polygon(image, new int[]{23, 41, 36, 28}, new int[]{20, 20, 24, 24}, light);
        rect(image, 26, 26, 38, 43, shade(base, 0.58F));
        line(image, 24, 47, 40, 47, dark);
        if (id.contains("cup") || id.contains("bowl")) {
            line(image, 18, 25, 23, 25, light);
            line(image, 41, 25, 47, 29, light);
        }
        point(image, 30 + (index & 5), 30, light);
    }

    private void brickTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        rect(image, 13, 20, 51, 47, deep);
        rect(image, 16, 21, 48, 44, base);
        line(image, 16, 30, 48, 30, dark);
        line(image, 16, 38, 48, 38, shade(base, 0.62F));
        line(image, 28 + (index & 3), 22, 28 + (index & 3), 30, dark);
        line(image, 38 - (index & 3), 30, 38 - (index & 3), 38, dark);
        line(image, 27 + (index & 1), 38, 27 + (index & 1), 44, dark);
        line(image, 17, 22, 47, 22, light);
    }

    private void rubberTexture64(BufferedImage image, String id, int index, int base, int dark, int light, int deep) {
        if (containsAny(id, "tire", "ring", "seal")) {
            oval(image, 14, 14, 38, 38, deep);
            oval(image, 17, 17, 32, 32, dark);
            clearOval(image, 23, 23, 20, 20);
            for (int tread = 0; tread < 8; tread++) {
                int x = 19 + ((tread * 9 + index) % 26);
                int y = tread % 2 == 0 ? 18 : 45;
                rect(image, x, y, x + 4, y + 2, light);
            }
            return;
        }
        polygon(image, new int[]{14, 25, 49, 44, 21, 12}, new int[]{33, 19, 24, 43, 48, 43}, deep);
        polygon(image, new int[]{17, 26, 46, 41, 22, 15}, new int[]{33, 22, 27, 40, 45, 41}, base);
        for (int rib = 0; rib < 4; rib++) {
            line(image, 21, 35 + rib * 3, 43, 28 + rib * 3, shade(base, 0.70F));
        }
        line(image, 21, 31, 45, 26, light);
    }

    private void ringTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        for (int tooth = 0; tooth < 12; tooth++) {
            int angle = tooth * 30;
            int x = 32 + (int) Math.round(Math.cos(Math.toRadians(angle)) * 21);
            int y = 32 + (int) Math.round(Math.sin(Math.toRadians(angle)) * 21);
            rect(image, x - 3, y - 3, x + 3, y + 3, deep);
        }
        oval(image, 12, 12, 40, 40, deep);
        oval(image, 16, 16, 32, 32, base);
        clearOval(image, 24, 24, 16, 16);
        oval(image, 20, 20, 24, 24, shade(base, 0.72F));
        oval(image, 25, 25, 14, 14, deep);
        line(image, 20, 26, 40, 26, light);
        point(image, 42, 32 + (index & 3), light);
    }

    private void rodTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        polygon(image, new int[]{13, 20, 47, 53, 46, 18}, new int[]{42, 49, 20, 14, 23, 51}, deep);
        polygon(image, new int[]{16, 22, 48, 50, 44, 20}, new int[]{42, 46, 18, 17, 24, 48}, base);
        line(image, 21, 44, 47, 19, light);
        for (int band = 0; band < 4; band++) {
            int x = 25 + band * 6;
            line(image, x, 40 - band * 6, x + 5, 40 - band * 6, dark);
        }
        point(image, 26 + (index & 7), 36 - (index & 7), light);
    }

    private void waferTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        oval(image, 13, 13, 40, 40, deep);
        oval(image, 16, 16, 34, 34, dark);
        oval(image, 18, 18, 30, 30, base);
        rect(image, 18, 31, 48, 34, shade(base, 0.59F));
        for (int circuit = 0; circuit < 5; circuit++) {
            int coordinate = 23 + circuit * 5;
            line(image, coordinate, 23, coordinate, 42, light);
            line(image, 21, coordinate, 44, coordinate, shade(base, 0.64F));
            point(image, coordinate, 25 + ((circuit + index) & 3) * 4, 0xDDFFFFFF);
        }
        rect(image, 27, 46, 38, 49, dark);
    }

    private void componentTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        rect(image, 17, 20, 47, 45, deep);
        rect(image, 20, 22, 44, 43, base);
        rect(image, 25, 27, 39, 39, dark);
        rect(image, 28, 30, 36, 36, shade(base, 0.74F));
        for (int pin = 0; pin < 6; pin++) {
            int coordinate = 22 + pin * 4;
            rect(image, coordinate, 15, coordinate + 1, 21, light);
            rect(image, coordinate, 44, coordinate + 1, 50, dark);
        }
        line(image, 21, 23, 43, 23, 0xCCFFFFFF);
        materialCode(image, 28, 32, index, light);
    }

    private void specimenTexture64(BufferedImage image, int index, int base, int dark, int light, int deep) {
        polygon(image, new int[]{15, 30, 49, 45, 33, 16, 11}, new int[]{36, 13, 23, 45, 52, 48, 43}, deep);
        polygon(image, new int[]{18, 30, 46, 42, 32, 18, 14}, new int[]{35, 17, 25, 42, 48, 45, 42}, base);
        polygon(image, new int[]{30, 46, 42, 32}, new int[]{17, 25, 42, 48}, light);
        line(image, 19, 36, 31, 43, shade(base, 0.62F));
        line(image, 31, 20, 31, 47, shade(base, 0.75F));
        mineralSpecks(image, index, base, light, 11);
    }

    private void materialSignature64(BufferedImage image, int index, int base, int dark, int light) {
        int accent = shade(base, 0.74F + (index % 4) * 0.09F);
        for (int bit = 0; bit < 6; bit++) {
            if ((index & (1 << bit)) != 0) {
                rect(image, 5 + bit * 4, 57, 7 + bit * 4, 58, accent);
            }
        }
        rect(image, 49, 57, 57, 58, dark);
        point(image, 56, 56, light);
    }

    private void materialCode(BufferedImage image, int startX, int startY, int code, int color) {
        for (int bit = 0; bit < 10; bit++) {
            if ((code & (1 << bit)) != 0) {
                int x = startX + (bit % 5) * 3;
                int y = startY + (bit / 5) * 2;
                rect(image, x, y, x + 1, y, color);
            }
        }
    }

    private void mineralSpecks(BufferedImage image, int index, int base, int light, int count) {
        for (int speck = 0; speck < count; speck++) {
            int x = 17 + Math.floorMod(index * 17 + speck * 11, 31);
            int y = 18 + Math.floorMod(index * 7 + speck * 13, 30);
            if ((image.getRGB(x, y) >>> 24) != 0) {
                int color = speck % 3 == 0 ? light : shade(base, 0.72F + (speck % 4) * 0.08F);
                rect(image, x, y, x + 1, y + 1, color);
            }
        }
    }

    private void powderGrains(BufferedImage image, int index, int base, int dark, int light) {
        for (int grain = 0; grain < 26; grain++) {
            int x = 17 + Math.floorMod(index * 5 + grain * 9, 31);
            int y = 26 + Math.floorMod(index * 3 + grain * 5, 19);
            if ((image.getRGB(x, y) >>> 24) != 0) {
                int color = grain % 4 == 0 ? light : (grain % 3 == 0 ? dark : shade(base, 0.88F));
                rect(image, x, y, x + 1 + (grain & 1), y + 1, color);
            }
        }
    }

    private void pelletHighlights(BufferedImage image, int index, int base, int light, int deep) {
        for (int pellet = 0; pellet < 8; pellet++) {
            int x = 18 + Math.floorMod(index + pellet * 13, 27);
            int y = 20 + Math.floorMod(index * 3 + pellet * 7, 25);
            if ((image.getRGB(x, y) >>> 24) != 0) {
                point(image, x, y, light);
                point(image, Math.min(63, x + 2), Math.min(63, y + 2), deep);
            }
        }
    }

    private void organicSpots(BufferedImage image, int index, int dark, int light) {
        for (int spot = 0; spot < 9; spot++) {
            int x = 21 + Math.floorMod(index + spot * 5, 22);
            int y = 23 + Math.floorMod(index * 3 + spot * 7, 22);
            if ((image.getRGB(x, y) >>> 24) != 0) {
                rect(image, x, y, x + 1, y + 1, spot % 3 == 0 ? light : dark);
            }
        }
    }

    private void outlineOpaquePixels(BufferedImage image, int outline) {
        BufferedImage copy = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = copy.createGraphics();
        graphics.drawImage(image, 0, 0, null);
        graphics.dispose();
        for (int y = 1; y < 63; y++) {
            for (int x = 1; x < 63; x++) {
                if ((copy.getRGB(x, y) >>> 24) != 0) continue;
                if ((copy.getRGB(x - 1, y) >>> 24) != 0
                        || (copy.getRGB(x + 1, y) >>> 24) != 0
                        || (copy.getRGB(x, y - 1) >>> 24) != 0
                        || (copy.getRGB(x, y + 1) >>> 24) != 0) {
                    image.setRGB(x, y, outline);
                }
            }
        }
    }

    /**
     * The index is encoded around the edge of every material icon. This makes all registered
     * process materials visually distinct while retaining a silhouette that matches its form.
     */
    private void materialIdentityMark(BufferedImage image, int index,
                                      int base, int dark, int light) {
        int accent = shade(base, 0.78F + (index % 5) * 0.06F);
        int[][] bitLocations = {
                {0, 0}, {2, 0}, {4, 0}, {6, 0}, {8, 0},
                {10, 0}, {12, 0}, {14, 0}, {15, 2}
        };
        for (int bit = 0; bit < bitLocations.length; bit++) {
            int[] location = bitLocations[bit];
            point(image, location[0], location[1], (index & (1 << bit)) != 0 ? accent : dark);
        }
        point(image, 15, 15, light);
        point(image, 0, 15, dark);
    }

    private MaterialVisual materialVisual(String id) {
        if (id.equals("mixed_mortar_ball")) return MaterialVisual.PELLET;
        if (containsAny(id, "wafer", "chip", "reticle", "photovoltaic", "substrate")) return MaterialVisual.WAFER;
        if (containsAny(id, "bowl", "pot", "mold", "cup")) return MaterialVisual.VESSEL;
        if (containsAny(id, "fruit", "seed", "kernel", "bean", "capsule", "bunch", "bran", "leaf")) return MaterialVisual.ORGANIC;
        if (containsAny(id, "rubber", "latex", "tire", "belt", "seal")) return MaterialVisual.RUBBER;
        if (containsAny(id, "slurry", "liquor", "solution", "oil", "glycerol", "acid", "reagent", "resin",
                "chemical", "lubricant", "hydraulic", "antifreeze", "biodiesel", "prepolymer",
                "rust_preventive")) return MaterialVisual.LIQUID;
        if (containsAny(id, "ore", "sinter", "slag", "mud", "residue", "clump", "shale")) return MaterialVisual.ORE;
        if (containsAny(id, "powder", "ash", "loess", "dust", "flour", "meal", "charcoal",
                "concentrate", "oxide", "hydroxide", "alumina", "magnesia", "biochar", "carbon")) return MaterialVisual.POWDER;
        if (containsAny(id, "ingot", "billet", "stock", "cast", "alloy", "matte", "cathode", "anode")) return MaterialVisual.INGOT;
        if (containsAny(id, "crystal", "salt", "oxide", "hydroxide", "borax", "cryolite")) return MaterialVisual.CRYSTAL;
        if (containsAny(id, "pellet", "granule", "catalyst", "additive", "charge", "batch")) return MaterialVisual.PELLET;
        if (containsAny(id, "sheet", "plate", "cloth", "paper", "film", "glass", "blank")) return MaterialVisual.SHEET;
        if (containsAny(id, "stalk", "fiber", "cellulose", "yarn", "rope", "lignin", "scaffold")) return MaterialVisual.FIBER;
        if (containsAny(id, "brick", "briquette", "asphalt")) return MaterialVisual.BRICK;
        if (containsAny(id, "ring", "wheel", "rotor")) return MaterialVisual.RING;
        if (containsAny(id, "rod", "shaft", "tube", "wire", "frame", "electrode", "coil", "profile")) return MaterialVisual.ROD;
        if (containsAny(id, "component", "housing", "blade", "tool", "cavity", "lens", "sensor", "structure", "part")) return MaterialVisual.COMPONENT;
        return MaterialVisual.SPECIMEN;
    }

    private static boolean containsAny(String id, String... fragments) {
        for (String fragment : fragments) {
            if (id.contains(fragment)) return true;
        }
        return false;
    }

    private void oreTexture(BufferedImage image, int base, int dark, int light, int index) {
        int variant = index & 3;
        int[] x = variant < 2 ? new int[]{3, 8, 12, 11, 6, 2} : new int[]{4, 10, 13, 9, 4, 2};
        int[] y = variant < 2 ? new int[]{5, 3, 6, 11, 13, 10} : new int[]{3, 4, 9, 13, 11, 7};
        polygon(image, x, y, dark);
        for (int offset = 0; offset < x.length; offset++) {
            int point = (offset + 1) % x.length;
            line(image, x[offset], y[offset], x[point], y[point], base);
        }
        point(image, 6 + variant, 6, light);
        point(image, 9, 9 + variant, light);
    }

    private void powderTexture(BufferedImage image, int base, int dark, int light, int index) {
        oval(image, 2, 8, 12, 5, dark);
        oval(image, 3, 6, 10, 7, base);
        for (int dot = 0; dot < 4; dot++) {
            int x = 4 + ((index >> (dot * 2)) & 3) * 2;
            int y = 7 + ((index >> (dot + 3)) & 1) * 2;
            point(image, x, y, light);
        }
    }

    private void ingotTexture(BufferedImage image, int base, int dark, int light, int index) {
        polygon(image, new int[]{3, 5, 12, 13, 10, 4}, new int[]{7, 4, 4, 8, 11, 11}, dark);
        polygon(image, new int[]{4, 6, 11, 12, 10, 5}, new int[]{6, 5, 5, 8, 9, 9}, base);
        line(image, 6, 5, 11, 5, light);
        line(image, 5, 10, 10, 10, shade(base, 0.40F));
        point(image, 7 + (index & 3), 7, light);
    }

    private void crystalTexture(BufferedImage image, int base, int dark, int light, int index) {
        polygon(image, new int[]{7, 10, 12, 9, 7, 4, 3}, new int[]{2, 5, 10, 14, 13, 10, 6}, dark);
        polygon(image, new int[]{7, 9, 10, 8, 7, 5, 5}, new int[]{3, 6, 10, 12, 11, 9, 6}, base);
        line(image, 7, 3, 7, 11, light);
        line(image, 5, 6, 9, 6 + (index & 1), shade(base, 0.75F));
    }

    private void pelletTexture(BufferedImage image, int base, int dark, int light, int index) {
        for (int pellet = 0; pellet < 6; pellet++) {
            int x = 3 + ((pellet * 5 + index) % 9);
            int y = 4 + ((pellet * 3 + (index >>> 2)) % 7);
            oval(image, x, y, 3, 3, pellet % 2 == 0 ? dark : base);
            point(image, x + 1, y, light);
        }
    }

    private void sheetTexture(BufferedImage image, int base, int dark, int light, int index) {
        polygon(image, new int[]{3, 11, 13, 5}, new int[]{5, 3, 8, 12}, dark);
        polygon(image, new int[]{4, 11, 12, 5}, new int[]{5, 4, 8, 11}, base);
        line(image, 5, 6, 10, 5, light);
        line(image, 6, 10, 11, 8, shade(base, 0.72F));
        if ((index & 1) != 0) line(image, 8, 5, 8, 9, dark);
    }

    private void fiberTexture(BufferedImage image, int base, int dark, int light, int index) {
        for (int strand = 0; strand < 4; strand++) {
            int x = 4 + strand * 2;
            line(image, x, 13, x + ((index + strand) % 3) - 1, 3, strand % 2 == 0 ? dark : base);
        }
        line(image, 3, 9, 12, 7, light);
        if ((index & 1) != 0) line(image, 4, 11, 11, 9, shade(base, 0.75F));
    }

    private void organicTexture(BufferedImage image, int base, int dark, int light, int index) {
        oval(image, 3, 6, 7, 7, dark);
        oval(image, 7, 4, 6, 7, base);
        point(image, 9, 5, light);
        point(image, 5, 8, light);
        line(image, 8, 4, 7 + (index & 1), 2, 0xFF477A32);
    }

    private void liquidTexture(BufferedImage image, int base, int dark, int light, int index) {
        rect(image, 6, 3, 10, 5, dark);
        rect(image, 5, 5, 11, 13, dark);
        rect(image, 6, 6, 10, 12, shade(base, 0.48F));
        rect(image, 6, 9, 10, 12, base);
        line(image, 6, 9, 10, 9, light);
        point(image, 7 + (index & 2), 10, shade(base, 1.55F));
    }

    private void vesselTexture(BufferedImage image, int base, int dark, int light, int index) {
        rect(image, 4, 5, 11, 12, dark);
        rect(image, 5, 4, 10, 11, base);
        rect(image, 6, 5, 9, 8, shade(base, 0.36F));
        line(image, 4, 4, 11, 4, light);
        if ((index & 1) != 0) point(image, 10, 10, light);
    }

    private void brickTexture(BufferedImage image, int base, int dark, int light, int index) {
        rect(image, 3, 4, 12, 12, dark);
        rect(image, 4, 5, 11, 11, base);
        line(image, 4, 7, 11, 7, shade(base, 0.68F));
        line(image, 7 + (index & 1), 5, 7 + (index & 1), 11, shade(base, 0.68F));
        line(image, 4, 5, 11, 5, light);
    }

    private void rubberTexture(BufferedImage image, int base, int dark, int light, int index) {
        oval(image, 3, 4, 10, 10, dark);
        oval(image, 4, 5, 8, 8, base);
        oval(image, 6, 7, 4, 4, shade(base, 0.28F));
        line(image, 5, 6, 10, 6, light);
        if ((index & 1) != 0) line(image, 5, 12, 10, 12, shade(base, 0.72F));
    }

    private void ringTexture(BufferedImage image, int base, int dark, int light, int index) {
        oval(image, 3, 3, 10, 10, dark);
        oval(image, 4, 4, 8, 8, base);
        oval(image, 6, 6, 4, 4, 0x00000000);
        line(image, 5, 5, 10, 5, light);
        point(image, 11, 8 + (index & 1), light);
    }

    private void rodTexture(BufferedImage image, int base, int dark, int light, int index) {
        line(image, 3, 12, 12, 3, dark);
        line(image, 4, 12, 13, 3, base);
        line(image, 5, 11, 12, 4, light);
        if ((index & 1) != 0) line(image, 7, 8, 10, 8, dark);
    }

    private void waferTexture(BufferedImage image, int base, int dark, int light, int index) {
        oval(image, 3, 3, 10, 10, dark);
        oval(image, 4, 4, 8, 8, base);
        rect(image, 5, 7, 11, 8, shade(base, 0.54F));
        line(image, 5, 6, 10, 6, light);
        point(image, 6 + (index & 3), 9, light);
    }

    private void componentTexture(BufferedImage image, int base, int dark, int light, int index) {
        rect(image, 4, 4, 11, 11, dark);
        rect(image, 5, 5, 10, 10, base);
        rect(image, 7, 7, 9, 9, shade(base, 0.40F));
        for (int pin = 0; pin < 4; pin++) {
            int x = 5 + pin * 2;
            line(image, x, 3, x, 4, light);
            line(image, x, 11, x, 12, dark);
        }
        point(image, 6 + (index & 3), 6, light);
    }

    private void specimenTexture(BufferedImage image, int base, int dark, int light, int index) {
        polygon(image, new int[]{4, 8, 12, 10, 5, 3}, new int[]{4, 3, 6, 12, 13, 9}, dark);
        polygon(image, new int[]{5, 8, 11, 9, 5, 4}, new int[]{5, 4, 7, 11, 11, 9}, base);
        point(image, 7 + (index & 2), 6, light);
        point(image, 6, 10, shade(base, 0.72F));
    }

    private int primitiveColor(String id) {
        if (id.contains("brick")) {
            return 0xFFB5623B;
        }
        if (id.contains("calcium")) {
            return 0xFFE8E0C8;
        }
        if (id.contains("bronze")) {
            return 0xFFB9783E;
        }
        if (id.contains("malachite")) {
            return 0xFF5CA875;
        }
        if (id.contains("cassiterite")) {
            return 0xFFC8C0A8;
        }
        if (id.contains("galena")) {
            return 0xFF6A6E78;
        }
        return 0xFFC48A52;
    }

    private int sorghumColor(String id) {
        if (id.contains("ethanol") || id.contains("antifreeze")) {
            return 0xFF77C8F2;
        }
        if (id.contains("rubber") || id.contains("biochar") || id.contains("carbon")) {
            return 0xFF2E3034;
        }
        if (id.contains("plastic") || id.contains("polyethylene")) {
            return 0xFFE0E8E5;
        }
        if (id.contains("lignin") || id.contains("bran")) {
            return 0xFF8A5A2F;
        }
        if (id.contains("cellulose")) {
            return 0xFFEADDBB;
        }
        return 0xFFD9B85F;
    }

    private int materialColor(IndustrialProcessMaterial material) {
        if (material.module() == IndustrialProcessModule.PRIMITIVE) {
            return primitiveColor(material.id());
        }
        if (material.module() == IndustrialProcessModule.RUBBER_TREE) {
            if (material.id().contains("latex")) {
                return 0xFFF4F0D2;
            }
            if (material.id().contains("rubber") || material.id().contains("seal") || material.id().contains("tire")) {
                return 0xFF222326;
            }
            return 0xFF6A8F3A;
        }
        if (material.module() == IndustrialProcessModule.OIL_PALM) {
            if (material.id().contains("biodiesel") || material.id().contains("oil") || material.id().contains("olein")) {
                return 0xFFD79B2B;
            }
            return 0xFF9B6E2E;
        }
        if (material.module() == IndustrialProcessModule.PINE_TREE) {
            if (material.id().contains("paper")) {
                return 0xFFE8E0C8;
            }
            if (material.id().contains("rosin") || material.id().contains("adhesive") || material.id().contains("paint")) {
                return 0xFFD59A37;
            }
            return 0xFF7D9A4B;
        }
        if (material.module() == IndustrialProcessModule.EUCALYPTUS_TREE) {
            if (material.id().contains("tannin")) {
                return 0xFF875534;
            }
            if (material.id().contains("board")) {
                return 0xFFC49A61;
            }
            return 0xFF7DAD8A;
        }
        if (material.module() == IndustrialProcessModule.EUCOMMIA_TREE) {
            return material.id().contains("rubber") ? 0xFF485648 : 0xFF90A956;
        }
        if (material.module() == IndustrialProcessModule.LACQUER_TREE) {
            return material.id().contains("paint") || material.id().contains("resin") ? 0xFF8F3022 : 0xFFB65432;
        }
        if (material.module() == IndustrialProcessModule.CASTOR) {
            if (material.id().contains("nylon") || material.id().contains("polyurethane")) {
                return 0xFFE2E7DC;
            }
            return 0xFFB79045;
        }
        if (material.module() == IndustrialProcessModule.SISAL) {
            if (material.id().contains("paper")) {
                return 0xFFE9DFC8;
            }
            return 0xFFB6A65D;
        }
        if (material.module() == IndustrialProcessModule.JOJOBA) {
            if (material.id().contains("lubricant") || material.id().contains("hydraulic")) {
                return 0xFF8FC4F2;
            }
            return 0xFFD4B35A;
        }
        if (material.module() == IndustrialProcessModule.STANDARD_INDUSTRY) {
            if (material.id().contains("seal")) {
                return 0xFF2A2E32;
            }
            if (material.id().contains("report") || material.id().contains("kit")) {
                return 0xFF6D7D8D;
            }
            return 0xFF9DAAB6;
        }
        if (material.module() == IndustrialProcessModule.MICROWAVE) {
            if (material.id().contains("plasma") || material.id().contains("magnetron") || material.id().contains("klystron")) {
                return 0xFFB86AFF;
            }
            return 0xFFC88638;
        }
        if (material.module() == IndustrialProcessModule.QUANTUM_INDUSTRY) {
            if (material.id().contains("quantum") || material.id().contains("qubit") || material.id().contains("josephson")) {
                return 0xFF6FD8FF;
            }
            return 0xFF9B70E8;
        }
        if (material.module() == IndustrialProcessModule.IRON_METALLURGY) {
            if (material.id().contains("slag")) {
                return 0xFF6C6A62;
            }
            if (material.id().contains("coke") || material.id().contains("coal")) {
                return 0xFF202124;
            }
            return 0xFF8B939C;
        }
        if (material.module() == IndustrialProcessModule.COPPER_METALLURGY) {
            if (material.id().contains("slime")) {
                return 0xFF6F4A58;
            }
            return 0xFFD27A45;
        }
        if (material.module() == IndustrialProcessModule.ALUMINUM_METALLURGY) {
            if (material.id().contains("red_mud") || material.id().contains("bauxite")) {
                return 0xFFB66A45;
            }
            return 0xFFC9D3DD;
        }
        if (material.module() == IndustrialProcessModule.CHLOR_ALKALI) {
            return 0xFFBDE8FF;
        }
        if (material.module() == IndustrialProcessModule.ELECTROCHEMISTRY) {
            if (material.id().contains("gold")) {
                return 0xFFF2C94C;
            }
            if (material.id().contains("silver") || material.id().contains("platinum")) {
                return 0xFFD8E4EE;
            }
            if (material.id().contains("nickel") || material.id().contains("zinc") || material.id().contains("chromium")) {
                return 0xFF9CC8D8;
            }
            if (material.id().contains("anodized")) {
                return material.id().contains("red") ? 0xFFD95B56
                        : material.id().contains("blue") ? 0xFF4F89D8
                        : material.id().contains("green") ? 0xFF62BB85
                        : material.id().contains("purple") ? 0xFF9A6DD1
                        : material.id().contains("black") ? 0xFF313944
                        : 0xFFCAD7DF;
            }
            return 0xFF75D7E8;
        }
        if (material.module() == IndustrialProcessModule.NUCLEAR_FUEL_CYCLE) {
            return material.id().contains("plutonium") || material.id().contains("mox") ? 0xFFB9D86B : 0xFF83A951;
        }
        if (material.module() == IndustrialProcessModule.CERAMICS) {
            return material.id().contains("zircon") ? 0xFFE9E7DC
                    : material.id().contains("silicon") ? 0xFF495A60 : 0xFFE0C7A2;
        }
        if (material.module() == IndustrialProcessModule.TEXTILE_COMPOSITES) {
            return material.id().contains("carbon") ? 0xFF29313A : 0xFFB8A56E;
        }
        if (material.module() == IndustrialProcessModule.SURFACE_ENGINEERING) {
            return material.id().contains("report") ? 0xFF8BC5E8 : 0xFF9DAAB8;
        }
        if (material.module() == IndustrialProcessModule.POWDER_METALLURGY) {
            return material.id().contains("powder") ? 0xFF9DA8AD : 0xFF75838D;
        }
        if (material.module() == IndustrialProcessModule.PAPER_PACKAGING) {
            return material.id().contains("black") ? 0xFF403225 : 0xFFE8DFC7;
        }
        if (material.module() == IndustrialProcessModule.BIOCHEMISTRY) {
            return material.id().contains("acid") ? 0xFFE0D065 : 0xFF87C77B;
        }
        if (material.module() == IndustrialProcessModule.REFRIGERATION) {
            return 0xFF75C8E8;
        }
        if (material.module() == IndustrialProcessModule.INDUSTRIAL_GASES) {
            return 0xFFB6E6F5;
        }
        if (material.module() == IndustrialProcessModule.FUSION_FUEL) {
            return material.id().contains("tritium") ? 0xFF8EE6B0 : 0xFF8EDCF5;
        }
        if (material.module() == IndustrialProcessModule.HELIUM3_EXTRACTION) {
            return material.id().contains("regolith") ? 0xFF9A9A9A : 0xFFAEDBFF;
        }
        if (material.module() == IndustrialProcessModule.SUPERALLOYS) {
            return material.id().contains("blade") ? 0xFFE5B85A : 0xFF8795A3;
        }
        if (material.module() == IndustrialProcessModule.SILICON_INDUSTRY) {
            return material.id().contains("glass") ? 0xFFAEDCF2 : 0xFF7A7F86;
        }
        if (material.module() == IndustrialProcessModule.PRECIOUS_METAL) {
            if (material.id().contains("gold")) {
                return 0xFFF2C94C;
            }
            if (material.id().contains("silver")) {
                return 0xFFE2E8EF;
            }
            return 0xFFC4B8D8;
        }
        if (material.module() == IndustrialProcessModule.NONFERROUS_METALLURGY) {
            if (material.id().contains("lead")) {
                return 0xFF68708A;
            }
            if (material.id().contains("zinc") || material.id().contains("magnesium")) {
                return 0xFFC8D4DC;
            }
            if (material.id().contains("nickel")) {
                return 0xFFC9D08A;
            }
            if (material.id().contains("cobalt")) {
                return 0xFF7A7FD2;
            }
            if (material.id().contains("tin")) {
                return 0xFFD8E2E3;
            }
            return 0xFF8FA0A8;
        }
        if (material.module() == IndustrialProcessModule.REFRACTORY_METALLURGY) {
            if (material.id().contains("titanium")) {
                return 0xFFBFC8D2;
            }
            if (material.id().contains("tungsten")) {
                return 0xFF566070;
            }
            if (material.id().contains("molybdenum") || material.id().contains("rhenium")) {
                return 0xFF7C8A96;
            }
            if (material.id().contains("zircon") || material.id().contains("hafnium")) {
                return 0xFFC9D2C8;
            }
            return 0xFF9AA5B0;
        }
        if (material.module() == IndustrialProcessModule.RARE_EARTH_METALLURGY) {
            if (material.id().contains("heavy")) {
                return 0xFF7D6BC8;
            }
            if (material.id().contains("light")) {
                return 0xFFC8A86B;
            }
            if (material.id().contains("oxide") || material.id().contains("polishing")) {
                return 0xFFE2D6A8;
            }
            return 0xFFA688D8;
        }
        if (material.module() == IndustrialProcessModule.DISPERSED_METAL_RECOVERY) {
            if (material.id().contains("selenium") || material.id().contains("tellurium")) {
                return 0xFFB87A5A;
            }
            if (material.id().contains("gallium") || material.id().contains("indium")) {
                return 0xFFB9C7D2;
            }
            if (material.id().contains("vanadium")) {
                return 0xFF8EA0A8;
            }
            if (material.id().contains("tantalum") || material.id().contains("niobium")) {
                return 0xFF7DA5C8;
            }
            return 0xFFA09288;
        }
        if (material.module() == IndustrialProcessModule.NONMETALLIC_MINERALS) {
            if (material.id().contains("graphite")) {
                return 0xFF25272A;
            }
            if (material.id().contains("fluorite")) {
                return 0xFF86C8D8;
            }
            if (material.id().contains("barite")) {
                return 0xFFE6E1D2;
            }
            if (material.id().contains("kaolin")) {
                return 0xFFE8E0D0;
            }
            if (material.id().contains("phosphate")) {
                return 0xFFC0B27A;
            }
            return 0xFFB8B0A0;
        }
        if (material.module() == IndustrialProcessModule.PETROLEUM) {
            if (material.id().contains("pellet") || material.id().contains("resin")) {
                return 0xFFE8E2D2;
            }
            if (material.id().contains("coke") || material.id().contains("asphalt")) {
                return 0xFF171310;
            }
            return 0xFF3A2A1E;
        }
        if (material.module() == IndustrialProcessModule.PRECISION_MANUFACTURING) {
            if (material.id().contains("wafer") || material.id().contains("chip")) {
                return 0xFF7BD7FF;
            }
            if (material.id().contains("quantum") || material.id().contains("topological") || material.id().contains("time_crystal")) {
                return 0xFFB86CFF;
            }
            if (material.id().contains("dark_matter") || material.id().contains("subspace")) {
                return 0xFF282044;
            }
            if (material.id().contains("glass") || material.id().contains("film")) {
                return 0xFFD8F4FF;
            }
            return 0xFF9FB4C8;
        }
        if (material.module() == IndustrialProcessModule.OPTICS) {
            if (material.id().contains("crystal") || material.id().contains("prism")) {
                return 0xFFB68DFF;
            }
            if (material.id().contains("fiber") || material.id().contains("cable")) {
                return 0xFF78DDF0;
            }
            if (material.id().contains("coated") || material.id().contains("mirror")) {
                return 0xFFE3EFF8;
            }
            return 0xFF9BCBE8;
        }
        return sorghumColor(material.id());
    }

    private void machineSide(BufferedImage image, IndustrialProcessMachine machine) {
        boolean primitive = machine.module() == IndustrialProcessModule.PRIMITIVE;
        boolean precision = machine.module() == IndustrialProcessModule.PRECISION_MANUFACTURING;
        int shell = primitive ? 0xFF875636 : (precision ? 0xFF53667D : 0xFF3B4753);
        int panel = primitive ? 0xFF342116 : (precision ? 0xFF0B1323 : 0xFF101920);
        int accent = machineAccent(machine);
        int secondary = machineSecondaryAccent(machine);
        MachineVisual visual = machineVisual(machine);
        machineChassis(image, shell, panel, accent);
        switch (faceFamily(visual)) {
            case CRUSHER -> crusherFace(image, shell, accent, secondary);
            case MILL -> millFace(image, shell, accent, secondary);
            case SEPARATOR -> separatorFace(image, shell, accent, secondary);
            case FURNACE -> furnaceFace(image, shell, accent, secondary);
            case REACTOR -> reactorFace(image, shell, accent, secondary);
            case TOWER -> towerFace(image, shell, accent, secondary);
            case ELECTROLYZER -> electrolyzerFace(image, shell, accent, secondary);
            case PRESS -> pressFace(image, shell, accent, secondary);
            case TEXTILE -> textileFace(image, shell, accent, secondary);
            case HARVESTER -> harvesterFace(image, shell, accent, secondary);
            case TANK -> tankFace(image, shell, accent, secondary);
            case PRECISION -> precisionFace(image, shell, accent, secondary);
            case CONTROL -> controlFace(image, shell, accent, secondary);
        }
        visualBadge(image, visual, accent, secondary);
        tierNotches(image, machine, accent);
        point(image, 3, 3, 0xFFEAF4FF);
        point(image, 28, 28, 0xFF05070A);
    }

    private void machineTop(BufferedImage image, IndustrialProcessMachine machine) {
        boolean primitive = machine.module() == IndustrialProcessModule.PRIMITIVE;
        int shell = primitive ? 0xFF9A6844 : 0xFF52616E;
        int panel = primitive ? 0xFF51301C : 0xFF111A21;
        int accent = machineAccent(machine);
        int secondary = machineSecondaryAccent(machine);
        MachineFace face = faceFamily(machineVisual(machine));
        fill(image, darken(shell, 70));
        rect(image, 2, 2, 29, 29, darken(shell, 34));
        rect(image, 4, 4, 27, 27, shell);
        rect(image, 7, 7, 24, 24, panel);
        line(image, 5, 5, 26, 5, lighten(shell, 52));
        line(image, 5, 26, 26, 26, darken(shell, 58));
        switch (face) {
            case FURNACE -> {
                oval(image, 10, 10, 12, 12, darken(accent, 88));
                oval(image, 12, 12, 8, 8, accent);
                rect(image, 14, 4, 17, 11, darken(shell, 16));
            }
            case TOWER -> {
                rect(image, 13, 6, 18, 25, darken(shell, 52));
                rect(image, 14, 7, 17, 24, accent);
                for (int y = 9; y <= 21; y += 4) {
                    line(image, 13, y, 18, y, secondary);
                }
            }
            case REACTOR, TANK, ELECTROLYZER -> {
                oval(image, 8, 8, 16, 16, darken(accent, 80));
                oval(image, 10, 10, 12, 12, accent);
                rect(image, 14, 4, 17, 9, secondary);
            }
            case MILL -> {
                oval(image, 8, 9, 16, 14, darken(shell, 60));
                oval(image, 10, 11, 12, 10, secondary);
                rect(image, 5, 14, 10, 17, accent);
                rect(image, 21, 14, 26, 17, accent);
            }
            case PRESS -> {
                rect(image, 8, 7, 23, 10, darken(shell, 40));
                rect(image, 13, 10, 18, 23, accent);
                rect(image, 8, 22, 23, 25, secondary);
            }
            case PRECISION -> {
                rect(image, 8, 8, 23, 23, darken(accent, 82));
                rect(image, 10, 10, 21, 21, 0xFF111A28);
                line(image, 10, 15, 21, 15, accent);
                line(image, 15, 10, 15, 21, secondary);
            }
            default -> {
                rect(image, 10, 10, 21, 21, darken(shell, 52));
                rect(image, 12, 12, 19, 19, accent);
                line(image, 8, 16, 23, 16, secondary);
            }
        }
        point(image, 5, 5, 0xFFEAF4FF);
        point(image, 26, 26, 0xFF040609);
    }

    private void machineBottom(BufferedImage image, IndustrialProcessMachine machine) {
        int shell = machine.module() == IndustrialProcessModule.PRIMITIVE ? 0xFF76492D : 0xFF37434E;
        int accent = machineAccent(machine);
        MachineFace face = faceFamily(machineVisual(machine));
        fill(image, darken(shell, 88));
        rect(image, 2, 2, 29, 29, darken(shell, 44));
        rect(image, 5, 5, 26, 26, shell);
        rect(image, 8, 8, 23, 23, darken(shell, 64));
        switch (face) {
            case TOWER -> {
                rect(image, 13, 6, 18, 25, darken(accent, 52));
                line(image, 12, 8, 12, 23, 0xFF070A0D);
                line(image, 19, 8, 19, 23, 0xFF070A0D);
            }
            case MILL, REACTOR, TANK, ELECTROLYZER -> oval(image, 9, 9, 14, 14, darken(accent, 58));
            case PRESS -> {
                rect(image, 7, 13, 24, 18, darken(accent, 54));
                rect(image, 13, 8, 18, 23, 0xFF090D12);
            }
            default -> {
                rect(image, 11, 11, 20, 20, darken(accent, 62));
                line(image, 8, 15, 23, 15, 0xFF0A0E13);
            }
        }
    }

    private void machineChassis(BufferedImage image, int shell, int panel, int accent) {
        fill(image, 0xFF080C10);
        rect(image, 1, 1, 30, 30, 0xFF05080B);
        rect(image, 2, 2, 29, 29, darken(shell, 54));
        rect(image, 4, 4, 27, 27, shell);
        rect(image, 6, 6, 25, 25, panel);
        line(image, 5, 5, 26, 5, lighten(shell, 58));
        line(image, 5, 26, 26, 26, 0xFF050709);
        line(image, 5, 6, 5, 25, lighten(shell, 22));
        line(image, 26, 6, 26, 25, darken(shell, 60));
        rect(image, 7, 23, 10, 24, darken(accent, 28));
        rect(image, 21, 23, 24, 24, accent);
        point(image, 8, 24, 0xFF6FE8A0);
        point(image, 22, 23, 0xFFFFFFFF);
    }

    private void crusherFace(BufferedImage image, int shell, int accent, int secondary) {
        polygon(image, new int[]{8, 23, 12, 17, 19, 13, 23, 23},
                new int[]{9, 9, 21, 21, 9, 9, 23, 23}, darken(shell, 44));
        polygon(image, new int[]{10, 12, 15, 18, 20, 18, 15, 12},
                new int[]{10, 15, 20, 15, 10, 10, 16, 16}, accent);
        line(image, 11, 11, 19, 19, 0xFF12181D);
        line(image, 19, 11, 11, 19, secondary);
        for (int x = 10; x <= 20; x += 3) {
            line(image, x, 20, x + 2, 17, lighten(accent, 52));
        }
        rect(image, 12, 7, 19, 10, secondary);
    }

    private void millFace(BufferedImage image, int shell, int accent, int secondary) {
        rect(image, 7, 12, 24, 20, darken(shell, 36));
        oval(image, 9, 10, 14, 12, accent);
        oval(image, 11, 12, 10, 8, darken(accent, 76));
        oval(image, 14, 14, 4, 4, secondary);
        rect(image, 6, 14, 9, 18, secondary);
        rect(image, 23, 14, 26, 18, secondary);
        line(image, 11, 11, 21, 11, lighten(accent, 54));
    }

    private void separatorFace(BufferedImage image, int shell, int accent, int secondary) {
        rect(image, 8, 8, 23, 22, darken(shell, 42));
        for (int x = 10; x <= 21; x += 4) {
            line(image, x, 10, x, 20, accent);
            line(image, x + 1, 10, x + 1, 20, secondary);
        }
        rect(image, 7, 11, 10, 18, secondary);
        rect(image, 22, 11, 25, 18, accent);
        line(image, 9, 21, 22, 21, lighten(accent, 34));
    }

    private void furnaceFace(BufferedImage image, int shell, int accent, int secondary) {
        rect(image, 9, 10, 22, 23, darken(shell, 42));
        rect(image, 11, 12, 20, 21, darken(accent, 84));
        oval(image, 12, 15, 8, 6, accent);
        rect(image, 14, 7, 18, 12, secondary);
        rect(image, 7, 20, 10, 23, darken(shell, 70));
        rect(image, 21, 20, 24, 23, darken(shell, 70));
        point(image, 15, 16, 0xFFFFF1B0);
        point(image, 17, 18, 0xFFFFB14E);
    }

    private void reactorFace(BufferedImage image, int shell, int accent, int secondary) {
        oval(image, 9, 8, 14, 16, darken(shell, 38));
        oval(image, 11, 10, 10, 12, darken(accent, 56));
        rect(image, 13, 11, 18, 20, accent);
        rect(image, 7, 13, 11, 17, secondary);
        rect(image, 21, 13, 25, 17, secondary);
        line(image, 12, 10, 20, 10, lighten(accent, 46));
        line(image, 12, 21, 20, 21, darken(accent, 54));
        point(image, 15, 13, 0xFFE9FBFF);
    }

    private void towerFace(BufferedImage image, int shell, int accent, int secondary) {
        rect(image, 12, 7, 19, 24, darken(shell, 36));
        rect(image, 14, 8, 17, 23, accent);
        for (int y = 10; y <= 21; y += 4) {
            line(image, 12, y, 19, y, secondary);
        }
        rect(image, 8, 18, 12, 21, secondary);
        rect(image, 19, 11, 23, 14, secondary);
        point(image, 15, 9, 0xFFEAF7FF);
    }

    private void electrolyzerFace(BufferedImage image, int shell, int accent, int secondary) {
        rect(image, 8, 12, 23, 22, darken(shell, 38));
        rect(image, 10, 15, 21, 20, darken(accent, 48));
        line(image, 12, 9, 12, 19, secondary);
        line(image, 19, 9, 19, 19, accent);
        rect(image, 10, 9, 14, 11, secondary);
        rect(image, 17, 9, 21, 11, accent);
        for (int x = 11; x <= 20; x += 3) {
            point(image, x, 14, lighten(accent, 86));
        }
    }

    private void pressFace(BufferedImage image, int shell, int accent, int secondary) {
        rect(image, 8, 8, 23, 11, darken(shell, 34));
        rect(image, 13, 10, 18, 19, accent);
        rect(image, 8, 20, 23, 23, secondary);
        rect(image, 10, 11, 13, 18, darken(shell, 50));
        rect(image, 18, 11, 21, 18, darken(shell, 50));
        line(image, 8, 20, 23, 20, lighten(secondary, 44));
    }

    private void textileFace(BufferedImage image, int shell, int accent, int secondary) {
        oval(image, 8, 11, 7, 8, accent);
        oval(image, 18, 11, 7, 8, secondary);
        oval(image, 10, 13, 3, 4, darken(accent, 66));
        oval(image, 20, 13, 3, 4, darken(secondary, 66));
        line(image, 13, 14, 20, 14, 0xFFE6E2CF);
        line(image, 13, 17, 20, 17, 0xFFC8B870);
        rect(image, 7, 20, 25, 22, darken(shell, 42));
    }

    private void harvesterFace(BufferedImage image, int shell, int accent, int secondary) {
        rect(image, 8, 11, 23, 19, darken(shell, 38));
        rect(image, 10, 9, 20, 13, accent);
        for (int x = 8; x <= 23; x += 3) {
            line(image, x, 20, x + 1, 23, secondary);
        }
        rect(image, 20, 8, 24, 18, darken(accent, 54));
        point(image, 12, 10, 0xFFFFE9A8);
    }

    private void tankFace(BufferedImage image, int shell, int accent, int secondary) {
        rect(image, 9, 8, 22, 23, darken(shell, 36));
        rect(image, 11, 11, 20, 21, darken(accent, 64));
        rect(image, 12, 16, 19, 20, accent);
        line(image, 12, 16, 19, 16, lighten(accent, 72));
        rect(image, 7, 11, 10, 20, secondary);
        for (int y = 12; y <= 19; y += 3) {
            point(image, 8, y, 0xFFE9F6FF);
        }
        line(image, 10, 9, 21, 9, lighten(shell, 44));
    }

    private void precisionFace(BufferedImage image, int shell, int accent, int secondary) {
        rect(image, 8, 8, 23, 23, darken(accent, 82));
        rect(image, 10, 10, 21, 21, 0xFF101929);
        for (int x = 11; x <= 20; x += 3) {
            line(image, x, 11, x, 20, darken(accent, 28));
        }
        for (int y = 11; y <= 20; y += 3) {
            line(image, 11, y, 20, y, darken(secondary, 18));
        }
        line(image, 9, 22, 23, 8, accent);
        line(image, 11, 22, 25, 8, secondary);
        point(image, 17, 13, 0xFFFFFFFF);
    }

    private void controlFace(BufferedImage image, int shell, int accent, int secondary) {
        rect(image, 8, 8, 23, 22, darken(shell, 42));
        rect(image, 10, 10, 21, 15, darken(accent, 72));
        for (int x = 11; x <= 20; x += 3) {
            point(image, x, 12, accent);
        }
        rect(image, 10, 17, 13, 20, secondary);
        rect(image, 15, 17, 18, 20, accent);
        rect(image, 20, 17, 21, 20, secondary);
    }

    private static MachineVisual machineVisual(IndustrialProcessMachine machine) {
        String id = machine.id();
        if (machine.module() == IndustrialProcessModule.PRIMITIVE) {
            if (id.contains("mortar")) {
                return MachineVisual.PRIMITIVE_MORTAR;
            }
            if (id.contains("kiln")) {
                return MachineVisual.PRIMITIVE_KILN;
            }
            if (id.contains("comminutor")) {
                return MachineVisual.PRIMITIVE_GRINDER;
            }
            return MachineVisual.PRIMITIVE_TANK;
        }
        if (machine.module() == IndustrialProcessModule.PRECISION_MANUFACTURING) {
            if (id.endsWith("_line")) {
                return MachineVisual.ENGINEERING_LINE;
            }
            if (id.contains("cnc") || id.contains("five_axis") || id.contains("ultra_precision_lathe")) {
                return MachineVisual.CNC_CENTER;
            }
            if (id.contains("edm")) {
                return MachineVisual.EDM_MACHINE;
            }
            if (id.contains("waterjet")) {
                return MachineVisual.WATERJET_CUTTER;
            }
            if (id.contains("laser") || id.contains("direct_write")) {
                return MachineVisual.LASER_CUTTER;
            }
            if (id.contains("photolithography") || id.contains("electron_beam_lithography")) {
                return MachineVisual.PHOTOLITHOGRAPHY;
            }
            if (id.contains("cvd") || id.contains("pvd") || id.contains("ald") || id.contains("mbe")
                    || id.contains("transparent_conductive") || id.contains("superconducting_film")) {
                return MachineVisual.VACUUM_DEPOSITION;
            }
            if (id.contains("quantum") || id.contains("superconducting") || id.contains("topological")
                    || id.contains("two_dimensional") || id.contains("time_crystal") || id.contains("dark_matter")
                    || id.contains("subspace") || id.contains("squid")) {
                return MachineVisual.QUANTUM_FABRICATOR;
            }
            if (id.contains("nano") || id.contains("multiphoton") || id.contains("molecular_assembler")
                    || id.contains("self_assembly")) {
                return MachineVisual.NANO_FABRICATOR;
            }
            return MachineVisual.WAFER_TOOL;
        }
        if (machine.module() == IndustrialProcessModule.PETROLEUM) {
            if (id.contains("storage")) {
                return MachineVisual.PETROLEUM_STORAGE;
            }
            if (id.contains("drilling") || id.contains("oil_gas_separator") || id.contains("desalter")) {
                return MachineVisual.PETROLEUM_SEPARATOR;
            }
            if (id.contains("cracking") || id.contains("coker") || id.contains("reformer") || id.contains("hydrotreating")
                    || id.contains("steam_cracker")) {
                return MachineVisual.PETROLEUM_CRACKER;
            }
            if (id.contains("poly") || id.contains("styrene") || id.contains("ethylene_glycol")) {
                return MachineVisual.PETROLEUM_POLYMER;
            }
            return MachineVisual.CHEMICAL_REFINERY;
        }
        if (id.endsWith("_line")) return MachineVisual.ENGINEERING_LINE;
        if (id.contains("harvester")) return MachineVisual.HARVESTER;
        if (id.contains("jaw_crusher")) return MachineVisual.JAW_CRUSHER;
        if (id.contains("cone_crusher")) return MachineVisual.CONE_CRUSHER;
        if (id.contains("crusher") || id.contains("comminutor")) return MachineVisual.JAW_CRUSHER;
        if (id.contains("ball_mill")) return MachineVisual.BALL_MILL;
        if (id.contains("screening")) return MachineVisual.SCREENING;
        if (id.contains("shaking_table")) return MachineVisual.SHAKING_TABLE;
        if (id.contains("jig")) return MachineVisual.JIG_SEPARATOR;
        if (id.contains("flotation")) return MachineVisual.FLOTATION_CELL;
        if (id.contains("magnetic")) return MachineVisual.MAGNETIC_SEPARATOR;
        if (id.contains("filter")) return MachineVisual.FILTER_PRESS;
        if (id.contains("washer") || id.contains("washing")) return MachineVisual.WASHER;
        if (id.contains("dehuller")) return MachineVisual.DEHULLER;
        if (id.contains("thresher")) return MachineVisual.THRESHER;
        if (id.contains("drying")) return MachineVisual.DRYER;
        if (id.contains("coke_oven")) return MachineVisual.COKE_OVEN;
        if (id.contains("blast_furnace")) return MachineVisual.BLAST_FURNACE;
        if (id.contains("converter") || id.contains("converting")) return MachineVisual.CONVERTER;
        if (id.contains("arc_furnace")) return MachineVisual.ARC_FURNACE;
        if (id.contains("rotary_kiln")) return MachineVisual.ROTARY_KILN;
        if (id.contains("reduction_furnace")) return MachineVisual.REDUCTION_FURNACE;
        if (id.contains("furnace") || id.contains("kiln") || id.contains("oven") || id.contains("roasting")) {
            return MachineVisual.HEARTH_FURNACE;
        }
        if (id.contains("molecular_sieve")) return MachineVisual.MOLECULAR_SIEVE;
        if (id.contains("distillation")) return MachineVisual.DISTILLATION_TOWER;
        if (id.contains("extraction_tower") || id.contains("extraction_column")) return MachineVisual.EXTRACTION_TOWER;
        if (id.contains("ion_exchange")) return MachineVisual.ION_EXCHANGE_COLUMN;
        if (id.contains("tower") || id.contains("column")) return MachineVisual.DISTILLATION_TOWER;
        if (id.contains("molten_salt")) return MachineVisual.MOLTEN_SALT_CELL;
        if (id.contains("electrolytic") || id.contains("electrolysis")) return MachineVisual.ELECTROLYTIC_CELL;
        if (id.contains("rolling_mill")) return MachineVisual.ROLLING_MILL;
        if (id.contains("caster") || id.contains("casting")) return MachineVisual.CASTING_LINE;
        if (id.contains("extrusion")) return MachineVisual.EXTRUDER;
        if (id.contains("drawing")) return MachineVisual.WIRE_DRAWER;
        if (id.contains("molder") || id.contains("former")) return MachineVisual.MOLDER;
        if (id.contains("spinning")) return MachineVisual.SPINNING_MACHINE;
        if (id.contains("loom")) return MachineVisual.LOOM;
        if (id.contains("rope_maker")) return MachineVisual.ROPE_MAKER;
        if (id.contains("carding")) return MachineVisual.CARDING_MACHINE;
        if (id.contains("decorticator")) return MachineVisual.DECORTICATOR;
        if (id.contains("press") || id.contains("roller") || id.contains("slicing")) return MachineVisual.PRESS;
        if (id.contains("fermentation")) return MachineVisual.FERMENTER;
        if (id.contains("clarification")) return MachineVisual.CLARIFIER;
        if (id.contains("tank") || id.contains("vat") || id.contains("pool") || id.contains("trough")) {
            return id.contains("process") ? MachineVisual.PROCESS_TANK : MachineVisual.PROCESS_TANK;
        }
        if (id.contains("kettle")) return MachineVisual.KETTLE;
        if (id.contains("vessel")) return MachineVisual.PROCESS_VESSEL;
        if (id.contains("reactor") || id.contains("digestion") || id.contains("treatment")
                || id.contains("leach") || id.contains("hydrolysis") || id.contains("esterification")
                || id.contains("polymerization") || id.contains("chlorination") || id.contains("decomposition")
                || id.contains("deaerator") || id.contains("crystallizer")) {
            return MachineVisual.REACTOR;
        }
        return MachineVisual.CONTROL;
    }

    private static MachineFace faceFamily(MachineVisual visual) {
        return switch (visual) {
            case PRIMITIVE_MORTAR, PRIMITIVE_GRINDER, JAW_CRUSHER, CONE_CRUSHER -> MachineFace.CRUSHER;
            case BALL_MILL, ROLLING_MILL, WIRE_DRAWER, CARDING_MACHINE -> MachineFace.MILL;
            case SCREENING, JIG_SEPARATOR, SHAKING_TABLE, FLOTATION_CELL, MAGNETIC_SEPARATOR, FILTER_PRESS,
                    WASHER, DEHULLER, THRESHER, CLARIFIER -> MachineFace.SEPARATOR;
            case PRIMITIVE_KILN, HEARTH_FURNACE, COKE_OVEN, BLAST_FURNACE, CONVERTER, ARC_FURNACE, ROTARY_KILN,
                    REDUCTION_FURNACE, DRYER -> MachineFace.FURNACE;
            case REACTOR, KETTLE, PROCESS_VESSEL, FERMENTER, PETROLEUM_CRACKER, PETROLEUM_POLYMER,
                    CHEMICAL_REFINERY -> MachineFace.REACTOR;
            case DISTILLATION_TOWER, EXTRACTION_TOWER, ION_EXCHANGE_COLUMN, MOLECULAR_SIEVE -> MachineFace.TOWER;
            case ELECTROLYTIC_CELL, MOLTEN_SALT_CELL -> MachineFace.ELECTROLYZER;
            case PRESS, CASTING_LINE, EXTRUDER, MOLDER, DECORTICATOR -> MachineFace.PRESS;
            case SPINNING_MACHINE, LOOM, ROPE_MAKER -> MachineFace.TEXTILE;
            case HARVESTER -> MachineFace.HARVESTER;
            case PRIMITIVE_TANK, PROCESS_TANK, PETROLEUM_STORAGE, PETROLEUM_SEPARATOR -> MachineFace.TANK;
            case CNC_CENTER, EDM_MACHINE, LASER_CUTTER, WATERJET_CUTTER, WAFER_TOOL, PHOTOLITHOGRAPHY,
                    VACUUM_DEPOSITION, NANO_FABRICATOR, QUANTUM_FABRICATOR -> MachineFace.PRECISION;
            case ENGINEERING_LINE, CONTROL -> MachineFace.CONTROL;
        };
    }

    private void visualBadge(BufferedImage image, MachineVisual visual, int accent, int secondary) {
        int code = visual.ordinal();
        int x = 8;
        int y = 7;
        rect(image, x - 1, y - 1, x + 7, y + 4, 0xFF070A0D);
        for (int bit = 0; bit < 6; bit++) {
            if ((code & (1 << bit)) != 0) {
                int px = x + (bit % 3) * 2;
                int py = y + (bit / 3) * 2;
                rect(image, px, py, px + 1, py + 1, bit % 2 == 0 ? accent : secondary);
            }
        }
        switch (visual) {
            case BLAST_FURNACE, ARC_FURNACE, HEARTH_FURNACE -> line(image, 22, 8, 25, 11, 0xFFFFD26A);
            case DISTILLATION_TOWER, EXTRACTION_TOWER, ION_EXCHANGE_COLUMN, MOLECULAR_SIEVE ->
                    line(image, 22, 8, 22, 13, secondary);
            case ELECTROLYTIC_CELL, MOLTEN_SALT_CELL -> {
                point(image, 23, 8, 0xFFE4F8FF);
                point(image, 25, 10, 0xFFE4F8FF);
            }
            case CNC_CENTER, EDM_MACHINE, LASER_CUTTER, WATERJET_CUTTER -> {
                line(image, 22, 8, 25, 11, accent);
                line(image, 25, 8, 22, 11, secondary);
            }
            case WAFER_TOOL, PHOTOLITHOGRAPHY, VACUUM_DEPOSITION, NANO_FABRICATOR, QUANTUM_FABRICATOR ->
                    oval(image, 22, 8, 4, 4, accent);
            default -> {
            }
        }
    }

    private void tierNotches(BufferedImage image, IndustrialProcessMachine machine, int accent) {
        int level;
        int energy = machine.energyPerTick();
        if (energy <= 0) level = 1;
        else if (energy <= 16) level = 2;
        else if (energy <= 36) level = 3;
        else if (energy <= 72) level = 4;
        else if (energy <= 260) level = 5;
        else if (energy <= 760) level = 6;
        else level = 7;
        for (int index = 0; index < 7; index++) {
            int color = index < level ? accent : 0xFF151B20;
            rect(image, 8 + index * 2, 25, 9 + index * 2, 26, color);
        }
    }

    private static int machineAccent(IndustrialProcessMachine machine) {
        return switch (machine.module().name()) {
            case "PRIMITIVE" -> 0xFFD39A57;
            case "SORGHUM" -> 0xFFE0B64F;
            case "RUBBER_TREE" -> 0xFFD9E8D5;
            case "OIL_PALM" -> 0xFFE49A2E;
            case "PINE_TREE" -> 0xFFD89B37;
            case "EUCALYPTUS_TREE" -> 0xFF7BCB9A;
            case "EUCOMMIA_TREE" -> 0xFFB5CA5D;
            case "LACQUER_TREE" -> 0xFFC34C32;
            case "CASTOR" -> 0xFFCCA459;
            case "SISAL" -> 0xFFC4C269;
            case "JOJOBA" -> 0xFF88B5E8;
            case "IRON_METALLURGY" -> 0xFFB2BBC5;
            case "COPPER_METALLURGY" -> 0xFFD47742;
            case "ALUMINUM_METALLURGY" -> 0xFFC8D6E2;
            case "CHLOR_ALKALI" -> 0xFF9DE4FF;
            case "ELECTROCHEMISTRY" -> 0xFF4AD9E8;
            case "NANOMATERIALS" -> 0xFF83E1CB;
            case "CRYOGENIC_ENGINEERING" -> 0xFF8FCBFF;
            case "OPTICS" -> 0xFF9BD9FF;
            case "FLUID_DYNAMICS" -> 0xFF4AB4E8;
            case "NUCLEAR_FUEL_CYCLE" -> 0xFFA6D75C;
            case "CERAMICS" -> 0xFFE6C898;
            case "TEXTILE_COMPOSITES" -> 0xFFB99A6E;
            case "SURFACE_ENGINEERING" -> 0xFFB9C8D2;
            case "POWDER_METALLURGY" -> 0xFF93A3AA;
            case "PAPER_PACKAGING" -> 0xFFE9DFC2;
            case "BIOCHEMISTRY" -> 0xFF88CC7A;
            case "REFRIGERATION" -> 0xFF76C8EE;
            case "INDUSTRIAL_GASES" -> 0xFFB6E9F8;
            case "FUSION_FUEL" -> 0xFF82E4D0;
            case "HELIUM3_EXTRACTION" -> 0xFFB7DDFF;
            case "SUPERALLOYS" -> 0xFFC9A76A;
            case "SILICON_INDUSTRY" -> 0xFF75C7E5;
            case "PRECIOUS_METAL" -> 0xFFE7C350;
            case "NONFERROUS_METALLURGY" -> 0xFF91B1C2;
            case "REFRACTORY_METALLURGY" -> 0xFF8E9AA9;
            case "RARE_EARTH_METALLURGY" -> 0xFFB289D8;
            case "DISPERSED_METAL_RECOVERY" -> 0xFFA8897A;
            case "NONMETALLIC_MINERALS" -> 0xFFC6B99E;
            case "PETROLEUM" -> 0xFFB97735;
            case "PRECISION_MANUFACTURING" -> 0xFF8BB8FF;
            default -> 0xFF58C7D9;
        };
    }

    private void hydraulicPipeTexture(BufferedImage image, HydraulicPipeSpec pipe, boolean end) {
        int base = hydraulicColor(pipe.id());
        int dark = shade(base, 0.48F);
        int light = lighten(base, 52);
        fill(image, dark);
        if (end) {
            oval(image, 3, 3, 10, 10, 0xFF101820);
            oval(image, 5, 5, 6, 6, 0xFF1E8EC4);
            line(image, 4, 4, 11, 4, light);
        } else {
            rect(image, 0, 4, 15, 11, base);
            rect(image, 0, 6, 15, 9, dark);
            line(image, 0, 4, 15, 4, light);
            line(image, 3, 5, 3, 10, 0xFF252E38);
            line(image, 12, 5, 12, 10, 0xFF252E38);
        }
    }

    private void pneumaticPipeTexture(BufferedImage image, PneumaticPipeSpec pipe, boolean end) {
        int base = pipe.id().contains("copper") ? 0xFFC98748
                : pipe.id().contains("aluminum") ? 0xFFB8CBD0
                : pipe.id().contains("plastic") ? 0xFF6F9CC2
                : pipe.id().contains("stainless") ? 0xFFA8BCC4 : 0xFF70808A;
        int dark = shade(base, 0.45F);
        int light = lighten(base, 62);
        fill(image, dark);
        rect(image, 2, 2, 13, 13, base);
        rect(image, 3, 3, 12, 4, light);
        if (end) {
            rect(image, 4, 4, 11, 11, dark);
            rect(image, 5, 5, 10, 10, 0xFFB8F2FF);
            rect(image, 6, 6, 9, 9, 0xFF397AA3);
        } else {
            rect(image, 1, 7, 14, 8, 0xFFB8F2FF);
            rect(image, 7, 1, 8, 14, 0xFFB8F2FF);
        }
    }

    private void hydraulicDeviceTexture(BufferedImage image, HydraulicDeviceSpec device, int face) {
        int base = hydraulicColor(device.id());
        int dark = shade(base, 0.42F);
        int light = lighten(base, 56);
        fill(image, dark);
        rect(image, 1, 1, 14, 14, base);
        rect(image, 2, 2, 13, 13, shade(base, 0.72F));
        if (face == 0) {
            switch (device.kind()) {
                case FLOW_METER, PRESSURE_GAUGE, THERMOMETER, LEVEL_GAUGE -> {
                    oval(image, 4, 3, 8, 8, 0xFF15222D);
                    oval(image, 5, 4, 6, 6, 0xFF77D9FF);
                    line(image, 8, 7, 11, 5, 0xFFFFFFFF);
                    rect(image, 6, 12, 9, 13, 0xFFFF5A4A);
                }
                case GLOBE_VALVE, BALL_VALVE, CHECK_VALVE, PRESSURE_REDUCING_VALVE, SAFETY_VALVE -> {
                    rect(image, 2, 6, 13, 9, 0xFF16212A);
                    oval(image, 5, 4, 6, 6, light);
                    line(image, 8, 1, 8, 5, 0xFFCED8E0);
                }
                case DISTRIBUTOR -> {
                    oval(image, 5, 5, 6, 6, 0xFF17232D);
                    line(image, 8, 8, 2, 3, light);
                    line(image, 8, 8, 13, 3, light);
                    line(image, 8, 8, 3, 13, light);
                    line(image, 8, 8, 12, 13, light);
                }
                case FILTER -> {
                    for (int row = 4; row <= 11; row += 2) line(image, 3, row, 12, row, light);
                }
                default -> {
                    oval(image, 3, 3, 10, 10, 0xFF202C36);
                    oval(image, 5, 5, 6, 6, light);
                    rect(image, 7, 1, 8, 14, 0xFF1A242C);
                }
            }
        } else if (face == 4) {
            rect(image, 3, 3, 12, 12, shade(base, 0.55F));
            oval(image, 5, 5, 6, 6, 0xFF1E9AD0);
        } else {
            line(image, 2, 3, 13, 3, light);
            line(image, 2, 12, 13, 12, dark);
        }
    }

    private static int hydraulicColor(String id) {
        if (id.contains("titanium")) return 0xFF98B8D1;
        if (id.contains("stainless")) return 0xFFB7C4CC;
        if (id.contains("steel")) return 0xFF818C96;
        if (id.contains("copper")) return 0xFFC77A42;
        if (id.contains("pvc")) return 0xFF6E8FA8;
        if (id.contains("polyethylene")) return 0xFFD9D8C2;
        if (id.contains("vacuum")) return 0xFF725DB4;
        if (id.contains("filter")) return 0xFF6EC5A3;
        if (id.contains("meter") || id.contains("gauge") || id.contains("thermometer")) return 0xFF50BCE8;
        return 0xFF5E8EA8;
    }

    private void hydraulicFittingTexture(BufferedImage image, HydraulicFitting fitting) {
        fill(image, 0x00000000);
        int metal = fitting.id().contains("filter") ? 0xFF5AAE8B : 0xFFB57843;
        int dark = shade(metal, 0.46F);
        if (fitting.id().contains("filter")) {
            rect(image, 4, 2, 11, 13, dark);
            rect(image, 5, 3, 10, 12, metal);
            for (int row = 5; row <= 10; row += 2) line(image, 5, row, 10, row, 0xFFE4F5D8);
            return;
        }
        if (fitting.id().contains("tee")) {
            rect(image, 2, 7, 13, 10, metal);
            rect(image, 7, 2, 10, 13, metal);
        } else if (fitting.id().contains("elbow")) {
            rect(image, 3, 8, 11, 11, metal);
            rect(image, 8, 4, 11, 11, metal);
        } else if (fitting.id().contains("flange")) {
            oval(image, 3, 3, 10, 10, metal);
            oval(image, 6, 6, 4, 4, dark);
        } else {
            rect(image, 3, 6, 12, 9, metal);
            rect(image, 5, 5, 10, 10, dark);
        }
        line(image, 3, 6, 12, 6, lighten(metal, 64));
    }

    private static int machineSecondaryAccent(IndustrialProcessMachine machine) {
        int accent = machineAccent(machine);
        return machine.module() == IndustrialProcessModule.PRIMITIVE ? shade(accent, 0.72F) : lighten(accent, 48);
    }

    private enum MaterialVisual {
        ORE,
        POWDER,
        INGOT,
        CRYSTAL,
        PELLET,
        SHEET,
        FIBER,
        ORGANIC,
        LIQUID,
        VESSEL,
        BRICK,
        RUBBER,
        RING,
        ROD,
        WAFER,
        COMPONENT,
        SPECIMEN
    }

    private enum MachineFace {
        CRUSHER,
        MILL,
        SEPARATOR,
        FURNACE,
        REACTOR,
        TOWER,
        ELECTROLYZER,
        PRESS,
        TEXTILE,
        HARVESTER,
        TANK,
        PRECISION,
        CONTROL
    }

    /**
     * Exactly sixty-four visual process families. The icon face identifies the operation and
     * the six-bit badge distinguishes subtypes that share a physical machine silhouette.
     */
    private enum MachineVisual {
        PRIMITIVE_MORTAR,
        PRIMITIVE_KILN,
        PRIMITIVE_GRINDER,
        PRIMITIVE_TANK,
        HARVESTER,
        JAW_CRUSHER,
        CONE_CRUSHER,
        BALL_MILL,
        SCREENING,
        JIG_SEPARATOR,
        SHAKING_TABLE,
        FLOTATION_CELL,
        MAGNETIC_SEPARATOR,
        FILTER_PRESS,
        WASHER,
        DEHULLER,
        THRESHER,
        DRYER,
        HEARTH_FURNACE,
        COKE_OVEN,
        BLAST_FURNACE,
        CONVERTER,
        ARC_FURNACE,
        ROTARY_KILN,
        REDUCTION_FURNACE,
        REACTOR,
        KETTLE,
        PROCESS_VESSEL,
        FERMENTER,
        PROCESS_TANK,
        CLARIFIER,
        DISTILLATION_TOWER,
        EXTRACTION_TOWER,
        ION_EXCHANGE_COLUMN,
        MOLECULAR_SIEVE,
        ELECTROLYTIC_CELL,
        MOLTEN_SALT_CELL,
        PRESS,
        ROLLING_MILL,
        CASTING_LINE,
        EXTRUDER,
        WIRE_DRAWER,
        MOLDER,
        SPINNING_MACHINE,
        LOOM,
        ROPE_MAKER,
        CARDING_MACHINE,
        DECORTICATOR,
        CNC_CENTER,
        EDM_MACHINE,
        LASER_CUTTER,
        WATERJET_CUTTER,
        WAFER_TOOL,
        PHOTOLITHOGRAPHY,
        VACUUM_DEPOSITION,
        NANO_FABRICATOR,
        QUANTUM_FABRICATOR,
        PETROLEUM_SEPARATOR,
        PETROLEUM_STORAGE,
        PETROLEUM_CRACKER,
        PETROLEUM_POLYMER,
        CHEMICAL_REFINERY,
        ENGINEERING_LINE,
        CONTROL
    }

    private void plantTextures(CachedOutput cachedOutput, String id, int base, boolean tall) throws IOException {
        save(cachedOutput, "textures/item/" + id + "_seeds.png", 64, true, image -> seedTexture64(image, base));
        for (int age = 0; age <= 7; age++) {
            final int cropAge = age;
            if (tall) {
                save(cachedOutput, "textures/block/" + id + "_crop_lower_stage" + cropAge + ".png", 64, true,
                        image -> cropTexture64(image, id, base, cropAge, false));
                save(cachedOutput, "textures/block/" + id + "_crop_upper_stage" + cropAge + ".png", 64, true,
                        image -> cropTexture64(image, id, base, cropAge, true));
            } else {
                save(cachedOutput, "textures/block/" + id + "_crop_stage" + cropAge + ".png", 64, true,
                        image -> cropTexture64(image, id, base, cropAge, false));
            }
        }
    }

    private void seedTexture64(BufferedImage image, int base) {
        fill(image, 0x00000000);
        int dark = shade(base, 0.42F);
        int light = shade(base, 1.55F);
        for (int seed = 0; seed < 5; seed++) {
            int x = 16 + Math.floorMod(seed * 11, 27);
            int y = 25 + Math.floorMod(seed * 7, 17);
            oval(image, x, y, 14, 11, dark);
            oval(image, x + 2, y + 1, 10, 8, base);
            point(image, x + 4, y + 2, light);
        }
    }

    private void cropTexture64(BufferedImage image, String id, int base, int age, boolean upper) {
        fill(image, 0x00000000);
        if (id.equals("sorghum")) {
            sorghumCropTexture64(image, base, age, upper);
            return;
        }
        if (id.equals("oil_palm")) {
            oilPalmCropTexture64(image, base, age, upper);
            return;
        }
        if (id.equals("rubber_tree")) {
            rubberCropTexture64(image, base, age, upper);
            return;
        }
        if (id.equals("sisal")) {
            sisalCropTexture64(image, base, age, upper);
            return;
        }
        if (id.equals("castor") || id.equals("jojoba")) {
            shrubCropTexture64(image, id, base, age);
            return;
        }
    }

    private void sorghumCropTexture64(BufferedImage image, int base, int age, boolean upper) {
        int stem = 0xFF6B7A32;
        int sheath = 0xFF84943B;
        int leafDark = 0xFF3E6B37;
        int leaf = age >= 6 ? 0xFF859845 : 0xFF5D873F;
        int leafLight = age >= 6 ? 0xFFB0A952 : 0xFF82AC55;
        int grainDark = 0xFF8C5729;
        int grain = 0xFFE0B848;
        int grainLight = 0xFFFFE68A;
        int baseY = upper ? 63 : 58;
        int tipY = upper ? Math.max(5, 48 - age * 5) : Math.max(21, 58 - age * 4);
        int stemTop = upper ? 9 : Math.max(17, tipY);

        rect(image, 30, stemTop, 34, baseY, stem);
        rect(image, 32, stemTop + 1, 34, baseY, sheath);
        for (int node = baseY - 7; node > stemTop + 4; node -= 10) {
            rect(image, 29, node, 35, node + 2, 0xFF4D6430);
            line(image, 31, node + 1, 34, node + 1, leafLight);
        }

        int leaves = Math.min(6, Math.max(1, age));
        for (int leafIndex = 0; leafIndex < leaves; leafIndex++) {
            int attachY = baseY - 7 - leafIndex * 8;
            boolean left = (leafIndex & 1) == 0;
            int reachX = left ? 6 + leafIndex * 2 : 57 - leafIndex * 2;
            int reachY = Math.max(8, attachY - 14 - (leafIndex % 3) * 3);
            int midX = left ? 18 + leafIndex : 46 - leafIndex;
            polygon(image,
                    left
                            ? new int[]{32, 27, midX, reachX, midX + 4, 31}
                            : new int[]{32, 37, midX, reachX, midX - 4, 33},
                    left
                            ? new int[]{attachY, attachY - 3, reachY + 4, reachY, reachY + 7, attachY + 2}
                            : new int[]{attachY, attachY - 3, reachY + 4, reachY, reachY + 7, attachY + 2},
                    leafDark);
            polygon(image,
                    left
                            ? new int[]{31, 27, midX + 1, reachX + 3, midX + 5, 32}
                            : new int[]{33, 37, midX - 1, reachX - 3, midX - 5, 32},
                    left
                            ? new int[]{attachY, attachY - 1, reachY + 5, reachY + 2, reachY + 8, attachY + 1}
                            : new int[]{attachY, attachY - 1, reachY + 5, reachY + 2, reachY + 8, attachY + 1},
                    leaf);
            line(image, 32, attachY, reachX + (left ? 3 : -3), reachY + 4, leafLight);
        }

        if (age >= 4 && (upper || age >= 6)) {
            int panicleY = upper ? 5 : Math.max(5, stemTop - 11);
            line(image, 32, stemTop + 5, 32, panicleY + 11, 0xFF786738);
            for (int branch = 0; branch < 8; branch++) {
                boolean left = (branch & 1) == 0;
                int branchY = panicleY + 5 + branch * 4;
                int branchX = left ? 19 + (branch % 3) * 2 : 45 - (branch % 3) * 2;
                line(image, 32, branchY, branchX, branchY - 4, grainDark);
                for (int kernel = 0; kernel < 3; kernel++) {
                    int x = left ? branchX - kernel * 3 : branchX + kernel * 3;
                    int y = branchY - 5 + kernel * 2;
                    oval(image, x, y, 4, 5, grainDark);
                    oval(image, x + 1, y, 2, 3, grain);
                    point(image, x + 1, y + 1, grainLight);
                }
            }
        }
    }

    private void oilPalmCropTexture64(BufferedImage image, int base, int age, boolean upper) {
        int trunkDark = 0xFF4B321E;
        int trunk = 0xFF85542B;
        int trunkLight = 0xFFB77A3B;
        int frondDark = 0xFF294D32;
        int frond = 0xFF4E7C42;
        int frondLight = 0xFF7FA357;
        int crownY = upper ? 33 : Math.max(28, 53 - age * 3);
        int bottom = upper ? 64 : 59;
        int visibleTrunkTop = upper ? 25 : crownY;
        if (age == 0) {
            line(image, 31, 57, 31, 49, trunkDark);
            line(image, 33, 57, 33, 49, trunk);
            palmFrond64(image, 32, 50, 12, 42, frondDark, frond, frondLight);
            palmFrond64(image, 32, 50, 51, 42, frondDark, frond, frondLight);
            return;
        }
        rect(image, 28, visibleTrunkTop, 36, bottom, trunkDark);
        rect(image, 30, visibleTrunkTop, 35, bottom, trunk);
        rect(image, 32, visibleTrunkTop, 34, bottom, trunkLight);
        for (int scar = visibleTrunkTop + 6; scar < bottom; scar += 7) {
            line(image, 29, scar, 35, scar + 2, 0xFF3E2C1C);
            line(image, 31, scar, 34, scar, trunkLight);
        }
        int[][] ends = {
                {4, crownY + 5}, {9, crownY - 8}, {19, crownY - 18},
                {45, crownY - 18}, {55, crownY - 8}, {60, crownY + 5}
        };
        for (int[] end : ends) {
            palmFrond64(image, 32, crownY, end[0], end[1], frondDark, frond, frondLight);
        }
        polygon(image, new int[]{32, 24, 28, 36, 40}, new int[]{crownY - 10, crownY, crownY + 8, crownY + 8, crownY}, frondDark);
        polygon(image, new int[]{32, 26, 29, 35, 38}, new int[]{crownY - 8, crownY, crownY + 6, crownY + 6, crownY}, frond);
        if (age >= 5 && !upper) {
            for (int fruit = 0; fruit < 15; fruit++) {
                int x = 21 + Math.floorMod(fruit * 7, 22);
                int y = crownY + 7 + Math.floorMod(fruit * 5, 13);
                oval(image, x, y, 5, 5, 0xFF71391D);
                oval(image, x + 1, y, 3, 3, fruit % 3 == 0 ? 0xFFE58D25 : 0xFFB95B1E);
                point(image, x + 2, y + 1, 0xFFFFC05B);
            }
        }
    }

    private void palmFrond64(BufferedImage image, int rootX, int rootY, int endX, int endY,
                              int dark, int base, int light) {
        line(image, rootX, rootY, endX, endY, dark);
        line(image, rootX + (endX < rootX ? -1 : 1), rootY - 1, endX, endY, base);
        int steps = 5;
        for (int step = 1; step < steps; step++) {
            float progress = step / (float) steps;
            int x = Math.round(rootX + (endX - rootX) * progress);
            int y = Math.round(rootY + (endY - rootY) * progress);
            int direction = endX < rootX ? -1 : 1;
            line(image, x, y, x + direction * 7, y - 4, dark);
            line(image, x, y + 1, x + direction * 6, y + 4, base);
            point(image, x + direction * 5, y - 3, light);
        }
    }

    private void rubberCropTexture64(BufferedImage image, int base, int age, boolean upper) {
        int trunkDark = 0xFF3D291D;
        int trunk = 0xFF755039;
        int leafDark = 0xFF244B2F;
        int leaf = 0xFF4E813B;
        int leafLight = 0xFF83B95B;
        int crownY = upper ? 30 : Math.max(30, 55 - age * 3);
        int bottom = upper ? 64 : 59;
        if (age <= 1) {
            line(image, 31, 57, 31, 45, trunk);
            rubberLeafCluster64(image, 32, 46, 12, 43, leafDark, leaf, leafLight);
            rubberLeafCluster64(image, 32, 46, 51, 43, leafDark, leaf, leafLight);
            return;
        }
        rect(image, 28, crownY, 36, bottom, trunkDark);
        rect(image, 30, crownY, 34, bottom, trunk);
        for (int branch = 0; branch < 5; branch++) {
            int rootY = crownY + 7 + (branch % 2) * 4;
            int endX = 7 + branch * 12;
            int endY = crownY - 13 + Math.floorMod(branch * 7, 14);
            line(image, 32, rootY, endX + 8, endY + 7, trunkDark);
            rubberLeafCluster64(image, endX + 8, endY + 7, endX, endY, leafDark, leaf, leafLight);
            rubberLeafCluster64(image, endX + 8, endY + 7, endX + 17, endY - 4, leafDark, leaf, leafLight);
        }
    }

    private void rubberLeafCluster64(BufferedImage image, int rootX, int rootY, int leafX, int leafY,
                                     int dark, int base, int light) {
        line(image, rootX, rootY, leafX, leafY, dark);
        for (int leaf = 0; leaf < 3; leaf++) {
            int x = leafX + (leaf - 1) * 6;
            int y = leafY + Math.abs(leaf - 1) * 3;
            polygon(image, new int[]{x, x - 5, x - 2, x + 4, x + 6},
                    new int[]{y, y + 7, y + 13, y + 12, y + 5}, dark);
            polygon(image, new int[]{x, x - 3, x - 1, x + 3, x + 4},
                    new int[]{y + 2, y + 7, y + 11, y + 10, y + 5}, base);
            line(image, x, y + 3, x, y + 10, light);
        }
    }

    private void sisalCropTexture64(BufferedImage image, int base, int age, boolean upper) {
        int dark = 0xFF314B35;
        int leaf = 0xFF6D8A46;
        int leafLight = 0xFFAFBF63;
        int height = 18 + age * 4;
        int rootY = upper ? 63 : 58;
        int centerY = Math.max(7, rootY - Math.min(height, 43));
        int[][] tips = {
                {4, centerY + 19}, {8, centerY + 6}, {17, centerY - 5}, {27, centerY - 12},
                {38, centerY - 11}, {48, centerY - 3}, {57, centerY + 9}, {61, centerY + 22}
        };
        for (int blade = 0; blade < tips.length; blade++) {
            int tipX = tips[blade][0];
            int tipY = Math.max(2, tips[blade][1]);
            int width = blade == 0 || blade == tips.length - 1 ? 3 : 5;
            polygon(image,
                    new int[]{32, 32 - width, tipX, 32 + width},
                    new int[]{rootY, rootY - 2, tipY, rootY + 1},
                    dark);
            polygon(image,
                    new int[]{32, 32 - Math.max(1, width - 2), tipX + (tipX < 32 ? 1 : -1), 32 + Math.max(1, width - 2)},
                    new int[]{rootY - 1, rootY - 3, tipY + 3, rootY},
                    blade % 2 == 0 ? leaf : shade(leaf, 0.82F));
            line(image, 32, rootY - 2, tipX, tipY + 3, leafLight);
            point(image, tipX, tipY, 0xFFD5CF81);
        }
        oval(image, 25, rootY - 7, 15, 9, dark);
        oval(image, 27, rootY - 6, 11, 6, 0xFF7D914B);
        if (age >= 6 && !upper) {
            line(image, 32, rootY - 8, 32, rootY - 23, 0xFF55693A);
            oval(image, 28, rootY - 25, 8, 7, 0xFFE2D771);
        }
    }

    private void shrubCropTexture64(BufferedImage image, String id, int base, int age) {
        int dark = id.equals("castor") ? 0xFF315138 : 0xFF3F5735;
        int leaf = id.equals("castor") ? 0xFF6F9348 : 0xFF718D4A;
        int leafLight = id.equals("castor") ? 0xFFB0C85D : 0xFFACC46A;
        int stem = id.equals("castor") ? 0xFF7A5130 : 0xFF62502F;
        int crownY = 54 - age * 4;
        line(image, 31, 59, 31, Math.max(11, crownY), shade(stem, 0.58F));
        line(image, 33, 59, 33, Math.max(11, crownY), stem);
        int leaves = 2 + Math.min(age, 5);
        for (int leafIndex = 0; leafIndex < leaves; leafIndex++) {
            int x = 8 + Math.floorMod(leafIndex * 13, 42);
            int y = Math.max(5, crownY + Math.floorMod(leafIndex * 9, 24) - 9);
            int rootX = 32 + ((leafIndex & 1) == 0 ? -2 : 2);
            int rootY = 45 - leafIndex * 4;
            line(image, rootX, rootY, x + 8, y + 10, stem);
            if (id.equals("castor")) {
                castorLeaf64(image, x + 8, y + 9, dark, leaf, leafLight);
            } else {
                oval(image, x, y, 17, 11, dark);
                oval(image, x + 2, y + 1, 13, 8, leaf);
                line(image, x + 3, y + 8, x + 13, y + 3, leafLight);
            }
        }
        if (age >= 6) {
            int fruit = id.equals("castor") ? 0xFF9A7B37 : 0xFFC6A949;
            for (int pod = 0; pod < 6; pod++) {
                int x = 19 + Math.floorMod(pod * 7, 22);
                int y = crownY + 15 + Math.floorMod(pod * 5, 13);
                oval(image, x, y, id.equals("castor") ? 7 : 6, id.equals("castor") ? 7 : 8, dark);
                oval(image, x + 1, y + 1, id.equals("castor") ? 5 : 4, id.equals("castor") ? 5 : 6, fruit);
                point(image, x + 2, y + 2, 0xFFFFE69A);
            }
        }
    }

    private void castorLeaf64(BufferedImage image, int centerX, int centerY, int dark, int base, int light) {
        int[][] lobes = {
                {0, -12}, {10, -7}, {12, 3}, {6, 11}, {-6, 11}, {-12, 3}, {-10, -7}
        };
        int[] x = new int[lobes.length + 1];
        int[] y = new int[lobes.length + 1];
        for (int index = 0; index < lobes.length; index++) {
            x[index] = centerX + lobes[index][0];
            y[index] = centerY + lobes[index][1];
        }
        x[lobes.length] = centerX;
        y[lobes.length] = centerY - 5;
        polygon(image, x, y, dark);
        int[][] inner = {
                {0, -9}, {8, -5}, {9, 2}, {5, 8}, {-5, 8}, {-9, 2}, {-8, -5}
        };
        for (int lobe = 0; lobe < inner.length; lobe++) {
            line(image, centerX, centerY, centerX + inner[lobe][0], centerY + inner[lobe][1], base);
            point(image, centerX + inner[lobe][0], centerY + inner[lobe][1], light);
        }
        oval(image, centerX - 3, centerY - 3, 7, 7, base);
        point(image, centerX, centerY - 2, light);
    }

    private void seedTexture(BufferedImage image, int base) {
        fill(image, 0x00000000);
        int dark = shade(base, 0.55F);
        int light = shade(base, 1.35F);
        oval(image, 4, 7, 5, 5, dark);
        oval(image, 7, 5, 5, 5, base);
        point(image, 8, 6, light);
        point(image, 5, 8, light);
    }

    private void cropTexture(BufferedImage image, int base, int age, boolean upper) {
        fill(image, 0x00000000);
        int height = Math.max(2, 3 + age + (upper ? 1 : 0));
        int stem = shade(base, 0.65F);
        int leaf = shade(base, 1.15F);
        line(image, 7, 15, 7, Math.max(1, 15 - height), stem);
        line(image, 8, 15, 8, Math.max(1, 14 - height), stem);
        for (int i = 0; i <= Math.min(age, 6); i++) {
            int y = 14 - i * 2;
            line(image, 7, y, 3 + (i % 2), Math.max(2, y - 2), leaf);
            line(image, 8, y, 12 - (i % 2), Math.max(2, y - 2), leaf);
        }
        if (age >= 6) {
            oval(image, 6, upper ? 5 : 7, 4, 4, shade(base, 1.45F));
        }
    }

    private void tappingKnifeTexture(BufferedImage image) {
        fill(image, 0x00000000);
        rect(image, 22, 42, 35, 56, 0xFF4B2B19);
        rect(image, 25, 38, 39, 52, 0xFF794528);
        line(image, 27, 43, 35, 51, 0xFFB67D46);
        polygon(image, new int[]{35, 39, 55, 49, 38}, new int[]{41, 35, 12, 9, 30}, 0xFF6D7B83);
        polygon(image, new int[]{38, 42, 54, 48, 40}, new int[]{37, 31, 13, 13, 30}, 0xFFDCE7EA);
        line(image, 43, 29, 53, 15, 0xFFFFFFFF);
        line(image, 38, 38, 48, 38, 0xFF26323A);
        rect(image, 31, 43, 34, 48, 0xFFD7B463);
    }

    private void treeKnifeTexture(BufferedImage image, int accent) {
        tappingKnifeTexture(image);
        rect(image, 22, 42, 35, 56, shade(accent, 0.42F));
        rect(image, 25, 38, 39, 52, accent);
        line(image, 27, 43, 35, 51, shade(accent, 1.48F));
        line(image, 42, 30, 53, 15, shade(accent, 1.62F));
    }

    private void rubberLogTexture(BufferedImage image) {
        fill(image, 0xFF51321F);
        rect(image, 2, 2, 61, 61, 0xFF7B4E2C);
        for (int stripe = -8; stripe < 68; stripe += 9) {
            line(image, stripe, 2, stripe - 18, 61, 0xFF472819);
            line(image, stripe + 3, 2, stripe - 14, 61, 0xFFA36B3B);
            line(image, stripe + 5, 2, stripe - 12, 61, 0xFF5E351E);
        }
        rect(image, 5, 10, 9, 47, 0xFFA96F3D);
        line(image, 7, 11, 7, 46, 0xFFD19A59);
        rect(image, 48, 12, 53, 53, 0xFF3D2417);
        line(image, 50, 14, 50, 51, 0xFF90572E);
        oval(image, 22, 18, 18, 27, 0xFF3E2417);
        oval(image, 25, 21, 12, 21, 0xFF7A4B29);
        oval(image, 28, 24, 6, 14, 0xFFBA7B40);
        line(image, 12, 54, 38, 49, 0xFFC7884C);
        line(image, 29, 8, 55, 13, 0xFF3D2417);
    }

    private void rubberLogTopTexture(BufferedImage image) {
        fill(image, 0xFF4D2E1C);
        oval(image, 4, 4, 56, 56, 0xFF4A2B19);
        oval(image, 7, 7, 50, 50, 0xFF9A6135);
        oval(image, 12, 12, 40, 40, 0xFF714021);
        oval(image, 17, 17, 30, 30, 0xFFC18248);
        oval(image, 23, 23, 18, 18, 0xFF815029);
        oval(image, 28, 28, 8, 8, 0xFF4E2C19);
        line(image, 10, 33, 26, 23, 0xFFE1A767);
        line(image, 45, 15, 52, 28, 0xFF4D2D1A);
        line(image, 18, 48, 34, 55, 0xFF4D2D1A);
        line(image, 14, 17, 27, 10, 0xFFD49351);
    }

    private void rubberLogWetTexture(BufferedImage image) {
        rubberLogTexture(image);
        polygon(image, new int[]{22, 40, 48, 41, 30}, new int[]{12, 14, 31, 52, 57}, 0xFF2E1D13);
        polygon(image, new int[]{24, 39, 46, 39, 30}, new int[]{14, 16, 31, 49, 54}, 0xFFE1C04E);
        polygon(image, new int[]{27, 36, 43, 37, 30}, new int[]{18, 19, 31, 45, 49}, 0xFFFFF2B6);
        oval(image, 28, 23, 10, 16, 0xFFFFFFFF);
        line(image, 25, 16, 45, 30, 0xFFB17D2A);
        line(image, 45, 30, 34, 51, 0xFFB17D2A);
    }

    private void rubberLogDryTexture(BufferedImage image) {
        rubberLogTexture(image);
        oval(image, 19, 12, 29, 42, 0xFF392116);
        oval(image, 23, 16, 21, 34, 0xFF1A100B);
        oval(image, 27, 20, 12, 24, 0xFF080605);
        line(image, 22, 16, 27, 47, 0xFFBE8148);
        line(image, 47, 16, 41, 47, 0xFF57311B);
        point(image, 29, 25, 0xFF73543A);
        point(image, 36, 37, 0xFF73543A);
    }

    private void rubberLeavesTexture(BufferedImage image) {
        fill(image, 0xFF294E29);
        rect(image, 3, 3, 60, 60, 0xFF3F7137);
        for (int cluster = 0; cluster < 11; cluster++) {
            int x = 4 + Math.floorMod(cluster * 17, 49);
            int y = 4 + Math.floorMod(cluster * 23, 48);
            oval(image, x, y, 17, 14, cluster % 3 == 0 ? 0xFF5F9846 : 0xFF397032);
            line(image, x + 3, y + 12, x + 13, y + 3, 0xFF74AB4F);
        }
        line(image, 3, 32, 60, 25, 0xFF244724);
        line(image, 14, 3, 8, 60, 0xFF2C582B);
        line(image, 49, 3, 42, 60, 0xFF234725);
        rect(image, 0, 0, 2, 2, 0x00000000);
        rect(image, 62, 0, 63, 2, 0x00000000);
        rect(image, 0, 62, 2, 63, 0x00000000);
        rect(image, 62, 62, 63, 63, 0x00000000);
    }

    private void rubberSaplingTexture(BufferedImage image) {
        fill(image, 0x00000000);
        rect(image, 28, 26, 35, 58, 0xFF673F25);
        line(image, 30, 47, 13, 32, 0xFF5C953D);
        line(image, 33, 43, 49, 25, 0xFF4B8137);
        line(image, 33, 35, 23, 17, 0xFF639D41);
        line(image, 33, 29, 43, 12, 0xFF4D8538);
        polygon(image, new int[]{8, 23, 27, 14}, new int[]{31, 29, 42, 44}, 0xFF6DA94B);
        polygon(image, new int[]{42, 58, 52, 36}, new int[]{24, 25, 40, 37}, 0xFF5E9A42);
        polygon(image, new int[]{17, 33, 28, 18}, new int[]{17, 10, 23, 30}, 0xFF72AF4F);
        polygon(image, new int[]{35, 50, 44, 29}, new int[]{13, 15, 28, 25}, 0xFF609C44);
        line(image, 13, 31, 25, 40, 0xFF9BC76A);
        line(image, 38, 25, 51, 35, 0xFF86BD61);
        rect(image, 21, 58, 43, 61, 0xFF482E1B);
    }

    private void petroleumOreTexture(BufferedImage image, int stone, int oil) {
        fill(image, shade(stone, 0.75F));
        rect(image, 0, 0, 15, 15, stone);
        rect(image, 1, 1, 14, 14, shade(stone, 0.9F));
        rect(image, 2, 3, 5, 6, oil);
        rect(image, 8, 2, 12, 5, oil);
        rect(image, 5, 9, 10, 13, oil);
        point(image, 3, 4, shade(oil, 1.6F));
        point(image, 9, 3, shade(oil, 1.55F));
        point(image, 7, 10, shade(oil, 1.5F));
        line(image, 1, 1, 13, 1, shade(stone, 1.18F));
        line(image, 2, 14, 14, 14, shade(stone, 0.55F));
    }

    private void fluidStill(BufferedImage image, IndustrialFluid fluid) {
        int base = normalizeAlpha(fluid.argbColor());
        fill(image, base);
        if (!isPlantFluid(fluid)) {
            return;
        }
        int dark = shade(base, 0.62F);
        int light = shade(base, 1.34F);
        int code = Math.floorMod(fluid.id().hashCode(), 7);
        if (fluid.id().contains("resin") || fluid.id().contains("lacquer") || fluid.id().contains("liquor")) {
            for (int drop = 0; drop < 4; drop++) {
                oval(image, 1 + Math.floorMod(code + drop * 5, 11), 2 + Math.floorMod(code * 2 + drop * 3, 10), 3, 3,
                        drop % 2 == 0 ? dark : light);
            }
        } else if (fluid.id().contains("oil") || fluid.id().contains("biodiesel")) {
            for (int wave = 0; wave < 3; wave++) {
                line(image, 1, 3 + wave * 5, 14, 1 + wave * 5, wave % 2 == 0 ? light : dark);
            }
        } else if (fluid.id().contains("eucalyptus")) {
            polygon(image, new int[]{8, 3, 7, 13}, new int[]{3, 8, 13, 8}, light);
            line(image, 8, 5, 8, 12, dark);
        } else {
            for (int grain = 0; grain < 5; grain++) {
                point(image, 2 + Math.floorMod(code + grain * 3, 12), 2 + Math.floorMod(code * 2 + grain * 5, 12),
                        grain % 2 == 0 ? light : dark);
            }
        }
    }

    private void fluidFlow(BufferedImage image, IndustrialFluid fluid) {
        int base = normalizeAlpha(fluid.argbColor());
        int dark = shade(base, 0.58F);
        int light = shade(base, 1.45F);
        fill(image, dark);
        for (int i = -10; i < 24; i += 4) {
            line(image, i, 15, i + 15, 0, base);
            line(image, i + 1, 15, i + 16, 0, shade(base, 0.85F));
        }
        line(image, 2, 12, 13, 2, light);
        line(image, 0, 7, 6, 1, shade(base, 1.2F));
        if (isPlantFluid(fluid) && (fluid.id().contains("resin") || fluid.id().contains("lacquer"))) {
            for (int drop = 0; drop < 3; drop++) {
                oval(image, 2 + drop * 5, 3 + drop * 4, 3, 3, shade(base, 0.46F));
            }
        }
    }

    private void bucketTexture(BufferedImage image, IndustrialFluid fluid) {
        fill(image, 0x00000000);
        int metal = 0xFFBFC7D1;
        int shadow = 0xFF56616D;
        int fluidColor = normalizeAlpha(fluid.argbColor());
        oval(image, 13, 5, 38, 26, shadow);
        oval(image, 16, 8, 32, 20, 0xFF1A232B);
        oval(image, 19, 11, 26, 14, fluidColor);
        line(image, 20, 13, 42, 13, shade(fluidColor, 1.42F));
        polygon(image, new int[]{15, 48, 42, 20}, new int[]{17, 17, 57, 57}, shadow);
        polygon(image, new int[]{18, 45, 39, 23}, new int[]{20, 20, 54, 54}, metal);
        polygon(image, new int[]{22, 41, 36, 27}, new int[]{30, 30, 52, 52}, fluidColor);
        line(image, 21, 22, 38, 22, 0xFFEAF2F8);
        line(image, 26, 48, 38, 48, shade(fluidColor, 0.62F));
        line(image, 12, 20, 9, 36, shadow);
        line(image, 49, 20, 53, 36, shadow);
        point(image, 25, 28, 0xCCFFFFFF);
    }

    private void emptyContainerTexture(BufferedImage image, FluidContainerMaterial material) {
        fill(image, 0x00000000);
        int shell = 0xFF000000 | material.color();
        int dark = shade(shell, 0.42F);
        int mid = shade(shell, 0.74F);
        int light = shade(shell, 1.32F);
        int frame = 0xFF17212B;
        int glass = 0xFF0B141D;

        rect(image, 23, 3, 41, 9, dark);
        rect(image, 26, 2, 38, 5, light);
        rect(image, 19, 8, 45, 15, 0xFF0A0F14);
        rect(image, 21, 9, 43, 14, shell);
        rect(image, 26, 10, 38, 13, 0xFF0A0F14);

        rect(image, 11, 15, 53, 57, 0xFF070B10);
        rect(image, 13, 16, 51, 55, dark);
        rect(image, 16, 18, 49, 53, shell);
        rect(image, 18, 20, 22, 51, light);
        rect(image, 24, 20, 43, 51, frame);
        rect(image, 27, 23, 40, 48, glass);
        rect(image, 45, 20, 48, 51, mid);

        rect(image, 10, 23, 14, 33, dark);
        rect(image, 10, 40, 14, 50, dark);
        rect(image, 50, 24, 54, 35, 0xFF05080C);
        rect(image, 50, 41, 54, 51, 0xFF05080C);
        rect(image, 16, 53, 49, 59, dark);
        rect(image, 18, 53, 47, 55, mid);
        line(image, 16, 18, 49, 18, light);
        line(image, 16, 56, 49, 56, shade(shell, 0.25F));

        rect(image, 19, 20, 22, 51, dark);
        line(image, 20, 24, 20, 48, light);
        for (int y = 24; y <= 48; y += 6) {
            rect(image, 44, y, 48, y + 1, light);
        }
        for (int y : new int[] {22, 50}) {
            oval(image, 16, y, 4, 4, 0xFFEAF2F8);
            oval(image, 46, y, 4, 4, 0xFF06090D);
        }
        point(image, 14, 18, 0xFFFFFFFF);
        point(image, 51, 55, 0xFF030507);
    }

    private void filledContainerTexture(BufferedImage image, FluidContainerMaterial material, IndustrialFluid fluid) {
        emptyContainerTexture(image, material);
        int fluidColor = normalizeAlpha(fluid.argbColor());
        rect(image, 27, 34, 40, 48, fluidColor);
        line(image, 27, 34, 40, 34, shade(fluidColor, 1.35F));
        line(image, 27, 48, 40, 48, shade(fluidColor, 0.64F));
        line(image, 29, 36, 29, 46, shade(fluidColor, 1.18F));
        point(image, 30, 36, 0xCCFFFFFF);
        if (fluid.family().equals("botanical_industry") || fluid.family().endsWith("_tree")) {
            oval(image, 33, 39, 4, 4, shade(fluidColor, 1.45F));
            point(image, 36, 42, 0xCCFFFFFF);
        }
    }

    private void geologicalProspectorTexture(BufferedImage image) {
        fill(image, 0x00000000);
        rect(image, 4, 3, 11, 13, 0xFF2E343C);
        rect(image, 5, 4, 10, 7, 0xFF1A222C);
        rect(image, 6, 5, 9, 6, 0xFF57D36A);
        rect(image, 5, 9, 10, 12, 0xFF4A5562);
        line(image, 3, 13, 12, 13, 0xFF11161C);
        line(image, 7, 1, 7, 3, 0xFFE2C15A);
        point(image, 8, 2, 0xFFFFF2A8);
    }

    private void botanicalFruitTexture(BufferedImage image, int base, int accent) {
        fill(image, 0x00000000);
        int dark = shade(base, 0.48F);
        oval(image, 14, 26, 25, 25, dark);
        oval(image, 18, 22, 25, 26, shade(base, 0.72F));
        oval(image, 25, 29, 25, 25, dark);
        oval(image, 29, 25, 22, 25, base);
        oval(image, 34, 29, 13, 15, shade(base, 1.18F));
        oval(image, 21, 27, 13, 15, accent);
        point(image, 26, 30, 0xFFFFFFFF);
        point(image, 40, 32, shade(accent, 1.25F));
        line(image, 30, 25, 25, 12, 0xFF47712C);
        line(image, 26, 16, 19, 12, 0xFF6A9B43);
        line(image, 27, 16, 35, 11, 0xFF5A8E3A);
    }

    private void sisalBundleTexture(BufferedImage image) {
        fill(image, 0x00000000);
        for (int strand = 0; strand < 11; strand++) {
            int x = 15 + strand * 3;
            line(image, x, 12 + (strand & 1) * 4, x - 5 + (strand % 3), 54, 0xFF6E6538);
            line(image, x + 1, 11 + (strand & 1) * 4, x - 3 + (strand % 3), 53, strand % 3 == 0 ? 0xFFE0D179 : 0xFFB8A861);
        }
        rect(image, 12, 34, 50, 42, 0xFF624424);
        rect(image, 14, 35, 48, 39, 0xFFC28F4C);
        line(image, 14, 36, 48, 36, 0xFFE5B86B);
    }

    private void saveItem(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", painter);
    }

    private void saveItem64(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", 64, false, painter);
    }

    private void saveItem64Override(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", 64, true, painter);
    }

    private void saveItem32(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        // Container art is checked into main resources. Avoid emitting a second, competing copy
        // under generated resources, which can leave a running client with stale resource order.
        save(cachedOutput, "textures/item/" + name + ".png", 32, false, painter);
    }

    private void saveBlock(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/" + name + ".png", painter);
    }

    private void saveBlock64(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/" + name + ".png", 64, true, painter);
    }

    private void saveBlock32(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/" + name + ".png", 32, true, painter);
    }

    private void saveBlockFluid(CachedOutput cachedOutput, String name, boolean overwriteMain, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/fluid/" + name + ".png", 16, overwriteMain, painter);
    }

    private void save(CachedOutput cachedOutput, String relativePath, TexturePainter painter) throws IOException {
        save(cachedOutput, relativePath, 16, false, painter);
    }

    private void save(CachedOutput cachedOutput, String relativePath, int size, boolean overwriteMain, TexturePainter painter) throws IOException {
        Path path = output.getOutputFolder().resolve("assets/ultratech/" + relativePath);
        if (!overwriteMain && mainResourceExists(relativePath)) {
            Files.deleteIfExists(path);
            return;
        }
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics.dispose();
        painter.paint(image);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        byte[] bytes = stream.toByteArray();
        cachedOutput.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
    }

    private boolean mainResourceExists(String relativePath) {
        Path projectRoot = output.getOutputFolder().getParent().getParent().getParent();
        return Files.exists(projectRoot.resolve("src/main/resources/assets/ultratech/" + relativePath));
    }

    private static int shade(int argb, float factor) {
        int a = argb & 0xFF000000;
        int r = Math.min(255, Math.max(0, Math.round(((argb >> 16) & 255) * factor)));
        int g = Math.min(255, Math.max(0, Math.round(((argb >> 8) & 255) * factor)));
        int b = Math.min(255, Math.max(0, Math.round((argb & 255) * factor)));
        return a | (r << 16) | (g << 8) | b;
    }

    private static int darken(int argb, int amount) {
        return shade(argb, Math.max(0.0F, 1.0F - amount / 255.0F));
    }

    private static int lighten(int argb, int amount) {
        int alpha = argb & 0xFF000000;
        int red = (argb >> 16) & 255;
        int green = (argb >> 8) & 255;
        int blue = argb & 255;
        return alpha
                | (Math.min(255, red + amount) << 16)
                | (Math.min(255, green + amount) << 8)
                | Math.min(255, blue + amount);
    }

    private static int normalizeAlpha(int argb) {
        return 0xFF000000 | (argb & 0x00FFFFFF);
    }

    private static void fill(BufferedImage image, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        graphics.dispose();
    }

    private static void rect(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(x1, y1, x2 - x1 + 1, y2 - y1 + 1);
        graphics.dispose();
    }

    private static void oval(BufferedImage image, int x, int y, int w, int h, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillOval(x, y, w, h);
        graphics.dispose();
    }

    private static void clearOval(BufferedImage image, int x, int y, int w, int h) {
        Graphics2D graphics = image.createGraphics();
        graphics.setComposite(AlphaComposite.Clear);
        graphics.fillOval(x, y, w, h);
        graphics.dispose();
    }

    private static void line(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.drawLine(x1, y1, x2, y2);
        graphics.dispose();
    }

    private static void polygon(BufferedImage image, int[] xPoints, int[] yPoints, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillPolygon(xPoints, yPoints, Math.min(xPoints.length, yPoints.length));
        graphics.dispose();
    }

    private static void point(BufferedImage image, int x, int y, int argb) {
        if (x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight()) {
            image.setRGB(x, y, argb);
        }
    }

    @FunctionalInterface
    private interface TexturePainter {
        void paint(BufferedImage image);
    }
}
