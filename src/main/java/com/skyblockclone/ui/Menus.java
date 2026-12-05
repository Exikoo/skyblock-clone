package com.skyblockclone.ui;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.collections.CollectionManager;
import com.skyblockclone.player.PlayerData;
import com.skyblockclone.skills.SkillManager;
import com.skyblockclone.skills.SkillType;
import com.skyblockclone.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the chest-inventory menus: the main SkyBlock menu, the skills
 * overview and the collections browser. Every menu is opened through
 * {@link MenuHolder} so {@link MenuListener} can route clicks.
 */
public final class Menus {

    public static final String MAIN = "main";
    public static final String SKILLS = "skills";
    public static final String COLLECTIONS = "collections";

    private static final String STAR_KEY = "menu_star";

    private Menus() {
    }

    // ----------------------------------------------------------------- main

    public static void openMain(SkyblockClone plugin, Player player) {
        MenuHolder holder = new MenuHolder(MAIN);
        Inventory inventory = Bukkit.createInventory(holder, 27, Text.color("&8SkyBlock Menu"));
        holder.setInventory(inventory);

        pane(inventory, 0);
        pane(inventory, 8);
        pane(inventory, 18);
        pane(inventory, 26);

        inventory.setItem(10, item(Material.IRON_PICKAXE, "&bSkills",
                "&7View your Mining, Foraging",
                "&7and Farming progress."));
        inventory.setItem(12, item(Material.GRASS_BLOCK, "&aCollections",
                "&7Every material you have",
                "&7gathered so far."));
        inventory.setItem(14, item(Material.GOLD_INGOT,
                "&6Coins: &e" + Text.commas(plugin.getEconomyManager().getCoins(player)),
                "&7Earn coins by selling items,",
                "&7completing collections and",
                "&7leveling up your skills."));
        inventory.setItem(16, item(Material.ENDER_PEARL, "&dYour Island",
                "&7Teleport back to your",
                "&7private island."));
        inventory.setItem(22, item(Material.BOOK, "&eHow to Play",
                "&7Punch trees, mine stone and",
                "&7harvest crops to grow your",
                "&7collections and skills.",
                "",
                "&eClick &7to see the full guide."));

        open(player, inventory);
    }

    // --------------------------------------------------------------- skills

    public static void openSkills(SkyblockClone plugin, Player player) {
        MenuHolder holder = new MenuHolder(SKILLS);
        Inventory inventory = Bukkit.createInventory(holder, 27, Text.color("&8Skills"));
        holder.setInventory(inventory);

        pane(inventory, 0);
        pane(inventory, 8);
        pane(inventory, 18);
        pane(inventory, 26);

        PlayerData data = plugin.getDataManager().get(player);
        int[] slots = {11, 13, 15};
        Material[] icons = {Material.IRON_PICKAXE, Material.DIAMOND_AXE, Material.WHEAT};
        String[] colors = {"&b", "&a", "&e"};

        int i = 0;
        for (SkillType skill : SkillType.values()) {
            long total = data.getSkillXp(skill);
            int level = SkillManager.levelFor(total);
            long start = SkillManager.levelStartXp(level);
            long reward = plugin.getConfig().getLong("economy.skill-levelup-reward", 100);

            List<String> lore = new ArrayList<>();
            if (level >= SkillManager.MAX_LEVEL) {
                lore.add(Text.color("&7Level: &a" + SkillManager.MAX_LEVEL + " &8(MAX)"));
                lore.add("");
                lore.add(Text.color("&aThis skill is fully maxed out!"));
            } else {
                long span = Math.max(1, SkillManager.levelStartXp(level + 1) - start);
                long into = total - start;
                lore.add(Text.color("&7Level: &f" + level + " &8/ &f" + SkillManager.MAX_LEVEL));
                lore.add("");
                lore.add(Text.color(Text.bar(into, span, 10)));
                lore.add(Text.color("&7XP: &f" + Text.commas(into) + " &7/ &f" + Text.commas(span)));
                lore.add("");
                lore.add(Text.color("&7Level-up reward: &6+" + Text.commas(reward) + " coins"));
            }

            inventory.setItem(slots[i], item(icons[i],
                    colors[i] + skill.display() + " &7- &eLevel " + level,
                    lore.toArray(new String[0])));
            i++;
        }

        inventory.setItem(22, item(Material.ARROW, "&eBack"));
        open(player, inventory);
    }

    // ---------------------------------------------------------- collections

    public static void openCollections(SkyblockClone plugin, Player player) {
        MenuHolder holder = new MenuHolder(COLLECTIONS);
        Inventory inventory = Bukkit.createInventory(holder, 54, Text.color("&8Collections"));
        holder.setInventory(inventory);

        PlayerData data = plugin.getDataManager().get(player);
        int slot = 0;
        for (Material material : plugin.getCollectionManager().getTracked()) {
            if (slot >= 48) {
                break;
            }

            long count = data.getCollection(material);
            int tier = CollectionManager.tierFor(count);
            long next = CollectionManager.nextThreshold(count);

            List<String> lore = new ArrayList<>();
            lore.add(Text.color("&7Mined: &f" + Text.commas(count)));
            lore.add("");

            if (tier == 0) {
                lore.add(Text.color("&7Tier: &8-"));
                lore.add(Text.color("&7First tier at: &f" + Text.commas(CollectionManager.TIERS[0])));
            } else if (next == -1) {
                lore.add(Text.color("&7Tier: &6" + Text.roman(tier) + "  &8(&aMAXED&8)"));
                lore.add(Text.color("&aThis collection is complete!"));
            } else {
                lore.add(Text.color("&7Tier: &6" + Text.roman(tier) + " &8\u00BB &6" + Text.roman(tier + 1)));
                lore.add(Text.color("&7Progress: &f" + Text.commas(count) + " &7/ &f" + Text.commas(next)));
                lore.add(Text.color(Text.bar(count, next, 10)));

                long reward = plugin.getConfig().getLong("economy.collection-tier-rewards." + (tier + 1), 0);
                if (reward > 0) {
                    lore.add(Text.color("&7Next reward: &6+" + Text.commas(reward) + " coins"));
                }
            }

            String name = "&f" + Text.titleCase(material.name())
                    + (tier > 0 ? " &7" + Text.roman(tier) : "");
            inventory.setItem(slot, item(material, name, lore.toArray(new String[0])));
            slot++;
        }

        inventory.setItem(53, item(Material.ARROW, "&eBack"));
        open(player, inventory);
    }

    // ----------------------------------------------------------- menu star

    /** Gives the player the hotbar "SkyBlock Menu" star if they don't have it. */
    public static void giveMenuStar(SkyblockClone plugin, Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (isMenuStar(plugin, item)) {
                return;
            }
        }
        int empty = player.getInventory().firstEmpty();
        if (empty != -1) {
            player.getInventory().setItem(empty, createStar(plugin));
        }
    }

    public static ItemStack createStar(SkyblockClone plugin) {
        ItemStack star = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = star.getItemMeta();
        meta.setDisplayName(Text.color("&6&lSkyBlock Menu"));
        meta.setLore(List.of(
                Text.color("&7Right-click to open your"),
                Text.color("&7menu, skills and collections.")));
        meta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, STAR_KEY), PersistentDataType.BYTE, (byte) 1);
        star.setItemMeta(meta);
        return star;
    }

    public static boolean isMenuStar(SkyblockClone plugin, ItemStack item) {
        if (item == null || item.getType() != Material.NETHER_STAR || !item.hasItemMeta()) {
            return false;
        }
        return item.getItemMeta().getPersistentDataContainer().has(
                new NamespacedKey(plugin, STAR_KEY), PersistentDataType.BYTE);
    }

    // -------------------------------------------------------------- helpers

    private static void open(Player player, Inventory inventory) {
        player.openInventory(inventory);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, 1.4f);
    }

    private static void pane(Inventory inventory, int slot) {
        inventory.setItem(slot, item(Material.GRAY_STAINED_GLASS_PANE, " "));
    }

    private static ItemStack item(Material material, String name, String... lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(Text.color(name));
        if (lore.length > 0) {
            List<String> lines = new ArrayList<>(lore.length);
            for (String line : lore) {
                lines.add(Text.color(line));
            }
            meta.setLore(lines);
        }
        stack.setItemMeta(meta);
        return stack;
    }
}
