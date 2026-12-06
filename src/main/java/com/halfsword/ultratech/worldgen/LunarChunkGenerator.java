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

public class LunarChunkGenerator extends ChunkGenerator {
    public static final int MIN_Y = -320;
    public static final int GEN_DEPTH = 320;
    public static final int MAX_TERRAIN_Y = -1;
    public static final Codec<LunarChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                            BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
                            Codec.LONG.optionalFieldOf("salt", 0L).forGetter(generator -> generator.salt))
                    .apply(instance, LunarChunkGenerator::new));

    private final long salt;
    private final BiomeSource biomeSource;

    public LunarChunkGenerator(BiomeSource biomeSource, long salt) {
        super(biomeSource);
        this.biomeSource = biomeSource;
        this.salt = salt;
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random, StructureManager structureManager, ChunkAccess chunk) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap worldSurface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);

        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                fillColumn(chunk, mutable, oceanFloor, worldSurface, localX, localZ);
            }
        }
        return CompletableFuture.completedFuture(chunk);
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
    public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap worldSurface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                fillColumn(chunk, mutable, oceanFloor, worldSurface, localX, localZ);
            }
        }
    }

    @Override
    public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {
    }

    @Override
    public int getSeaLevel() {
        return MIN_Y - 1;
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
        return -8;
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("UltraTech Lunar terrain: " + terrainClass(pos.getX(), pos.getZ()));
    }

    private int surfaceHeight(int x, int z) {
        double height = -24.0D;
        height += octaveNoise(x, z, 780.0D, 12.0D);
        height += octaveNoise(x + 1931, z - 971, 170.0D, 4.0D);

        for (NamedDisk mare : MARE) {
            double d = mare.normalizedDistance(x, z);
            if (d < 1.0D) {
                height = Mth.lerp(smooth(1.0D - d), height, -40.0D + mare.heightBias);
                height += ring(d, 0.93D, 0.045D) * 14.0D;
            }
        }

        for (NamedDisk basin : BASINS) {
            double d = basin.normalizedDistance(x, z);
            if (d < 1.0D) {
                height -= (1.0D - d) * 12.0D;
                height += ring(d, 0.88D, 0.035D) * 24.0D;
                if (basin.rings > 1) {
                    height += ring(d, 0.62D, 0.025D) * 10.0D;
                    height += ring(d, 0.37D, 0.020D) * 7.0D;
                }
            }
        }

        for (Ridge ridge : MOUNTAINS) {
            height += ridge.influence(x, z);
        }
        for (Ridge ridge : RILLES_AND_VALLEYS) {
            height -= ridge.influence(x, z);
        }
        for (Crater crater : RAY_CRATERS) {
            height += crater.influence(x, z);
        }
        height += randomCraterField(x, z);

        if (Math.abs(z) > 3800) {
            height -= polarShadow(x, z) ? 18.0D : 4.0D;
        }
        return Mth.clamp((int) Math.round(height), MIN_Y + 12, MAX_TERRAIN_Y);
    }

    private void fillColumn(ChunkAccess chunk, BlockPos.MutableBlockPos mutable, Heightmap oceanFloor, Heightmap worldSurface, int localX, int localZ) {
        int minY = Math.max(chunk.getMinBuildHeight(), MIN_Y);
        int maxY = Math.min(chunk.getMaxBuildHeight(), MIN_Y + GEN_DEPTH);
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

    private BlockState stateFor(int x, int y, int z, int surfaceY) {
        if (y <= MIN_Y + 1) {
            return Blocks.BEDROCK.defaultBlockState();
        }

        int depth = surfaceY - y;
        boolean mare = isInAny(x, z, MARE);
        boolean ray = isInRay(x, z);
        boolean polarIce = polarShadow(x, z) && depth < 8;
        double oreRoll = oreNoise(x, y, z);

        // Texture: permanently shadowed polar deposits, pale blue-white water ice mixed with gray dust.
        if (polarIce && oreRoll > 0.58D) {
            return ModBlocks.WATER_ICE.get().defaultBlockState();
        }
        if (depth <= 1) {
            if (ray) {
                return ModBlocks.LIGHT_REGOLITH.get().defaultBlockState();
            }
            if (mare) {
                return ModBlocks.LUNAR_BASALT.get().defaultBlockState();
            }
            return ModBlocks.MOON_DUST.get().defaultBlockState();
        }
        if (depth <= 5) {
            return ray ? ModBlocks.LIGHT_REGOLITH.get().defaultBlockState() : ModBlocks.MOON_REGOLITH.get().defaultBlockState();
        }
        if (depth <= 30) {
            if (oreRoll > 0.985D) {
                return ModBlocks.SOLAR_WIND_ENRICHED_REGOLITH.get().defaultBlockState();
            }
            return ModBlocks.FRACTURED_LUNAR_REGOLITH.get().defaultBlockState();
        }
        if (y < -200) {
            if (oreRoll > 0.990D) {
                return ModBlocks.LUNAR_NICKEL_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.982D) {
                return ModBlocks.LUNAR_COBALT_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.970D) {
                return ModBlocks.LUNAR_TITANIUM_ORE.get().defaultBlockState();
            }
            if (oreRoll > 0.952D) {
                return ModBlocks.LUNAR_IRON_ORE.get().defaultBlockState();
            }
        }
        if (depth <= 80) {
            if (mare && oreRoll > 0.955D) {
                return ModBlocks.LUNAR_ILMENITE_ORE.get().defaultBlockState();
            }
            if (inKreepProvince(x, z) && oreRoll > 0.965D) {
                return ModBlocks.KREEP_ROCK.get().defaultBlockState();
            }
            return ModBlocks.ANORTHOSITE.get().defaultBlockState();
        }
        if (depth <= 120) {
            return ModBlocks.GABBRO.get().defaultBlockState();
        }
        if (depth <= 200) {
            if (oreRoll > 0.975D) {
                return ModBlocks.OLIVINE_ORE.get().defaultBlockState();
            }
            return ModBlocks.PERIDOTITE.get().defaultBlockState();
        }
        if (depth <= 260) {
            if (oreRoll > 0.980D) {
                return ModBlocks.PYROXENE_ORE.get().defaultBlockState();
            }
            return ModBlocks.PYROXENITE.get().defaultBlockState();
        }
        if (depth <= 300) {
            if (oreRoll > 0.970D) {
                return ModBlocks.IRON_NICKEL_ALLOY_ORE.get().defaultBlockState();
            }
            return ModBlocks.MOLTEN_IRON_NICKEL.get().defaultBlockState();
        }
        return ModBlocks.SOLID_IRON_NICKEL_CORE.get().defaultBlockState();
    }

    private String terrainClass(int x, int z) {
        if (polarShadow(x, z)) {
            return "polar_shadow";
        }
        if (isInAny(x, z, MARE)) {
            return "mare";
        }
        if (isInAny(x, z, BASINS)) {
            return "impact_basin";
        }
        return z > 2500 ? "far_side_highlands" : "highlands";
    }

    private static boolean isInAny(int x, int z, NamedDisk[] disks) {
        for (NamedDisk disk : disks) {
            if (disk.normalizedDistance(x, z) < 1.0D) {
                return true;
            }
        }
        return false;
    }

    private static boolean inKreepProvince(int x, int z) {
        return MARE[0].normalizedDistance(x, z) < 1.05D || MARE[1].normalizedDistance(x, z) < 1.05D;
    }

    private static boolean isInRay(int x, int z) {
        for (Crater crater : RAY_CRATERS) {
            if (crater.rayMask(x, z)) {
                return true;
            }
        }
        return false;
    }

    private static boolean polarShadow(int x, int z) {
        if (Math.abs(z) < 3800) {
            return false;
        }
        double n = Math.abs(Math.sin(x * 0.006D) + Math.cos((x + z) * 0.004D));
        return n > 1.18D;
    }

    private static double randomCraterField(int x, int z) {
        int cell = 96;
        int cx = Math.floorDiv(x, cell);
        int cz = Math.floorDiv(z, cell);
        double delta = 0.0D;
        int multiplier = z > 2400 ? 3 : 1;
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                int sx = cx + ox;
                int sz = cz + oz;
                for (int i = 0; i < multiplier; i++) {
                    long h = hash(sx * 31L + i * 101L, sz * 17L - i * 43L, 4919L);
                    double chance = unit(h);
                    if (chance < 0.42D) {
                        double centerX = (sx + unit(h >> 8)) * cell;
                        double centerZ = (sz + unit(h >> 16)) * cell;
                        double radius = 5.0D + unit(h >> 24) * 35.0D;
                        double d = Math.sqrt(distanceSquared(x, z, centerX, centerZ)) / radius;
                        if (d < 1.0D) {
                            delta -= (1.0D - d * d) * 9.0D;
                            delta += ring(d, 0.95D, 0.075D) * 8.0D;
                        }
                    }
                }
            }
        }
        return delta;
    }

    private static double octaveNoise(int x, int z, double scale, double amplitude) {
        double a = Math.sin(x / scale * 6.283185307D) + Math.cos(z / (scale * 0.73D) * 6.283185307D);
        double b = Math.sin((x + z) / (scale * 0.51D)) * 0.55D;
        return (a * 0.5D + b) * amplitude;
    }

    private static double oreNoise(int x, int y, int z) {
        return unit(hash(x * 73428767L, y * 912931L + z * 42317861L, 138041L));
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

    private record NamedDisk(String name, int x, int z, int diameter, double xScale, double heightBias, int rings) {
        double normalizedDistance(double px, double pz) {
            double rx = diameter * 0.5D * xScale;
            double rz = diameter * 0.5D;
            return Math.sqrt(distanceSquared((px - x) / rx, (pz - z) / rz, 0.0D, 0.0D));
        }
    }

    private record Crater(String name, int x, int z, int diameter, int rayLength) {
        double influence(int px, int pz) {
            double radius = diameter * 0.5D;
            double d = Math.sqrt(distanceSquared(px, pz, x, z)) / radius;
            if (d < 1.0D) {
                return -(1.0D - d * d) * 22.0D + ring(d, 0.92D, 0.06D) * 18.0D;
            }
            return 0.0D;
        }

        boolean rayMask(int px, int pz) {
            double dx = px - x;
            double dz = pz - z;
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance < diameter * 0.55D || distance > rayLength) {
                return false;
            }
            double angle = Math.atan2(dz, dx);
            double spoke = Math.abs(Math.sin(angle * 9.0D));
            return spoke < 0.08D && unit(hash((int) (px / 32.0D), (int) (pz / 32.0D), name.hashCode())) > 0.25D;
        }
    }

    private record Ridge(String name, int x1, int z1, int x2, int z2, int width, int height) {
        double influence(int px, int pz) {
            double vx = x2 - x1;
            double vz = z2 - z1;
            double wx = px - x1;
            double wz = pz - z1;
            double c = Mth.clamp((wx * vx + wz * vz) / (vx * vx + vz * vz), 0.0D, 1.0D);
            double cx = x1 + c * vx;
            double cz = z1 + c * vz;
            double d = Math.sqrt(distanceSquared(px, pz, cx, cz)) / width;
            return d > 1.0D ? 0.0D : Math.exp(-d * d * 3.0D) * height;
        }
    }

    private static final NamedDisk[] MARE = {
            new NamedDisk("Oceanus Procellarum", -1500, 0, 3000, 1.10D, -4.0D, 1),
            new NamedDisk("Mare Imbrium", -350, -1050, 2200, 1.00D, -2.5D, 1),
            new NamedDisk("Mare Tranquillitatis", 1250, -350, 1800, 1.00D, -2.0D, 1),
            new NamedDisk("Mare Fecunditatis", 1700, 650, 1600, 1.00D, -1.5D, 1),
            new NamedDisk("Mare Crisium", 2500, -750, 1400, 1.00D, -2.0D, 1),
            new NamedDisk("Mare Serenitatis", 900, -1200, 1800, 1.00D, -2.0D, 1),
            new NamedDisk("Mare Nubium", -500, 1050, 1500, 1.00D, -1.5D, 1),
            new NamedDisk("Mare Humorum", -1350, 1300, 1200, 1.00D, -1.0D, 1),
            new NamedDisk("Mare Nectaris", 980, 1050, 1000, 1.00D, -1.0D, 1),
            new NamedDisk("Mare Frigoris", 300, -2300, 2000, 1.85D, -2.0D, 1),
            new NamedDisk("Mare Undarum", 2250, 450, 900, 1.00D, -0.5D, 1),
            new NamedDisk("Mare Insularum", -1050, 250, 800, 1.00D, -0.5D, 1),
            new NamedDisk("Mare Vaporum", 200, -250, 700, 1.00D, -0.5D, 1),
            new NamedDisk("Mare Cognitum", -900, 650, 800, 1.00D, -0.5D, 1),
            new NamedDisk("Mare Marginis", 3150, -100, 1100, 1.00D, -0.5D, 1),
            new NamedDisk("Mare Smythii", 3450, 500, 1200, 1.00D, -0.5D, 1),
            new NamedDisk("Mare Orientale", -3300, 850, 1500, 1.00D, -1.0D, 3),
            new NamedDisk("Mare Humboldtianum", 2550, -2100, 900, 1.00D, -0.5D, 1),
            new NamedDisk("Mare Moscoviense", 1200, 3200, 800, 1.00D, -0.5D, 1),
            new NamedDisk("Mare Australe", 2900, 2200, 700, 1.00D, -0.5D, 1),
            new NamedDisk("Hertzsprung Mare", -2100, 2600, 1000, 1.00D, -0.5D, 1),
            new NamedDisk("Sinus Medii", 0, 200, 400, 1.00D, 0.0D, 1)
    };

    private static final NamedDisk[] BASINS = {
            new NamedDisk("South Pole Aitken", 0, 4700, 5000, 1.00D, -7.0D, 1),
            new NamedDisk("Orientale Basin", -3300, 850, 2500, 1.00D, -4.0D, 3),
            new NamedDisk("Imbrium Basin", -350, -1050, 2200, 1.00D, -3.0D, 1),
            new NamedDisk("Tranquillitatis Basin", 1250, -350, 1800, 1.00D, -2.0D, 1),
            new NamedDisk("Crisium Basin", 2500, -750, 1400, 1.00D, -2.0D, 1),
            new NamedDisk("Serenitatis Basin", 900, -1200, 1800, 1.00D, -2.0D, 1),
            new NamedDisk("Fecunditatis Basin", 1700, 650, 1600, 1.00D, -2.0D, 1),
            new NamedDisk("Nubium Basin", -500, 1050, 1500, 1.00D, -2.0D, 1),
            new NamedDisk("Humorum Basin", -1350, 1300, 1200, 1.00D, -1.0D, 1),
            new NamedDisk("Smythii Basin", 3450, 500, 1200, 1.00D, -1.0D, 1)
    };

    private static final Crater[] RAY_CRATERS = {
            new Crater("Copernicus", -900, -180, 300, 1500),
            new Crater("Tycho", -500, 2100, 200, 1200),
            new Crater("Kepler", -1450, -120, 120, 800),
            new Crater("Aristarchus", -1900, -850, 150, 900),
            new Crater("Mendeleev", 500, 3050, 400, 0),
            new Crater("Korolev", -650, 3550, 350, 0),
            new Crater("Daedalus", 1700, 3650, 300, 0)
    };

    private static final Ridge[] MOUNTAINS = {
            new Ridge("Apennine Mountains", -900, -600, 500, -1500, 170, 80),
            new Ridge("Caucasus Mountains", 350, -1650, 1100, -1800, 130, 60),
            new Ridge("Alps Mountains", -300, -2050, 900, -2350, 130, 55),
            new Ridge("Carpathian Mountains", -1200, -500, -100, -850, 110, 40),
            new Ridge("Jura Mountains", -1050, -1600, -450, -1950, 90, 30),
            new Ridge("Pyrenees Mountains", 1100, 650, 1850, 1150, 95, 35),
            new Ridge("Taurus Mountains", 800, -1300, 1800, -900, 125, 50),
            new Ridge("Riphaeus Mountains", -1150, 650, -350, 950, 80, 25),
            new Ridge("Cordillera Mountains", -3950, 350, -2800, 1500, 150, 65),
            new Ridge("Rook Mountains", -3600, 150, -2550, 1200, 135, 50),
            new Ridge("Dorsa Mare Ridge", -1900, 0, 2300, -800, 45, 18),
            new Ridge("Dorsa Serpentine Ridge", -1500, 1100, 1800, 450, 40, 15)
    };

    private static final Ridge[] RILLES_AND_VALLEYS = {
            new Ridge("Sinuous Rille", -2100, -800, -1200, 850, 35, 28),
            new Ridge("Aristarchus Rille", -2000, -950, -1200, -300, 30, 24),
            new Ridge("Great Rille", -700, 500, 900, 1250, 50, 30),
            new Ridge("Bach Rille", 1900, 1500, 2700, 2250, 40, 20),
            new Ridge("Alpine Valley", -250, -2100, 900, -2300, 90, 28),
            new Ridge("Schroter Valley", -2050, -900, -1550, -250, 75, 24),
            new Ridge("Pyrenees Valley", 1200, 850, 1850, 1250, 70, 20),
            new Ridge("Altai Scarp", 950, 900, 2100, 1650, 65, 42),
            new Ridge("Cauchy Scarp", 1200, -100, 1850, 50, 45, 28)
    };
}
