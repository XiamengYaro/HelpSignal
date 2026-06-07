package com.xmcraft.helpsignal.downed;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.utils.GSitHelper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DownedManager {

    private final HelpSignalPlugin plugin;
    private final ConfigManager configManager;
    private final Map<UUID, DownedPlayer> downedPlayers = new HashMap<>();
    private final File dataFile;

    public DownedManager(HelpSignalPlugin plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.dataFile = new File(plugin.getDataFolder(), "downed.yml");
        loadDownedData();
    }

    public boolean isDowned(Player player) {
        return downedPlayers.containsKey(player.getUniqueId());
    }

    public boolean isDowned(UUID uuid) {
        return downedPlayers.containsKey(uuid);
    }

    public DownedPlayer getDownedPlayer(UUID uuid) {
        return downedPlayers.get(uuid);
    }

    public void triggerDowned(Player player) {
        if (!configManager.isDownedEnabled()) return;
        if (!isWorldEnabled(player)) return;
        if (player.hasPermission("helpsignal.downed.bypass")) return;
        if (isDowned(player)) return;

        double maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        double downedHealth = Math.max(maxHealth * 0.5, configManager.getDownedReviveHealthMin());
        player.setHealth(Math.min(downedHealth, maxHealth));

        int countdown = configManager.getDownedDeathCountdown();
        DownedPlayer data = new DownedPlayer(player.getUniqueId(), countdown);
        downedPlayers.put(player.getUniqueId(), data);

        player.setGameMode(org.bukkit.GameMode.SURVIVAL);
        player.setWalkSpeed(0f);
        player.setFlySpeed(0f);
        player.setFoodLevel(20);
        player.setSaturation(20f);

        player.sendMessage(configManager.getMessage("downed-triggered"));

        player.showTitle(Title.title(
                Component.text("你受了重伤！", NamedTextColor.RED),
                Component.text("等待其他玩家救援...", NamedTextColor.GRAY),
                Title.Times.times(
                        java.time.Duration.ofMillis(500),
                        java.time.Duration.ofSeconds(3),
                        java.time.Duration.ofMillis(500)
                )
        ));

        String broadcast = configManager.getMessage("downed-broadcast")
                .replace("%player%", player.getName());
        Bukkit.broadcastMessage(broadcast);

        GSitHelper.layDown(player);
        startCountdown(player);
    }

    public void restoreDowned(Player player, int remainingSeconds) {
        if (!player.isOnline()) return;
        if (isDowned(player)) return;

        double maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        double downedHealth = Math.max(maxHealth * 0.5, configManager.getDownedReviveHealthMin());
        player.setHealth(Math.min(downedHealth, maxHealth));

        DownedPlayer data = new DownedPlayer(player.getUniqueId(), remainingSeconds);
        downedPlayers.put(player.getUniqueId(), data);

        player.setGameMode(org.bukkit.GameMode.SURVIVAL);
        player.setWalkSpeed(0f);
        player.setFlySpeed(0f);
        player.setFoodLevel(20);
        player.setSaturation(20f);

        player.sendMessage(configManager.getMessage("downed-triggered"));

        player.showTitle(Title.title(
                Component.text("你受了重伤！", NamedTextColor.RED),
                Component.text("倒计时继续: " + remainingSeconds + " 秒", NamedTextColor.GRAY),
                Title.Times.times(
                        java.time.Duration.ofMillis(500),
                        java.time.Duration.ofSeconds(3),
                        java.time.Duration.ofMillis(500)
                )
        ));

        String broadcast = configManager.getMessage("downed-broadcast")
                .replace("%player%", player.getName());
        Bukkit.broadcastMessage(broadcast);

        GSitHelper.layDown(player);
        startCountdown(player);
    }

    private void startCountdown(Player player) {
        UUID uuid = player.getUniqueId();
        DownedPlayer data = downedPlayers.get(uuid);
        if (data == null) return;

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!isDowned(uuid)) {
                    cancel();
                    return;
                }

                Player p = Bukkit.getPlayer(uuid);
                if (p == null || !p.isOnline()) {
                    DownedPlayer dp2 = downedPlayers.get(uuid);
                    if (dp2 != null) {
                        saveDownedData(uuid, dp2.getRemainingSeconds());
                    }
                    cleanupDowned(uuid);
                    cancel();
                    return;
                }

                DownedPlayer dp = downedPlayers.get(uuid);
                if (dp == null) {
                    cancel();
                    return;
                }

                dp.tick();
                int remaining = dp.getRemainingSeconds();

                if (dp.isRescuing()) {
                    p.sendActionBar(Component.text(
                            "正在被救援... 剩余 " + remaining + " 秒",
                            NamedTextColor.GREEN
                    ));
                } else {
                    p.sendActionBar(Component.text(
                            "重伤倒计时: " + remaining + " 秒",
                            NamedTextColor.RED
                    ));
                }

                if (dp.isExpired()) {
                    killPlayer(p);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    public void startRescue(Player rescuer, Player target) {
        DownedPlayer data = downedPlayers.get(target.getUniqueId());
        if (data == null || data.isRescuing()) return;

        data.setRescuing(true);
        data.setRescuer(rescuer.getUniqueId());

        rescuer.sendActionBar(Component.text(
                "正在救援 " + target.getName() + "...",
                NamedTextColor.GREEN
        ));
        target.sendMessage(configManager.getMessage("downed-rescue-start")
                .replace("%rescuer%", rescuer.getName()));

        new BukkitRunnable() {
            int ticks = 0;
            int requiredTicks = configManager.getDownedRescueTime() * 20;

            @Override
            public void run() {
                if (!isDowned(target.getUniqueId()) || !target.isOnline() || !rescuer.isOnline()) {
                    cleanupDowned(target.getUniqueId());
                    cancel();
                    return;
                }

                DownedPlayer dp = downedPlayers.get(target.getUniqueId());
                if (dp == null || !dp.isRescuing() || !dp.getRescuer().equals(rescuer.getUniqueId())) {
                    cancel();
                    return;
                }

                ticks++;
                int remainingTicks = requiredTicks - ticks;
                int remainingSec = (int) Math.ceil(remainingTicks / 20.0);

                rescuer.sendActionBar(Component.text(
                        "正在救援 " + target.getName() + "... " + remainingSec + " 秒",
                        NamedTextColor.GREEN
                ));

                if (ticks >= requiredTicks) {
                    revivePlayer(target, rescuer);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    public void cancelRescue(Player target) {
        DownedPlayer data = downedPlayers.get(target.getUniqueId());
        if (data == null) return;

        UUID rescuerUuid = data.getRescuer();
        data.setRescuing(false);
        data.setRescuer(null);

        if (rescuerUuid != null) {
            Player rescuer = Bukkit.getPlayer(rescuerUuid);
            if (rescuer != null && rescuer.isOnline()) {
                rescuer.sendActionBar(Component.text("救援已取消", NamedTextColor.RED));
            }
        }
    }

    private void revivePlayer(Player target, Player rescuer) {
        GSitHelper.standUp(target);

        double maxHealth = target.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        double restoreHealth = Math.max(
                maxHealth * configManager.getDownedReviveHealthRatio(),
                configManager.getDownedReviveHealthMin()
        );
        target.setHealth(Math.min(restoreHealth, maxHealth));
        target.setWalkSpeed(0.2f);
        target.setFlySpeed(0.1f);

        removeDownedData(target.getUniqueId());
        cleanupDowned(target.getUniqueId());

        target.sendMessage(configManager.getMessage("downed-rescued")
                .replace("%rescuer%", rescuer.getName()));
        target.showTitle(Title.title(
                Component.text("已复活！", NamedTextColor.GREEN),
                Component.empty(),
                Title.Times.times(
                        java.time.Duration.ofMillis(500),
                        java.time.Duration.ofSeconds(2),
                        java.time.Duration.ofMillis(500)
                )
        ));
        rescuer.sendMessage(configManager.getMessage("downed-rescue-success")
                .replace("%target%", target.getName()));

        String broadcast = configManager.getMessage("downed-rescued-broadcast")
                .replace("%player%", target.getName())
                .replace("%rescuer%", rescuer.getName());
        Bukkit.broadcastMessage(broadcast);
    }

    public void killPlayer(Player player) {
        GSitHelper.standUp(player);
        player.setWalkSpeed(0.2f);
        player.setFlySpeed(0.1f);
        removeDownedData(player.getUniqueId());
        cleanupDowned(player.getUniqueId());

        player.sendMessage(configManager.getMessage("downed-death"));

        String broadcast = configManager.getMessage("downed-death-broadcast")
                .replace("%player%", player.getName());
        Bukkit.broadcastMessage(broadcast);

        player.setHealth(0);
    }

    public void forceKill(Player player) {
        if (!isDowned(player)) return;
        GSitHelper.standUp(player);
        player.setWalkSpeed(0.2f);
        player.setFlySpeed(0.1f);
        removeDownedData(player.getUniqueId());
        cleanupDowned(player.getUniqueId());

        player.sendMessage(configManager.getMessage("downed-killed"));

        String broadcast = configManager.getMessage("downed-death-broadcast")
                .replace("%player%", player.getName());
        Bukkit.broadcastMessage(broadcast);

        player.setHealth(0);
    }

    public void handleQuit(Player player) {
        UUID uuid = player.getUniqueId();
        DownedPlayer data = downedPlayers.get(uuid);
        if (data == null) return;

        GSitHelper.standUp(player);
        saveDownedData(uuid, data.getRemainingSeconds());
        cancelTask(uuid);
        downedPlayers.remove(uuid);
    }

    private void cleanupDowned(UUID uuid) {
        downedPlayers.remove(uuid);
        cancelTask(uuid);
    }

    private void cancelTask(UUID uuid) {
        BukkitTask task = countdownTasks.remove(uuid);
        if (task != null) {
            task.cancel();
        }
    }

    private final Map<UUID, BukkitTask> countdownTasks = new HashMap<>();

    private boolean isWorldEnabled(Player player) {
        java.util.List<String> worlds = configManager.getDownedEnabledWorlds();
        if (worlds.isEmpty()) return true;
        return worlds.contains(player.getWorld().getName());
    }

    // --- 持久化 ---

    private void saveDownedData(UUID uuid, int remainingSeconds) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(dataFile);
        config.set(uuid.toString(), remainingSeconds);
        try {
            config.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().warning("无法保存倒地数据: " + e.getMessage());
        }
    }

    private void removeDownedData(UUID uuid) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(dataFile);
        config.set(uuid.toString(), null);
        try {
            config.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().warning("无法删除倒地数据: " + e.getMessage());
        }
    }

    public int loadDownedSeconds(UUID uuid) {
        if (!dataFile.exists()) return -1;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(dataFile);
        return config.getInt(uuid.toString(), -1);
    }

    private void loadDownedData() {
        if (!dataFile.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(dataFile);
        for (String key : config.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                int remaining = config.getInt(key, -1);
                if (remaining > 0) {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player != null && player.isOnline()) {
                        restoreDowned(player, remaining);
                    }
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public void shutdown() {
        for (Map.Entry<UUID, DownedPlayer> entry : downedPlayers.entrySet()) {
            UUID uuid = entry.getKey();
            DownedPlayer data = entry.getValue();
            saveDownedData(uuid, data.getRemainingSeconds());

            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                GSitHelper.standUp(player);
                player.setWalkSpeed(0.2f);
                player.setFlySpeed(0.1f);
            }
        }
        for (BukkitTask task : countdownTasks.values()) {
            task.cancel();
        }
        downedPlayers.clear();
        countdownTasks.clear();
    }
}
