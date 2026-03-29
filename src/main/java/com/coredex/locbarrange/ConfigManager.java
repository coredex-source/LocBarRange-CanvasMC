package com.coredex.locbarrange;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {

    private final LocBarRange plugin;
    private FileConfiguration config;

    public ConfigManager(LocBarRange plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        config = plugin.getConfig();
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        config = plugin.getConfig();
    }

    public double getMaxRange() {
        double max = config.getDouble("max-range", 60000000);
        return max < 0 ? 60000000 : max;
    }

    public double getMinRange() {
        return config.getDouble("min-range", 0);
    }

    public double getDefaultTransmitRange() {
        double range = config.getDouble("default-transmit-range", -1);
        return range < 0 ? 60000000 : range;
    }

    public double getDefaultReceiveRange() {
        double range = config.getDouble("default-receive-range", -1);
        return range < 0 ? 60000000 : range;
    }

    public boolean isPersistRanges() {
        return config.getBoolean("persist-ranges", true);
    }

    public String getMessage(String key) {
        String message = config.getString("messages." + key, "&cMessage not found: " + key);
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public String getMessage(String key, String... replacements) {
        String message = getMessage(key);
        for (int i = 0; i < replacements.length; i += 2) {
            if (i + 1 < replacements.length) {
                message = message.replace(replacements[i], replacements[i + 1]);
            }
        }
        return message;
    }

    public List<String> getHelpMessages(String label) {
        List<String> messages = new ArrayList<>();
        List<String> rawMessages = config.getStringList("messages.help");
        for (String msg : rawMessages) {
            messages.add(ChatColor.translateAlternateColorCodes('&', msg.replace("%label%", label)));
        }
        return messages;
    }

    public List<String> getAdminHelpMessages(String label) {
        List<String> messages = new ArrayList<>();
        List<String> rawMessages = config.getStringList("messages.admin-help");
        for (String msg : rawMessages) {
            messages.add(ChatColor.translateAlternateColorCodes('&', msg.replace("%label%", label)));
        }
        return messages;
    }
}
