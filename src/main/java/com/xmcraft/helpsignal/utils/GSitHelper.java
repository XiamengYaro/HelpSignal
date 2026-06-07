package com.xmcraft.helpsignal.utils;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class GSitHelper {

    private static boolean enabled;

    static {
        enabled = Bukkit.getPluginManager().getPlugin("GSit") != null;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static boolean layDown(Player player) {
        if (!enabled) return false;
        return player.performCommand("lay");
    }

    public static boolean standUp(Player player) {
        if (!enabled) return false;
        return player.performCommand("stop");
    }
}
