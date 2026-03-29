package com.coredex.locbarrange;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RangeManager {

    private final LocBarRange plugin;
    private final Map<UUID, PlayerRangeData> playerRanges = new HashMap<>();
    private File dataFile;
    private FileConfiguration dataConfig;

    // Modifier keys for our attribute modifiers
    private static final org.bukkit.NamespacedKey TRANSMIT_MODIFIER_KEY = new org.bukkit.NamespacedKey("locbarrange", "transmit_range_modifier");
    private static final org.bukkit.NamespacedKey RECEIVE_MODIFIER_KEY = new org.bukkit.NamespacedKey("locbarrange", "receive_range_modifier");

    public RangeManager(LocBarRange plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "playerdata.yml");
    }

    public void loadPlayerRanges() {
        if (!plugin.getConfigManager().isPersistRanges()) {
            return;
        }

        if (!dataFile.exists()) {
            return;
        }

        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        for (String uuidStr : dataConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                double transmit = dataConfig.getDouble(uuidStr + ".transmit", -1);
                double receive = dataConfig.getDouble(uuidStr + ".receive", -1);

                if (transmit >= 0 || receive >= 0) {
                    playerRanges.put(uuid, new PlayerRangeData(transmit, receive));
                }
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID in playerdata.yml: " + uuidStr);
            }
        }
    }

    public void savePlayerRanges() {
        if (!plugin.getConfigManager().isPersistRanges()) {
            return;
        }

        dataConfig = new YamlConfiguration();

        for (Map.Entry<UUID, PlayerRangeData> entry : playerRanges.entrySet()) {
            String uuidStr = entry.getKey().toString();
            PlayerRangeData data = entry.getValue();

            if (data.getTransmitRange() >= 0) {
                dataConfig.set(uuidStr + ".transmit", data.getTransmitRange());
            }
            if (data.getReceiveRange() >= 0) {
                dataConfig.set(uuidStr + ".receive", data.getReceiveRange());
            }
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save player data: " + e.getMessage());
        }
    }

    public void setTransmitRange(Player player, double range) {
        AttributeInstance attribute = player.getAttribute(Attribute.WAYPOINT_TRANSMIT_RANGE);
        if (attribute == null) {
            plugin.getLogger().warning("Player " + player.getName() + " does not have WAYPOINT_TRANSMIT_RANGE attribute!");
            return;
        }

        // Remove existing modifier if present
        attribute.removeModifier(TRANSMIT_MODIFIER_KEY);

        // Calculate the modifier value needed to reach the target range
        // Base value is 60,000,000 by default. We use ADD_NUMBER to set absolute value relative to base.
        double baseValue = attribute.getBaseValue();
        double modifierValue = range - baseValue;

        // Add new modifier
        AttributeModifier modifier = new AttributeModifier(
                TRANSMIT_MODIFIER_KEY,
                modifierValue,
                AttributeModifier.Operation.ADD_NUMBER
        );
        attribute.addModifier(modifier);

        // Store in our data
        PlayerRangeData data = playerRanges.computeIfAbsent(player.getUniqueId(), k -> new PlayerRangeData(-1, -1));
        data.setTransmitRange(range);
    }

    public void setReceiveRange(Player player, double range) {
        AttributeInstance attribute = player.getAttribute(Attribute.WAYPOINT_RECEIVE_RANGE);
        if (attribute == null) {
            plugin.getLogger().warning("Player " + player.getName() + " does not have WAYPOINT_RECEIVE_RANGE attribute!");
            return;
        }

        // Remove existing modifier if present
        attribute.removeModifier(RECEIVE_MODIFIER_KEY);

        // Calculate the modifier value needed to reach the target range
        double baseValue = attribute.getBaseValue();
        double modifierValue = range - baseValue;

        // Add new modifier
        AttributeModifier modifier = new AttributeModifier(
                RECEIVE_MODIFIER_KEY,
                modifierValue,
                AttributeModifier.Operation.ADD_NUMBER
        );
        attribute.addModifier(modifier);

        // Store in our data
        PlayerRangeData data = playerRanges.computeIfAbsent(player.getUniqueId(), k -> new PlayerRangeData(-1, -1));
        data.setReceiveRange(range);
    }

    public void setBothRanges(Player player, double range) {
        setTransmitRange(player, range);
        setReceiveRange(player, range);
    }

    public double getTransmitRange(Player player) {
        AttributeInstance attribute = player.getAttribute(Attribute.WAYPOINT_TRANSMIT_RANGE);
        return attribute != null ? attribute.getValue() : 0;
    }

    public double getReceiveRange(Player player) {
        AttributeInstance attribute = player.getAttribute(Attribute.WAYPOINT_RECEIVE_RANGE);
        return attribute != null ? attribute.getValue() : 0;
    }

    public void applyStoredRanges(Player player) {
        PlayerRangeData data = playerRanges.get(player.getUniqueId());
        if (data != null) {
            if (data.getTransmitRange() >= 0) {
                setTransmitRange(player, data.getTransmitRange());
            }
            if (data.getReceiveRange() >= 0) {
                setReceiveRange(player, data.getReceiveRange());
            }
        }
    }

    public boolean isValidRange(double range, Player player) {
        double min = plugin.getConfigManager().getMinRange();
        double max = plugin.getConfigManager().getMaxRange();

        if (player != null) {
            if (player.hasPermission("locbarrange.bypass.min") && range < min) {
                return range >= 0;
            }
            if (player.hasPermission("locbarrange.bypass.max") && range > max) {
                return range <= 60000000;
            }
        }

        return range >= min && range <= max;
    }

    public static class PlayerRangeData {
        private double transmitRange;
        private double receiveRange;

        public PlayerRangeData(double transmitRange, double receiveRange) {
            this.transmitRange = transmitRange;
            this.receiveRange = receiveRange;
        }

        public double getTransmitRange() {
            return transmitRange;
        }

        public void setTransmitRange(double transmitRange) {
            this.transmitRange = transmitRange;
        }

        public double getReceiveRange() {
            return receiveRange;
        }

        public void setReceiveRange(double receiveRange) {
            this.receiveRange = receiveRange;
        }
    }
}
