package com.xmcraft.helpsignal.utils;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final HelpSignalPlugin plugin;
    private final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();

    public CooldownManager(HelpSignalPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isOnCooldown(Player player, String command) {
        if (!plugin.getConfigManager().isCooldownEnabled()) {
            return false;
        }

        UUID uuid = player.getUniqueId();
        Map<String, Long> playerCooldowns = cooldowns.get(uuid);
        if (playerCooldowns == null) {
            return false;
        }

        Long cooldownEnd = playerCooldowns.get(command);
        if (cooldownEnd == null) {
            return false;
        }

        if (System.currentTimeMillis() >= cooldownEnd) {
            playerCooldowns.remove(command);
            if (playerCooldowns.isEmpty()) {
                cooldowns.remove(uuid);
            }
            return false;
        }
        return true;
    }

    public int getRemainingCooldown(Player player, String command) {
        if (!isOnCooldown(player, command)) {
            return 0;
        }

        UUID uuid = player.getUniqueId();
        Map<String, Long> playerCooldowns = cooldowns.get(uuid);
        long cooldownEnd = playerCooldowns.get(command);
        long remainingMillis = Math.max(0L, cooldownEnd - System.currentTimeMillis());
        return (int) Math.ceil(remainingMillis / 1000.0);
    }

    public void setCooldown(Player player, String command, int seconds) {
        if (!plugin.getConfigManager().isCooldownEnabled() || seconds <= 0) {
            return;
        }
        UUID uuid = player.getUniqueId();
        cooldowns.computeIfAbsent(uuid, ignored -> new HashMap<>())
                .put(command, System.currentTimeMillis() + (seconds * 1000L));
    }

    public void removeCooldown(Player player, String command) {
        UUID uuid = player.getUniqueId();
        if (cooldowns.containsKey(uuid)) {
            cooldowns.get(uuid).remove(command);
        }
    }

    public void clearCooldowns(Player player) {
        cooldowns.remove(player.getUniqueId());
    }
}
