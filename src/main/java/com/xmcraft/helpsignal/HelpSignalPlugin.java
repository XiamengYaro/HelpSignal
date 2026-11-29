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
import com.xmcraft.helpsignal.utils.SafetyUtil;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;
import java.util.logging.Level;

public class HelpSignalPlugin extends JavaPlugin {

    private static HelpSignalPlugin instance;
    private ConfigManager configManager;
    private CooldownManager cooldownManager;
    private DownedManager downedManager;
    private SafetyUtil safetyUtil;

    @Override
    public void onEnable() {
        instance = this;
        
        saveDefaultConfig();
        
        configManager = new ConfigManager(this);
        cooldownManager = new CooldownManager(this);
        safetyUtil = new SafetyUtil(this);
        downedManager = new DownedManager(this);

        HelpCommand helpCommand = new HelpCommand(this);
        PluginCommand sosCommand = Objects.requireNonNull(getCommand("sos"));
        sosCommand.setExecutor(helpCommand);
        sosCommand.setTabCompleter(helpCommand);

        Objects.requireNonNull(getCommand("unstuck")).setExecutor(new UnstuckCommand(this));
        Objects.requireNonNull(getCommand("die")).setExecutor(new DieCommand(this, downedManager));
        Objects.requireNonNull(getCommand("helpreload")).setExecutor((sender, command, label, args) -> {
            if (!sender.hasPermission("helpsignal.reload")) {
                sender.sendMessage(configManager.getMessage("no-permission"));
                return true;
            }
            try {
                reloadConfig();
                configManager.reload();
                safetyUtil.reload();
                downedManager.reload();
                sender.sendMessage(configManager.getMessage("reload-success"));
            } catch (RuntimeException exception) {
                getLogger().log(Level.SEVERE, "配置重载失败", exception);
                sender.sendMessage(configManager.getMessage("reload-failed"));
            }
            return true;
        });
        
        getServer().getPluginManager().registerEvents(new DamageListener(downedManager, configManager), this);
        getServer().getPluginManager().registerEvents(
                new DownedStateListener(downedManager, configManager, cooldownManager),
                this
        );
        getServer().getPluginManager().registerEvents(new RescueListener(downedManager), this);
        
        getLogger().info("========================================");
        getLogger().info("  HelpSignal v" + getPluginMeta().getVersion());
        getLogger().info("  由 XMCraft 运营组开发");
        getLogger().info("  HelpSignal 已就绪");
        getLogger().info("========================================");
    }

    @Override
    public void onDisable() {
        if (downedManager != null) {
            downedManager.shutdown();
        }
        instance = null;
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

    public SafetyUtil getSafetyUtil() {
        return safetyUtil;
    }
}
