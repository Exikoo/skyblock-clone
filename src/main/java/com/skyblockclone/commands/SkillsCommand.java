package com.skyblockclone.commands;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.player.PlayerData;
import com.skyblockclone.skills.SkillManager;
import com.skyblockclone.skills.SkillType;
import com.skyblockclone.util.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /skills - show every skill level with XP progress bars.
 */
public class SkillsCommand implements CommandExecutor {

    private final SkyblockClone plugin;

    public SkillsCommand(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        PlayerData data = plugin.getDataManager().get(player);
        player.sendMessage(Text.color("&6&lSkills"));

        for (SkillType skill : SkillType.values()) {
            long totalXp = data.getSkillXp(skill);
            int level = SkillManager.levelFor(totalXp);
            long start = SkillManager.levelStartXp(level);

            String bar;
            String progress;
            if (level >= SkillManager.MAX_LEVEL) {
                bar = Text.bar(1, 1, 10);
                progress = "&cMAX";
            } else {
                long next = SkillManager.levelStartXp(level + 1);
                long span = Math.max(1, next - start);
                long into = totalXp - start;
                bar = Text.bar(into, span, 10);
                progress = "&7" + Text.commas(into) + "/" + Text.commas(span);
            }

            player.sendMessage(Text.color("&e" + skill.display() + " &6" + level + " " + bar + " " + progress));
        }
        return true;
    }
}
