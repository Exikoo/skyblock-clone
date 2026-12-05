package com.skyblockclone.commands;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.ui.Menus;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /menu - open the main SkyBlock menu (same as the hotbar star).
 */
public class MenuCommand implements CommandExecutor {

    private final SkyblockClone plugin;

    public MenuCommand(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }
        Menus.openMain(plugin, player);
        return true;
    }
}
