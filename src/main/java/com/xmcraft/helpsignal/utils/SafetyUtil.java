package com.xmcraft.helpsignal.utils;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SafetyUtil {

    private final HelpSignalPlugin plugin;
    private final Set<Material> safeBlocks = new HashSet<>();
    private final Set<Material> unsafeBlocks = new HashSet<>();

    public SafetyUtil(HelpSignalPlugin plugin) {
        this.plugin = plugin;
        loadMaterials();
    }

    private void loadMaterials() {
        List<String> safeBlockNames = plugin.getConfigManager().getSafeBlocks();
        List<String> unsafeBlockNames = plugin.getConfigManager().getUnsafeBlocks();

        for (String name : safeBlockNames) {
            try {
                Material material = Material.valueOf(name.toUpperCase());
                safeBlocks.add(material);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Unknown safe block: " + name);
            }
        }

        for (String name : unsafeBlockNames) {
            try {
                Material material = Material.valueOf(name.toUpperCase());
                unsafeBlocks.add(material);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Unknown unsafe block: " + name);
            }
        }
    }

    public Location findSafeLocation(Location current) {
        int searchRadius = plugin.getConfigManager().getSearchRadius();
        int maxRadius = plugin.getConfigManager().getMaxSearchRadius();

        Location safe = searchSafeLocation(current, searchRadius);
        if (safe != null) {
            return safe;
        }

        safe = searchSafeLocation(current, maxRadius);
        if (safe != null) {
            return safe;
        }

        World world = current.getWorld();
        return world.getSpawnLocation();
    }

    private Location searchSafeLocation(Location center, int radius) {
        World world = center.getWorld();
        int baseX = center.getBlockX();
        int baseY = center.getBlockY();
        int baseZ = center.getBlockZ();

        for (int r = 0; r <= radius; r++) {
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (Math.abs(x) != r && Math.abs(z) != r) {
                        continue;
                    }

                    for (int y = -r; y <= r; y++) {
                        int checkX = baseX + x;
                        int checkY = baseY + y;
                        int checkZ = baseZ + z;

                        Location checkLoc = new Location(world, checkX, checkY, checkZ);
                        if (isSafeLocation(checkLoc)) {
                            return checkLoc.add(0.5, 0, 0.5);
                        }
                    }
                }
            }
        }

        return null;
    }

    private boolean isSafeLocation(Location location) {
        World world = location.getWorld();
        Block block = world.getBlockAt(location);
        Block below = world.getBlockAt(location.clone().add(0, -1, 0));
        Block above = world.getBlockAt(location.clone().add(0, 1, 0));

        if (block.getType().isSolid()) {
            return false;
        }

        if (!below.getType().isSolid()) {
            return false;
        }

        if (above.getType().isSolid()) {
            return false;
        }

        if (unsafeBlocks.contains(block.getType())) {
            return false;
        }

        if (unsafeBlocks.contains(below.getType())) {
            return false;
        }

        return true;
    }

    public void reload() {
        safeBlocks.clear();
        unsafeBlocks.clear();
        loadMaterials();
    }
}
