package com.pluginforge.invcheck;

import com.pluginforge.invcheck.commands.InvCheckCommand;
import com.pluginforge.invcheck.listeners.InventoryListener;
import org.bukkit.plugin.java.JavaPlugin;

public class InvCheckPlugin extends JavaPlugin {

    private static InvCheckPlugin instance;

    @Override
    public void onEnable() {
        instance = this;
        
        // Register Command
        InvCheckCommand invCheckCommand = new InvCheckCommand(this);
        getCommand("invcheck").setExecutor(invCheckCommand);
        getCommand("invcheck").setTabCompleter(invCheckCommand);
        
        // Register Listener
        getServer().getPluginManager().registerEvents(new InventoryListener(this), this);
        
        getLogger().info("InvCheck has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("InvCheck has been disabled!");
    }

    public static InvCheckPlugin getInstance() {
        return instance;
    }
}
