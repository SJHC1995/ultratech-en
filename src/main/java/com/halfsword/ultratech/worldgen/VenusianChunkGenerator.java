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

public class VenusianChunkGenerator extends ChunkGenerator {
    public static final int MIN_Y = 0;
    public static final int GEN_DEPTH = 320;
    public static final int MAX_TERRAIN_Y = 304;
    private static final double SURFACE_Y_OFFSET = 280.0D;

    public static final Codec<VenusianChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                            BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
                            Codec.LONG.optionalFieldOf("salt", 0L).forGetter(generator -> generator.salt))
                    .apply(instance, VenusianChunkGenerator::new));

    private final BiomeSource biomeSource;
    private final long salt;

    public VenusianChunkGenerator(BiomeSource biomeSource, long salt) {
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
        info.add("UltraTech Venusian terrain: " + terrainClass(pos.getX(), pos.getZ()));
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
        double height = -30.0D + SURFACE_Y_OFFSET;
        height += octaveNoise(x, z, 880.0D, 10.0D);
        height += octaveNoise(x + 527, z - 901, 260.0D, 4.0D);
        height += craterField(x, z);
        for (Terra terra : TERRAE) {
            height += terra.influence(x, z);
        }
        for (Volcano volcano : VOLCANOES) {
            height += volcano.influence(x, z);
        }
        for (Channel channel : LAVA_CHANNELS) {
            height -= channel.influence(x, z);
        }
        return Mth.clamp((int) Math.round(height), MIN_Y + 12, MAX_TERRAIN_Y);
    }

    private BlockState stateFor(int x, int y, int z, int surfaceY) {
        if (y <= MIN_Y + 1) {
            return Blocks.BEDROCK.defaultBlockState();
        }

        int depth = surfaceY - y;
        double oreRoll = oreNoise(x, y, z);
        boolean volcanic = isVolcanic(x, z);
        boolean lavaChannel = isLavaChannel(x, z);

        if (depth <= 1) {
            if (lavaChannel) {
                return ModBlocks.VENUSIAN_SOLIDIFIED_LAVA.get().defaultBlockState();
            }
            return volcanic ? ModBlocks.VENUSIAN_BASALT.get().defaultBlockState()
                    : ModBlocks.VENUSIAN_WEATHERED_CRUST.get().defaultBlockState();
        }
        if (depth <= 10) {
            if (oreRoll > 0.955D) {
                return ModBlocks.VENUSIAN_IRON_OXIDE_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.925D) {
                return ModBlocks.VENUSIAN_SULFUR_DEPOSIT.get().defaultBlockState();
            }
            return ModBlocks.VENUSIAN_WEATHERED_CRUST.get().defaultBlockState();
        }
        if (depth <= 50) {
            if (oreRoll > 0.955D) {
                return ModBlocks.VENUSIAN_SULFIDE_ORE.get().defaultBlockState();
            }
            return ModBlocks.VENUSIAN_SEDIMENTARY_ROCK.get().defaultBlockState();
        }
        if (depth <= 120) {
            if (oreRoll > 0.945D) {
                return ModBlocks.VENUSIAN_HEAT_RESISTANT_ALLOY_ORE.get().defaultBlockState();
            }
            return volcanic ? ModBlocks.VENUSIAN_BASALT.get().defaultBlockState()
                    : ModBlocks.VENUSIAN_VOLCANIC_ROCK.get().defaultBlockState();
        }
        if (depth <= 180) {
            if (oreRoll > 0.965D) {
                return ModBlocks.VENUSIAN_COPPER_TIN_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.945D) {
                return ModBlocks.VENUSIAN_IRON_OXIDE_ORE.get().defaultBlockState();
            }
            return ModBlocks.GABBRO.get().defaultBlockState();
        }
        if (depth <= 240) {
            if (oreRoll > 0.965D) {
                return ModBlocks.VENUSIAN_NICKEL_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.950D) {
                return ModBlocks.VENUSIAN_PLATINUM_GROUP_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.930D) {
                return ModBlocks.VENUSIAN_SULFIDE_ORE.get().defaultBlockState();
            }
            return ModBlocks.PERIDOTITE.get().defaultBlockState();
        }
        if (oreRoll > 0.945D) {
            return ModBlocks.VENUSIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState();
        }
        if (oreRoll > 0.920D) {
            return ModBlocks.VENUSIAN_SULFIDE_ORE.get().defaultBlockState();
        }
        return ModBlocks.SOLID_IRON_NICKEL_CORE.get().defaultBlockState();
    }

    private String terrainClass(int x, int z) {
        if (isLavaChannel(x, z)) {
            return "lava_channel";
        }
        if (isVolcanic(x, z)) {
            return "shield_volcanic_province";
        }
        for (Terra terra : TERRAE) {
            if (terra.normalizedDistance(x, z) < 1.0D) {
                return terra.name.toLowerCase().replace(' ', '_');
            }
        }
        return "lowland_plains";
    }

    private static boolean isVolcanic(int x, int z) {
        for (Volcano volcano : VOLCANOES) {
            if (volcano.normalizedDistance(x, z) < 1.05D) {
                return true;
            }
        }
        return false;
    }

    private static boolean isLavaChannel(int x, int z) {
        for (Channel channel : LAVA_CHANNELS) {
            if (channel.distanceNorm(x, z) < 1.0D) {
                return true;
            }
        }
        return false;
    }

    private static double craterField(int x, int z) {
        int cell = 112;
        int cx = Math.floorDiv(x, cell);
        int cz = Math.floorDiv(z, cell);
        double delta = 0.0D;
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                int sx = cx + ox;
                int sz = cz + oz;
                long h = hash(sx, sz, 9833L);
                if (unit(h) < 0.34D) {
                    double centerX = (sx + unit(h >> 8)) * cell;
                    double centerZ = (sz + unit(h >> 16)) * cell;
                    double radius = 25.0D + unit(h >> 24) * 75.0D;
                    double d = Math.sqrt(distanceSquared(x, z, centerX, centerZ)) / radius;
                    if (d < 1.0D) {
                        delta -= (1.0D - d * d) * 14.0D;
                        delta += ring(d, 0.9D, 0.07D) * 10.0D;
                    }
                }
            }
        }
        return delta;
    }

    private static double octaveNoise(int x, int z, double scale, double amplitude) {
        double a = Math.sin(x / scale * 6.283185307D) + Math.cos(z / (scale * 0.82D) * 6.283185307D);
        double b = Math.sin((x + z) / (scale * 0.51D)) * 0.48D;
        return (a * 0.5D + b) * amplitude;
    }

    private static double oreNoise(int x, int y, int z) {
        return unit(hash(x * 73428767L + y * 912931L, z * 42317861L, 462737L));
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

    private record Terra(String name, int x, int z, int diameter, double xScale, int height) {
        double normalizedDistance(double px, double pz) {
            double rx = diameter * 0.5D * xScale;
            double rz = diameter * 0.5D;
            return Math.sqrt(distanceSquared((px - x) / rx, (pz - z) / rz, 0.0D, 0.0D));
        }

        double influence(int px, int pz) {
            double d = normalizedDistance(px, pz);
            if (d > 1.0D) {
                return 0.0D;
            }
            double rise = smooth(1.0D - d) * height;
            double rim = ring(d, 0.92D, 0.06D) * (height * 0.18D);
            return rise + rim;
        }
    }

    private record Volcano(String name, int x, int z, int diameter, int height, int calderaDiameter, int calderaDepth) {
        double normalizedDistance(double px, double pz) {
            return Math.sqrt(distanceSquared(px, pz, x, z)) / (diameter * 0.5D);
        }

        double influence(int px, int pz) {
            double d = normalizedDistance(px, pz);
            if (d > 1.0D) {
                return 0.0D;
            }
            double shield = Math.pow(1.0D - d, 1.7D) * height;
            double caldera = Math.sqrt(distanceSquared(px, pz, x, z)) / (calderaDiameter * 0.5D);
            if (caldera < 1.0D) {
                shield -= (1.0D - caldera * caldera) * calderaDepth;
            }
            return shield;
        }
    }

    private record Channel(String name, int x1, int z1, int x2, int z2, int width, int depth) {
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
            return d > 1.0D ? 0.0D : Math.exp(-d * d * 3.0D) * depth;
        }
    }

    private static final Terra[] TERRAE = {
            new Terra("Ishtar Terra", -1600, 900, 2000, 1.05D, 58),
            new Terra("Aphrodite Terra", 1500, -400, 3000, 1.45D, 48)
    };

    private static final Volcano[] VOLCANOES = {
            new Volcano("Sapas Mons", -900, -1350, 800, 40, 110, 12),
            new Volcano("Maat Mons", 900, 1350, 700, 38, 100, 12),
            new Volcano("Rada Mons", 2450, -1250, 520, 28, 80, 9)
    };

    private static final Channel[] LAVA_CHANNELS = {
            new Channel("Baltis Vallis Segment", -2600, -600, 2400, -180, 26, 24),
            new Channel("Equatorial Lava Channel A", -700, 720, 1850, 980, 18, 18),
            new Channel("Ishtar Lava Channel", -2200, 1280, -950, 920, 15, 16)
    };
}
