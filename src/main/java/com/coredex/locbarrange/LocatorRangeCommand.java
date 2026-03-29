package com.coredex.locbarrange;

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

public class LocatorRangeCommand implements CommandExecutor, TabCompleter {

    private final LocBarRange plugin;
    private final List<String> rangeTypes = Arrays.asList("transmit", "receive", "both");

    public LocatorRangeCommand(LocBarRange plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getConfigManager().getMessage("console-only-admin"));
            return true;
        }

        if (!player.hasPermission("locbarrange.use")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }

        // No args - show current range and usage info
        if (args.length == 0) {
            showCurrentRange(player, player);
            showUsageInfo(player, label);
            return true;
        }

        // Help command
        if (args[0].equalsIgnoreCase("help") || args[0].equalsIgnoreCase("?")) {
            showHelp(player, label);
            return true;
        }

        // One arg - invalid usage (unless it's help)
        if (args.length < 2) {
            player.sendMessage(plugin.getConfigManager().getMessage("usage", "%usage%", "/" + label + " <transmit|receive|both> <range>"));
            return true;
        }

        String type = args[0].toLowerCase();
        if (!rangeTypes.contains(type)) {
            player.sendMessage(plugin.getConfigManager().getMessage("invalid-type"));
            return true;
        }

        double range;
        try {
            range = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage(plugin.getConfigManager().getMessage("invalid-range",
                    "%min%", formatNumber(plugin.getConfigManager().getMinRange()),
                    "%max%", formatNumber(plugin.getConfigManager().getMaxRange())));
            return true;
        }

        if (!plugin.getRangeManager().isValidRange(range, player)) {
            player.sendMessage(plugin.getConfigManager().getMessage("invalid-range",
                    "%min%", formatNumber(plugin.getConfigManager().getMinRange()),
                    "%max%", formatNumber(plugin.getConfigManager().getMaxRange())));
            return true;
        }

        setRange(player, type, range);
        player.sendMessage(plugin.getConfigManager().getMessage("range-set",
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

    private void showCurrentRange(Player viewer, Player target) {
        double transmit = plugin.getRangeManager().getTransmitRange(target);
        double receive = plugin.getRangeManager().getReceiveRange(target);

        if (viewer.equals(target)) {
            viewer.sendMessage(plugin.getConfigManager().getMessage("range-current",
                    "%transmit%", formatNumber(transmit),
                    "%receive%", formatNumber(receive)));
        } else {
            viewer.sendMessage(plugin.getConfigManager().getMessage("range-current-other",
                    "%player%", target.getName(),
                    "%transmit%", formatNumber(transmit),
                    "%receive%", formatNumber(receive)));
        }
    }

    private void showUsageInfo(Player player, String label) {
        player.sendMessage(plugin.getConfigManager().getMessage("usage-info", "%label%", label));
    }

    private void showHelp(Player player, String label) {
        showCurrentRange(player, player);
        player.sendMessage("");
        for (String line : plugin.getConfigManager().getHelpMessages(label)) {
            player.sendMessage(line);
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
            for (String type : rangeTypes) {
                if (type.startsWith(args[0].toLowerCase())) {
                    completions.add(type);
                }
            }
            if ("help".startsWith(args[0].toLowerCase())) {
                completions.add("help");
            }
        } else if (args.length == 2) {
            // Suggest some common range values
            List<String> suggestions = Arrays.asList("0", "100", "500", "1000", "5000", "10000", "60000000");
            for (String suggestion : suggestions) {
                if (suggestion.startsWith(args[1])) {
                    completions.add(suggestion);
                }
            }
        }

        return completions;
    }
}
