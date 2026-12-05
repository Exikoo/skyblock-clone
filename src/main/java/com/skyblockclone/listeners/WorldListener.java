package com.skyblockclone.listeners;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.island.IslandManager;
import com.skyblockclone.util.Text;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.UUID;

/**
 * Island world rules: void safety, respawns, explosion/piston control,
 * PvP-style entity protection and bucket borders.
 */
public class WorldListener implements Listener {

    private final SkyblockClone plugin;

    public WorldListener(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    // ---------------------------------------------------------------- void

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        if (to == null) {
            return;
        }
        IslandManager islands = plugin.getIslandManager();
        if (!islands.isIslandWorld(to.getWorld())) {
            return;
        }
        double voidY = plugin.getConfig().getDouble("island.void-y", -32);
        if (to.getY() < voidY) {
            returnToIsland(event.getPlayer(), "You fell into the void!");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onVoidDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.VOID) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        IslandManager islands = plugin.getIslandManager();
        if (!islands.isIslandWorld(player.getWorld())) {
            return;
        }
        event.setCancelled(true);
        returnToIsland(player, "You fell into the void!");
    }

    private void returnToIsland(Player player, String reason) {
        Location safe = plugin.getIslandManager().safeLocation(player.getUniqueId());
        if (safe != null) {
            player.teleport(safe);
            player.sendMessage(Text.color("&e" + reason + " &7You were returned to your island."));
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        IslandManager islands = plugin.getIslandManager();
        if (!islands.isIslandWorld(event.getPlayer().getWorld())) {
            return;
        }
        Location safe = islands.safeLocation(event.getPlayer().getUniqueId());
        if (safe != null) {
            event.setRespawnLocation(safe);
        }
    }

    // ------------------------------------------------------------ explosions

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        IslandManager islands = plugin.getIslandManager();
        if (!islands.isIslandWorld(event.getLocation().getWorld())) {
            return;
        }
        UUID responsible = null;
        if (event.getEntity() instanceof TNTPrimed tnt && tnt.getSource() instanceof Player source) {
            responsible = source.getUniqueId();
        }
        final UUID builder = responsible;
        event.blockList().removeIf(block ->
                builder == null || !islands.canBuild(builder, block.getLocation()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        IslandManager islands = plugin.getIslandManager();
        if (!islands.isIslandWorld(event.getBlock().getWorld())) {
            return;
        }
        // Beds/anchors: no attributable owner, so no terrain damage at all.
        event.blockList().clear();
    }

    // --------------------------------------------------------------- pistons

    @EventHandler(ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (plugin.getIslandManager().isIslandWorld(event.getBlock().getWorld())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        if (plugin.getIslandManager().isIslandWorld(event.getBlock().getWorld())) {
            event.setCancelled(true);
        }
    }

    // ------------------------------------------------------------- entities

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamagedByPlayer(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damager)) {
            return;
        }
        IslandManager islands = plugin.getIslandManager();
        if (!islands.isIslandWorld(event.getEntity().getWorld())) {
            return;
        }
        if (!islands.canBuild(damager.getUniqueId(), event.getEntity().getLocation())) {
            event.setCancelled(true);
            damager.sendMessage(Text.color("&cYou cannot damage entities on someone else's island."));
        }
    }

    // --------------------------------------------------------------- buckets

    @EventHandler(ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        IslandManager islands = plugin.getIslandManager();
        if (!islands.isIslandWorld(event.getBlockClicked().getWorld())) {
            return;
        }
        if (!islands.canBuild(player.getUniqueId(), event.getBlockClicked().getLocation())
                || !islands.canBuild(player.getUniqueId(), event.getBlock().getLocation())) {
            event.setCancelled(true);
            player.sendMessage(Text.color("&cYou cannot place liquids on someone else's island."));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent event) {
        Player player = event.getPlayer();
        IslandManager islands = plugin.getIslandManager();
        if (!islands.isIslandWorld(event.getBlockClicked().getWorld())) {
            return;
        }
        if (!islands.canBuild(player.getUniqueId(), event.getBlockClicked().getLocation())
                || !islands.canBuild(player.getUniqueId(), event.getBlock().getLocation())) {
            event.setCancelled(true);
            player.sendMessage(Text.color("&cYou cannot collect liquids on someone else's island."));
        }
    }
}
