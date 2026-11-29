package com.xmcraft.helpsignal.commands;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.utils.CooldownManager;
import com.xmcraft.helpsignal.utils.TextUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class HelpCommand implements TabExecutor {

    private final HelpSignalPlugin plugin;

    public HelpCommand(HelpSignalPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getConfigManager().getMessage("player-only"));
            return true;
        }

        ConfigManager configManager = plugin.getConfigManager();
        if (!player.hasPermission("helpsignal.use")) {
            player.sendMessage(configManager.getMessage("no-permission"));
            return true;
        }

        CooldownManager cooldownManager = plugin.getCooldownManager();
        if (cooldownManager.isOnCooldown(player, "help")) {
            int remaining = cooldownManager.getRemainingCooldown(player, "help");
            player.sendMessage(configManager.getMessage("cooldown-active")
                    .replace("%time%", String.valueOf(remaining)));
            return true;
        }

        boolean adminOnly = args.length > 0 && args[0].equalsIgnoreCase("admin");
        int detailStart = adminOnly ? 1 : 0;
        String details = sanitizeDetails(args, detailStart, configManager);
        if (!configManager.isAllowCustomHelpMessage()
                && args.length > detailStart) {
            player.sendMessage(configManager.getMessage("help-custom-disabled"));
            return true;
        }

        Set<Player> recipients = new LinkedHashSet<>();
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (adminOnly || !configManager.isBroadcastToAll()) {
                if (onlinePlayer.hasPermission("helpsignal.admin")) {
                    recipients.add(onlinePlayer);
                }
            } else {
                recipients.add(onlinePlayer);
            }
        }

        if (recipients.isEmpty()) {
            player.sendMessage(configManager.getMessage("help-no-recipients"));
            return true;
        }

        String format = adminOnly || !configManager.isBroadcastToAll()
                ? configManager.getHelpAdminFormat()
                : configManager.getHelpFormat();
        Component message = buildMessage(format, player, details);

        for (Player recipient : recipients) {
            recipient.sendMessage(message);
        }
        Bukkit.getConsoleSender().sendMessage(message);
        player.sendMessage(configManager.getMessage("help-sent"));
        cooldownManager.setCooldown(player, "help", configManager.getHelpCooldown());
        return true;
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {
        if (args.length != 1 || !sender.hasPermission("helpsignal.use")) {
            return List.of();
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> suggestions = new ArrayList<>();
        if ("admin".startsWith(prefix)) {
            suggestions.add("admin");
        }
        return suggestions;
    }

    private Component buildMessage(String format, Player player, String details) {
        boolean formatIncludesDetails = format.contains("%message%");
        String rendered = format
                .replace("%player%", player.getName())
                .replace("%world%", player.getWorld().getName())
                .replace("%x%", String.valueOf(player.getLocation().getBlockX()))
                .replace("%y%", String.valueOf(player.getLocation().getBlockY()))
                .replace("%z%", String.valueOf(player.getLocation().getBlockZ()))
                .replace("%message%", details);

        Component result = TextUtil.fromConfig(rendered);
        if (!details.isEmpty() && !formatIncludesDetails) {
            result = result
                    .append(Component.text(" "))
                    .append(Component.text(details, NamedTextColor.GRAY));
        }
        return appendTeleportAction(result, player);
    }

    private Component appendTeleportAction(Component message, Player player) {
        ConfigManager configManager = plugin.getConfigManager();
        String configuredCommand = configManager.getHelpClickCommand().trim();
        if (configuredCommand.isEmpty() || configuredCommand.equalsIgnoreCase("none")) {
            return message;
        }

        String command = configuredCommand.replace("%player%", player.getName());
        if (!command.startsWith("/")) {
            command = "/" + command;
        }

        Component click = TextUtil.fromConfig(configManager.getRawMessage("help-click"))
                .clickEvent(ClickEvent.runCommand(command))
                .hoverEvent(HoverEvent.showText(TextUtil.fromConfig(
                        configManager.getRawMessage("help-click-hover")
                                .replace("%player%", player.getName())
                )));

        return message
                .append(Component.text(" "))
                .append(click);
    }

    private String sanitizeDetails(String[] args, int start, ConfigManager configManager) {
        if (start >= args.length) {
            return "";
        }

        String details = TextUtil.plainText(String.join(" ", Arrays.copyOfRange(args, start, args.length)))
                .replace('\n', ' ')
                .replace('\r', ' ')
                .replace('§', ' ')
                .trim();
        int maxLength = configManager.getHelpMaxMessageLength();
        if (details.length() > maxLength) {
            details = details.substring(0, maxLength).trim();
        }
        return details;
    }
}
