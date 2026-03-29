package com.coredex.locbarrange;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class LocatorRangeAdminCommand implements CommandExecutor, TabCompleter {

    private final LocBarRange plugin;
    private final List<String> rangeTypes = Arrays.asList("transmit", "receive", "both");

    public LocatorRangeAdminCommand(LocBarRange plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("locbarrange.admin")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }

        // No args or help - show usage info
        if (args.length == 0) {
            showHelp(sender, label);
            return true;
        }

        // Help command
        if (args[0].equalsIgnoreCase("help") || args[0].equalsIgnoreCase("?")) {
            showHelp(sender, label);
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(plugin.getConfigManager().getMessage("player-not-found"));
            return true;
        }

        // Just player name - show their current range
        if (args.length == 1) {
            showCurrentRange(sender, target);
            return true;
        }

        // Player name + type but no range
        if (args.length < 3) {
            sender.sendMessage(plugin.getConfigManager().getMessage("usage", "%usage%", "/" + label + " <player> <transmit|receive|both> <range>"));
            return true;
        }

        String type = args[1].toLowerCase();
        if (!rangeTypes.contains(type)) {
            sender.sendMessage(plugin.getConfigManager().getMessage("invalid-type"));
            return true;
        }

        double range;
        try {
            range = Double.parseDouble(args[2]);
        } catch (NumberFormatException e) {
            sender.sendMessage(plugin.getConfigManager().getMessage("invalid-range",
                    "%min%", formatNumber(plugin.getConfigManager().getMinRange()),
                    "%max%", formatNumber(plugin.getConfigManager().getMaxRange())));
            return true;
        }

        // For admin command, check if the sender has bypass perms (use null for console)
        Player permPlayer = sender instanceof Player ? (Player) sender : null;
        if (!plugin.getRangeManager().isValidRange(range, permPlayer)) {
            // Allow admins to bypass limits
            if (permPlayer == null || !permPlayer.hasPermission("locbarrange.bypass.max") && !permPlayer.hasPermission("locbarrange.bypass.min")) {
                sender.sendMessage(plugin.getConfigManager().getMessage("invalid-range",
                        "%min%", formatNumber(plugin.getConfigManager().getMinRange()),
                        "%max%", formatNumber(plugin.getConfigManager().getMaxRange())));
                return true;
            }
        }

        setRange(target, type, range);
        sender.sendMessage(plugin.getConfigManager().getMessage("range-set-other",
                "%player%", target.getName(),
                "%type%", type,
                "%range%", formatNumber(range)));

        return true;
    }

    private void setRange(Player player, String type, double range) {
        switch (type) {
            case "transmit" -> plugin.getRangeManager().setTransmitRange(player, range);
            case "receive" -> plugin.getRangeManager().setReceiveRange(player, range);
            case "both" -> plugin.getRangeManager().setBothRanges(player, range);
        }
    }

    private void showCurrentRange(CommandSender viewer, Player target) {
        double transmit = plugin.getRangeManager().getTransmitRange(target);
        double receive = plugin.getRangeManager().getReceiveRange(target);

        viewer.sendMessage(plugin.getConfigManager().getMessage("range-current-other",
                "%player%", target.getName(),
                "%transmit%", formatNumber(transmit),
                "%receive%", formatNumber(receive)));
    }

    private void showHelp(CommandSender sender, String label) {
        for (String line : plugin.getConfigManager().getAdminHelpMessages(label)) {
            sender.sendMessage(line);
        }
    }

    private String formatNumber(double number) {
        NumberFormat formatter = NumberFormat.getInstance(Locale.US);
        return formatter.format(number);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // Complete player names
            String partial = args[0].toLowerCase();
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(partial)) {
                    completions.add(player.getName());
                }
            }
            if ("help".startsWith(partial)) {
                completions.add("help");
            }
        } else if (args.length == 2) {
            for (String type : rangeTypes) {
                if (type.startsWith(args[1].toLowerCase())) {
                    completions.add(type);
                }
            }
        } else if (args.length == 3) {
            // Suggest some common range values
            List<String> suggestions = Arrays.asList("0", "100", "500", "1000", "5000", "10000", "60000000");
            for (String suggestion : suggestions) {
                if (suggestion.startsWith(args[2])) {
                    completions.add(suggestion);
                }
            }
        }

        return completions;
    }
}
