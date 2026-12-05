package com.skyblockclone.ui;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.player.PlayerData;
import com.skyblockclone.skills.SkillManager;
import com.skyblockclone.skills.SkillType;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Adds an overall-level badge to chat: {@code [12] Steve: hello}.
 * The overall level is the sum of all skill levels.
 */
public class ChatListener implements Listener {

    private final SkyblockClone plugin;

    public ChatListener(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        if (!plugin.getConfig().getBoolean("ui.chat-badges", true)) {
            return;
        }

        Player player = event.getPlayer();
        PlayerData data = plugin.getDataManager().get(player);
        int overall = 0;
        for (SkillType skill : SkillType.values()) {
            overall += SkillManager.levelFor(data.getSkillXp(skill));
        }
        final int level = overall;

        event.renderer((source, displayName, message, viewer) -> Component.text()
                .append(Component.text("[", NamedTextColor.DARK_GRAY))
                .append(Component.text(String.valueOf(level), NamedTextColor.GREEN))
                .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                .append(displayName)
                .append(Component.text(": ", NamedTextColor.GRAY))
                .append(message)
                .build());
    }
}
