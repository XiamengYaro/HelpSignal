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
        this.safetyUtil = plugin.getSafetyUtil();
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

        ConfigManager configManager = plugin.getConfigManager();
        if (plugin.getDownedManager().isDowned(player)) {
            player.sendMessage(configManager.getMessage("unstuck-downed"));
            return true;
        }

        CooldownManager cooldownManager = plugin.getCooldownManager();
        if (cooldownManager.isOnCooldown(player, "unstuck")) {
            int remaining = cooldownManager.getRemainingCooldown(player, "unstuck");
            String message = configManager.getMessage("cooldown-active")
                    .replace("%time%", String.valueOf(remaining));
            player.sendMessage(message);
            return true;
        }

        SafetyUtil.Result result = safetyUtil.findSafeLocation(player.getLocation());
        if (result.outcome() == SafetyUtil.Outcome.FAILED || result.location() == null) {
            player.sendMessage(configManager.getMessage("unstuck-no-safe-location"));
            return true;
        }

        Location safeLocation = result.location();
        player.leaveVehicle();
        if (!player.teleport(safeLocation)) {
            player.sendMessage(configManager.getMessage("unstuck-teleport-failed"));
            return true;
        }

        switch (result.outcome()) {
            case SAFE -> player.sendMessage(configManager.getMessage("unstuck-success"));
            case FAR_SAFE -> player.sendMessage(configManager.getMessage("unstuck-far-success"));
            case SPAWN -> player.sendMessage(configManager.getMessage("unstuck-failed"));
            case FAILED -> {
                return true;
            }
        }

        cooldownManager.setCooldown(player, "unstuck", configManager.getUnstuckCooldown());

        return true;
    }
}
