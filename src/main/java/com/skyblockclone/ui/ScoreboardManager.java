package com.skyblockclone.ui;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.player.PlayerData;
import com.skyblockclone.skills.SkillManager;
import com.skyblockclone.skills.SkillType;
import com.skyblockclone.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Hypixel-style right-side scoreboard sidebar plus the tab list
 * header/footer. The board refreshes once a second from live player data.
 */
public class ScoreboardManager {

    private static final int LINES = 11;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ROOT);
    private static final char[] ENTRY_CHARS = "0123456789abcdef".toCharArray();

    private final SkyblockClone plugin;
    private final Map<UUID, Objective> boards = new HashMap<>();

    public ScoreboardManager(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    public void start() {
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
    }

    private void tick() {
        boards.keySet().removeIf(id -> Bukkit.getPlayer(id) == null);

        boolean sidebar = plugin.getConfig().getBoolean("ui.scoreboard", true);
        boolean tab = plugin.getConfig().getBoolean("ui.tab-list", true);

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (sidebar) {
                Objective objective = boards.get(player.getUniqueId());
                if (objective == null) {
                    attach(player);
                } else {
                    render(player, objective);
                }
            }
            if (tab) {
                updateTab(player);
            }
        }
    }

    /** Creates and hands a fresh sidebar board to the player. */
    public void attach(Player player) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective objective = board.registerNewObjective(
                "skyblock", Criteria.DUMMY,
                Component.text("SkyBlockClone", NamedTextColor.GOLD, TextDecoration.BOLD));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        for (int i = 0; i < LINES; i++) {
            Team team = board.registerNewTeam("sbc_line" + i);
            team.addEntry(entryFor(i));
            team.setPrefix(" ");
            team.setSuffix("");
        }

        player.setScoreboard(board);
        boards.put(player.getUniqueId(), objective);
        render(player, objective);
    }

    private void render(Player player, Objective objective) {
        List<String> lines = buildLines(player);
        Scoreboard board = objective.getScoreboard();

        for (int i = 0; i < LINES; i++) {
            String text = i < lines.size() ? lines.get(i) : "";
            Team team = board.getTeam("sbc_line" + i);
            String[] parts = splitLegacy(text, 16);
            team.setPrefix(parts[0]);
            team.setSuffix(parts[1]);
            objective.getScore(entryFor(i)).setScore(LINES - i);
        }
    }

    private List<String> buildLines(Player player) {
        PlayerData data = plugin.getDataManager().get(player);
        List<String> lines = new ArrayList<>();

        lines.add(Text.color("&6&lSkyBlockClone"));
        lines.add(Text.color("&8&m           "));
        lines.add(Text.color("&7" + LocalDate.now().format(DATE)));
        lines.add("");

        for (SkillType skill : SkillType.values()) {
            long total = data.getSkillXp(skill);
            int level = SkillManager.levelFor(total);
            long start = SkillManager.levelStartXp(level);

            String progress;
            if (level >= SkillManager.MAX_LEVEL) {
                progress = "MAX";
            } else {
                long span = Math.max(1, SkillManager.levelStartXp(level + 1) - start);
                long into = total - start;
                progress = into + "/" + span;
            }

            String color = switch (skill) {
                case MINING -> "&b";
                case FORAGING -> "&a";
                case FARMING -> "&e";
            };
            lines.add(Text.color(color + skill.display() + " &f" + level + " &7(" + progress + ")"));
        }

        lines.add("");
        lines.add(Text.color("&6Coins: &e" + Text.commas(plugin.getEconomyManager().getCoins(player))));
        lines.add("");
        lines.add(Text.color("&7Your Island"));

        return lines;
    }

    private void updateTab(Player player) {
        int online = Bukkit.getOnlinePlayers().size();

        Component header = Component.text()
                .append(Component.text("SkyBlockClone", NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.newline())
                .append(Component.text("Your own private island awaits", NamedTextColor.GRAY))
                .build();

        Component footer = Component.text()
                .append(Component.text("Online: ", NamedTextColor.GRAY))
                .append(Component.text(String.valueOf(online), NamedTextColor.GREEN))
                .append(Component.text("  \u2022  ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Right-click the ", NamedTextColor.GRAY))
                .append(Component.text("SkyBlock Menu", NamedTextColor.GOLD))
                .append(Component.text(" to get started", NamedTextColor.GRAY))
                .build();

        player.sendPlayerListHeaderAndFooter(header, footer);
    }

    /**
     * Splits a legacy string so the first part fits the 16-character team
     * prefix without cutting a colour code in half.
     */
    private static String[] splitLegacy(String text, int max) {
        if (text.length() <= max) {
            return new String[]{text, ""};
        }
        int cut = max;
        if (cut > 0 && text.charAt(cut - 1) == '\u00A7') {
            cut--;
        }
        return new String[]{text.substring(0, cut), text.substring(cut)};
    }

    /** Invisible unique score entry per line: a section sign plus one char. */
    private static String entryFor(int index) {
        return "\u00A7" + ENTRY_CHARS[index];
    }
}
