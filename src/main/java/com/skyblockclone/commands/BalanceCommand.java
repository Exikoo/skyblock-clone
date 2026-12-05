package com.skyblockclone.commands;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.util.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /balance - show your coin wallet.
 */
public class BalanceCommand implements CommandExecutor {

    private final SkyblockClone plugin;

    public BalanceCommand(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }
        long coins = plugin.getEconomyManager().getCoins(player);
        player.sendMessage(Text.color("&6Coins: &e" + Text.commas(coins)));
        return true;
    }
}
