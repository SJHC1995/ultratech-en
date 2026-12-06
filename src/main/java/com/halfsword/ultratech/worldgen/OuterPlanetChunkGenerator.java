package com.halfsword.ultratech.worldgen;

import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public abstract class OuterPlanetChunkGenerator extends ChunkGenerator {
    public static final int MIN_Y = 0;
    public static final int GEN_DEPTH = 320;
    private static final int MAX_TERRAIN_Y = 304;
    private static final double SURFACE_Y_OFFSET = 280.0D;

    protected final BiomeSource biomeSource;
    protected final long salt;
    private final Profile profile;

    protected OuterPlanetChunkGenerator(BiomeSource biomeSource, long salt, Profile profile) {
        super(biomeSource);
        this.biomeSource = biomeSource;
        this.salt = salt;
        this.profile = profile;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        fillChunk(chunk);
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk) {
        fillChunk(chunk);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        int surface = surfaceHeight(x, z);
        return type.isOpaque().test(stateAt(x, surface, z, surface)) ? surface + 1 : level.getMinBuildHeight();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor height, RandomState random) {
        int minY = Math.max(height.getMinBuildHeight(), MIN_Y);
        int maxY = Math.min(height.getMaxBuildHeight(), MIN_Y + GEN_DEPTH);
        int surfaceY = surfaceHeight(x, z);
        BlockState[] states = new BlockState[Math.max(0, maxY - minY)];
        for (int i = 0; i < states.length; i++) {
            int y = minY + i;
            states[i] = stateAt(x, y, z, surfaceY);
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager,
                             StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {
    }

    @Override
    public int getSeaLevel() {
        return MIN_Y;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public int getGenDepth() {
        return GEN_DEPTH;
    }

    @Override
    public int getSpawnHeight(LevelHeightAccessor level) {
        return 292;
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("UltraTech " + profile.debugName + " terrain: " + terrainClass(pos.getX(), pos.getZ()));
    }

    private void fillChunk(ChunkAccess chunk) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap worldSurface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        int minY = Math.max(chunk.getMinBuildHeight(), MIN_Y);
        int maxY = Math.min(chunk.getMaxBuildHeight(), MIN_Y + GEN_DEPTH);
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int worldX = chunk.getPos().getMinBlockX() + localX;
                int worldZ = chunk.getPos().getMinBlockZ() + localZ;
                int surfaceY = surfaceHeight(worldX, worldZ);
                for (int y = minY; y < maxY; y++) {
                    BlockState state = stateAt(worldX, y, worldZ, surfaceY);
                    mutable.set(worldX, y, worldZ);
                    chunk.setBlockState(mutable, state, false);
                    oceanFloor.update(localX, y, localZ, state);
                    worldSurface.update(localX, y, localZ, state);
                }
            }
        }
    }

    private BlockState stateAt(int x, int y, int z, int surfaceY) {
        if (y <= MIN_Y + 1) {
            return Blocks.BEDROCK.defaultBlockState();
        }
        if (profile == Profile.SATURN && y > surfaceY && y <= methaneLakeLevel(x, z)) {
            return ModFluids.FLUID_SETS.get("liquid_methane").block.get().defaultBlockState();
        }
        if (y > surfaceY) {
            return Blocks.AIR.defaultBlockState();
        }
        return layeredState(x, y, z, surfaceY);
    }

    private int surfaceHeight(int x, int z) {
        double height = SURFACE_Y_OFFSET + profile.baseOffset;
        height += octaveNoise(x + profile.seedShift, z - profile.seedShift, profile.largeScale, profile.largeAmplitude);
        height += octaveNoise(x - 713, z + 1297, profile.smallScale, profile.smallAmplitude);
        height += terrainFeature(x, z);
        height += craterField(x, z, profile.craterChance, profile.craterDepth, profile.seedShift * 31L);
        return Mth.clamp((int) Math.round(height), MIN_Y + 12, MAX_TERRAIN_Y);
    }

    private double terrainFeature(int x, int z) {
        return switch (profile) {
            case SATURN -> ammoniaHills(x, z) + methaneLakeDepression(x, z);
            case URANUS -> waterIceMountains(x, z) - methaneCanyons(x, z) + polarLightPartition(x, z);
            case NEPTUNE -> methaneStormMountains(x, z) + cryovolcanoes(x, z) - nitrogenPlainSink(x, z);
            case PLUTO -> waterIceHighlands(x, z) + methaneHummocks(x, z) - plutoFissures(x, z);
        };
    }

    private BlockState layeredState(int x, int y, int z, int surfaceY) {
        int depth = surfaceY - y;
        double ore = oreNoise(x, y, z, profile.seedShift);
        return switch (profile) {
            case SATURN -> saturnState(depth, ore, x, z);
            case URANUS -> uranusState(depth, ore, x, z);
            case NEPTUNE -> neptuneState(depth, ore, x, z);
            case PLUTO -> plutoState(depth, ore, x, z);
        };
    }

    private BlockState saturnState(int depth, double ore, int x, int z) {
        if (depth <= 50) {
            if (ore > 0.955D) return ModBlocks.SATURNIAN_METHANE_ICE_ORE.get().defaultBlockState();
            if (ore > 0.925D || inAmmoniaHill(x, z)) return ModBlocks.SATURNIAN_AMMONIA_ICE_ORE.get().defaultBlockState();
            return ModBlocks.SATURNIAN_ICE_CRUST.get().defaultBlockState();
        }
        if (depth <= 120) {
            return ore > 0.940D ? ModBlocks.SATURNIAN_AMMONIA_ICE_ORE.get().defaultBlockState()
                    : ModBlocks.SATURNIAN_AMMONIA_ICE.get().defaultBlockState();
        }
        if (depth <= 200) {
            return ore > 0.952D ? ModBlocks.SATURNIAN_ILMENITE_ORE.get().defaultBlockState()
                    : ModBlocks.PLANETARY_SURFACE_BLOCKS.get("saturnian").get().defaultBlockState();
        }
        return ore > 0.930D ? ModBlocks.SATURNIAN_NICKEL_COBALT_ORE.get().defaultBlockState()
                : ModBlocks.SOLID_IRON_NICKEL_CORE.get().defaultBlockState();
    }

    private BlockState uranusState(int depth, double ore, int x, int z) {
        if (depth <= 40) {
            if (ore > 0.955D) return ModBlocks.URANIAN_METHANE_ICE_ORE.get().defaultBlockState();
            return polarDaySide(x, z) ? ModBlocks.URANIAN_WATER_ICE_CRUST.get().defaultBlockState()
                    : ModBlocks.URANIAN_METHANE_ICE.get().defaultBlockState();
        }
        if (depth <= 130) {
            if (ore > 0.975D) return ModBlocks.URANIAN_HELIUM3_ORE.get().defaultBlockState();
            return ModBlocks.URANIAN_WATER_ICE_CRUST.get().defaultBlockState();
        }
        if (depth <= 240) {
            return ore > 0.950D ? ModBlocks.URANIAN_RARE_EARTH_ORE.get().defaultBlockState()
                    : ModBlocks.PLANETARY_SURFACE_BLOCKS.get("uranian").get().defaultBlockState();
        }
        return ore > 0.925D ? ModBlocks.URANIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState()
                : ModBlocks.SOLID_IRON_NICKEL_CORE.get().defaultBlockState();
    }

    private BlockState neptuneState(int depth, double ore, int x, int z) {
        if (depth <= 30) {
            if (ore > 0.950D) return ModBlocks.NEPTUNIAN_NITROGEN_ICE_ORE.get().defaultBlockState();
            return stormBand(x, z) ? ModBlocks.NEPTUNIAN_METHANE_ICE.get().defaultBlockState()
                    : ModBlocks.NEPTUNIAN_NITROGEN_ICE.get().defaultBlockState();
        }
        if (depth <= 100) {
            return ore > 0.940D ? ModBlocks.NEPTUNIAN_METHANE_ICE_ORE.get().defaultBlockState()
                    : ModBlocks.NEPTUNIAN_NITROGEN_ICE.get().defaultBlockState();
        }
        if (depth <= 220) {
            return ModBlocks.PLANETARY_SURFACE_BLOCKS.get("neptunian").get().defaultBlockState();
        }
        if (ore > 0.955D) return ModBlocks.NEPTUNIAN_IRIDIUM_ORE.get().defaultBlockState();
        if (ore > 0.925D) return ModBlocks.NEPTUNIAN_PLATINUM_GROUP_ORE.get().defaultBlockState();
        return ModBlocks.SOLID_IRON_NICKEL_CORE.get().defaultBlockState();
    }

    private BlockState plutoState(int depth, double ore, int x, int z) {
        if (depth <= 40) {
            if (ore > 0.955D) return ModBlocks.PLUTONIAN_METHANE_ICE.get().defaultBlockState();
            return ModBlocks.PLUTONIAN_NITROGEN_ICE.get().defaultBlockState();
        }
        if (depth <= 120) {
            return ModBlocks.PLUTONIAN_WATER_ICE_ROCK.get().defaultBlockState();
        }
        if (depth <= 220) {
            return ore > 0.940D ? ModBlocks.PLUTONIAN_PLUTO_STONE_ORE.get().defaultBlockState()
                    : ModBlocks.PLUTONIAN_CARBONACEOUS_CHONDRITE.get().defaultBlockState();
        }
        return ore > 0.930D ? ModBlocks.PLUTONIAN_IRON_NICKEL_SULFIDE_ORE.get().defaultBlockState()
                : ModBlocks.SOLID_IRON_NICKEL_CORE.get().defaultBlockState();
    }

    private String terrainClass(int x, int z) {
        return switch (profile) {
            case SATURN -> methaneLakeLevel(x, z) > surfaceHeight(x, z) ? "methane_lake" : inAmmoniaHill(x, z) ? "ammonia_ice_hills" : "ice_plain";
            case URANUS -> polarDaySide(x, z) ? "permanent_day_ice_field" : "permanent_night_methane_chasm";
            case NEPTUNE -> stormBand(x, z) ? "great_dark_storm_band" : "nitrogen_ice_plain";
            case PLUTO -> Math.abs(z) < 520 ? "nitrogen_plain" : "methane_hill_and_water_ice_ridge";
        };
    }

    private int methaneLakeLevel(int x, int z) {
        double basin = Math.max(lakeInfluence(x, z, -700, 260, 520), lakeInfluence(x, z, 980, -860, 360));
        return basin > 0.25D ? (int) (247 + basin * 5.0D) : Integer.MIN_VALUE;
    }

    private double methaneLakeDepression(int x, int z) {
        return -lakeInfluence(x, z, -700, 260, 520) * 28.0D - lakeInfluence(x, z, 980, -860, 360) * 20.0D;
    }

    private static double lakeInfluence(int x, int z, int cx, int cz, int diameter) {
        double d = normalizedDistance(x, z, cx, cz, diameter);
        return d >= 1.0D ? 0.0D : smooth(1.0D - d);
    }

    private static double ammoniaHills(int x, int z) {
        return hill(x, z, 440, -540, 760, 34) + hill(x, z, -1250, -980, 540, 22);
    }

    private static boolean inAmmoniaHill(int x, int z) {
        return normalizedDistance(x, z, 440, -540, 760) < 1.0D || normalizedDistance(x, z, -1250, -980, 540) < 1.0D;
    }

    private static double waterIceMountains(int x, int z) {
        return hill(x, z, -520, 620, 1200, 42) + hill(x, z, 1050, -820, 820, 36);
    }

    private static double methaneCanyons(int x, int z) {
        return trench(x, z, -1300, -900, 1050, 680, 48, 26) + trench(x, z, 220, 1100, 1140, 420, 42, 20);
    }

    private static double polarLightPartition(int x, int z) {
        return polarDaySide(x, z) ? 5.0D : -7.0D;
    }

    private static boolean polarDaySide(int x, int z) {
        return Math.sin((x + z) / 1800.0D) + z / 4200.0D > 0.0D;
    }

    private static double methaneStormMountains(int x, int z) {
        return hill(x, z, 320, -420, 960, 44) + hill(x, z, -980, 760, 720, 34);
    }

    private static double cryovolcanoes(int x, int z) {
        return hill(x, z, 1280, 940, 180, 34) + hill(x, z, -340, -1160, 240, 28);
    }

    private static double nitrogenPlainSink(int x, int z) {
        return lakeInfluence(x, z, -240, 160, 1800) * 18.0D;
    }

    private static boolean stormBand(int x, int z) {
        return Math.abs(Math.sin((z + x * 0.18D) / 280.0D)) > 0.72D;
    }

    private static double waterIceHighlands(int x, int z) {
        return hill(x, z, -760, -520, 900, 38) + hill(x, z, 940, 820, 620, 27);
    }

    private static double methaneHummocks(int x, int z) {
        return octaveNoise(x + 4000, z - 3000, 180.0D, 7.0D);
    }

    private static double plutoFissures(int x, int z) {
        return trench(x, z, -1100, 260, 1120, -180, 24, 18) + trench(x, z, 420, -900, 890, -180, 18, 12);
    }

    private static double hill(int x, int z, int cx, int cz, int diameter, int height) {
        double d = normalizedDistance(x, z, cx, cz, diameter);
        return d > 1.0D ? 0.0D : Math.pow(1.0D - d, 1.7D) * height;
    }

    private static double trench(int px, int pz, int x1, int z1, int x2, int z2, int width, int depth) {
        double vx = x2 - x1;
        double vz = z2 - z1;
        double wx = px - x1;
        double wz = pz - z1;
        double c = Mth.clamp((wx * vx + wz * vz) / (vx * vx + vz * vz), 0.0D, 1.0D);
        double cx = x1 + c * vx;
        double cz = z1 + c * vz;
        double d = Math.sqrt(distanceSquared(px, pz, cx, cz)) / width;
        return d > 1.0D ? 0.0D : Math.exp(-d * d * 3.0D) * depth;
    }

    private static double craterField(int x, int z, double chance, int depth, long seed) {
        int cell = 112;
        int cx = Math.floorDiv(x, cell);
        int cz = Math.floorDiv(z, cell);
        double delta = 0.0D;
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                int sx = cx + ox;
                int sz = cz + oz;
                long h = hash(sx, sz, seed);
                if (unit(h) < chance) {
                    double centerX = (sx + unit(h >> 8)) * cell;
                    double centerZ = (sz + unit(h >> 16)) * cell;
                    double radius = 10.0D + unit(h >> 24) * 54.0D;
                    double d = Math.sqrt(distanceSquared(x, z, centerX, centerZ)) / radius;
                    if (d < 1.0D) {
                        delta -= (1.0D - d * d) * depth;
                        delta += ring(d, 0.91D, 0.07D) * depth * 0.55D;
                    }
                }
            }
        }
        return delta;
    }

    private static double octaveNoise(int x, int z, double scale, double amplitude) {
        double a = Math.sin(x / scale * Math.PI * 2.0D) + Math.cos(z / (scale * 0.78D) * Math.PI * 2.0D);
        double b = Math.sin((x - z) / (scale * 0.47D)) * 0.48D;
        return (a * 0.5D + b) * amplitude;
    }

    private static double oreNoise(int x, int y, int z, long seed) {
        return unit(hash(x * 73428767L + y * 912931L, z * 42317861L, seed + 7717L));
    }

    private static double normalizedDistance(double x, double z, double centerX, double centerZ, double diameter) {
        return Math.sqrt(distanceSquared(x, z, centerX, centerZ)) / (diameter * 0.5D);
    }

    private static double ring(double value, double center, double width) {
        double d = (value - center) / width;
        return Math.exp(-d * d);
    }

    private static double smooth(double value) {
        double clamped = Mth.clamp(value, 0.0D, 1.0D);
        return clamped * clamped * (3.0D - 2.0D * clamped);
    }

    private static double distanceSquared(double x, double z, double centerX, double centerZ) {
        double dx = x - centerX;
        double dz = z - centerZ;
        return dx * dx + dz * dz;
    }

    private static long hash(long x, long z, long seed) {
        long h = x * 0x9E3779B97F4A7C15L ^ z * 0xC2B2AE3D27D4EB4FL ^ seed;
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        h *= 0xc4ceb9fe1a85ec53L;
        h ^= h >>> 33;
        return h;
    }

    private static double unit(long value) {
        return ((value >>> 11) & ((1L << 53) - 1)) / (double) (1L << 53);
    }

    protected enum Profile {
        SATURN("Saturn", -24.0D, 840.0D, 18.0D, 220.0D, 6.0D, 0.18D, 7, 1231),
        URANUS("Uranus", -30.0D, 760.0D, 16.0D, 190.0D, 7.0D, 0.16D, 8, 2137),
        NEPTUNE("Neptune", -28.0D, 700.0D, 20.0D, 150.0D, 8.0D, 0.20D, 9, 3259),
        PLUTO("Pluto", -36.0D, 640.0D, 14.0D, 130.0D, 5.5D, 0.24D, 8, 4481);

        private final String debugName;
        private final double baseOffset;
        private final double largeScale;
        private final double largeAmplitude;
        private final double smallScale;
        private final double smallAmplitude;
        private final double craterChance;
        private final int craterDepth;
        private final int seedShift;

        Profile(String debugName, double baseOffset, double largeScale, double largeAmplitude,
                double smallScale, double smallAmplitude, double craterChance, int craterDepth, int seedShift) {
            this.debugName = debugName;
            this.baseOffset = baseOffset;
            this.largeScale = largeScale;
            this.largeAmplitude = largeAmplitude;
            this.smallScale = smallScale;
            this.smallAmplitude = smallAmplitude;
            this.craterChance = craterChance;
            this.craterDepth = craterDepth;
            this.seedShift = seedShift;
        }
    }
}
