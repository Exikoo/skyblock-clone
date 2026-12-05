package com.skyblockclone.island;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.util.Text;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Owns the island world and answers questions like "may this player build here?"
 */
public class IslandManager {

    private final SkyblockClone plugin;
    private final World world;
    private final int spacing;

    public IslandManager(SkyblockClone plugin) {
        this.plugin = plugin;
        this.spacing = Math.max(64, plugin.getConfig().getInt("island.spacing", 512));

        String worldName = plugin.getConfig().getString("island.world-name", "skyblock");
        World existing = plugin.getServer().getWorld(worldName);
        if (existing != null) {
            this.world = existing;
        } else {
            WorldCreator creator = new WorldCreator(worldName);
            creator.generator(new VoidChunkGenerator());
            creator.environment(World.Environment.NORMAL);
            creator.generateStructures(false);
            this.world = creator.createWorld();
        }

        if (this.world == null) {
            plugin.getLogger().severe("Could not create island world '" + worldName + "'!");
        } else {
            this.world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
            this.world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
            this.world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
        }
    }

    public World getWorld() {
        return world;
    }

    public int getSpacing() {
        return spacing;
    }

    public boolean isIslandWorld(World other) {
        return world != null && world.equals(other);
    }

    /**
     * Grid cell that contains the given location.
     */
    public int[] cellOf(Location location) {
        return new int[]{
                Math.floorDiv(location.getBlockX(), spacing),
                Math.floorDiv(location.getBlockZ(), spacing)
        };
    }

    /**
     * Centre of an island - also its spawn point (standing on the grass).
     */
    public Location spawnOf(Island island) {
        double x = island.cellX() * (double) spacing + spacing / 2.0;
        double z = island.cellZ() * (double) spacing + spacing / 2.0;
        return new Location(world, x, IslandGenerator.SURFACE_Y + 1, z);
    }

    /**
     * Whether the player may break/place at this location (their own cell only).
     * Locations outside the island world are not policed by this plugin.
     */
    public boolean canBuild(UUID player, Location location) {
        if (!isIslandWorld(location.getWorld())) {
            return true;
        }
        int[] cell = cellOf(location);
        UUID owner = plugin.getIslandRegistry().ownerOfCell(cell[0], cell[1]);
        return player.equals(owner);
    }

    /**
     * The player's island, generating terrain on first ever use.
     */
    public Island getOrCreateIsland(Player player) {
        IslandRegistry registry = plugin.getIslandRegistry();
        Island island = registry.islandOf(player.getUniqueId());
        if (island == null) {
            island = registry.createFor(player.getUniqueId());
            if (world != null) {
                IslandGenerator.generate(world, island.cellX(), island.cellZ(), spacing);
            }
        }
        return island;
    }

    /**
     * Teleports the player home, creating their island if they do not have one.
     */
    public void teleportHome(Player player) {
        if (world == null) {
            player.sendMessage(Text.color("&cThe island world could not be loaded."));
            return;
        }
        Island island = getOrCreateIsland(player);
        player.teleport(spawnOf(island));
    }

    /**
     * Safe respawn/fallback location for a player: their island, or world spawn.
     */
    public Location safeLocation(UUID owner) {
        if (world == null) {
            return null;
        }
        Island island = plugin.getIslandRegistry().islandOf(owner);
        if (island == null) {
            return world.getSpawnLocation();
        }
        return spawnOf(island);
    }
}
