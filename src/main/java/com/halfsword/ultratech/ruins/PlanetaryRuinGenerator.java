package com.halfsword.ultratech.ruins;

import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;

import java.util.Random;

public final class PlanetaryRuinGenerator {
    private PlanetaryRuinGenerator() {
    }

    public static void generateChunkPart(ServerLevel level, LevelChunk chunk) {
        RuinPlanet planet = RuinPlanet.byDimension(level.dimension());
        if (planet == null) {
            return;
        }
        int chunkMinX = chunk.getPos().getMinBlockX();
        int chunkMinZ = chunk.getPos().getMinBlockZ();
        int chunkMaxX = chunkMinX + 15;
        int chunkMaxZ = chunkMinZ + 15;
        int regionRadius = Math.max(1, (planet.radius() + 16) / planet.regionSize() + 1);
        int centerRegionX = Math.floorDiv(chunkMinX, planet.regionSize());
        int centerRegionZ = Math.floorDiv(chunkMinZ, planet.regionSize());
        RuinExplorationSavedData data = RuinExplorationSavedData.get(level.getServer());
        for (int regionX = centerRegionX - regionRadius; regionX <= centerRegionX + regionRadius; regionX++) {
            for (int regionZ = centerRegionZ - regionRadius; regionZ <= centerRegionZ + regionRadius; regionZ++) {
                for (int slot = 0; slot < planet.sitesPerRegion(); slot++) {
                    RuinSite site = RuinLocator.site(level.getSeed(), planet, regionX, regionZ, slot);
                    if (!intersects(site, chunkMinX, chunkMinZ, chunkMaxX, chunkMaxZ)) {
                        continue;
                    }
                    String chunkKey = level.dimension().location() + ":" + site.id() + ":" + chunk.getPos().x + ":" + chunk.getPos().z;
                    if (data.markChunkGenerated(chunkKey)) {
                        placeSitePart(level, chunk, RuinLocator.atSurface(level, site));
                    }
                }
            }
        }
    }

    private static boolean intersects(RuinSite site, int minX, int minZ, int maxX, int maxZ) {
        int radius = site.planet().radius();
        return site.x() + radius >= minX && site.x() - radius <= maxX
                && site.z() + radius >= minZ && site.z() - radius <= maxZ;
    }

    private static void placeSitePart(ServerLevel level, LevelChunk chunk, RuinSite site) {
        switch (site.planet()) {
            case MOON -> lunarOutpost(level, chunk, site);
            case MARS -> martianBase(level, chunk, site);
            case MERCURY -> mercurianMine(level, chunk, site);
            case CERES -> ceresLaboratory(level, chunk, site);
            case IO -> ionianStation(level, chunk, site);
            case PLUTO -> plutonianArray(level, chunk, site);
        }
    }

    private static void lunarOutpost(ServerLevel level, LevelChunk chunk, RuinSite site) {
        int y = site.y();
        shell(level, chunk, site, 16, 10, y, true);
        corridor(level, chunk, site, y - 6, 18, false);
        coreRoom(level, chunk, site, y - 9);
        if (site.variant() == 1) {
            antenna(level, chunk, site.x() + 11, y + 2, site.z() - 8, 8);
        }
    }

    private static void martianBase(ServerLevel level, LevelChunk chunk, RuinSite site) {
        int y = site.y();
        rectangularFacility(level, chunk, site, 19, 12, y);
        corridor(level, chunk, site, y - 7, 21, true);
        coreRoom(level, chunk, site, y - 11);
        pipeRun(level, chunk, site.x() - 19, y + 1, site.z() + 6, 32);
    }

    private static void mercurianMine(ServerLevel level, LevelChunk chunk, RuinSite site) {
        int y = site.y();
        rectangularFacility(level, chunk, site, 15, 10, y);
        for (int index = -2; index <= 2; index++) {
            solarPanel(level, chunk, site.x() + index * 8, y + 4, site.z() - 17);
        }
        corridor(level, chunk, site, y - 8, 16, true);
        coreRoom(level, chunk, site, y - 12);
    }

    private static void ceresLaboratory(ServerLevel level, LevelChunk chunk, RuinSite site) {
        int y = site.y();
        shell(level, chunk, site, 13, 8, y - 3, false);
        shaft(level, chunk, site.x(), y + 8, site.z(), y - 13);
        coreRoom(level, chunk, site, y - 14);
        antenna(level, chunk, site.x() + 9, y + 1, site.z() + 7, 5);
    }

    private static void ionianStation(ServerLevel level, LevelChunk chunk, RuinSite site) {
        int y = site.y();
        rectangularFacility(level, chunk, site, 17, 9, y);
        for (int x = -16; x <= 16; x += 8) {
            put(level, chunk, site.x() + x, y + 1, site.z() + 12, ModBlocks.ANCIENT_STEEL.get().defaultBlockState());
            put(level, chunk, site.x() + x, y + 2, site.z() + 12, ModBlocks.ANCIENT_CIRCUITRY.get().defaultBlockState());
        }
        corridor(level, chunk, site, y - 7, 20, true);
        coreRoom(level, chunk, site, y - 11);
    }

    private static void plutonianArray(ServerLevel level, LevelChunk chunk, RuinSite site) {
        int y = site.y();
        rectangularFacility(level, chunk, site, 20, 11, y - 3);
        for (int index = -2; index <= 2; index++) {
            antenna(level, chunk, site.x() + index * 8, y + 3, site.z() - 13, 11 + Math.abs(index));
        }
        corridor(level, chunk, site, y - 9, 22, false);
        coreRoom(level, chunk, site, y - 13);
    }

    private static void shell(ServerLevel level, LevelChunk chunk, RuinSite site, int radius, int height, int y, boolean glass) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double normalized = (x * x + z * z) / (double) (radius * radius);
                if (normalized > 1.0D) {
                    continue;
                }
                int top = y + (int) Math.round((1.0D - normalized) * height);
                for (int currentY = y - 7; currentY <= top; currentY++) {
                    boolean edge = normalized > 0.72D || currentY == top || currentY == y - 7;
                    if (edge) {
                        put(level, chunk, site.x() + x, currentY, site.z() + z,
                                glass && normalized < 0.80D && currentY > y
                                        ? ModBlocks.WEATHERED_GLASS.get().defaultBlockState()
                                        : ModBlocks.WEATHERED_METAL_BLOCK.get().defaultBlockState());
                    } else {
                        put(level, chunk, site.x() + x, currentY, site.z() + z, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        placeCrate(level, chunk, site, site.x() - 6, y - 5, site.z() + 5, 0);
        placeCrate(level, chunk, site, site.x() + 7, y - 5, site.z() - 4, 1);
    }

    private static void rectangularFacility(ServerLevel level, LevelChunk chunk, RuinSite site, int halfWidth, int height, int y) {
        for (int x = -halfWidth; x <= halfWidth; x++) {
            for (int z = -halfWidth + 3; z <= halfWidth - 3; z++) {
                for (int currentY = y - 6; currentY <= y + height; currentY++) {
                    boolean boundary = Math.abs(x) == halfWidth || Math.abs(z) == halfWidth - 3 || currentY == y - 6 || currentY == y + height;
                    if (boundary) {
                        boolean window = currentY > y && currentY < y + height - 2 && (x + z) % 7 == 0;
                        put(level, chunk, site.x() + x, currentY, site.z() + z,
                                window ? ModBlocks.WEATHERED_GLASS.get().defaultBlockState()
                                        : ModBlocks.ANCIENT_STEEL.get().defaultBlockState());
                    } else {
                        put(level, chunk, site.x() + x, currentY, site.z() + z, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        for (int x = -halfWidth + 2; x <= halfWidth - 2; x += 7) {
            put(level, chunk, site.x() + x, y + 2, site.z() - halfWidth + 3, ModBlocks.ANCIENT_CIRCUITRY.get().defaultBlockState());
        }
        placeCrate(level, chunk, site, site.x() - halfWidth + 4, y - 4, site.z(), 0);
        placeCrate(level, chunk, site, site.x() + halfWidth - 4, y - 4, site.z() + 3, 1);
    }

    private static void corridor(ServerLevel level, LevelChunk chunk, RuinSite site, int y, int length, boolean locked) {
        for (int step = 0; step <= length; step++) {
            int z = site.z() + step;
            for (int x = -2; x <= 2; x++) {
                for (int currentY = y; currentY <= y + 5; currentY++) {
                    boolean boundary = Math.abs(x) == 2 || currentY == y || currentY == y + 5;
                    put(level, chunk, site.x() + x, currentY, z,
                            boundary ? ModBlocks.WEATHERED_METAL_BLOCK.get().defaultBlockState() : Blocks.AIR.defaultBlockState());
                }
            }
        }
        put(level, chunk, site.x(), y + 1, site.z() + length, locked
                ? ModBlocks.ANCIENT_LOCKED_DOOR.get().defaultBlockState()
                : ModBlocks.ANCIENT_STEEL.get().defaultBlockState());
        if (site.variant() == 2) {
            put(level, chunk, site.x(), y + 1, site.z() + 4, Blocks.STONE_PRESSURE_PLATE.defaultBlockState());
            put(level, chunk, site.x(), y, site.z() + 4, Blocks.TNT.defaultBlockState());
        }
    }

    private static void coreRoom(ServerLevel level, LevelChunk chunk, RuinSite site, int y) {
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                for (int currentY = y; currentY <= y + 7; currentY++) {
                    boolean boundary = Math.abs(x) == 5 || Math.abs(z) == 5 || currentY == y || currentY == y + 7;
                    put(level, chunk, site.x() + x, currentY, site.z() + z,
                            boundary ? ModBlocks.ANCIENT_STEEL.get().defaultBlockState() : Blocks.AIR.defaultBlockState());
                }
            }
        }
        put(level, chunk, site.x(), y + 1, site.z(), ModBlocks.ANCIENT_CORE.get().defaultBlockState());
        put(level, chunk, site.x() - 2, y + 1, site.z(), ModBlocks.ANCIENT_CIRCUITRY.get().defaultBlockState());
        put(level, chunk, site.x() + 2, y + 1, site.z(), ModBlocks.ANCIENT_CIRCUITRY.get().defaultBlockState());
    }

    private static void shaft(ServerLevel level, LevelChunk chunk, int x, int topY, int z, int bottomY) {
        for (int y = bottomY; y <= topY; y++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    put(level, chunk, x + dx, y, z + dz, edge
                            ? ModBlocks.WEATHERED_METAL_BLOCK.get().defaultBlockState() : Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    private static void antenna(ServerLevel level, LevelChunk chunk, int x, int y, int z, int height) {
        for (int step = 0; step <= height; step++) {
            put(level, chunk, x, y + step, z, ModBlocks.ANCIENT_STEEL.get().defaultBlockState());
            if (step % 3 == 0) {
                put(level, chunk, x + 1, y + step, z, ModBlocks.ANCIENT_CIRCUITRY.get().defaultBlockState());
            }
        }
    }

    private static void solarPanel(ServerLevel level, LevelChunk chunk, int x, int y, int z) {
        for (int dx = -3; dx <= 3; dx++) {
            put(level, chunk, x + dx, y, z, ModBlocks.WEATHERED_GLASS.get().defaultBlockState());
            put(level, chunk, x + dx, y - 1, z, ModBlocks.ANCIENT_STEEL.get().defaultBlockState());
        }
    }

    private static void pipeRun(ServerLevel level, LevelChunk chunk, int x, int y, int z, int length) {
        for (int step = 0; step < length; step++) {
            put(level, chunk, x + step, y, z, ModBlocks.WEATHERED_METAL_BLOCK.get().defaultBlockState());
            if (step % 5 == 0) {
                put(level, chunk, x + step, y + 1, z, ModBlocks.ANCIENT_CIRCUITRY.get().defaultBlockState());
            }
        }
    }

    private static void placeCrate(ServerLevel level, LevelChunk chunk, RuinSite site, int x, int y, int z, int salt) {
        put(level, chunk, x, y, z, Blocks.BARREL.defaultBlockState());
        if (!inside(chunk, x, z)) {
            return;
        }
        BlockEntity entity = level.getBlockEntity(new BlockPos(x, y, z));
        if (!(entity instanceof Container container)) {
            return;
        }
        Random random = new Random(RuinLocator.mix(level.getSeed(), site.planet().ordinal(), site.regionX(), site.regionZ(), site.slot() + salt * 31));
        container.setItem(0, new ItemStack(site.planet().artifacts().get(random.nextInt(site.planet().artifacts().size())).get(), 1 + random.nextInt(2)));
        if (random.nextInt(10) == 0) {
            container.setItem(1, new ItemStack(ModItems.RUINS_KEY.get()));
        }
        container.setItem(2, new ItemStack(ModItems.UNANALYSED_ARTIFACT.get()));
        entity.setChanged();
    }

    private static void put(ServerLevel level, LevelChunk chunk, int x, int y, int z, net.minecraft.world.level.block.state.BlockState state) {
        if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight() || !inside(chunk, x, z)) {
            return;
        }
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.getBlockState(pos).is(ModBlocks.WEATHERED_METAL_BLOCK.get())
                && !level.getBlockState(pos).is(ModBlocks.WEATHERED_GLASS.get())
                && !level.getBlockState(pos).is(ModBlocks.ANCIENT_STEEL.get())
                && !level.getBlockState(pos).is(ModBlocks.ANCIENT_CIRCUITRY.get())
                && !level.getBlockState(pos).is(ModBlocks.ANCIENT_CORE.get())) {
            level.setBlock(pos, state, 2);
        }
    }

    private static boolean inside(LevelChunk chunk, int x, int z) {
        return (x >> 4) == chunk.getPos().x && (z >> 4) == chunk.getPos().z;
    }
}
