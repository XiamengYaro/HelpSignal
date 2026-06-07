package com.xmcraft.helpsignal;

import com.xmcraft.helpsignal.commands.DieCommand;
import com.xmcraft.helpsignal.commands.HelpCommand;
import com.xmcraft.helpsignal.commands.UnstuckCommand;
import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.downed.DownedManager;
import com.xmcraft.helpsignal.listeners.DamageListener;
import com.xmcraft.helpsignal.listeners.DownedStateListener;
import com.xmcraft.helpsignal.listeners.RescueListener;
import com.xmcraft.helpsignal.utils.CooldownManager;
import org.bukkit.plugin.java.JavaPlugin;

public class HelpSignalPlugin extends JavaPlugin {

    private static HelpSignalPlugin instance;
    private ConfigManager configManager;
    private CooldownManager cooldownManager;
    private DownedManager downedManager;

    @Override
    public void onEnable() {
        instance = this;
        
        saveDefaultConfig();
        
        configManager = new ConfigManager(this);
        cooldownManager = new CooldownManager(this);
        downedManager = new DownedManager(this);
        
        getCommand("sos").setExecutor(new HelpCommand(this));
        getCommand("unstuck").setExecutor(new UnstuckCommand(this));
        getCommand("die").setExecutor(new DieCommand(this, downedManager));
        getCommand("helpreload").setExecutor((sender, command, label, args) -> {
            if (!sender.hasPermission("helpsignal.reload")) {
                sender.sendMessage(configManager.getMessage("no-permission"));
                return true;
            }
            reloadConfig();
            configManager.reload();
            sender.sendMessage("§a配置已重载！");
            return true;
        });
        
        getServer().getPluginManager().registerEvents(new DamageListener(downedManager, configManager), this);
        getServer().getPluginManager().registerEvents(new DownedStateListener(downedManager, configManager), this);
        getServer().getPluginManager().registerEvents(new RescueListener(downedManager), this);
        
        getLogger().info("========================================");
        getLogger().info("  HelpSignal v" + getDescription().getVersion());
        getLogger().info("  由 XMCraft 运营组开发");
        getLogger().info("  HelpSignal 已就绪");
        getLogger().info("========================================");
    }

    @Override
    public void onDisable() {
        if (downedManager != null) {
            downedManager.shutdown();
        }
        getLogger().info("HelpSignal 已卸载，感谢使用！");
    }

    public static HelpSignalPlugin getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public DownedManager getDownedManager() {
        return downedManager;
    }
}
