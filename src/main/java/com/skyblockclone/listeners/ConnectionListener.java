package com.skyblockclone.listeners;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.island.IslandManager;
import com.skyblockclone.ui.Menus;
import com.skyblockclone.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.time.Duration;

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
        Menus.giveMenuStar(plugin, player);

        player.showTitle(Title.title(
                Component.text("SkyBlockClone", NamedTextColor.GOLD, TextDecoration.BOLD),
                Component.text(firstJoin ? "Welcome to your island!" : "Welcome back!", NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(1000))));
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.8f, 1.2f);

        if (firstJoin) {
            player.sendMessage(Text.color("&6&lWelcome to &e&lSkyBlockClone&e&l!"));
            player.sendMessage(Text.color("&7You have been given your own private island."));
            player.sendMessage(Text.color("&ePunch the tree&7 to gather wood, then craft your first tools."));
            player.sendMessage(Text.color("&7Grow &ecollections&7, train &eskills&7 and earn &6coins&7."));
            player.sendMessage(Text.color("&eRight-click the &6SkyBlock Menu&e star in your hotbar."));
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
