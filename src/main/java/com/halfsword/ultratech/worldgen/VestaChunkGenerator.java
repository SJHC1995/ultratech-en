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

public class VestaChunkGenerator extends ChunkGenerator {
    public static final int MIN_Y = 0;
    public static final int GEN_DEPTH = 320;
    public static final int MAX_TERRAIN_Y = 304;
    private static final double SURFACE_Y_OFFSET = 280.0D;

    public static final Codec<VestaChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                            BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
                            Codec.LONG.optionalFieldOf("salt", 0L).forGetter(generator -> generator.salt))
                    .apply(instance, VestaChunkGenerator::new));

    private final BiomeSource biomeSource;
    private final long salt;

    public VestaChunkGenerator(BiomeSource biomeSource, long salt) {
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
        info.add("UltraTech Vesta terrain: " + terrainClass(pos.getX(), pos.getZ()));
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
        double height = -26.0D + SURFACE_Y_OFFSET;
        height += octaveNoise(x, z, 720.0D, 16.0D);
        height += octaveNoise(x + 701, z - 331, 180.0D, 5.0D);
        height += hemisphereRelief(x, z);
        height += randomCraterField(x, z);
        height += basinInfluence(x, z, 0, -650, 3000, 50, 20);
        height += basinInfluence(x, z, 780, 1120, 1500, 30, 12);
        height += centralPeak(x, z, 0, -650, 160, 20);
        return Mth.clamp((int) Math.round(height), MIN_Y + 12, MAX_TERRAIN_Y);
    }

    private BlockState stateFor(int x, int y, int z, int surfaceY) {
        if (y <= MIN_Y + 1) {
            return Blocks.BEDROCK.defaultBlockState();
        }
        int depth = surfaceY - y;
        double oreRoll = oreNoise(x, y, z);
        boolean rheasilvia = normalizedDistance(x, z, 0, -650, 3000) < 1.0D;
        boolean peak = normalizedDistance(x, z, 0, -650, 180) < 1.0D;

        if (depth <= 5) {
            if ((rheasilvia && oreRoll > 0.78D) || (peak && oreRoll > 0.45D)) {
                return ModBlocks.VESTA_IRON_NICKEL_ALLOY_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.975D) {
                return ModBlocks.VESTA_CHROMIUM_COBALT_ORE.get().defaultBlockState();
            }
            return ModBlocks.VESTA_REGOLITH.get().defaultBlockState();
        }
        if (depth <= 40) {
            if (oreRoll > 0.965D) {
                return ModBlocks.VESTA_IRON_NICKEL_ALLOY_ORE.get().defaultBlockState();
            }
            return ModBlocks.VESTA_BRECCIA.get().defaultBlockState();
        }
        if (depth <= 100) {
            return oreRoll > 0.968D ? ModBlocks.PYROXENE_ORE.get().defaultBlockState() : ModBlocks.VESTA_BASALT.get().defaultBlockState();
        }
        if (depth <= 160) {
            return oreRoll > 0.940D ? ModBlocks.VESTA_IRON_NICKEL_ALLOY_ORE.get().defaultBlockState() : ModBlocks.VESTA_PYROXENITE.get().defaultBlockState();
        }
        if (depth <= 220) {
            return oreRoll > 0.950D ? ModBlocks.VESTA_CHROMIUM_COBALT_ORE.get().defaultBlockState() : ModBlocks.VESTA_PERIDOTITE.get().defaultBlockState();
        }
        if (depth <= 260) {
            return oreRoll > 0.930D ? ModBlocks.VESTA_TUNGSTEN_RHENIUM_ORE.get().defaultBlockState() : ModBlocks.VESTA_DENSE_ROCK.get().defaultBlockState();
        }
        return oreRoll > 0.915D ? ModBlocks.VESTA_IRON_NICKEL_CORE_ORE.get().defaultBlockState() : ModBlocks.SOLID_IRON_NICKEL_CORE.get().defaultBlockState();
    }

    private String terrainClass(int x, int z) {
        if (normalizedDistance(x, z, 0, -650, 3000) < 1.0D) {
            return "rheasilvia_basin";
        }
        if (normalizedDistance(x, z, 780, 1120, 1500) < 1.0D) {
            return "veneneia_basin";
        }
        return z < 0 ? "southern_cratered_highland" : "northern_basaltic_lowland";
    }

    private static double basinInfluence(int x, int z, int cx, int cz, int diameter, int depth, int rimHeight) {
        double d = normalizedDistance(x, z, cx, cz, diameter);
        if (d > 1.0D) {
            return 0.0D;
        }
        return -(1.0D - d * d) * depth + ring(d, 0.92D, 0.055D) * rimHeight;
    }

    private static double centralPeak(int x, int z, int cx, int cz, int diameter, int height) {
        double d = normalizedDistance(x, z, cx, cz, diameter);
        return d > 1.0D ? 0.0D : Math.pow(1.0D - d, 1.4D) * height;
    }

    private static double randomCraterField(int x, int z) {
        int cell = 88;
        int cx = Math.floorDiv(x, cell);
        int cz = Math.floorDiv(z, cell);
        double delta = 0.0D;
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                int sx = cx + ox;
                int sz = cz + oz;
                long h = hash(sx, sz, 8209L);
                double chance = z < 0 ? 0.62D : 0.38D;
                if (unit(h) < chance) {
                    double centerX = (sx + unit(h >> 8)) * cell;
                    double centerZ = (sz + unit(h >> 16)) * cell;
                    double radius = 8.0D + unit(h >> 24) * 54.0D;
                    double d = Math.sqrt(distanceSquared(x, z, centerX, centerZ)) / radius;
                    if (d < 1.0D) {
                        delta -= (1.0D - d * d) * 8.5D;
                        delta += ring(d, 0.91D, 0.07D) * 5.0D;
                    }
                }
            }
        }
        return delta;
    }

    private static double hemisphereRelief(int x, int z) {
        double south = z < 0 ? Math.min(1.0D, -z / 2200.0D) * 18.0D : -Math.min(1.0D, z / 2600.0D) * 8.0D;
        return south + Math.sin(x / 510.0D) * 3.0D;
    }

    private static double octaveNoise(int x, int z, double scale, double amplitude) {
        double a = Math.sin(x / scale * 6.283185307D) + Math.cos(z / (scale * 0.81D) * 6.283185307D);
        double b = Math.sin((x + z) / (scale * 0.52D)) * 0.45D;
        return (a * 0.5D + b) * amplitude;
    }

    private static double oreNoise(int x, int y, int z) {
        return unit(hash(x * 73428767L + y * 912931L, z * 42317861L, 91121L));
    }

    private static double normalizedDistance(double x, double z, double centerX, double centerZ, double diameter) {
        return Math.sqrt(distanceSquared(x, z, centerX, centerZ)) / (diameter * 0.5D);
    }

    private static double ring(double value, double center, double width) {
        double d = (value - center) / width;
        return Math.exp(-d * d);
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
}
