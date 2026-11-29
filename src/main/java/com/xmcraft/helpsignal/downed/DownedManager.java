package com.xmcraft.helpsignal.downed;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.utils.GSitHelper;
import com.xmcraft.helpsignal.utils.TextUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class DownedManager {

    private static final Title.Times DOWNED_TITLE_TIMES = Title.Times.times(
            Duration.ofMillis(400),
            Duration.ofSeconds(3),
            Duration.ofMillis(500)
    );

    private final HelpSignalPlugin plugin;
    private final ConfigManager configManager;
    private final Map<UUID, DownedPlayer> downedPlayers = new HashMap<>();
    private final Map<UUID, BukkitTask> countdownTasks = new HashMap<>();
    private final Map<UUID, BukkitTask> rescueTasks = new HashMap<>();
    private final File dataFile;

    public DownedManager(HelpSignalPlugin plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.dataFile = new File(plugin.getDataFolder(), "downed.yml");
        loadDownedData();
    }

    public boolean isDowned(Player player) {
        return isDowned(player.getUniqueId());
    }

    public boolean isDowned(UUID uuid) {
        return downedPlayers.containsKey(uuid);
    }

    public DownedPlayer getDownedPlayer(UUID uuid) {
        return downedPlayers.get(uuid);
    }

    public boolean canBecomeDowned(Player player, EntityDamageEvent.DamageCause cause) {
        if (!configManager.isDownedEnabled()
                || !isWorldEnabled(player)
                || player.isDead()
                || isDowned(player)
                || player.hasPermission("helpsignal.downed.bypass")
                || !player.hasPermission("helpsignal.downed.use")) {
            return false;
        }

        if (cause != null && configManager.getDownedIgnoredDamageCauses().contains(cause.name())) {
            return false;
        }
        return true;
    }

    public boolean triggerDowned(Player player) {
        return triggerDowned(player, null);
    }

    public boolean triggerDowned(Player player, EntityDamageEvent.DamageCause cause) {
        if (!canBecomeDowned(player, cause)) {
            return false;
        }
        beginDowned(player, configManager.getDownedDeathCountdown(), false);
        return true;
    }

    public void restoreDowned(Player player, int remainingSeconds) {
        if (!player.isOnline() || isDowned(player) || remainingSeconds <= 0) {
            return;
        }
        if (!configManager.isDownedEnabled()
                || !isWorldEnabled(player)
                || player.hasPermission("helpsignal.downed.bypass")
                || !player.hasPermission("helpsignal.downed.use")) {
            removeDownedData(player.getUniqueId());
            return;
        }
        beginDowned(player, remainingSeconds, true);
    }

    private void beginDowned(Player player, int remainingSeconds, boolean restored) {
        int safeRemaining = Math.max(1, remainingSeconds);
        DownedPlayer data = new DownedPlayer(player.getUniqueId(), safeRemaining);
        downedPlayers.put(player.getUniqueId(), data);
        saveDownedData(player.getUniqueId(), safeRemaining);

        double maxHealth = getMaxHealth(player);
        double downedHealth = Math.max(
                1.0,
                maxHealth * configManager.getDownedInitialHealthRatio()
        );
        player.setHealth(Math.min(downedHealth, maxHealth));
        player.setWalkSpeed(0f);
        player.setFireTicks(0);
        player.setFallDistance(0f);
        player.setRemainingAir(player.getMaximumAir());
        player.setFoodLevel(Math.max(player.getFoodLevel(), 6));
        player.setVelocity(new Vector(0, 0, 0));

        player.sendMessage(configManager.getMessage(restored ? "downed-restored" : "downed-triggered"));
        player.showTitle(Title.title(
                component("downed-title"),
                component(
                        restored ? "downed-restored-subtitle" : "downed-subtitle",
                        "%time%", String.valueOf(safeRemaining)
                ),
                DOWNED_TITLE_TIMES
        ));

        broadcast("downed-broadcast", "%player%", player.getName());
        GSitHelper.layDown(player);
        startCountdown(player);
    }

    private void startCountdown(Player player) {
        UUID uuid = player.getUniqueId();
        cancelCountdown(uuid);

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                DownedPlayer data = downedPlayers.get(uuid);
                if (data == null) {
                    cancelCountdown(uuid);
                    cancel();
                    return;
                }

                Player onlinePlayer = Bukkit.getPlayer(uuid);
                if (onlinePlayer == null || !onlinePlayer.isOnline()) {
                    saveDownedData(uuid, data.getRemainingSeconds());
                    detachForOffline(uuid);
                    cancel();
                    return;
                }

                data.tick();
                int remaining = data.getRemainingSeconds();
                if (data.isRescuing()) {
                    onlinePlayer.sendActionBar(component(
                            "downed-rescue-target-progress",
                            "%time%", String.valueOf(remaining)
                    ));
                } else {
                    onlinePlayer.sendActionBar(component(
                            "downed-countdown",
                            "%time%", String.valueOf(remaining)
                    ));
                }

                if (data.isExpired()) {
                    killFromTimeout(onlinePlayer);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);

        countdownTasks.put(uuid, task);
    }

    public boolean startRescue(Player rescuer, Player target) {
        if (rescuer.equals(target) || !isDowned(target) || isDowned(rescuer)) {
            return false;
        }
        if (!rescuer.hasPermission("helpsignal.rescue")) {
            rescuer.sendMessage(configManager.getMessage("downed-rescue-no-permission"));
            return false;
        }
        if (!isWithinRescueDistance(rescuer, target)) {
            rescuer.sendMessage(configManager.getMessage("downed-rescue-too-far"));
            return false;
        }

        DownedPlayer data = downedPlayers.get(target.getUniqueId());
        if (data == null) {
            return false;
        }
        if (data.isRescuing()) {
            rescuer.sendMessage(configManager.getMessage("downed-rescue-busy"));
            return false;
        }

        data.setRescuing(true);
        data.setRescuer(rescuer.getUniqueId());

        rescuer.sendActionBar(component(
                "downed-rescue-progress",
                "%target%", target.getName(),
                "%time%", String.valueOf(configManager.getDownedRescueTime())
        ));
        target.sendMessage(message(
                "downed-rescue-start",
                "%rescuer%", rescuer.getName()
        ));

        startRescueTask(rescuer, target);
        return true;
    }

    private void startRescueTask(Player rescuer, Player target) {
        UUID targetId = target.getUniqueId();
        UUID rescuerId = rescuer.getUniqueId();
        cancelRescueTask(targetId);

        int requiredTicks = Math.max(1, configManager.getDownedRescueTime() * 20);
        BukkitTask task = new BukkitRunnable() {
            private int ticks;

            @Override
            public void run() {
                DownedPlayer data = downedPlayers.get(targetId);
                Player currentTarget = Bukkit.getPlayer(targetId);
                Player currentRescuer = Bukkit.getPlayer(rescuerId);

                if (data == null) {
                    cancelRescueTask(targetId);
                    cancel();
                    return;
                }
                if (currentTarget == null || !currentTarget.isOnline()
                        || currentRescuer == null || !currentRescuer.isOnline()) {
                    cancelRescueInternal(targetId, "downed-rescue-cancelled", true);
                    cancel();
                    return;
                }
                if (!data.isRescuing() || !rescuerId.equals(data.getRescuer())) {
                    cancelRescueTask(targetId);
                    cancel();
                    return;
                }
                if (isDowned(currentRescuer)) {
                    cancelRescueInternal(targetId, "downed-rescue-cancelled", true);
                    cancel();
                    return;
                }
                if (!isWithinRescueDistance(currentRescuer, currentTarget)) {
                    cancelRescueInternal(targetId, "downed-rescue-too-far", true);
                    cancel();
                    return;
                }
                if (!currentRescuer.hasPermission("helpsignal.rescue")) {
                    cancelRescueInternal(targetId, "downed-rescue-no-permission", true);
                    cancel();
                    return;
                }

                ticks++;
                int remainingSeconds = (int) Math.ceil(
                        Math.max(0, requiredTicks - ticks) / 20.0
                );
                currentRescuer.sendActionBar(component(
                        "downed-rescue-progress",
                        "%target%", currentTarget.getName(),
                        "%time%", String.valueOf(remainingSeconds)
                ));
                currentTarget.sendActionBar(component(
                        "downed-rescue-target-progress",
                        "%time%", String.valueOf(remainingSeconds)
                ));

                if (ticks >= requiredTicks) {
                    revivePlayer(currentTarget, currentRescuer);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        rescueTasks.put(targetId, task);
    }

    public void cancelRescue(Player target) {
        cancelRescueInternal(target.getUniqueId(), "downed-rescue-cancelled", true);
    }

    private void cancelRescueInternal(UUID targetId, String messageKey, boolean notify) {
        DownedPlayer data = downedPlayers.get(targetId);
        if (data == null) {
            cancelRescueTask(targetId);
            return;
        }

        UUID rescuerId = data.getRescuer();
        data.setRescuing(false);
        data.setRescuer(null);
        cancelRescueTask(targetId);

        if (!notify) {
            return;
        }

        Player target = Bukkit.getPlayer(targetId);
        if (target != null && target.isOnline()) {
            target.sendActionBar(component("downed-rescue-cancelled"));
        }
        if (rescuerId != null) {
            Player rescuer = Bukkit.getPlayer(rescuerId);
            if (rescuer != null && rescuer.isOnline()) {
                rescuer.sendActionBar(component(messageKey));
            }
        }
    }

    private void revivePlayer(Player target, Player rescuer) {
        GSitHelper.standUp(target);
        restoreSpeed(target);

        double maxHealth = getMaxHealth(target);
        double restoreHealth = Math.max(
                maxHealth * configManager.getDownedReviveHealthRatio(),
                configManager.getDownedReviveHealthMin()
        );
        target.setHealth(Math.min(restoreHealth, maxHealth));

        removeDowned(target.getUniqueId());
        target.sendMessage(message("downed-rescued", "%rescuer%", rescuer.getName()));
        target.showTitle(Title.title(
                component("downed-revived-title"),
                Component.empty(),
                DOWNED_TITLE_TIMES
        ));
        rescuer.sendMessage(message("downed-rescue-success", "%target%", target.getName()));
        broadcast(
                "downed-rescued-broadcast",
                "%player%", target.getName(),
                "%rescuer%", rescuer.getName()
        );
    }

    private void killFromTimeout(Player player) {
        finishDowned(player, "downed-no-rescue");
    }

    public void forceKill(Player player) {
        if (isDowned(player)) {
            finishDowned(player, "downed-killed");
        }
    }

    private void finishDowned(Player player, String messageKey) {
        GSitHelper.standUp(player);
        restoreSpeed(player);
        removeDowned(player.getUniqueId());
        player.sendMessage(configManager.getMessage(messageKey));
        broadcast("downed-death-broadcast", "%player%", player.getName());
        player.setHealth(0);
    }

    public void handleExternalDeath(Player player) {
        GSitHelper.standUp(player);
        restoreSpeed(player);
        removeDowned(player.getUniqueId());
    }

    public void handleRespawn(Player player) {
        restoreSpeed(player);
    }

    public void handleQuit(Player player) {
        UUID uuid = player.getUniqueId();
        DownedPlayer data = downedPlayers.get(uuid);
        if (data == null) {
            return;
        }

        saveDownedData(uuid, data.getRemainingSeconds());
        GSitHelper.standUp(player);
        restoreSpeed(player);
        detachForOffline(uuid);
    }

    private void detachForOffline(UUID uuid) {
        downedPlayers.remove(uuid);
        cancelCountdown(uuid);
        cancelRescueTask(uuid);
    }

    private void removeDowned(UUID uuid) {
        downedPlayers.remove(uuid);
        cancelCountdown(uuid);
        cancelRescueTask(uuid);
        removeDownedData(uuid);
    }

    private void cancelCountdown(UUID uuid) {
        BukkitTask task = countdownTasks.remove(uuid);
        if (task != null) {
            task.cancel();
        }
    }

    private void cancelRescueTask(UUID uuid) {
        BukkitTask task = rescueTasks.remove(uuid);
        if (task != null) {
            task.cancel();
        }
    }

    private boolean isWithinRescueDistance(Player rescuer, Player target) {
        if (!rescuer.getWorld().equals(target.getWorld())) {
            return false;
        }
        if (configManager.isRescueLineOfSightRequired() && !rescuer.hasLineOfSight(target)) {
            return false;
        }
        double distance = configManager.getDownedRescueDistance();
        return rescuer.getLocation().distanceSquared(target.getLocation()) <= distance * distance;
    }

    public boolean isWorldEnabled(Player player) {
        java.util.List<String> worlds = configManager.getDownedEnabledWorlds();
        return worlds.isEmpty() || worlds.contains(player.getWorld().getName());
    }

    public void reload() {
        for (UUID uuid : new HashSet<>(downedPlayers.keySet())) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null
                    && player.isOnline()
                    && configManager.isDownedEnabled()
                    && isWorldEnabled(player)) {
                continue;
            }
            if (player == null || !player.isOnline()) {
                if (!configManager.isDownedEnabled()) {
                    removeDownedData(uuid);
                    detachForOffline(uuid);
                }
                continue;
            }
            GSitHelper.standUp(player);
            restoreSpeed(player);
            player.setHealth(Math.min(getMaxHealth(player), configManager.getDownedReviveHealthMin()));
            player.sendMessage(configManager.getMessage("downed-disabled-revive"));
            removeDowned(uuid);
        }
    }

    public void shutdown() {
        for (Map.Entry<UUID, DownedPlayer> entry : downedPlayers.entrySet()) {
            saveDownedData(entry.getKey(), entry.getValue().getRemainingSeconds());
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player != null && player.isOnline()) {
                GSitHelper.standUp(player);
                restoreSpeed(player);
            }
        }
        for (BukkitTask task : new HashSet<>(countdownTasks.values())) {
            task.cancel();
        }
        for (BukkitTask task : new HashSet<>(rescueTasks.values())) {
            task.cancel();
        }
        downedPlayers.clear();
        countdownTasks.clear();
        rescueTasks.clear();
    }

    public int getActiveCount() {
        return downedPlayers.size();
    }

    @SuppressWarnings("deprecation")
    private double getMaxHealth(Player player) {
        return Math.max(1.0, player.getMaxHealth());
    }

    private void restoreSpeed(Player player) {
        player.setWalkSpeed(0.2f);
    }

    private String message(String key, String... replacements) {
        String value = configManager.getRawMessage(key);
        for (int index = 0; index + 1 < replacements.length; index += 2) {
            value = value.replace(replacements[index], replacements[index + 1]);
        }
        return TextUtil.colorize(value);
    }

    private Component component(String key, String... replacements) {
        String value = configManager.getRawMessage(key);
        for (int index = 0; index + 1 < replacements.length; index += 2) {
            value = value.replace(replacements[index], replacements[index + 1]);
        }
        return TextUtil.fromConfig(value);
    }

    private void broadcast(String key, String... replacements) {
        plugin.getServer().broadcast(component(key, replacements));
    }

    // --- persistence ---

    private void saveDownedData(UUID uuid, int remainingSeconds) {
        YamlConfiguration config = loadData();
        config.set(uuid.toString(), Math.max(0, remainingSeconds));
        saveData(config);
    }

    private void removeDownedData(UUID uuid) {
        if (!dataFile.exists()) {
            return;
        }
        YamlConfiguration config = loadData();
        config.set(uuid.toString(), null);
        saveData(config);
    }

    public int loadDownedSeconds(UUID uuid) {
        if (!dataFile.exists()) {
            return -1;
        }
        YamlConfiguration config = loadData();
        int remaining = config.getInt(uuid.toString(), -1);
        if (remaining <= 0) {
            if (config.contains(uuid.toString())) {
                removeDownedData(uuid);
            }
            return -1;
        }
        return remaining;
    }

    private void loadDownedData() {
        if (!dataFile.exists()) {
            return;
        }

        YamlConfiguration config = loadData();
        Map<UUID, Integer> pending = new HashMap<>();
        for (String key : config.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException ignored) {
                config.set(key, null);
                continue;
            }

            int remaining = config.getInt(key, -1);
            if (remaining <= 0) {
                config.set(key, null);
                continue;
            }
            pending.put(uuid, remaining);
        }
        saveData(config);

        for (Map.Entry<UUID, Integer> entry : pending.entrySet()) {
            UUID uuid = entry.getKey();
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                restoreDowned(player, entry.getValue());
            }
        }
    }

    private YamlConfiguration loadData() {
        YamlConfiguration config = new YamlConfiguration();
        if (!dataFile.exists()) {
            return config;
        }
        try {
            config.load(dataFile);
        } catch (IOException | InvalidConfigurationException exception) {
            plugin.getLogger().warning("无法读取倒地数据: " + exception.getMessage());
        }
        return config;
    }

    private void saveData(YamlConfiguration config) {
        File parent = dataFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            plugin.getLogger().warning("无法创建插件数据目录: " + parent.getAbsolutePath());
            return;
        }

        Path target = dataFile.toPath();
        Path temporary = target.resolveSibling(dataFile.getName() + ".tmp");
        try {
            config.save(temporary.toFile());
            try {
                Files.move(
                        temporary,
                        target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            plugin.getLogger().warning("无法保存倒地数据: " + exception.getMessage());
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException ignored) {
                // Best-effort cleanup only.
            }
        }
    }
}
