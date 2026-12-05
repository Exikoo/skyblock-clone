package com.skyblockclone.commands;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * /pay &lt;player&gt; &lt;amount&gt; - transfer coins to another online player.
 */
public class PayCommand implements CommandExecutor, TabCompleter {

    private final SkyblockClone plugin;

    public PayCommand(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }
        if (args.length != 2) {
            player.sendMessage(Text.color("&eUsage: /" + label + " <player> <amount>"));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            player.sendMessage(Text.color("&cPlayer not found - they must be online."));
            return true;
        }
        if (target.equals(player)) {
            player.sendMessage(Text.color("&cYou cannot pay yourself."));
            return true;
        }

        long amount;
        try {
            amount = Long.parseLong(args[1].replace("_", ""));
        } catch (NumberFormatException ex) {
            player.sendMessage(Text.color("&c'" + args[1] + "' is not a valid amount."));
            return true;
        }
        if (amount <= 0) {
            player.sendMessage(Text.color("&cThe amount must be positive."));
            return true;
        }

        if (!plugin.getEconomyManager().withdraw(player, amount)) {
            player.sendMessage(Text.color("&cYou do not have that many coins."));
            return true;
        }
        plugin.getEconomyManager().addCoins(target, amount);

        player.sendMessage(Text.color("&aYou paid &6" + Text.commas(amount)
                + " coins&a to &e" + target.getName() + "&a."));
        target.sendMessage(Text.color("&e" + player.getName()
                + " &apaid you &6" + Text.commas(amount) + " coins&a."));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            List<String> names = new ArrayList<>();
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                    names.add(online.getName());
                }
            }
            return names;
        }
        return List.of();
    }
}
