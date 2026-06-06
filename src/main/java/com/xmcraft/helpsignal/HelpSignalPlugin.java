package com.xmcraft.helpsignal;

import com.xmcraft.helpsignal.commands.HelpCommand;
import com.xmcraft.helpsignal.commands.UnstuckCommand;
import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.utils.CooldownManager;
import org.bukkit.plugin.java.JavaPlugin;

public class HelpSignalPlugin extends JavaPlugin {

    private static HelpSignalPlugin instance;
    private ConfigManager configManager;
    private CooldownManager cooldownManager;

    @Override
    public void onEnable() {
        instance = this;
        
        saveDefaultConfig();
        
        configManager = new ConfigManager(this);
        cooldownManager = new CooldownManager(this);
        
        getCommand("sos").setExecutor(new HelpCommand(this));
        getCommand("unstuck").setExecutor(new UnstuckCommand(this));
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
        
        getLogger().info("========================================");
        getLogger().info("  HelpSignal v" + getDescription().getVersion());
        getLogger().info("  由 XMCraft 运营组开发");
        getLogger().info("  HelpSignal 已就绪");
        getLogger().info("========================================");
    }

    @Override
    public void onDisable() {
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
}
