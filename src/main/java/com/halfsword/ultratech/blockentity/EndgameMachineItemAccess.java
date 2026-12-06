package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.AlloyComponent;
import com.halfsword.ultratech.content.ChemicalForm;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.world.item.Item;

final class EndgameMachineItemAccess {
    private EndgameMachineItemAccess() {
    }

    static Item precision(String id) {
        return ModItems.PRECISION_MANUFACTURING_ITEMS.get(id).get();
    }

    static Item chemicalCrystal(String id) {
        return ModItems.CHEMICAL_INTERMEDIATE_ITEMS.get(id).get(ChemicalForm.CRYSTAL).get();
    }

    static Item alloyIngot(String id) {
        return ModItems.MATERIAL_COMPONENT_ITEMS.get(id).get(AlloyComponent.INGOT).get();
    }
}
