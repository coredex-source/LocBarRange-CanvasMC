package com.coredex.locbarrange;

import org.bukkit.plugin.java.JavaPlugin;

public class LocBarRange extends JavaPlugin {

    private ConfigManager configManager;
    private RangeManager rangeManager;

    @Override
    public void onEnable() {
        configManager = new ConfigManager(this);
        configManager.loadConfig();

        rangeManager = new RangeManager(this);
        rangeManager.loadPlayerRanges();

        // Register commands
        LocatorRangeCommand locatorRangeCommand = new LocatorRangeCommand(this);
        getCommand("locatorrange").setExecutor(locatorRangeCommand);
        getCommand("locatorrange").setTabCompleter(locatorRangeCommand);

        LocatorRangeAdminCommand adminCommand = new LocatorRangeAdminCommand(this);
        getCommand("locatorrangeadmin").setExecutor(adminCommand);
        getCommand("locatorrangeadmin").setTabCompleter(adminCommand);

        // Register events
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);

        getLogger().info("LocBarRange has been enabled!");
    }

    @Override
    public void onDisable() {
        if (rangeManager != null) {
            rangeManager.savePlayerRanges();
        }
        getLogger().info("LocBarRange has been disabled!");
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public RangeManager getRangeManager() {
        return rangeManager;
    }
}
