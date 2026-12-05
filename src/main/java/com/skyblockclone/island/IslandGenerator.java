package com.skyblockclone.island;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

/**
 * Builds the classic starter island: a small grass/dirt/stone disc with two trees,
 * a pond, and a coal-ore mound to get mining started.
 *
 * <p>Every island uses the same deterministic template so all players start fair.</p>
 */
public final class IslandGenerator {

    /** Y level of the grass surface. */
    public static final int SURFACE_Y = 64;

    private static final int RADIUS = 6;

    private IslandGenerator() {
    }

    /**
     * Generates an island centred in the given grid cell.
     */
    public static void generate(World world, int cellX, int cellZ, int spacing) {
        int originX = cellX * spacing + spacing / 2;
        int originZ = cellZ * spacing + spacing / 2;

        // Main landmass: grass on top, two dirt layers, a stone core.
        for (int dx = -RADIUS - 2; dx <= RADIUS + 2; dx++) {
            for (int dz = -RADIUS - 2; dz <= RADIUS + 2; dz++) {
                int jitter = hash(dx, dz) % 4; // 0..3, deterministic per offset
                if (dx * dx + dz * dz > RADIUS * RADIUS + jitter * 2) {
                    continue;
                }
                set(world, originX + dx, SURFACE_Y, originZ + dz, Material.GRASS_BLOCK);
                set(world, originX + dx, SURFACE_Y - 1, originZ + dz, Material.DIRT);
                set(world, originX + dx, SURFACE_Y - 2, originZ + dz, Material.DIRT);
                if (dx * dx + dz * dz <= (RADIUS - 1) * (RADIUS - 1)) {
                    set(world, originX + dx, SURFACE_Y - 3, originZ + dz, Material.STONE);
                }
            }
        }

        // Small stone mound with coal ore - a taste of mining at spawn.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = 3; dz <= 4; dz++) {
                Material material = ((dx + dz) & 1) == 0 ? Material.COAL_ORE : Material.STONE;
                set(world, originX + dx, SURFACE_Y + 1, originZ + dz, material);
            }
        }

        // Tiny 2x2 infinite pond.
        for (int dx = 2; dx <= 3; dx++) {
            for (int dz = -1; dz <= 0; dz++) {
                set(world, originX + dx, SURFACE_Y, originZ + dz, Material.WATER);
            }
        }

        // Two oak trees to punch for wood.
        tree(world, originX - 3, originZ - 2);
        tree(world, originX + 3, originZ - 3);
    }

    private static void tree(World world, int x, int z) {
        int height = 4;
        int top = SURFACE_Y + height;

        // Canopy first so the trunk always wins on the centre column.
        for (int dy = -1; dy <= 2; dy++) {
            int radius = dy <= 0 ? 2 : 1;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx == 0 && dz == 0 && dy <= 0) {
                        continue; // trunk column
                    }
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius && (dy == 2 || hash(dx + x, dz + z) % 2 == 0)) {
                        continue; // round the corners a little
                    }
                    Block block = world.getBlockAt(x + dx, top + dy, z + dz);
                    if (block.getType() == Material.AIR || block.getType() == Material.OAK_LEAVES) {
                        block.setType(Material.OAK_LEAVES, false);
                    }
                }
            }
        }

        for (int i = 1; i <= height; i++) {
            set(world, x, SURFACE_Y + i, z, Material.OAK_LOG);
        }
    }

    private static void set(World world, int x, int y, int z, Material material) {
        world.getBlockAt(x, y, z).setType(material, false);
    }

    /** Deterministic pseudo-random in {@code [0, 2^31)} for edge jitter. */
    private static int hash(int x, int z) {
        int h = x * 374761393 + z * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return (h ^ (h >>> 16)) & 0x7fffffff;
    }
}
