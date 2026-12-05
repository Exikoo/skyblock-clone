package com.skyblockclone.listeners;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.island.IslandManager;
import com.skyblockclone.util.Text;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * First-join island creation, welcome flow, and profile save on disconnect.
 */
public class ConnectionListener implements Listener {

    private final SkyblockClone plugin;

    public ConnectionListener(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        IslandManager islands = plugin.getIslandManager();

        boolean firstJoin = !plugin.getIslandRegistry().hasIsland(player.getUniqueId());
        plugin.getDataManager().get(player); // preload profile

        islands.teleportHome(player);

        if (firstJoin) {
            player.sendMessage(Text.color("&6&lWelcome to &e&lSkyBlockClone&e&l!"));
            player.sendMessage(Text.color("&7You have been given your own private island."));
            player.sendMessage(Text.color("&ePunch the tree&7 to gather wood, then craft your first tools."));
            player.sendMessage(Text.color("&7Grow &ecollections&7, train &eskills&7 and earn &6coins&7."));
            player.sendMessage("");
            player.sendMessage(Text.color("&e/island &8- &7teleport to your island"));
            player.sendMessage(Text.color("&e/collection &8- &7what you have gathered"));
            player.sendMessage(Text.color("&e/skills &8- &7your skill levels"));
            player.sendMessage(Text.color("&e/sell all &8- &7turn items into coins"));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        plugin.getDataManager().unload(event.getPlayer().getUniqueId());
    }
}
