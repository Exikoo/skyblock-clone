package com.skyblockclone.ui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Marker holder so click events can recognise plugin menus and their id.
 */
public final class MenuHolder implements InventoryHolder {

    private final String menu;
    private Inventory inventory;

    public MenuHolder(String menu) {
        this.menu = menu;
    }

    public String getMenu() {
        return menu;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
