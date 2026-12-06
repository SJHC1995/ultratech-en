package com.halfsword.ultratech.multiblock;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.resources.ResourceLocation;

/**
 * The five tree-industry controllers keep their historic block ids while
 * gaining distinct structure definitions and processing behavior.
 */
public enum PlantMultiblockKind {
    PINE_RESIN_DISTILLERY("pine_resin_distiller", "Pine Resin Distillery", "Pine Resin Distillery", MultiblockTier.BASIC),
    EUCALYPTUS_OIL_DISTILLERY("eucalyptus_leaf_distillation_kettle", "Plant Essential Oil Distillery", "Plant Essential Oil Distillery", MultiblockTier.BASIC),
    EUCOMMIA_EXTRACTION("eucommia_extract_tank", "Eucommia Extraction Plant", "Eucommia Extraction Plant", MultiblockTier.REINFORCED),
    LACQUER_REFINERY("lacquer_refining_kettle", "Lacquer Refinery", "Lacquer Refinery", MultiblockTier.REINFORCED),
    TANNIN_EXTRACTION("eucalyptus_tannin_extraction_tank", "Tannin Extraction Plant", "Tannin Extraction Plant", MultiblockTier.ADVANCED);

    private final String id;
    private final String enName;
    private final String zhName;
    private final MultiblockTier tier;

    PlantMultiblockKind(String id, String enName, String zhName, MultiblockTier tier) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
        this.tier = tier;
    }

    public String id() {
        return id;
    }

    public String enName() {
        return enName;
    }

    public String zhName() {
        return zhName;
    }

    public MultiblockTier tier() {
        return tier;
    }

    public ResourceLocation structureId() {
        return UltraTech.id(id);
    }

    public static boolean isControllerId(String id) {
        for (PlantMultiblockKind kind : values()) {
            if (kind.id.equals(id)) {
                return true;
            }
        }
        return false;
    }

    public static PlantMultiblockKind byId(String id) {
        for (PlantMultiblockKind kind : values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        throw new IllegalArgumentException("Unknown plant multiblock controller: " + id);
    }
}
