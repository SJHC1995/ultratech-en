package com.halfsword.ultratech.multiblock;

import java.util.List;

/**
 * Shared progression for modular multiblock hardware. Transfer limits are
 * intentionally hard-coded so a controller can rely on its installed tier.
 */
public enum MultiblockTier {
    BASIC("basic", "Basic", "Basic", "iron", 4, 0x6C7480, 0xC87836, 4, 250, 512),
    REINFORCED("reinforced", "Reinforced", "Reinforced", "steel", 7, 0x5F6D78, 0xD7E3EC, 8, 500, 2_048),
    ADVANCED("advanced", "Advanced", "Advanced", "stainless_steel", 12, 0x8A9AA3, 0x58B9FF, 16, 1_000, 131_072),
    ELITE("elite", "Elite", "Elite", "titanium_alloy", 17, 0x758DA5, 0xB56CFF, 32, 2_000, 32_768),
    ULTIMATE("ultimate", "Ultimate", "Ultimate", "tungsten_steel", 22, 0x414D5C, 0xF0AB44, 64, 4_000, 131_072),
    SINGULARITY("singularity", "Singularity", "Singularity", "niobium_titanium", 25, 0x4A638D, 0x6EEBFF, 128, 8_000, 524_288),
    SPACETIME("spacetime", "Spacetime", "Spacetime", "shadow_alloy", 29, 0x1A142C, 0xA467FF, 256, 16_000, 2_097_152),
    NIHILITY("nihility", "Nihility", "Nihility", "nihility_alloy", 30, 0x07080C, 0xF2FBFF, 512, 32_000, 8_388_608);

    private final String id;
    private final String enName;
    private final String zhName;
    private final String materialId;
    private final int researchStage;
    private final int colorA;
    private final int colorB;
    private final int itemTransferRate;
    private final int fluidTransferRate;
    private final int energyTransferRate;

    MultiblockTier(String id, String enName, String zhName, String materialId, int researchStage,
                   int colorA, int colorB, int itemTransferRate, int fluidTransferRate, int energyTransferRate) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
        this.materialId = materialId;
        this.researchStage = researchStage;
        this.colorA = colorA;
        this.colorB = colorB;
        this.itemTransferRate = itemTransferRate;
        this.fluidTransferRate = fluidTransferRate;
        this.energyTransferRate = energyTransferRate;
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

    public String materialId() {
        return materialId;
    }

    public int researchStage() {
        return researchStage;
    }

    public int colorA() {
        return colorA;
    }

    public int colorB() {
        return colorB;
    }

    public int itemTransferRate() {
        return itemTransferRate;
    }

    public int fluidTransferRate() {
        return fluidTransferRate;
    }

    public int energyTransferRate() {
        return energyTransferRate;
    }

    public int energyCapacity() {
        return Math.min(Integer.MAX_VALUE, energyTransferRate * 128);
    }

    public String componentBlockName(MultiblockComponentType type) {
        return id + "_" + type.id();
    }

    public String casingBlockName() {
        return componentBlockName(MultiblockComponentType.MACHINE_CASING);
    }

    public String hatchBlockName(MultiblockPortType portType) {
        return id + "_" + portType.id() + "_hatch";
    }

    public String partItemName(MultiblockPartType partType) {
        return id + "_" + partType.id();
    }

    public static List<MultiblockTier> valuesList() {
        return List.of(values());
    }
}
