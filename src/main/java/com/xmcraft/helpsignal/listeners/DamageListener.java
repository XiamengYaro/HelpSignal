package com.xmcraft.helpsignal.listeners;

import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.downed.DownedManager;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class DamageListener implements Listener {

    private final DownedManager downedManager;
    private final ConfigManager configManager;

    public DamageListener(DownedManager downedManager, ConfigManager configManager) {
        this.downedManager = downedManager;
        this.configManager = configManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();

        if (downedManager.isDowned(player)) {
            handleDownedDamage(event, player);
            return;
        }

        if (event.getFinalDamage() >= player.getHealth()) {
            if (!configManager.isDownedEnabled()) return;
            if (player.hasPermission("helpsignal.downed.bypass")) return;

            event.setCancelled(true);
            downedManager.triggerDowned(player);
        }
    }

    private void handleDownedDamage(EntityDamageEvent event, Player player) {
        if (event instanceof EntityDamageByEntityEvent) {
            EntityDamageByEntityEvent entityEvent = (EntityDamageByEntityEvent) event;
            if (entityEvent.getDamager() instanceof Player) {
                if (configManager.isAllowAttackDowned()) {
                    return;
                }
                event.setCancelled(true);
                return;
            }
        }

        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        Player attacker = (Player) event.getDamager();

        if (downedManager.isDowned(attacker) && !configManager.isDownedCanAttack()) {
            event.setCancelled(true);
        }

        if (!(event.getEntity() instanceof Player)) return;
        Player victim = (Player) event.getEntity();

        if (downedManager.isDowned(victim) && !configManager.isAllowAttackDowned()) {
            event.setCancelled(true);
        }
    }
}
