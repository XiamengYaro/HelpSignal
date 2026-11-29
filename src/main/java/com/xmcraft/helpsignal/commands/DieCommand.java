package com.xmcraft.helpsignal.commands;

import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.downed.DownedManager;
import com.xmcraft.helpsignal.HelpSignalPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DieCommand implements CommandExecutor {

    private final ConfigManager configManager;
    private final DownedManager downedManager;

    public DieCommand(HelpSignalPlugin plugin, DownedManager downedManager) {
        this.configManager = plugin.getConfigManager();
        this.downedManager = downedManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(configManager.getMessage("player-only"));
            return true;
        }

        if (!downedManager.isDowned(player)) {
            player.sendMessage(configManager.getMessage("not-downed"));
            return true;
        }

        downedManager.forceKill(player);
        return true;
    }
}
