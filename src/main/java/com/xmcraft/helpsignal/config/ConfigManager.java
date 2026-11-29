package com.xmcraft.helpsignal.config;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import com.xmcraft.helpsignal.utils.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ConfigManager {

    private static final int MAX_SEARCH_RADIUS = 32;

    private final HelpSignalPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(HelpSignalPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        this.config = plugin.getConfig();
        try (InputStream stream = plugin.getResource("config.yml")) {
            if (stream != null) {
                YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(stream, StandardCharsets.UTF_8)
                );
                this.config.setDefaults(defaults);
                for (String key : defaults.getKeys(true)) {
                    if (!defaults.isConfigurationSection(key) && !this.config.isSet(key)) {
                        this.config.set(key, defaults.get(key));
                    }
                }
            }
        } catch (IOException exception) {
            plugin.getLogger().warning("无法读取内置默认配置: " + exception.getMessage());
        }
    }

    public String getMessage(String path) {
        return TextUtil.colorize(getRawMessage(path));
    }

    public Component getMessageComponent(String path) {
        return TextUtil.fromConfig(getRawMessage(path));
    }

    public String getRawMessage(String path) {
        return config.getString("messages." + path, "&c消息未找到: " + path);
    }

    public String getHelpFormat() {
        return config.getString(
                "help.format",
                "&c[求救] &e%player% &7正在请求帮助！位置: &f%x%, %y%, %z%"
        );
    }

    public String getHelpAdminFormat() {
        return config.getString(
                "help.admin-format",
                "&c[管理员求救] &e%player% &7正在请求帮助！位置: &f%x%, %y%, %z%"
        );
    }

    public boolean isBroadcastToAll() {
        return config.getBoolean("help.broadcast-to-all", true);
    }

    public boolean isAllowCustomHelpMessage() {
        return config.getBoolean("help.allow-custom-message", true);
    }

    public int getHelpMaxMessageLength() {
        return boundedInt("help.max-message-length", 120, 0, 256);
    }

    public String getHelpClickCommand() {
        return config.getString("help.click-command", "tpa %player%");
    }

    public int getSearchRadius() {
        return boundedInt("unstuck.search-radius", 5, 0, MAX_SEARCH_RADIUS);
    }

    public int getMaxSearchRadius() {
        return boundedInt(
                "unstuck.max-search-radius",
                Math.max(10, getSearchRadius()),
                getSearchRadius(),
                MAX_SEARCH_RADIUS
        );
    }

    public boolean isFallbackToSpawn() {
        return config.getBoolean("unstuck.fallback-to-spawn", true);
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
        return boundedInt("cooldown.help-cooldown", 60, 0, 86400);
    }

    public int getUnstuckCooldown() {
        return boundedInt("cooldown.unstuck-cooldown", 300, 0, 86400);
    }

    // Downed system config

    public boolean isDownedEnabled() {
        return config.getBoolean("downed.enabled", true);
    }

    public int getDownedDeathCountdown() {
        return boundedInt("downed.death-countdown", 30, 1, 3600);
    }

    public int getDownedRescueTime() {
        return boundedInt("downed.rescue-time", 5, 0, 60);
    }

    public double getDownedInitialHealthRatio() {
        return boundedDouble("downed.initial-health-ratio", 0.5, 0.1, 1.0);
    }

    public double getDownedReviveHealthRatio() {
        return boundedDouble("downed.revive-health-ratio", 0.5, 0.1, 1.0);
    }

    public double getDownedReviveHealthMin() {
        return boundedDouble("downed.revive-health-min", 4, 1, 100);
    }

    public Set<String> getDownedAllowedDamageTypes() {
        return config.getStringList("downed.allowed-damage-types").stream()
                .map(value -> value.trim().toUpperCase(Locale.ROOT))
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toSet());
    }

    public Set<String> getDownedIgnoredDamageCauses() {
        return config.getStringList("downed.ignored-damage-causes").stream()
                .map(value -> value.trim().toUpperCase(Locale.ROOT))
                .filter(value -> !value.isEmpty())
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

    public double getDownedRescueDistance() {
        return boundedDouble("downed.rescue-distance", 3.0, 1.0, 16.0);
    }

    public boolean isRescueLineOfSightRequired() {
        return config.getBoolean("downed.require-line-of-sight", true);
    }

    public boolean isDownedTeleportBlocked() {
        return config.getBoolean("downed.cancel-teleports", true);
    }

    private int boundedInt(String path, int fallback, int min, int max) {
        int value = config.getInt(path, fallback);
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    private double boundedDouble(String path, double fallback, double min, double max) {
        double value = config.getDouble(path, fallback);
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }
}
