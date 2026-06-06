package com.xmcraft.helpsignal.commands;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.utils.CooldownManager;
import com.xmcraft.helpsignal.utils.SafetyUtil;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class UnstuckCommand implements CommandExecutor {

    private final HelpSignalPlugin plugin;
    private final SafetyUtil safetyUtil;

    public UnstuckCommand(HelpSignalPlugin plugin) {
        this.plugin = plugin;
        this.safetyUtil = new SafetyUtil(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getConfigManager().getMessage("player-only"));
            return true;
        }

        if (!player.hasPermission("helpsignal.unstuck")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }

        CooldownManager cooldownManager = plugin.getCooldownManager();
        if (cooldownManager.isOnCooldown(player, "unstuck")) {
            int remaining = cooldownManager.getRemainingCooldown(player, "unstuck");
            String message = plugin.getConfigManager().getMessage("cooldown-active")
                    .replace("%time%", String.valueOf(remaining));
            player.sendMessage(message);
            return true;
        }

        ConfigManager configManager = plugin.getConfigManager();

        Location originalLocation = player.getLocation().clone();

        Location safeLocation = safetyUtil.findSafeLocation(player.getLocation());

        boolean foundSafe = !safeLocation.equals(player.getWorld().getSpawnLocation());

        player.teleport(safeLocation);

        if (foundSafe) {
            player.sendMessage(configManager.getMessage("unstuck-success"));
        } else {
            player.sendMessage(configManager.getMessage("unstuck-failed"));
        }

        cooldownManager.setCooldown(player, "unstuck", configManager.getUnstuckCooldown());

        return true;
    }
}
