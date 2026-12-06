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

public class MercurianChunkGenerator extends ChunkGenerator {
    public static final int MIN_Y = 0;
    public static final int GEN_DEPTH = 320;
    public static final int MAX_TERRAIN_Y = 304;
    private static final double SURFACE_Y_OFFSET = 280.0D;
    public static final Codec<MercurianChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                            BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
                            Codec.LONG.optionalFieldOf("salt", 0L).forGetter(generator -> generator.salt))
                    .apply(instance, MercurianChunkGenerator::new));

    private final BiomeSource biomeSource;
    private final long salt;

    public MercurianChunkGenerator(BiomeSource biomeSource, long salt) {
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
        info.add("UltraTech Mercurian terrain: " + terrainClass(pos.getX(), pos.getZ()));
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
        double height = -28.0D + SURFACE_Y_OFFSET;
        height += octaveNoise(x, z, 720.0D, 10.0D);
        height += octaveNoise(x + 937, z - 2347, 210.0D, 4.5D);
        height += randomCraterField(x, z);

        for (Basin basin : BASINS) {
            double d = basin.normalizedDistance(x, z);
            if (d < 1.0D) {
                height = Mth.lerp(smooth(1.0D - d), height, basin.floorY + SURFACE_Y_OFFSET);
                height += ring(d, 0.93D, 0.045D) * basin.rimHeight;
                for (double inner : basin.innerRings) {
                    height += ring(d, inner, 0.018D) * (basin.rimHeight * 0.45D);
                }
            }
        }

        height += pantheonFossaeInfluence(x, z);
        for (Rupes rupes : RUPES) {
            height += rupes.influence(x, z);
        }
        for (Disk terrain : PLAINS_AND_TERRA) {
            double d = terrain.normalizedDistance(x, z);
            if (d < 1.0D) {
                height = Mth.lerp(smooth(1.0D - d), height, terrain.floorY + SURFACE_Y_OFFSET);
                height += ring(d, 0.92D, 0.05D) * terrain.rimHeight;
            }
        }
        for (Crater crater : NAMED_CRATERS) {
            height += crater.influence(x, z);
        }
        for (Rift rift : THERMAL_RIFTS) {
            height -= rift.influence(x, z);
        }
        if (Math.abs(z) > 3800) {
            height -= polarShadow(x, z) ? 22.0D : 5.0D;
        }
        return Mth.clamp((int) Math.round(height), MIN_Y + 12, MAX_TERRAIN_Y);
    }

    private BlockState stateFor(int x, int y, int z, int surfaceY) {
        if (y <= MIN_Y + 1) {
            return Blocks.BEDROCK.defaultBlockState();
        }

        int depth = surfaceY - y;
        double oreRoll = oreNoise(x, y, z);
        boolean basin = isInAnyBasin(x, z);
        boolean caloris = CALORIS.normalizedDistance(x, z) < 1.0D;
        boolean fossae = isPantheonFossae(x, z);
        boolean rift = isThermalRift(x, z);
        boolean polarIce = polarShadow(x, z) && depth <= 10;

        // Texture: shadowed polar crater floor, blue-white water ice sealed under gray regolith.
        if (polarIce && oreRoll > 0.50D) {
            return ModBlocks.WATER_ICE.get().defaultBlockState();
        }
        if (depth <= 1) {
            if (fossae || rift) {
                return ModBlocks.MERCURIAN_IMPACT_BRECCIA.get().defaultBlockState();
            }
            return (basin || caloris) ? ModBlocks.MERCURIAN_BASALT.get().defaultBlockState()
                    : ModBlocks.MERCURIAN_REGOLITH.get().defaultBlockState();
        }
        if (depth <= 5) {
            return ModBlocks.MERCURIAN_REGOLITH.get().defaultBlockState();
        }
        if (depth <= 30) {
            if (basin && oreRoll > 0.955D) {
                return ModBlocks.MERCURIAN_IMPACT_MELT.get().defaultBlockState();
            }
            if (caloris && oreRoll > 0.935D) {
                return ModBlocks.MERCURIAN_GLASSY_MINERALS.get().defaultBlockState();
            }
            return ModBlocks.MERCURIAN_IMPACT_BRECCIA.get().defaultBlockState();
        }
        if (depth <= 80) {
            if (oreRoll > 0.965D) {
                return ModBlocks.MERCURIAN_CHROMITE_ORE.get().defaultBlockState();
            }
            return basin ? ModBlocks.MERCURIAN_BASALT.get().defaultBlockState()
                    : ModBlocks.MERCURIAN_ANORTHOSITE.get().defaultBlockState();
        }
        if (depth <= 120) {
            if (oreRoll > 0.965D) {
                return ModBlocks.MERCURIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState();
            }
            return ModBlocks.MERCURIAN_BASALT.get().defaultBlockState();
        }
        if (depth <= 180) {
            if (oreRoll > 0.965D) {
                return ModBlocks.MERCURIAN_CHROMITE_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.945D) {
                return ModBlocks.MERCURIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState();
            }
            return ModBlocks.MERCURIAN_ANORTHOSITE.get().defaultBlockState();
        }
        if (depth <= 240) {
            if (oreRoll > 0.945D) {
                return ModBlocks.MERCURIAN_SULFIDE_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.925D) {
                return ModBlocks.MERCURIAN_HYDROTHERMAL_MINERALS.get().defaultBlockState();
            }
            return ModBlocks.MERCURIAN_IMPACT_BRECCIA.get().defaultBlockState();
        }
        if (depth <= 280) {
            if (oreRoll > 0.950D) {
                return ModBlocks.MERCURIAN_SULFIDE_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.925D) {
                return ModBlocks.MERCURIAN_SULFIDE_ORE.get().defaultBlockState();
            }
            return ModBlocks.MERCURIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState();
        }
        if (oreRoll > 0.940D) {
            return ModBlocks.MERCURIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState();
        }
        return ModBlocks.MERCURIAN_IRON_NICKEL_CORE_ORE.get().defaultBlockState();
    }

    private String terrainClass(int x, int z) {
        if (polarShadow(x, z)) {
            return "polar_shadow_ice";
        }
        if (CALORIS.normalizedDistance(x, z) < 1.0D) {
            return isPantheonFossae(x, z) ? "pantheon_fossae" : "caloris_basin";
        }
        if (isThermalRift(x, z)) {
            return "thermal_rift";
        }
        return isInAnyBasin(x, z) ? "impact_basin" : "cratered_highlands";
    }

    private static boolean isInAnyBasin(int x, int z) {
        for (Basin basin : BASINS) {
            if (basin.normalizedDistance(x, z) < 1.0D) {
                return true;
            }
        }
        return false;
    }

    private static double pantheonFossaeInfluence(int x, int z) {
        double dx = x - CALORIS.x;
        double dz = z - CALORIS.z;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance > 1000.0D) {
            return 0.0D;
        }
        if (distance < 45.0D) {
            return 10.0D * (1.0D - distance / 45.0D);
        }
        double angle = Math.atan2(dz, dx);
        double spokes = Math.abs(Math.sin(angle * 92.0D + Math.sin(distance * 0.012D) * 1.6D));
        double crack = spokes < 0.052D ? (1.0D - spokes / 0.052D) : 0.0D;
        double taper = smooth(1.0D - distance / 1000.0D);
        return -18.0D * crack * taper;
    }

    private static boolean isPantheonFossae(int x, int z) {
        return pantheonFossaeInfluence(x, z) < -2.0D || distanceSquared(x, z, CALORIS.x, CALORIS.z) < 90.0D * 90.0D;
    }

    private static boolean isThermalRift(int x, int z) {
        for (Rift rift : THERMAL_RIFTS) {
            if (rift.distanceNorm(x, z) < 1.0D) {
                return true;
            }
        }
        return false;
    }

    private static boolean polarShadow(int x, int z) {
        if (Math.abs(z) < 3820) {
            return false;
        }
        double cells = Math.abs(Math.sin(x * 0.010D) + Math.cos((x - z) * 0.007D));
        return cells > 1.22D;
    }

    private static double randomCraterField(int x, int z) {
        int cell = 64;
        int cx = Math.floorDiv(x, cell);
        int cz = Math.floorDiv(z, cell);
        double delta = 0.0D;
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                int sx = cx + ox;
                int sz = cz + oz;
                for (int i = 0; i < 2; i++) {
                    long h = hash(sx * 41L + i * 97L, sz * 23L - i * 53L, 7127L);
                    if (unit(h) < 0.62D) {
                        double centerX = (sx + unit(h >> 8)) * cell;
                        double centerZ = (sz + unit(h >> 16)) * cell;
                        double radius = 5.0D + unit(h >> 24) * 34.0D;
                        double d = Math.sqrt(distanceSquared(x, z, centerX, centerZ)) / radius;
                        if (d < 1.0D) {
                            delta -= (1.0D - d * d) * 8.5D;
                            delta += ring(d, 0.94D, 0.07D) * 7.5D;
                        }
                    }
                }
            }
        }
        return delta;
    }

    private static double octaveNoise(int x, int z, double scale, double amplitude) {
        double a = Math.sin(x / scale * 6.283185307D) + Math.cos(z / (scale * 0.69D) * 6.283185307D);
        double b = Math.sin((x - z) / (scale * 0.47D)) * 0.55D;
        return (a * 0.5D + b) * amplitude;
    }

    private static double oreNoise(int x, int y, int z) {
        return unit(hash(x * 73428767L + y * 912931L, z * 42317861L, 611953L));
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

    private record Basin(String name, int x, int z, int diameter, double xScale, double floorY, double rimHeight,
                         double... innerRings) {
        double normalizedDistance(double px, double pz) {
            double rx = diameter * 0.5D * xScale;
            double rz = diameter * 0.5D;
            return Math.sqrt(distanceSquared((px - x) / rx, (pz - z) / rz, 0.0D, 0.0D));
        }
    }

    private record Disk(String name, int x, int z, int diameter, double xScale, double floorY, double rimHeight) {
        double normalizedDistance(double px, double pz) {
            double rx = diameter * 0.5D * xScale;
            double rz = diameter * 0.5D;
            return Math.sqrt(distanceSquared((px - x) / rx, (pz - z) / rz, 0.0D, 0.0D));
        }
    }

    private record Crater(String name, int x, int z, int diameter) {
        double influence(int px, int pz) {
            double radius = diameter * 0.5D;
            double d = Math.sqrt(distanceSquared(px, pz, x, z)) / radius;
            if (d >= 1.0D) {
                return 0.0D;
            }
            return -(1.0D - d * d) * (diameter >= 400 ? 26.0D : 18.0D) + ring(d, 0.91D, 0.06D) * 20.0D;
        }
    }

    private record Rupes(String name, int x1, int z1, int x2, int z2, int width, int height) {
        double influence(int px, int pz) {
            double vx = x2 - x1;
            double vz = z2 - z1;
            double wx = px - x1;
            double wz = pz - z1;
            double c = Mth.clamp((wx * vx + wz * vz) / (vx * vx + vz * vz), 0.0D, 1.0D);
            double cx = x1 + c * vx;
            double cz = z1 + c * vz;
            double side = Math.signum((px - cx) * -vz + (pz - cz) * vx);
            double d = Math.sqrt(distanceSquared(px, pz, cx, cz)) / width;
            return d > 1.0D ? 0.0D : side * Math.exp(-d * d * 3.0D) * height;
        }
    }

    private record Rift(String name, int x1, int z1, int x2, int z2, int width, int depth) {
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
            return d > 1.0D ? 0.0D : Math.exp(-d * d * 4.0D) * depth;
        }
    }

    private static final Basin CALORIS = new Basin("Caloris Basin", 0, 0, 4000, 1.0D, -58.0D, 28.0D,
            0.50D, 0.25D, 0.10D);

    private static final Basin[] BASINS = {
            CALORIS,
            new Basin("Rembrandt Basin", -2700, 1300, 2000, 1.0D, -48.0D, 20.0D),
            new Basin("Beethoven Basin", 2400, 1600, 1500, 1.0D, -44.0D, 17.0D),
            new Basin("Dorne Basin", -1700, -2300, 1200, 1.0D, -42.0D, 14.0D),
            new Basin("Tolstoj Basin", 2100, -1900, 800, 1.0D, -39.0D, 12.0D)
    };

    private static final Disk[] PLAINS_AND_TERRA = {
            new Disk("Ruta Planitia", -2400, -500, 800, 1.0D, -38.0D, 5.0D),
            new Disk("Tir Planitia", 1750, -650, 600, 1.0D, -37.0D, 5.0D),
            new Disk("Victoria Terra", -900, 2600, 1500, 1.0D, -14.0D, 8.0D),
            new Disk("Dort Terra", 1350, 2600, 1200, 1.0D, -16.0D, 7.0D)
    };

    private static final Crater[] NAMED_CRATERS = {
            new Crater("Shakespeare", -1400, 550, 800),
            new Crater("Mozart", 1200, 1000, 600),
            new Crater("Vivaldi", -2400, -1450, 500),
            new Crater("Dante", 2850, -700, 400),
            new Crater("Goethe", 350, 2450, 700),
            new Crater("Homer", -500, -2850, 500),
            new Crater("Marco Polo", 2600, 2300, 300)
    };

    private static final Rupes[] RUPES = {
            new Rupes("Discovery Rupes", -3300, -500, -300, -250, 90, 56),
            new Rupes("Verrio Rupes", 550, -2500, 3000, -2100, 80, 48),
            new Rupes("Alfred Rupes", -2600, 2100, -700, 1750, 75, 42),
            new Rupes("Lancelot Rupes", 900, 1950, 2600, 1600, 70, 36),
            new Rupes("Michelangelo Rupes", -500, -1800, 900, -1350, 65, 38),
            new Rupes("Atlanta Rupes", 1800, 200, 3000, 450, 60, 30)
    };

    private static final Rift[] THERMAL_RIFTS = {
            new Rift("Caloris Vallis", -1800, 820, -980, 500, 38, 26),
            new Rift("Equatorial Thermal Crack A", -3200, -120, -700, 180, 18, 24),
            new Rift("Equatorial Thermal Crack B", 400, -220, 3100, 120, 16, 22),
            new Rift("Equatorial Thermal Crack C", -1500, 320, 1200, 620, 14, 20)
    };
}
