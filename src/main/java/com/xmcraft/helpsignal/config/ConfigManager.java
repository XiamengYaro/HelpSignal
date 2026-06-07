package com.xmcraft.helpsignal.config;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

import org.bukkit.entity.EntityType;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ConfigManager {

    private final HelpSignalPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(HelpSignalPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    public void reload() {
        this.config = plugin.getConfig();
    }

    public String getMessage(String path) {
        String message = config.getString("messages." + path, "&c消息未找到: " + path);
        return colorize(message);
    }

    public String getHelpFormat() {
        return colorize(config.getString("help.format", "&c[求救] &e%player% &7正在请求帮助！"));
    }

    public String getHelpAdminFormat() {
        return colorize(config.getString("help.admin-format", "&c[管理员求救] &e%player% &7正在请求帮助！"));
    }

    public boolean isBroadcastToAll() {
        return config.getBoolean("help.broadcast-to-all", true);
    }

    public int getSearchRadius() {
        return config.getInt("unstuck.search-radius", 5);
    }

    public int getMaxSearchRadius() {
        return config.getInt("unstuck.max-search-radius", 10);
    }

    public List<String> getSafeBlocks() {
        return config.getStringList("unstuck.safe-blocks");
    }

    public List<String> getUnsafeBlocks() {
        return config.getStringList("unstuck.unsafe-blocks");
    }

    public boolean isCooldownEnabled() {
        return config.getBoolean("cooldown.enabled", true);
    }

    public int getHelpCooldown() {
        return config.getInt("cooldown.help-cooldown", 60);
    }

    public int getUnstuckCooldown() {
        return config.getInt("cooldown.unstuck-cooldown", 300);
    }

    // Downed system config

    public boolean isDownedEnabled() {
        return config.getBoolean("downed.enabled", true);
    }

    public int getDownedDeathCountdown() {
        return config.getInt("downed.death-countdown", 30);
    }

    public int getDownedRescueTime() {
        return config.getInt("downed.rescue-time", 5);
    }

    public double getDownedReviveHealthRatio() {
        return config.getDouble("downed.revive-health-ratio", 0.5);
    }

    public double getDownedReviveHealthMin() {
        return config.getDouble("downed.revive-health-min", 4);
    }

    public Set<EntityType> getAllowedDamageTypes() {
        return config.getStringList("downed.allowed-damage-types").stream()
                .map(s -> {
                    try {
                        return EntityType.valueOf(s.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public List<String> getDownedEnabledWorlds() {
        return config.getStringList("downed.enabled-worlds");
    }

    public boolean isAllowAttackDowned() {
        return config.getBoolean("downed.allow-attack-downed", false);
    }

    public boolean isDownedCanAttack() {
        return config.getBoolean("downed.downed-can-attack", false);
    }

    public boolean isMonstersIgnoreDowned() {
        return config.getBoolean("downed.monsters-ignore-downed", true);
    }

    private String colorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
