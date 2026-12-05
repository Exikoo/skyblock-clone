package com.skyblockclone.player;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.skills.SkillType;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Loads and saves {@link PlayerData} as one YAML file per player.
 */
public class DataManager {

    private final SkyblockClone plugin;
    private final File folder;
    private final Map<UUID, PlayerData> cache = new HashMap<>();

    public DataManager(SkyblockClone plugin) {
        this.plugin = plugin;
        this.folder = new File(plugin.getDataFolder(), "players");
        if (!folder.exists() && !folder.mkdirs()) {
            plugin.getLogger().warning("Could not create players data folder: " + folder);
        }
    }

    /**
     * Cached profile for an online player, loading from disk on first access.
     */
    public PlayerData get(Player player) {
        return cache.computeIfAbsent(player.getUniqueId(), uuid -> load(uuid, player.getName()));
    }

    public PlayerData load(UUID uuid, String name) {
        PlayerData data = new PlayerData(uuid, name);
        File file = fileFor(uuid);
        if (!file.exists()) {
            data.setCoins(plugin.getConfig().getLong("economy.starting-coins", 0));
            data.clearDirty();
            return data;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        data.setName(yaml.getString("name", name));
        data.setCoins(yaml.getLong("coins", plugin.getConfig().getLong("economy.starting-coins", 0)));

        ConfigurationSection skills = yaml.getConfigurationSection("skills");
        if (skills != null) {
            for (String key : skills.getKeys(false)) {
                try {
                    data.setSkillXp(SkillType.valueOf(key), skills.getLong(key, 0));
                } catch (IllegalArgumentException ex) {
                    plugin.getLogger().warning("Unknown skill '" + key + "' for " + name);
                }
            }
        }

        ConfigurationSection collections = yaml.getConfigurationSection("collections");
        if (collections != null) {
            for (String key : collections.getKeys(false)) {
                Material material = Material.matchMaterial(key);
                if (material != null) {
                    data.setCollection(material, collections.getLong(key, 0));
                }
            }
        }

        data.clearDirty();
        return data;
    }

    public void save(PlayerData data) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("name", data.getName());
        yaml.set("coins", data.getCoins());

        for (Map.Entry<SkillType, Long> entry : data.getSkillXpView().entrySet()) {
            yaml.set("skills." + entry.getKey().name(), entry.getValue());
        }
        for (Map.Entry<Material, Long> entry : data.getCollectionsView().entrySet()) {
            yaml.set("collections." + entry.getKey().name(), entry.getValue());
        }

        try {
            yaml.save(fileFor(data.getUuid()));
            data.clearDirty();
        } catch (IOException ex) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save data for " + data.getName(), ex);
        }
    }

    /**
     * Writes every changed profile to disk (periodic autosave / shutdown).
     */
    public void saveAll() {
        for (PlayerData data : cache.values()) {
            if (data.isDirty()) {
                save(data);
            }
        }
    }

    /**
     * Saves and evicts a player who just disconnected.
     */
    public void unload(UUID uuid) {
        PlayerData data = cache.remove(uuid);
        if (data != null) {
            save(data);
        }
    }

    private File fileFor(UUID uuid) {
        return new File(folder, uuid + ".yml");
    }
}
