package com.xmcraft.helpsignal.commands;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.downed.DownedManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DieCommand implements CommandExecutor {

    private final HelpSignalPlugin plugin;
    private final ConfigManager configManager;
    private final DownedManager downedManager;

    public DieCommand(HelpSignalPlugin plugin, DownedManager downedManager) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.downedManager = downedManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(configManager.getMessage("player-only"));
            return true;
        }

        Player player = (Player) sender;

        if (!downedManager.isDowned(player)) {
            player.sendMessage("§c你当前没有处于倒地状态");
            return true;
        }

        downedManager.forceKill(player);
        return true;
    }
}
