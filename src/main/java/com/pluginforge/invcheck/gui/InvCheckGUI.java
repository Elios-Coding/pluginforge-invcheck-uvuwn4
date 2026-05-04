package com.pluginforge.invcheck.gui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class InvCheckGUI implements InventoryHolder {

    private final Inventory inventory;
    private final Player target;

    public InvCheckGUI(Player target) {
        this.target = target;
        this.inventory = Bukkit.createInventory(this, 54, "Inventory: " + target.getName());
        updateInventory();
    }

    /**
     * Syncs the target's inventory to the GUI.
     */
    public void updateInventory() {
        // Slots 0-35: Main Inventory
        for (int i = 0; i < 36; i++) {
            inventory.setItem(i, target.getInventory().getItem(i));
        }

        // Slots 36-39: Armor
        // 36: Boots, 37: Leggings, 38: Chestplate, 39: Helmet
        inventory.setItem(36, target.getInventory().getBoots());
        inventory.setItem(37, target.getInventory().getLeggings());
        inventory.setItem(38, target.getInventory().getChestplate());
        inventory.setItem(39, target.getInventory().getHelmet());

        // Slot 40: Offhand
        inventory.setItem(40, target.getInventory().getItemInOffHand());

        // Fill remaining slots with glass panes as separators
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = filler.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            filler.setItemMeta(meta);
        }
        for (int i = 41; i < 54; i++) {
            inventory.setItem(i, filler);
        }
    }

    public Player getTarget() {
        return target;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
