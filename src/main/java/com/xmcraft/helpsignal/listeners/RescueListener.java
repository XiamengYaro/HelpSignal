package com.xmcraft.helpsignal.listeners;

import com.xmcraft.helpsignal.downed.DownedManager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class RescueListener implements Listener {

    private final DownedManager downedManager;

    public RescueListener(DownedManager downedManager) {
        this.downedManager = downedManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!(event.getRightClicked() instanceof Player target)) return;

        Player rescuer = event.getPlayer();
        if (!downedManager.isDowned(target)) return;
        if (rescuer.equals(target)) return;

        event.setCancelled(true);
        downedManager.startRescue(rescuer, target);
    }
}
