package com.skyblockclone.commands;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.util.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /island [create] - teleport home, or claim a first island.
 */
public class IslandCommand implements CommandExecutor, TabCompleter {

    private final SkyblockClone plugin;

    public IslandCommand(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        if (args.length == 0) {
            plugin.getIslandManager().teleportHome(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("create")) {
            if (plugin.getIslandRegistry().hasIsland(player.getUniqueId())) {
                player.sendMessage(Text.color("&cYou already own an island. Use &e/" + label + " &cto go home."));
            } else {
                plugin.getIslandManager().teleportHome(player);
                player.sendMessage(Text.color("&aYour island has been created!"));
            }
            return true;
        }

        player.sendMessage(Text.color("&eUsage: /" + label + " [create]"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("create");
        }
        return List.of();
    }
}
