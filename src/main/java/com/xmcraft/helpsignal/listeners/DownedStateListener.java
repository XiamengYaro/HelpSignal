package com.xmcraft.helpsignal.listeners;

import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.downed.DownedManager;
import com.xmcraft.helpsignal.utils.CooldownManager;
import com.xmcraft.helpsignal.utils.TextUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DownedStateListener implements Listener {

    private static final long MOVE_WARNING_INTERVAL_MS = 1_500L;
    private static final Title.Times MOVE_WARNING_TIMES = Title.Times.times(
            Duration.ofMillis(100),
            Duration.ofSeconds(2),
            Duration.ofMillis(300)
    );

    private final DownedManager downedManager;
    private final ConfigManager configManager;
    private final CooldownManager cooldownManager;
    private final Map<UUID, Long> lastMoveWarning = new HashMap<>();

    public DownedStateListener(
            DownedManager downedManager,
            ConfigManager configManager,
            CooldownManager cooldownManager
    ) {
        this.downedManager = downedManager;
        this.configManager = configManager;
        this.cooldownManager = cooldownManager;
    }

    private void showMoveWarning(Player player) {
        long now = System.currentTimeMillis();
        long previous = lastMoveWarning.getOrDefault(player.getUniqueId(), 0L);
        if (now - previous < MOVE_WARNING_INTERVAL_MS) {
            return;
        }
        lastMoveWarning.put(player.getUniqueId(), now);

        player.showTitle(Title.title(
                configManager.getMessageComponent("downed-move-warning"),
                Component.empty(),
                MOVE_WARNING_TIMES
        ));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!downedManager.isDowned(player)) {
            return;
        }

        if (event.getFrom().getX() != event.getTo().getX()
                || event.getFrom().getY() != event.getTo().getY()
                || event.getFrom().getZ() != event.getTo().getZ()) {
            event.setTo(event.getFrom());
            showMoveWarning(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onToggleSneak(PlayerToggleSneakEvent event) {
        cancelDownedAction(event.getPlayer(), () -> event.setCancelled(true), true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onToggleSprint(PlayerToggleSprintEvent event) {
        cancelDownedAction(event.getPlayer(), () -> event.setCancelled(true), false);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        cancelDownedAction(event.getPlayer(), () -> event.setCancelled(true), false);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onToggleGlide(EntityToggleGlideEvent event) {
        if (event.getEntity() instanceof Player player) {
            cancelDownedAction(player, () -> event.setCancelled(true), false);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        cancelDownedAction(event.getPlayer(), () -> event.setCancelled(true), true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        cancelDownedAction(event.getPlayer(), () -> event.setCancelled(true), true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        cancelDownedAction(event.getPlayer(), () -> event.setCancelled(true), false);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            cancelDownedAction(player, () -> event.setCancelled(true), false);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            cancelDownedAction(player, () -> event.setCancelled(true), false);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDropItem(PlayerDropItemEvent event) {
        cancelDownedAction(event.getPlayer(), () -> event.setCancelled(true), false);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSwapHandItems(PlayerSwapHandItemsEvent event) {
        cancelDownedAction(event.getPlayer(), () -> event.setCancelled(true), false);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        if (configManager.isDownedTeleportBlocked()) {
            cancelDownedAction(event.getPlayer(), () -> event.setCancelled(true), false);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        cooldownManager.clearCooldowns(player);
        lastMoveWarning.remove(player.getUniqueId());
        if (downedManager.isDowned(player)) {
            downedManager.handleQuit(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        lastMoveWarning.remove(player.getUniqueId());

        int remaining = downedManager.loadDownedSeconds(player.getUniqueId());
        if (remaining > 0) {
            downedManager.restoreDowned(player, remaining);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        lastMoveWarning.remove(player.getUniqueId());
        if (downedManager.isDowned(player)) {
            downedManager.handleExternalDeath(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        downedManager.handleRespawn(event.getPlayer());
    }

    private void cancelDownedAction(Player player, Runnable cancel, boolean warn) {
        if (!downedManager.isDowned(player)) {
            return;
        }
        cancel.run();
        if (warn) {
            showMoveWarning(player);
        }
    }
}
