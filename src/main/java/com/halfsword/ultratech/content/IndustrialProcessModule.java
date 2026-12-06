package com.halfsword.ultratech.content;

public enum IndustrialProcessModule {
    PRIMITIVE("primitive", "Primitive Industry", "Primitive Industry"),
    SORGHUM_BIOPLASTIC("sorghum_bioplastic", "Sorghum Bioplastic Industry", "Sorghum Bioplastic Industry"),
    RUBBER_TREE("rubber_tree", "Rubber Tree Industry", "Rubber Tree Industry"),
    OIL_PALM("oil_palm", "Oil Palm Industry", "Oil Palm Industry"),
    PINE_TREE("pine_tree", "Pine Tree Industry", "Pine Tree Industry"),
    EUCALYPTUS_TREE("eucalyptus_tree", "Eucalyptus Industry", "Eucalyptus Industry"),
    EUCOMMIA_TREE("eucommia_tree", "Eucommia Industry", "Eucommia Industry"),
    LACQUER_TREE("lacquer_tree", "Lacquer Tree Industry", "Lacquer Tree Industry"),
    CASTOR("castor", "Castor Industry", "Castor Industry"),
    SISAL("sisal", "Sisal Industry", "Sisal Industry"),
    JOJOBA("jojoba", "Jojoba Industry", "Jojoba Industry"),
    IRON_METALLURGY("iron_metallurgy", "Iron Metallurgy Industry", "Iron Metallurgy Industry"),
    COPPER_METALLURGY("copper_metallurgy", "Copper Metallurgy Industry", "Copper Metallurgy Industry"),
    ALUMINUM_METALLURGY("aluminum_metallurgy", "Aluminum Metallurgy Industry", "Aluminum Metallurgy Industry"),
    CHLOR_ALKALI("chlor_alkali", "Chlor-Alkali Chemical Industry", "Chlor-Alkali Chemical Industry"),
    ELECTROCHEMISTRY("electrochemistry", "Electrochemical Industry", "Electrochemical Industry"),
    NANOMATERIALS("nanomaterials", "Nanomaterials Industry", "Nanomaterials Industry"),
    CRYOGENIC_ENGINEERING("cryogenic_engineering", "Cryogenic Engineering", "Cryogenic Engineering"),
    OPTICS("optics", "Optics Industry", "Optics"),
    FLUID_DYNAMICS("fluid_dynamics", "Fluid Dynamics Industry", "Fluid Dynamics Industry"),
    STANDARD_INDUSTRY("standard_industry", "Standard Industry", "Standard industry"),
    MICROWAVE("microwave", "Microwave Industry", "Microwave Industry"),
    QUANTUM_INDUSTRY("quantum_industry", "Quantum Industry", "Quantum industry"),
    NUCLEAR_FUEL_CYCLE("nuclear_fuel_cycle", "Nuclear Fuel Cycle", "Nuclear Fuel Cycle"),
    CERAMICS("ceramics", "Ceramics Industry", "Ceramics Industry"),
    TEXTILE_COMPOSITES("textile_composites", "Textile and Composite Industry", "Textile and Composite Industry"),
    SURFACE_ENGINEERING("surface_engineering", "Surface Engineering", "Surface Engineering"),
    POWDER_METALLURGY("powder_metallurgy", "Powder Metallurgy", "Powder metallurgy"),
    PAPER_PACKAGING("paper_packaging", "Paper and Packaging Industry", "Paper and Packaging Industry"),
    BIOCHEMISTRY("biochemistry", "Biochemical Industry", "Biochemical Industry"),
    REFRIGERATION("refrigeration", "Refrigeration and Heat Pump Industry", "Refrigeration and Heat Pump Industry"),
    INDUSTRIAL_GASES("industrial_gases", "Industrial Gases", "Industrial Gases"),
    FUSION_FUEL("fusion_fuel", "Fusion Fuel Cycle", "Fusion fuel cycle"),
    HELIUM3_EXTRACTION("helium3_extraction", "Helium-3 Extraction", "Helium-3 Extraction"),
    SUPERALLOYS("superalloys", "Superalloy Industry", "Superalloy Industry"),
    INDUSTRIAL_WATER_TREATMENT("industrial_water_treatment", "Industrial Water Treatment", "Industrial water treatment"),
    INDUSTRIAL_CATALYSIS("industrial_catalysis", "Industrial Catalysis", "Industrial catalysts"),
    PLASTIC_PROCESSING("plastic_processing", "Plastic Processing Industry", "Plastic Processing Industry"),
    RUBBER_PROCESSING("rubber_processing", "Rubber Processing Industry", "Rubber Processing Industry"),
    COMPRESSED_AIR_SYSTEM("compressed_air_system", "Compressed Air System", "Compressed Air System"),
    SILICON_INDUSTRY("silicon_industry", "Silicon Industry", "Silicon Industry"),
    PRECIOUS_METAL("precious_metal", "Precious Metal Recovery Industry", "Precious Metal Recovery Industry"),
    NONFERROUS_METALLURGY("nonferrous_metallurgy", "Nonferrous Metallurgy Industry", "Nonferrous Metallurgy Industry"),
    REFRACTORY_METALLURGY("refractory_metallurgy", "Rare and Refractory Metallurgy Industry", "Rare and Refractory Metallurgy Industry"),
    RARE_EARTH_METALLURGY("rare_earth_metallurgy", "Rare Earth Metallurgy Industry", "Rare Earth Metallurgy Industry"),
    DISPERSED_METAL_RECOVERY("dispersed_metal_recovery", "Dispersed Metal Recovery Industry", "Dispersed Metal Recovery Industry"),
    NONMETALLIC_MINERALS("nonmetallic_minerals", "Nonmetallic Mineral Processing Industry", "Nonmetallic Mineral Processing Industry"),
    PRECISION_MANUFACTURING("precision_manufacturing", "Precision Manufacturing Industry", "Precision Manufacturing Industry"),
    PETROLEUM("petroleum", "Petroleum Industry", "Petroleum Industry"),
    INTEGRATION_FABRIC("integration_fabric", "Integration Fabric", "Integration Fabric");

    private final String id;
    private final String enName;
    private final String zhName;

    IndustrialProcessModule(String id, String enName, String zhName) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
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
}
