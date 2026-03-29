package com.coredex.locbarrange;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerListener implements Listener {

    private final LocBarRange plugin;

    public PlayerListener(LocBarRange plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Apply stored ranges when player joins
        // Use the scheduler to ensure the player is fully loaded
        event.getPlayer().getScheduler().runDelayed(plugin, task -> {
            plugin.getRangeManager().applyStoredRanges(event.getPlayer());
        }, null, 1L);
    }
}
