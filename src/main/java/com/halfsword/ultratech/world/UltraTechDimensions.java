package com.halfsword.ultratech.world;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class UltraTechDimensions {
    public static final ResourceKey<Level> SPACE = ResourceKey.create(Registries.DIMENSION, UltraTech.id("space"));
    public static final ResourceKey<Level> LUNAR = ResourceKey.create(Registries.DIMENSION, UltraTech.id("lunar"));
    public static final ResourceKey<Level> MOON = ResourceKey.create(Registries.DIMENSION, UltraTech.id("moon"));
    public static final ResourceKey<Level> VENUSIAN = ResourceKey.create(Registries.DIMENSION, UltraTech.id("venusian"));
    public static final ResourceKey<Level> CERES = ResourceKey.create(Registries.DIMENSION, UltraTech.id("ceres"));
    public static final ResourceKey<Level> VESTA = ResourceKey.create(Registries.DIMENSION, UltraTech.id("vesta"));
    public static final ResourceKey<Level> MARTIAN = ResourceKey.create(Registries.DIMENSION, UltraTech.id("martian"));
    public static final ResourceKey<Level> MERCURIAN = ResourceKey.create(Registries.DIMENSION, UltraTech.id("mercurian"));
    public static final ResourceKey<Level> JOVIAN = ResourceKey.create(Registries.DIMENSION, UltraTech.id("jovian"));
    public static final ResourceKey<Level> IONIAN = ResourceKey.create(Registries.DIMENSION, UltraTech.id("ionian"));
    public static final ResourceKey<Level> SATURNIAN = ResourceKey.create(Registries.DIMENSION, UltraTech.id("saturnian"));
    public static final ResourceKey<Level> URANIAN = ResourceKey.create(Registries.DIMENSION, UltraTech.id("uranian"));
    public static final ResourceKey<Level> NEPTUNIAN = ResourceKey.create(Registries.DIMENSION, UltraTech.id("neptunian"));
    public static final ResourceKey<Level> PLUTONIAN = ResourceKey.create(Registries.DIMENSION, UltraTech.id("plutonian"));

    private UltraTechDimensions() {
    }
}
