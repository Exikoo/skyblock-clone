package com.skyblockclone.economy;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.player.PlayerData;
import com.skyblockclone.util.Text;
import org.bukkit.entity.Player;

/**
 * Coin wallet operations backed by {@link PlayerData}.
 */
public class EconomyManager {

    private final SkyblockClone plugin;

    public EconomyManager(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    public long getCoins(Player player) {
        return plugin.getDataManager().get(player).getCoins();
    }

    public void addCoins(Player player, long amount) {
        if (amount <= 0) {
            return;
        }
        PlayerData data = plugin.getDataManager().get(player);
        data.addCoins(amount);
    }

    /**
     * @return {@code true} if the player had enough coins and they were removed.
     */
    public boolean withdraw(Player player, long amount) {
        PlayerData data = plugin.getDataManager().get(player);
        return data.withdrawCoins(amount);
    }

    public static String format(long amount) {
        return Text.commas(amount);
    }
}
