package com.skyblockclone.commands;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.ui.Menus;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /collection - open the collections menu.
 */
public class CollectionCommand implements CommandExecutor {

    private final SkyblockClone plugin;

    public CollectionCommand(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }
        Menus.openCollections(plugin, player);
        return true;
    }
}
