package com.xmcraft.helpsignal.commands;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.utils.CooldownManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HelpCommand implements CommandExecutor {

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

        if (!player.hasPermission("helpsignal.use")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }

        CooldownManager cooldownManager = plugin.getCooldownManager();
        if (cooldownManager.isOnCooldown(player, "help")) {
            int remaining = cooldownManager.getRemainingCooldown(player, "help");
            String message = plugin.getConfigManager().getMessage("cooldown-active")
                    .replace("%time%", String.valueOf(remaining));
            player.sendMessage(message);
            return true;
        }

        ConfigManager configManager = plugin.getConfigManager();

        String playerName = player.getName();
        int x = player.getLocation().getBlockX();
        int y = player.getLocation().getBlockY();
        int z = player.getLocation().getBlockZ();

        Component helpMessage = Component.text()
                .append(Component.text("[求救] ", NamedTextColor.RED))
                .append(Component.text(playerName, NamedTextColor.YELLOW))
                .append(Component.text(" 正在请求帮助！位置: ", NamedTextColor.GRAY))
                .append(Component.text(x + ", " + y + " " + z, NamedTextColor.WHITE))
                .append(Component.text(" [点击传送]", NamedTextColor.GREEN, TextDecoration.BOLD))
                .clickEvent(ClickEvent.runCommand("/tpa " + playerName))
                .hoverEvent(HoverEvent.showText(Component.text("点击传送到 " + playerName, NamedTextColor.GREEN)))
                .build();

        Component adminMessage = Component.text()
                .append(Component.text("[管理员求救] ", NamedTextColor.RED))
                .append(Component.text(playerName, NamedTextColor.YELLOW))
                .append(Component.text(" 正在请求帮助！位置: ", NamedTextColor.GRAY))
                .append(Component.text(x + ", " + y + " " + z, NamedTextColor.WHITE))
                .append(Component.text(" [点击传送]", NamedTextColor.GREEN, TextDecoration.BOLD))
                .clickEvent(ClickEvent.runCommand("/tpa " + playerName))
                .hoverEvent(HoverEvent.showText(Component.text("点击传送到 " + playerName, NamedTextColor.GREEN)))
                .build();

        boolean adminOnly = args.length > 0 && args[0].equalsIgnoreCase("admin");

        if (adminOnly) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                if (onlinePlayer.hasPermission("helpsignal.admin")) {
                    onlinePlayer.sendMessage(adminMessage);
                }
            }
        } else if (configManager.isBroadcastToAll()) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                onlinePlayer.sendMessage(helpMessage);
            }
        }

        player.sendMessage(configManager.getMessage("help-sent"));

        cooldownManager.setCooldown(player, "help", configManager.getHelpCooldown());

        return true;
    }
}
