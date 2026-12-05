package com.skyblockclone.commands;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.util.Text;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.List;

/**
 * /sell &lt;all|hand&gt; - sell inventory items at the prices in config.yml.
 */
public class SellCommand implements CommandExecutor, TabCompleter {

    private final SkyblockClone plugin;

    public SellCommand(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }
        if (args.length != 1 || !(args[0].equalsIgnoreCase("all") || args[0].equalsIgnoreCase("hand"))) {
            player.sendMessage(Text.color("&eUsage: /" + label + " <all|hand>"));
            return true;
        }

        ConfigurationSection prices = plugin.getConfig().getConfigurationSection("sell.prices");
        if (prices == null) {
            player.sendMessage(Text.color("&cNo sell prices are configured."));
            return true;
        }

        if (args[0].equalsIgnoreCase("hand")) {
            sellHand(player, prices);
        } else {
            sellAll(player, prices);
        }
        return true;
    }

    private void sellHand(Player player, ConfigurationSection prices) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (held.getType() == Material.AIR) {
            player.sendMessage(Text.color("&cYou are not holding anything."));
            return;
        }
        long price = prices.getLong(held.getType().name(), -1);
        if (price < 0) {
            player.sendMessage(Text.color("&c" + Text.titleCase(held.getType().name()) + " cannot be sold here."));
            return;
        }
        int amount = held.getAmount();
        long total = price * amount;
        player.getInventory().setItemInMainHand(null);
        plugin.getEconomyManager().addCoins(player, total);
        player.sendMessage(Text.color("&aSold &f" + amount + " " + Text.titleCase(held.getType().name())
                + "&a for &6" + Text.commas(total) + " coins&a."));
        coinFeedback(player, total);
    }

    private void sellAll(Player player, ConfigurationSection prices) {
        PlayerInventory inventory = player.getInventory();
        ItemStack[] storage = inventory.getStorageContents();

        long totalCoins = 0;
        int totalItems = 0;
        boolean[] sold = new boolean[storage.length];

        for (int i = 0; i < storage.length; i++) {
            ItemStack item = storage[i];
            if (item == null || item.getType() == Material.AIR) {
                continue;
            }
            long price = prices.getLong(item.getType().name(), -1);
            if (price < 0) {
                continue;
            }
            sold[i] = true;
            totalCoins += price * item.getAmount();
            totalItems += item.getAmount();
        }

        if (totalItems == 0) {
            player.sendMessage(Text.color("&cNothing in your inventory can be sold."));
            return;
        }

        for (int i = 0; i < storage.length; i++) {
            if (sold[i]) {
                storage[i] = null;
            }
        }
        inventory.setStorageContents(storage);

        plugin.getEconomyManager().addCoins(player, totalCoins);
        player.sendMessage(Text.color("&aSold &f" + Text.commas(totalItems) + " items&a for &6"
                + Text.commas(totalCoins) + " coins&a."));
        coinFeedback(player, totalCoins);
    }

    /** Coin jingle plus an action-bar flash of the amount earned. */
    private void coinFeedback(Player player, long amount) {
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.2f);
        player.sendActionBar(net.kyori.adventure.text.Component.text(
                "+" + Text.commas(amount) + " coins", net.kyori.adventure.text.format.NamedTextColor.GOLD));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("all", "hand");
        }
        return List.of();
    }
}
