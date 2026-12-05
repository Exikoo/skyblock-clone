package com.skyblockclone.listeners;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.island.IslandManager;
import com.skyblockclone.skills.SkillManager;
import com.skyblockclone.skills.SkillType;
import com.skyblockclone.util.Text;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

/**
 * Island build protection plus skill/collection rewards for mining and farming.
 */
public class BlockListener implements Listener {

    private final SkyblockClone plugin;

    public BlockListener(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        IslandManager islands = plugin.getIslandManager();

        if (islands.isIslandWorld(block.getWorld())
                && !islands.canBuild(player.getUniqueId(), block.getLocation())) {
            event.setCancelled(true);
            player.sendMessage(Text.color("&cYou cannot break blocks on someone else's island."));
            return;
        }

        // Immature crops must be fully grown before they can be harvested.
        BlockData blockData = block.getBlockData();
        if (blockData instanceof Ageable ageable && ageable.getAge() < ageable.getMaximumAge()) {
            event.setCancelled(true);
            player.sendMessage(Text.color("&cThis crop is not fully grown yet."));
            return;
        }

        award(player, block.getType());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        IslandManager islands = plugin.getIslandManager();

        if (islands.isIslandWorld(block.getWorld())
                && !islands.canBuild(player.getUniqueId(), block.getLocation())) {
            event.setCancelled(true);
            player.sendMessage(Text.color("&cYou cannot build on someone else's island."));
        }
    }

    private void award(Player player, Material material) {
        SkillType skill = SkillManager.skillFor(material);
        if (skill != null) {
            int xp = SkillManager.xpFor(material);
            if (xp > 0) {
                plugin.getSkillManager().addXp(player, skill, xp);
            }
        }
        plugin.getCollectionManager().record(player, material);
    }
}
