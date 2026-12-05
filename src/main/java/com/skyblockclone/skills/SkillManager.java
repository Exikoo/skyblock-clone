package com.skyblockclone.skills;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.player.PlayerData;
import com.skyblockclone.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.time.Duration;

/**
 * Skill XP gains, level curves and level-up celebrations.
 *
 * <p>XP needed to advance from level {@code L} to {@code L+1} is
 * {@code 100 * L + 10 * L^2}, capped at level 50.</p>
 */
public class SkillManager {

    public static final int MAX_LEVEL = 50;

    private final SkyblockClone plugin;

    public SkillManager(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    /**
     * XP required to go from {@code level} to the next one.
     */
    public static long xpToNext(int level) {
        return 100L * level + 10L * (long) level * level;
    }

    /**
     * Current level for a total XP amount.
     */
    public static int levelFor(long totalXp) {
        int level = 0;
        long remaining = totalXp;
        while (level < MAX_LEVEL) {
            long needed = xpToNext(level);
            if (remaining < needed) {
                break;
            }
            remaining -= needed;
            level++;
        }
        return level;
    }

    /**
     * Total XP at which {@code level} begins.
     */
    public static long levelStartXp(int level) {
        long total = 0;
        for (int i = 0; i < level; i++) {
            total += xpToNext(i);
        }
        return total;
    }

    /**
     * Which skill a broken block trains, or {@code null} if it trains none.
     */
    public static SkillType skillFor(Material material) {
        String name = material.name();
        if (name.endsWith("_LOG") || name.endsWith("_STEM") || name.endsWith("_WOOD")) {
            return SkillType.FORAGING;
        }
        if (isMining(name)) {
            return SkillType.MINING;
        }
        if (isFarming(name)) {
            return SkillType.FARMING;
        }
        return null;
    }

    /**
     * XP awarded for breaking one block of the given material (0 if it trains no skill).
     */
    public static int xpFor(Material material) {
        SkillType skill = skillFor(material);
        if (skill == null) {
            return 0;
        }
        String name = material.name();
        switch (skill) {
            case FORAGING:
                return name.endsWith("_LOG") || name.endsWith("_STEM") ? 3 : 1;
            case MINING:
                if (name.contains("ANCIENT_DEBRIS")) return 10;
                if (name.contains("DIAMOND") || name.contains("EMERALD")) return 8;
                if (name.contains("GOLD") || name.contains("REDSTONE") || name.contains("LAPIS") || name.contains("QUARTZ")) return 4;
                if (name.contains("IRON") || name.contains("COPPER")) return 3;
                if (name.contains("COAL")) return 2;
                if (name.equals("OBSIDIAN")) return 3;
                return 1;
            case FARMING:
                if (name.equals("MELON") || name.equals("PUMPKIN")
                        || name.equals("RED_MUSHROOM") || name.equals("BROWN_MUSHROOM")) {
                    return 1;
                }
                return 2;
            default:
                return 1;
        }
    }

    private static boolean isMining(String name) {
        return name.endsWith("_ORE")
                || name.equals("STONE") || name.equals("COBBLESTONE")
                || name.equals("DEEPSLATE") || name.equals("COBBLEDEEPSLATE")
                || name.equals("DIRT") || name.equals("SAND") || name.equals("RED_SAND")
                || name.equals("GRAVEL") || name.equals("CLAY")
                || name.equals("OBSIDIAN") || name.equals("BLACKSTONE")
                || name.equals("BASALT") || name.equals("TUFF") || name.equals("CALCITE")
                || name.equals("NETHERRACK") || name.equals("SOUL_SAND") || name.equals("SOUL_SOIL")
                || name.equals("ANCIENT_DEBRIS");
    }

    private static boolean isFarming(String name) {
        return name.equals("WHEAT") || name.equals("CARROTS") || name.equals("POTATOES")
                || name.equals("BEETROOTS") || name.equals("MELON") || name.equals("PUMPKIN")
                || name.equals("SUGAR_CANE") || name.equals("CACTUS") || name.equals("COCOA")
                || name.equals("NETHER_WART") || name.equals("RED_MUSHROOM")
                || name.equals("BROWN_MUSHROOM") || name.equals("BAMBOO")
                || name.equals("CHORUS_PLANT") || name.equals("KELP");
    }

    /**
     * Grants skill XP, showing an action-bar flash and celebrating any level-ups.
     */
    public void addXp(Player player, SkillType skill, int amount) {
        if (amount <= 0) {
            return;
        }
        PlayerData data = plugin.getDataManager().get(player);
        long before = data.getSkillXp(skill);
        long after = before + amount;
        data.setSkillXp(skill, after);

        if (plugin.getConfig().getBoolean("skills.show-xp-messages", true)) {
            player.sendActionBar(Component.text(
                    "+" + amount + " " + skill.display() + " XP",
                    NamedTextColor.GOLD));
        }

        int oldLevel = levelFor(before);
        int newLevel = levelFor(after);
        if (newLevel > oldLevel) {
            for (int level = oldLevel + 1; level <= newLevel; level++) {
                levelUp(player, skill, level);
            }
        }
    }

    private void levelUp(Player player, SkillType skill, int level) {
        int reward = plugin.getConfig().getInt("economy.skill-levelup-reward", 100);
        plugin.getEconomyManager().addCoins(player, reward);

        player.sendMessage(Text.color("&6&lLEVEL UP! &e" + skill.display() + " &7is now level &a" + level
                + " &8(+" + Text.commas(reward) + " coins)"));
        player.showTitle(Title.title(
                Component.text("LEVEL UP!", NamedTextColor.GOLD, TextDecoration.BOLD),
                Component.text(skill.display() + " " + level, NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(400), Duration.ofSeconds(2), Duration.ofMillis(800))));
        Location location = player.getLocation();
        player.playSound(location, Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.3f);
        player.playSound(location, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.7f, 1.6f);
    }
}
