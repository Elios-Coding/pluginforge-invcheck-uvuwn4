package com.pluginforge.invcheck.listeners;

import com.pluginforge.invcheck.InvCheckPlugin;
import com.pluginforge.invcheck.gui.InvCheckGUI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class InventoryListener implements Listener {

    private final InvCheckPlugin plugin;
    private final Map<UUID, BukkitTask> activeTasks = new HashMap<>();

    public InventoryListener(InvCheckPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (event.getInventory().getHolder() instanceof InvCheckGUI) {
            InvCheckGUI gui = (InvCheckGUI) event.getInventory().getHolder();
            
            // Start a sync task to update the GUI if the target changes their inventory
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, gui::updateInventory, 5L, 5L);
            activeTasks.put(event.getPlayer().getUniqueId(), task);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        BukkitTask task = activeTasks.remove(event.getPlayer().getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory topInv = event.getView().getTopInventory();
        if (!(topInv.getHolder() instanceof InvCheckGUI)) return;

        InvCheckGUI gui = (InvCheckGUI) topInv.getHolder();
        Player target = gui.getTarget();

        // Prevent clicking the filler slots
        if (event.getRawSlot() >= 41 && event.getRawSlot() <= 53) {
            event.setCancelled(true);
            return;
        }

        // We use a delayed task to sync the GUI changes back to the target player
        // because the event hasn't finished updating the inventory yet.
        Bukkit.getScheduler().runTask(plugin, () -> syncGuiToTarget(topInv, target));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory topInv = event.getView().getTopInventory();
        if (!(topInv.getHolder() instanceof InvCheckGUI)) return;

        InvCheckGUI gui = (InvCheckGUI) topInv.getHolder();
        Player target = gui.getTarget();

        // Check if any dragged slots are filler slots
        for (int slot : event.getRawSlots()) {
            if (slot >= 41 && slot <= 53) {
                event.setCancelled(true);
                return;
            }
        }

        Bukkit.getScheduler().runTask(plugin, () -> syncGuiToTarget(topInv, target));
    }

    private void syncGuiToTarget(Inventory guiInv, Player target) {
        if (target == null || !target.isOnline()) return;

        // Sync Main Inventory (0-35)
        for (int i = 0; i < 36; i++) {
            target.getInventory().setItem(i, guiInv.getItem(i));
        }

        // Sync Armor (36-39)
        target.getInventory().setBoots(guiInv.getItem(36));
        target.getInventory().setLeggings(guiInv.getItem(37));
        target.getInventory().setChestplate(guiInv.getItem(38));
        target.getInventory().setHelmet(guiInv.getItem(39));

        // Sync Offhand (40)
        target.getInventory().setItemInOffHand(guiInv.getItem(40));
    }
}
