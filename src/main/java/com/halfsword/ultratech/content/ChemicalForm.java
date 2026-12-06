package com.halfsword.ultratech.content;

public enum ChemicalForm {
    POWDER("powder", "Powder", "Powder"),
    CRYSTAL("crystal", "Crystal", "Crystal"),
    GRANULE("granule", "Granule", "Granule");

    private final String id;
    private final String enName;
    private final String zhName;

    ChemicalForm(String id, String enName, String zhName) {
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

    public String translationKey() {
        return "chemical_form.ultratech." + id;
    }

    public String itemName(ChemicalIntermediate chemical) {
        return chemical.id() + "_" + id;
    }
}
