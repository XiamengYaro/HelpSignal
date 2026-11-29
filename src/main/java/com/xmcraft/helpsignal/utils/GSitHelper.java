package com.xmcraft.helpsignal.utils;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;

public class GSitHelper {

    private GSitHelper() {
    }

    public static boolean isEnabled() {
        return Bukkit.getPluginManager().isPluginEnabled("GSit");
    }

    public static boolean layDown(Player player) {
        if (!isEnabled()) return false;
        return player.performCommand("lay");
    }

    public static boolean standUp(Player player) {
        if (!isEnabled() || player.isSleeping() || player.getPose() != Pose.SLEEPING) {
            return false;
        }
        return player.performCommand("lay");
    }
}
