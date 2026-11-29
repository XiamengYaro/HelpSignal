package com.xmcraft.helpsignal.listeners;

import com.xmcraft.helpsignal.config.ConfigManager;
import com.xmcraft.helpsignal.downed.DownedManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;

import java.util.Set;

public class DamageListener implements Listener {

    private final DownedManager downedManager;
    private final ConfigManager configManager;

    public DamageListener(DownedManager downedManager, ConfigManager configManager) {
        this.downedManager = downedManager;
        this.configManager = configManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (downedManager.isDowned(player)) {
            if (!isDamageAllowed(event)) {
                event.setCancelled(true);
            }
            return;
        }

        if (event.getFinalDamage() < player.getHealth()) {
            return;
        }
        if (downedManager.triggerDowned(player, event.getCause())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Entity responsible = resolveDamager(event.getDamager());
        if (responsible instanceof Player attacker
                && downedManager.isDowned(attacker)
                && !configManager.isDownedCanAttack()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMonsterTarget(EntityTargetLivingEntityEvent event) {
        if (!configManager.isMonstersIgnoreDowned()
                || !(event.getEntity() instanceof Enemy)
                || !(event.getTarget() instanceof Player target)) {
            return;
        }
        if (downedManager.isDowned(target)) {
            event.setTarget(null);
        }
    }

    private boolean isDamageAllowed(EntityDamageEvent event) {
        Set<String> allowed = configManager.getDownedAllowedDamageTypes();
        Entity responsible = null;
        Entity directDamager = null;
        if (event instanceof EntityDamageByEntityEvent entityEvent) {
            directDamager = entityEvent.getDamager();
            responsible = resolveDamager(directDamager);
        }

        if (responsible instanceof Player) {
            return configManager.isAllowAttackDowned();
        }

        if (responsible instanceof Enemy && configManager.isMonstersIgnoreDowned()) {
            return false;
        }

        if (responsible instanceof LivingEntity) {
            if (allowed.contains("ALL")
                    || allowed.contains("MOB_ATTACK")
                    || allowed.contains("ENTITY_ATTACK")
                    || allowed.contains(event.getCause().name())) {
                return true;
            }
        }

        if (allowed.contains("ALL")) {
            return true;
        }

        if (directDamager instanceof Projectile
                && (allowed.contains("PROJECTILE")
                || allowed.contains(event.getCause().name()))) {
            return true;
        }

        return allowed.contains(event.getCause().name());
    }

    private Entity resolveDamager(Entity damager) {
        Entity current = damager;
        while (current instanceof Projectile projectile
                && projectile.getShooter() instanceof Entity shooter) {
            current = shooter;
        }
        return current;
    }
}
