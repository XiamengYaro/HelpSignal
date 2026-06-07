package com.xmcraft.helpsignal.listeners;

import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.downed.DownedManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class DownedStateListener implements Listener {

    private final DownedManager downedManager;
    private final ConfigManager configManager;

    private static final Title.Times MOVE_WARNING_TIMES = Title.Times.times(
            java.time.Duration.ofMillis(100),
            java.time.Duration.ofSeconds(2),
            java.time.Duration.ofMillis(300)
    );

    public DownedStateListener(DownedManager downedManager, ConfigManager configManager) {
        this.downedManager = downedManager;
        this.configManager = configManager;
    }

    private void showMoveWarning(Player player) {
        String msg = configManager.getMessage("downed-move-warning");
        player.showTitle(Title.title(
                Component.text(msg),
                Component.empty(),
                MOVE_WARNING_TIMES
        ));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!downedManager.isDowned(player)) return;

        if (event.getFrom().getX() != event.getTo().getX() ||
            event.getFrom().getY() != event.getTo().getY() ||
            event.getFrom().getZ() != event.getTo().getZ()) {
            event.setTo(event.getFrom());
            showMoveWarning(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onToggleSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (!downedManager.isDowned(player)) return;

        event.setCancelled(true);
        showMoveWarning(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!downedManager.isDowned(player)) return;

        event.setCancelled(true);
        showMoveWarning(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!downedManager.isDowned(player)) return;

        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player) {
            Player player = (Player) event.getWhoClicked();
            if (downedManager.isDowned(player)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player) {
            Player player = (Player) event.getWhoClicked();
            if (downedManager.isDowned(player)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDropItem(PlayerDropItemEvent event) {
        if (downedManager.isDowned(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSwapHandItems(PlayerSwapHandItemsEvent event) {
        if (downedManager.isDowned(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (downedManager.isDowned(player)) {
            player.setWalkSpeed(0.2f);
            player.setFlySpeed(0.1f);
            downedManager.handleQuit(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (player.getWalkSpeed() != 0.2f) {
            player.setWalkSpeed(0.2f);
        }
        if (player.getFlySpeed() != 0.1f) {
            player.setFlySpeed(0.1f);
        }

        int remaining = downedManager.loadDownedSeconds(player.getUniqueId());
        if (remaining > 0) {
            downedManager.restoreDowned(player, remaining);
        }
    }
}
