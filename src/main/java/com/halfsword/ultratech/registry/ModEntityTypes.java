package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.entity.UltraTechRocketEntity;
import com.halfsword.ultratech.entity.UltraTechRoverEntity;
import com.halfsword.ultratech.entity.EasterEggCreatureEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, UltraTech.MODID);

    public static final RegistryObject<EntityType<UltraTechRocketEntity>> ULTRATECH_ROCKET =
            ENTITY_TYPES.register("ultratech_rocket", () -> EntityType.Builder
                    .of(UltraTechRocketEntity::new, MobCategory.MISC)
                    .sized(1.35F, 4.4F)
                    .clientTrackingRange(12)
                    .updateInterval(1)
                    .build(UltraTech.id("ultratech_rocket").toString()));

    public static final RegistryObject<EntityType<UltraTechRoverEntity>> PLANETARY_ROVER =
            ENTITY_TYPES.register("planetary_rover", () -> EntityType.Builder
                    .of(UltraTechRoverEntity::new, MobCategory.MISC)
                    .sized(1.85F, 1.15F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(UltraTech.id("planetary_rover").toString()));

    public static final RegistryObject<EntityType<EasterEggCreatureEntity>> GEAR_MOUSE =
            easterEggCreature("gear_mouse", 0.55F, 0.38F);
    public static final RegistryObject<EntityType<EasterEggCreatureEntity>> INDUSTRIAL_CAT =
            easterEggCreature("industrial_cat", 0.85F, 0.62F);
    public static final RegistryObject<EntityType<EasterEggCreatureEntity>> PIPE_GHOST =
            easterEggCreature("pipe_ghost", 0.48F, 0.72F);

    private static RegistryObject<EntityType<EasterEggCreatureEntity>> easterEggCreature(String id, float width, float height) {
        return ENTITY_TYPES.register(id, () -> EntityType.Builder
                .of(EasterEggCreatureEntity::new, MobCategory.CREATURE)
                .sized(width, height)
                .clientTrackingRange(8)
                .updateInterval(2)
                .build(UltraTech.id(id).toString()));
    }

    private ModEntityTypes() {
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
