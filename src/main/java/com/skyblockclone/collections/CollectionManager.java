package com.skyblockclone.collections;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.player.PlayerData;
import com.skyblockclone.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks how many of each configured block a player has mined/harvested,
 * with six unlock tiers per collection.
 */
public class CollectionManager {

    /** Count needed to reach collection tier I .. VI. */
    public static final long[] TIERS = {1, 10, 50, 250, 1000, 5000};

    private final SkyblockClone plugin;
    private final List<Material> tracked = new ArrayList<>();

    public CollectionManager(SkyblockClone plugin) {
        this.plugin = plugin;
        for (String entry : plugin.getConfig().getStringList("collections")) {
            Material material = Material.matchMaterial(entry);
            if (material != null) {
                tracked.add(material);
            } else {
                plugin.getLogger().warning("Unknown material in collections list: " + entry);
            }
        }
    }

    public List<Material> getTracked() {
        return tracked;
    }

    public boolean isTracked(Material material) {
        return tracked.contains(material);
    }

    /**
     * @return 0 when not unlocked, otherwise 1..6 for tiers I..VI.
     */
    public static int tierFor(long count) {
        int tier = 0;
        for (long threshold : TIERS) {
            if (count >= threshold) {
                tier++;
            }
        }
        return tier;
    }

    /**
     * @return the count needed for the next tier, or {@code -1} at max tier.
     */
    public static long nextThreshold(long count) {
        for (long threshold : TIERS) {
            if (count < threshold) {
                return threshold;
            }
        }
        return -1;
    }

    /**
     * Records one broken block of a tracked material and fires tier unlocks.
     */
    public void record(Player player, Material material) {
        if (!isTracked(material)) {
            return;
        }
        PlayerData data = plugin.getDataManager().get(player);
        long before = data.getCollection(material);
        long after = before + 1;
        data.setCollection(material, after);

        int beforeTier = tierFor(before);
        int afterTier = tierFor(after);
        if (afterTier > beforeTier) {
            tierUnlock(player, material, afterTier);
        }
    }

    private void tierUnlock(Player player, Material material, int tier) {
        long reward = plugin.getConfig().getLong("economy.collection-tier-rewards." + tier, 0);
        plugin.getEconomyManager().addCoins(player, reward);

        String title = Text.titleCase(material.name());
        player.sendMessage(Text.color("&6&lNEW COLLECTION! &e" + title + " " + Text.roman(tier)
                + " &8(+" + Text.commas(reward) + " coins)"));
        player.sendActionBar(Component.text(
                "Collection unlocked: " + title + " " + Text.roman(tier), NamedTextColor.GOLD));
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.6f);
    }
}
