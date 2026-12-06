package com.halfsword.ultratech.worldgen;

import com.halfsword.ultratech.registry.ModBlocks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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

public class MartianChunkGenerator extends ChunkGenerator {
    public static final int MIN_Y = 0;
    public static final int GEN_DEPTH = 320;
    public static final int MAX_TERRAIN_Y = 304;
    private static final double SURFACE_Y_OFFSET = 280.0D;
    public static final Codec<MartianChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                            BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
                            Codec.LONG.optionalFieldOf("salt", 0L).forGetter(generator -> generator.salt))
                    .apply(instance, MartianChunkGenerator::new));

    private final long salt;
    private final BiomeSource biomeSource;

    public MartianChunkGenerator(BiomeSource biomeSource, long salt) {
        super(biomeSource);
        this.biomeSource = biomeSource;
        this.salt = salt;
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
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
        return type.isOpaque().test(stateFor(x, surface, z, surface)) ? surface + 1 : level.getMinBuildHeight();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor height, RandomState random) {
        int minY = Math.max(height.getMinBuildHeight(), MIN_Y);
        int maxY = Math.min(height.getMaxBuildHeight(), MIN_Y + GEN_DEPTH);
        int surfaceY = surfaceHeight(x, z);
        BlockState[] states = new BlockState[Math.max(0, maxY - minY)];
        for (int i = 0; i < states.length; i++) {
            int y = minY + i;
            states[i] = y <= surfaceY ? stateFor(x, y, z, surfaceY) : Blocks.AIR.defaultBlockState();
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
        info.add("UltraTech Martian terrain: " + terrainClass(pos.getX(), pos.getZ()));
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
                    BlockState state = y <= surfaceY ? stateFor(worldX, y, worldZ, surfaceY) : Blocks.AIR.defaultBlockState();
                    mutable.set(worldX, y, worldZ);
                    chunk.setBlockState(mutable, state, false);
                    oceanFloor.update(localX, y, localZ, state);
                    worldSurface.update(localX, y, localZ, state);
                }
            }
        }
    }

    private int surfaceHeight(int x, int z) {
        double height = -32.0D + SURFACE_Y_OFFSET;
        height += octaveNoise(x, z, 900.0D, 16.0D);
        height += octaveNoise(x + 4111, z - 173, 260.0D, 5.0D);
        height += randomCraterField(x, z);

        for (Volcano volcano : VOLCANOES) {
            height += volcano.influence(x, z);
        }
        for (Canyon canyon : CANYONS) {
            height -= canyon.influence(x, z);
        }
        for (NamedDisk plain : PLAINS_AND_BASINS) {
            double d = plain.normalizedDistance(x, z);
            if (d < 1.0D) {
                height = Mth.lerp(smooth(1.0D - d), height, plain.floorY + SURFACE_Y_OFFSET);
                height += ring(d, 0.94D, 0.05D) * plain.rimHeight;
            }
        }

        if (Math.abs(z) > 3600) {
            height += polarCap(x, z) ? 18.0D : 6.0D;
        }
        return Mth.clamp((int) Math.round(height), MIN_Y + 12, MAX_TERRAIN_Y);
    }

    private BlockState stateFor(int x, int y, int z, int surfaceY) {
        if (y <= MIN_Y + 1) {
            return Blocks.BEDROCK.defaultBlockState();
        }

        int depth = surfaceY - y;
        double oreRoll = oreNoise(x, y, z);
        boolean polar = polarCap(x, z);
        boolean volcanic = isVolcanic(x, z);
        boolean canyon = isCanyon(x, z);

        // Texture: pale CO2 frost over polar regolith with sharp white highlights.
        if (polar && depth <= 2 && oreRoll > 0.45D) {
            return ModBlocks.MARTIAN_DRY_ICE.get().defaultBlockState();
        }
        if (polar && depth <= 12 && oreRoll > 0.64D) {
            return ModBlocks.WATER_ICE.get().defaultBlockState();
        }
        if (depth <= 1) {
            return volcanic ? ModBlocks.MARTIAN_BASALT.get().defaultBlockState() : ModBlocks.MARTIAN_REGOLITH.get().defaultBlockState();
        }
        if (depth <= 5) {
            return ModBlocks.MARTIAN_REGOLITH.get().defaultBlockState();
        }
        if (depth <= 20) {
            if (canyon && oreRoll > 0.94D) {
                return ModBlocks.MARTIAN_GYPSUM.get().defaultBlockState();
            }
            return ModBlocks.MARTIAN_SOIL.get().defaultBlockState();
        }
        if (depth <= 60) {
            if ((canyon || isChannelProvince(x, z)) && oreRoll > 0.93D) {
                return ModBlocks.MARTIAN_HYDRATED_MINERALS.get().defaultBlockState();
            }
            if (oreRoll > 0.965D) {
                return ModBlocks.MARTIAN_HEMATITE_ORE.get().defaultBlockState();
            }
            return ModBlocks.MARTIAN_SEDIMENTARY_ROCK.get().defaultBlockState();
        }
        if (depth <= 120) {
            if (volcanic && oreRoll > 0.94D) {
                return ModBlocks.MARTIAN_VOLCANIC_GLASS.get().defaultBlockState();
            }
            if (volcanic && oreRoll > 0.91D) {
                return ModBlocks.MARTIAN_PUMICE.get().defaultBlockState();
            }
            return ModBlocks.MARTIAN_BASALT.get().defaultBlockState();
        }
        if (depth <= 180) {
            if (oreRoll > 0.972D) {
                return ModBlocks.MARTIAN_HEMATITE_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.955D) {
                return ModBlocks.MARTIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState();
            }
            return ModBlocks.MARTIAN_BASALT.get().defaultBlockState();
        }
        if (depth <= 240) {
            if (oreRoll > 0.965D) {
                return ModBlocks.MARTIAN_SULFIDE_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.948D) {
                return ModBlocks.MARTIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState();
            }
            return ModBlocks.MARTIAN_SEDIMENTARY_ROCK.get().defaultBlockState();
        }
        if (depth <= 280) {
            if (oreRoll > 0.955D) {
                return ModBlocks.MARTIAN_SULFIDE_ORE.get().defaultBlockState();
            }
            return ModBlocks.MARTIAN_BASALT.get().defaultBlockState();
        }
        if (oreRoll > 0.955D) {
            return ModBlocks.MARTIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState();
        }
        return ModBlocks.MARTIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState();
    }

    private String terrainClass(int x, int z) {
        if (polarCap(x, z)) {
            return "polar_cap";
        }
        if (isVolcanic(x, z)) {
            return "volcanic_rise";
        }
        if (isCanyon(x, z)) {
            return "valles_marineris";
        }
        return "red_plains";
    }

    private static boolean isVolcanic(int x, int z) {
        for (Volcano volcano : VOLCANOES) {
            if (volcano.normalizedDistance(x, z) < 1.15D) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCanyon(int x, int z) {
        for (Canyon canyon : CANYONS) {
            if (canyon.distanceNorm(x, z) < 1.0D) {
                return true;
            }
        }
        return false;
    }

    private static boolean isChannelProvince(int x, int z) {
        return x > -2500 && x < 1800 && z > 500 && z < 2600;
    }

    private static boolean polarCap(int x, int z) {
        if (Math.abs(z) < 3600) {
            return false;
        }
        double waviness = Math.sin((x + z) * 0.004D) * 120.0D + Math.cos(x * 0.006D) * 90.0D;
        return Math.abs(z) + waviness > 3900;
    }

    private static double randomCraterField(int x, int z) {
        int cell = 92;
        int cx = Math.floorDiv(x, cell);
        int cz = Math.floorDiv(z, cell);
        double delta = 0.0D;
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                int sx = cx + ox;
                int sz = cz + oz;
                long h = hash(sx, sz, 8093L);
                if (unit(h) < 0.55D) {
                    double centerX = (sx + unit(h >> 8)) * cell;
                    double centerZ = (sz + unit(h >> 16)) * cell;
                    double radius = 5.0D + unit(h >> 24) * 38.0D;
                    double d = Math.sqrt(distanceSquared(x, z, centerX, centerZ)) / radius;
                    if (d < 1.0D) {
                        delta -= (1.0D - d * d) * 8.0D;
                        delta += ring(d, 0.92D, 0.07D) * 6.5D;
                    }
                }
            }
        }
        return delta;
    }

    private static double octaveNoise(int x, int z, double scale, double amplitude) {
        double a = Math.sin(x / scale * 6.283185307D) + Math.cos(z / (scale * 0.77D) * 6.283185307D);
        double b = Math.sin((x - z) / (scale * 0.43D)) * 0.5D;
        return (a * 0.5D + b) * amplitude;
    }

    private static double oreNoise(int x, int y, int z) {
        return unit(hash(x * 73428767L + y * 912931L, z * 42317861L, 138041L));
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

    private record NamedDisk(String name, int x, int z, int diameter, double xScale, double floorY, double rimHeight) {
        double normalizedDistance(double px, double pz) {
            double rx = diameter * 0.5D * xScale;
            double rz = diameter * 0.5D;
            return Math.sqrt(distanceSquared((px - x) / rx, (pz - z) / rz, 0.0D, 0.0D));
        }
    }

    private record Volcano(String name, int x, int z, int diameter, int height, int calderaDiameter, int calderaDepth) {
        double normalizedDistance(double px, double pz) {
            double r = diameter * 0.5D;
            return Math.sqrt(distanceSquared(px, pz, x, z)) / r;
        }

        double influence(int px, int pz) {
            double d = normalizedDistance(px, pz);
            if (d > 1.0D) {
                return 0.0D;
            }
            double shield = Math.pow(1.0D - d, 1.85D) * height;
            double crater = Math.sqrt(distanceSquared(px, pz, x, z)) / (calderaDiameter * 0.5D);
            if (crater < 1.0D) {
                shield -= (1.0D - crater * crater) * calderaDepth;
            }
            return shield;
        }
    }

    private record Canyon(String name, int x1, int z1, int x2, int z2, int width, int depth) {
        double distanceNorm(int px, int pz) {
            double vx = x2 - x1;
            double vz = z2 - z1;
            double wx = px - x1;
            double wz = pz - z1;
            double c = Mth.clamp((wx * vx + wz * vz) / (vx * vx + vz * vz), 0.0D, 1.0D);
            double cx = x1 + c * vx;
            double cz = z1 + c * vz;
            return Math.sqrt(distanceSquared(px, pz, cx, cz)) / width;
        }

        double influence(int px, int pz) {
            double d = distanceNorm(px, pz);
            return d > 1.0D ? 0.0D : Math.exp(-d * d * 2.0D) * depth;
        }
    }

    private static final Volcano[] VOLCANOES = {
            new Volcano("Olympus Mons", -2600, -850, 5000, 120, 500, 30),
            new Volcano("Arsia Mons", -900, -350, 2500, 70, 300, 22),
            new Volcano("Pavonis Mons", -150, -250, 2000, 70, 250, 20),
            new Volcano("Ascraeus Mons", 650, -350, 2200, 75, 280, 24),
            new Volcano("Elysium Mons", 2350, -1100, 1500, 55, 150, 18),
            new Volcano("Hecates Tholus", 2600, -1650, 800, 35, 120, 12),
            new Volcano("Albor Tholus", 2050, -1550, 700, 35, 110, 12)
    };

    private static final Canyon[] CANYONS = {
            new Canyon("Valles Marineris", -3000, 650, 3000, 1050, 210, 80),
            new Canyon("Ius Chasma", -3300, 560, -1800, 820, 100, 60),
            new Canyon("Tithonium Chasma", -2100, 760, -900, 970, 85, 50),
            new Canyon("Hebes Chasma", -900, 520, -500, 610, 160, 45),
            new Canyon("Candor Chasma", -700, 870, 300, 1060, 120, 50),
            new Canyon("Melas Chasma", 100, 980, 900, 1160, 110, 45),
            new Canyon("Coprates Chasma", 850, 1050, 1650, 1240, 90, 40)
    };

    private static final NamedDisk[] PLAINS_AND_BASINS = {
            new NamedDisk("Chryse Planitia", -1600, 1900, 2000, 1.05D, -45.0D, 8.0D),
            new NamedDisk("Utopia Planitia", 2200, -2300, 3000, 1.15D, -43.0D, 7.0D),
            new NamedDisk("Syrtis Major", 1750, 750, 1500, 1.0D, -37.0D, 5.0D),
            new NamedDisk("Amazonis Planitia", -2600, -1900, 2000, 1.05D, -42.0D, 6.0D),
            new NamedDisk("Arcadia Planitia", -900, -2450, 1800, 1.0D, -40.0D, 6.0D),
            new NamedDisk("Elysium Planitia", 2450, -650, 1500, 1.0D, -39.0D, 6.0D),
            new NamedDisk("Hellas Planitia", 1300, 3000, 2000, 1.0D, -68.0D, 16.0D),
            new NamedDisk("Isidis Planitia", 2550, 1200, 1500, 1.0D, -52.0D, 12.0D),
            new NamedDisk("Argyre Planitia", -2100, 2650, 1200, 1.0D, -55.0D, 12.0D)
    };
}
