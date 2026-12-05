package com.skyblockclone.ui;

import com.skyblockclone.SkyblockClone;
import com.skyblockclone.util.Text;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.block.Action;

/**
 * Routes menu clicks and handles right-clicking the SkyBlock Menu star.
 */
public class MenuListener implements Listener {

    private final SkyblockClone plugin;

    public MenuListener(SkyblockClone plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MenuHolder holder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getClickedInventory() != event.getInventory()) {
            return; // clicks in the player's own inventory do nothing
        }

        int slot = event.getRawSlot();
        switch (holder.getMenu()) {
            case Menus.MAIN -> onMain(player, slot);
            case Menus.SKILLS -> {
                if (slot == 22) {
                    Menus.openMain(plugin, player);
                }
            }
            case Menus.COLLECTIONS -> {
                if (slot == 53) {
                    Menus.openMain(plugin, player);
                }
            }
            default -> {
            }
        }

        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 1.6f);
    }

    private void onMain(Player player, int slot) {
        switch (slot) {
            case 10 -> Menus.openSkills(plugin, player);
            case 12 -> Menus.openCollections(plugin, player);
            case 14 -> player.sendMessage(Text.color(
                    "&7Coins: &6" + Text.commas(plugin.getEconomyManager().getCoins(player))));
            case 16 -> {
                player.closeInventory();
                plugin.getIslandManager().teleportHome(player);
            }
            case 22 -> {
                player.sendMessage(Text.color("&6&lHow to Play"));
                player.sendMessage(Text.color("&7Punch the &etree&7 on your island for wood,"));
                player.sendMessage(Text.color("&7mine the &ecoal mound&7, and farm the soil."));
                player.sendMessage(Text.color("&7Sell surplus with &e/sell all&7 for coins."));
                player.sendMessage(Text.color("&7Grow &ecollections&7 and &eskills&7 to earn rewards."));
                player.sendMessage(Text.color("&7Use &e/island&7 to teleport home any time."));
            }
            default -> {
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() instanceof MenuHolder)) {
            return;
        }
        int topSize = event.getInventory().getSize();
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < topSize) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onStarUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack item = event.getItem();
        if (!Menus.isMenuStar(plugin, item)) {
            return;
        }
        event.setCancelled(true);
        Menus.openMain(plugin, event.getPlayer());
    }
}
