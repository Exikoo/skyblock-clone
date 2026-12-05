package com.skyblockclone.commands;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.collections.CollectionManager;
import com.skyblockclone.player.PlayerData;
import com.skyblockclone.util.Text;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * /collection [filter] - list collection progress with tiers and bars.
 */
public class CollectionCommand implements CommandExecutor, TabCompleter {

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

        PlayerData data = plugin.getDataManager().get(player);
        String filter = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : null;

        player.sendMessage(Text.color("&6&lCollections"));
        int shown = 0;
        for (Material material : plugin.getCollectionManager().getTracked()) {
            String title = Text.titleCase(material.name());
            if (filter != null && !title.toLowerCase(Locale.ROOT).contains(filter)) {
                continue;
            }

            long count = data.getCollection(material);
            int tier = CollectionManager.tierFor(count);
            long next = CollectionManager.nextThreshold(count);

            String tierLabel = tier == 0 ? "&8-" : "&6" + Text.roman(tier);
            String bar;
            if (tier == 0) {
                bar = Text.bar(0, 1, 6);
            } else if (next == -1) {
                bar = Text.bar(1, 1, 6);
            } else {
                long tierStart = CollectionManager.TIERS[tier - 1];
                long span = Math.max(1, next - tierStart);
                bar = Text.bar(count - tierStart, span, 6);
            }

            player.sendMessage(Text.color("&e" + title + " &7(" + Text.commas(count) + ") "
                    + tierLabel + " " + bar));
            shown++;
        }

        if (shown == 0) {
            player.sendMessage(Text.color("&7No collections match that filter."));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (Material material : plugin.getCollectionManager().getTracked()) {
            String name = material.name().toLowerCase(Locale.ROOT);
            if (name.contains(prefix)) {
                matches.add(name);
            }
        }
        return matches;
    }
}
