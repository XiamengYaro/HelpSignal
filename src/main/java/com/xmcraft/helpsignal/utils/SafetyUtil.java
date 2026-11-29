package com.xmcraft.helpsignal.utils;

import com.xmcraft.helpsignal.HelpSignalPlugin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SafetyUtil {

    public enum Outcome {
        SAFE,
        FAR_SAFE,
        SPAWN,
        FAILED
    }

    public record Result(Location location, Outcome outcome) {
    }

    private static final Set<Material> BUILT_IN_UNSAFE = EnumSet.of(
            Material.LAVA,
            Material.WATER,
            Material.FIRE,
            Material.SOUL_FIRE,
            Material.MAGMA_BLOCK,
            Material.CACTUS,
            Material.COBWEB,
            Material.POWDER_SNOW,
            Material.SWEET_BERRY_BUSH,
            Material.WITHER_ROSE,
            Material.POINTED_DRIPSTONE,
            Material.CAMPFIRE,
            Material.SOUL_CAMPFIRE,
            Material.NETHER_PORTAL,
            Material.END_PORTAL,
            Material.END_GATEWAY,
            Material.BUBBLE_COLUMN
    );

    private final HelpSignalPlugin plugin;
    private final Set<Material> safeBlocks = new HashSet<>();
    private final Set<Material> unsafeBlocks = EnumSet.noneOf(Material.class);

    public SafetyUtil(HelpSignalPlugin plugin) {
        this.plugin = plugin;
        loadMaterials();
    }

    private void loadMaterials() {
        List<String> safeBlockNames = plugin.getConfigManager().getSafeBlocks();
        List<String> unsafeBlockNames = plugin.getConfigManager().getUnsafeBlocks();

        for (String name : safeBlockNames) {
            Material material = Material.matchMaterial(name.trim());
            if (material != null) {
                safeBlocks.add(material);
            } else {
                plugin.getLogger().warning("Unknown safe block: " + name);
            }
        }

        for (String name : unsafeBlockNames) {
            Material material = Material.matchMaterial(name.trim());
            if (material != null) {
                unsafeBlocks.add(material);
            } else {
                plugin.getLogger().warning("Unknown unsafe block: " + name);
            }
        }
    }

    public Result findSafeLocation(Location current) {
        if (current == null || current.getWorld() == null) {
            return new Result(null, Outcome.FAILED);
        }

        int searchRadius = plugin.getConfigManager().getSearchRadius();
        int maxRadius = plugin.getConfigManager().getMaxSearchRadius();

        Location safe = searchSafeLocation(current, 0, searchRadius);
        if (safe != null) {
            return new Result(safe, Outcome.SAFE);
        }

        safe = searchSafeLocation(current, searchRadius + 1, maxRadius);
        if (safe != null) {
            return new Result(safe, Outcome.FAR_SAFE);
        }

        World world = current.getWorld();
        if (plugin.getConfigManager().isFallbackToSpawn()) {
            Location spawn = world.getSpawnLocation();
            Location safeSpawn = searchSafeLocation(spawn, 0, maxRadius);
            if (safeSpawn != null) {
                safeSpawn.setYaw(current.getYaw());
                safeSpawn.setPitch(current.getPitch());
                return new Result(safeSpawn, Outcome.SPAWN);
            }
        }

        return new Result(null, Outcome.FAILED);
    }

    private Location searchSafeLocation(Location center, int minRadius, int maxRadius) {
        World world = center.getWorld();
        int baseX = center.getBlockX();
        int baseY = center.getBlockY();
        int baseZ = center.getBlockZ();

        for (int r = minRadius; r <= maxRadius; r++) {
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (Math.abs(x) != r && Math.abs(z) != r) {
                        continue;
                    }

                    for (int yOffset = 0; yOffset <= r; yOffset++) {
                        int[] offsets = yOffset == 0
                                ? new int[]{0}
                                : new int[]{-yOffset, yOffset};
                        for (int y : offsets) {
                            Location checkLoc = new Location(
                                    world,
                                    baseX + x,
                                    baseY + y,
                                    baseZ + z
                            );
                            if (isSafeLocation(checkLoc)) {
                                checkLoc.add(0.5, 0, 0.5);
                                checkLoc.setYaw(center.getYaw());
                                checkLoc.setPitch(center.getPitch());
                                return checkLoc;
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    private boolean isSafeLocation(Location location) {
        World world = location.getWorld();
        if (world == null || !world.getWorldBorder().isInside(location)) {
            return false;
        }
        if (location.getBlockY() <= world.getMinHeight()
                || location.getBlockY() >= world.getMaxHeight() - 1) {
            return false;
        }

        Block block = world.getBlockAt(location);
        Block below = block.getRelative(BlockFace.DOWN);
        Block above = block.getRelative(BlockFace.UP);

        if (!isPassable(block) || !isPassable(above)) {
            return false;
        }

        if (!below.getType().isSolid()) {
            return false;
        }

        if (isUnsafe(block.getType()) || isUnsafe(above.getType())) {
            return false;
        }

        if (isUnsafe(below.getType())) {
            return false;
        }

        return safeBlocks.isEmpty() || safeBlocks.contains(below.getType());
    }

    private boolean isPassable(Block block) {
        return !block.getType().isSolid() && !block.isLiquid();
    }

    private boolean isUnsafe(Material material) {
        return BUILT_IN_UNSAFE.contains(material) || unsafeBlocks.contains(material);
    }

    public void reload() {
        safeBlocks.clear();
        unsafeBlocks.clear();
        loadMaterials();
    }
}
