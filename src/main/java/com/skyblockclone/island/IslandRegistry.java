package com.skyblockclone.island;

import com.skyblockclone.SkyblockClone;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Persistent mapping between island grid cells and their owners (islands.yml).
 */
public class IslandRegistry {

    private final SkyblockClone plugin;
    private final File file;

    private final Map<Long, UUID> ownersByCell = new HashMap<>();
    private final Map<UUID, Long> cellByOwner = new HashMap<>();
    private int nextIndex;

    public IslandRegistry(SkyblockClone plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "islands.yml");
    }

    public static long cellKey(int cellX, int cellZ) {
        return ((long) cellX << 32) | (cellZ & 0xffffffffL);
    }

    public void load() {
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        nextIndex = yaml.getInt("next-index", 0);
        ConfigurationSection owners = yaml.getConfigurationSection("owners");
        if (owners == null) {
            return;
        }
        for (String key : owners.getKeys(false)) {
            String[] parts = key.split(",");
            if (parts.length != 2) {
                plugin.getLogger().warning("Skipping malformed island key: " + key);
                continue;
            }
            try {
                int cellX = Integer.parseInt(parts[0].trim());
                int cellZ = Integer.parseInt(parts[1].trim());
                UUID owner = UUID.fromString(owners.getString(key, ""));
                long cell = cellKey(cellX, cellZ);
                ownersByCell.put(cell, owner);
                cellByOwner.put(owner, cell);
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Skipping malformed island entry: " + key);
            }
        }
        plugin.getLogger().info("Loaded " + ownersByCell.size() + " island(s).");
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("next-index", nextIndex);
        for (Map.Entry<Long, UUID> entry : ownersByCell.entrySet()) {
            int cellX = (int) (entry.getKey() >> 32);
            int cellZ = (int) entry.getKey().longValue();
            yaml.set("owners." + cellX + "," + cellZ, entry.getValue().toString());
        }
        try {
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save islands.yml", ex);
        }
    }

    public boolean hasIsland(UUID player) {
        return cellByOwner.containsKey(player);
    }

    /**
     * @return the player's island, or {@code null} if they do not own one yet.
     */
    public Island islandOf(UUID player) {
        Long cell = cellByOwner.get(player);
        if (cell == null) {
            return null;
        }
        return new Island(player, (int) (cell >> 32), (int) cell.longValue());
    }

    /**
     * @return the owner of the given cell, or {@code null} for unclaimed wilderness.
     */
    public UUID ownerOfCell(int cellX, int cellZ) {
        return ownersByCell.get(cellKey(cellX, cellZ));
    }

    /**
     * Assigns the next free grid cell to the player and persists the registry.
     */
    public synchronized Island createFor(UUID player) {
        Island existing = islandOf(player);
        if (existing != null) {
            return existing;
        }
        int index = nextIndex;
        int cellX;
        int cellZ;
        do {
            cellX = index % 64;
            cellZ = index / 64;
            index++;
        } while (ownersByCell.containsKey(cellKey(cellX, cellZ)));
        nextIndex = index;

        Island island = new Island(player, cellX, cellZ);
        long cell = cellKey(cellX, cellZ);
        ownersByCell.put(cell, player);
        cellByOwner.put(player, cell);
        save();
        return island;
    }
}
