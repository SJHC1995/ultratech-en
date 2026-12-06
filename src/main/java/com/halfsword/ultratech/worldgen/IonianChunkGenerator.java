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

public class IonianChunkGenerator extends ChunkGenerator {
    public static final Codec<IonianChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                            BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
                            Codec.LONG.optionalFieldOf("salt", 0L).forGetter(generator -> generator.salt))
                    .apply(instance, IonianChunkGenerator::new));
    private static final int MIN_Y = 0;
    private static final int GEN_DEPTH = 320;
    private static final int MAX_TERRAIN_Y = 304;
    private static final double SURFACE_Y_OFFSET = 276.0D;

    protected final BiomeSource biomeSource;
    protected final long salt;

    public IonianChunkGenerator(BiomeSource biomeSource, long salt) {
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
        return 286;
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("UltraTech Io terrain: " + terrainClass(pos.getX(), pos.getZ()));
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
        if (y > surfaceY) {
            return Blocks.AIR.defaultBlockState();
        }
        return layeredState(x, y, z, surfaceY);
    }

    private int surfaceHeight(int x, int z) {
        double height = SURFACE_Y_OFFSET;
        height += octaveNoise(x, z, 580.0D, 18.0D);
        height += octaveNoise(x - 911, z + 401, 145.0D, 6.0D);
        height += volcanoDome(x, z, 320, -480, 260, 28);
        height += volcanoDome(x, z, -980, 760, 190, 22);
        height -= caldera(x, z, 320, -480, 96, 20);
        height -= sulfurPlainSink(x, z);
        return Mth.clamp((int) Math.round(height), MIN_Y + 16, MAX_TERRAIN_Y);
    }

    private BlockState layeredState(int x, int y, int z, int surfaceY) {
        int depth = surfaceY - y;
        double ore = oreNoise(x, y, z);
        if (depth <= 20) {
            if (ventField(x, z) && depth <= 3) {
                return ModBlocks.IONIAN_VOLCANIC_GLASS.get().defaultBlockState();
            }
            return ore > 0.965D ? ModBlocks.IONIAN_SULFIDE_ORE.get().defaultBlockState()
                    : ModBlocks.IONIAN_SULFUR_BLOCK.get().defaultBlockState();
        }
        if (depth <= 80) {
            if (ore > 0.955D) {
                return ModBlocks.IONIAN_VOLCANIC_GLASS.get().defaultBlockState();
            }
            return ModBlocks.IONIAN_VOLCANIC_ROCK.get().defaultBlockState();
        }
        if (depth <= 180) {
            return ore > 0.925D ? ModBlocks.IONIAN_SULFIDE_ORE.get().defaultBlockState()
                    : ModBlocks.IONIAN_VOLCANIC_ROCK.get().defaultBlockState();
        }
        return ore > 0.900D ? ModBlocks.IONIAN_SULFIDE_ORE.get().defaultBlockState()
                : ModBlocks.SOLID_IRON_NICKEL_CORE.get().defaultBlockState();
    }

    private String terrainClass(int x, int z) {
        if (ventField(x, z)) {
            return "sulfur_fumarole_field";
        }
        if (caldera(x, z, 320, -480, 96, 20) > 6.0D) {
            return "active_caldera";
        }
        return "sulfur_plain";
    }

    private static boolean ventField(int x, int z) {
        return Math.abs(Math.sin(x / 38.0D) + Math.cos(z / 41.0D)) > 1.72D;
    }

    private static double sulfurPlainSink(int x, int z) {
        return Math.max(0.0D, Math.sin((x + z) / 900.0D)) * 8.0D;
    }

    private static double volcanoDome(int x, int z, int cx, int cz, int diameter, int height) {
        double d = normalizedDistance(x, z, cx, cz, diameter);
        return d > 1.0D ? 0.0D : Math.pow(1.0D - d, 1.8D) * height;
    }

    private static double caldera(int x, int z, int cx, int cz, int diameter, int depth) {
        double d = normalizedDistance(x, z, cx, cz, diameter);
        return d > 1.0D ? 0.0D : (1.0D - d * d) * depth;
    }

    private static double octaveNoise(int x, int z, double scale, double amplitude) {
        double a = Math.sin(x / scale * Math.PI * 2.0D) + Math.cos(z / (scale * 0.73D) * Math.PI * 2.0D);
        double b = Math.sin((x - z) / (scale * 0.39D)) * 0.45D;
        return (a * 0.5D + b) * amplitude;
    }

    private static double oreNoise(int x, int y, int z) {
        return unit(hash(x * 73428767L + y * 912931L, z * 42317861L, 0x10BEEFL));
    }

    private static double normalizedDistance(double x, double z, double centerX, double centerZ, double diameter) {
        double dx = x - centerX;
        double dz = z - centerZ;
        return Math.sqrt(dx * dx + dz * dz) / (diameter * 0.5D);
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
