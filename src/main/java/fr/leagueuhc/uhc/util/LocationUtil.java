package fr.leagueuhc.uhc.util;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.List;
import java.util.Random;

public final class LocationUtil {

    private static final Random RANDOM = new Random();

    private LocationUtil() {}

    public static Location findSafeRandomLocation(World world, double radius,
                                                  List<Location> usedLocations,
                                                  double minDistance) {
        Location location;
        int maxAttempts = 100;
        int attempts = 0;

        do {
            double x = (RANDOM.nextDouble() * 2 - 1) * radius;
            double z = (RANDOM.nextDouble() * 2 - 1) * radius;

            int chunkX = (int) x >> 4;
            int chunkZ = (int) z >> 4;

            if (!world.isChunkLoaded(chunkX, chunkZ)) {
                world.loadChunk(chunkX, chunkZ, true);
            }

            int y = world.getHighestBlockYAt((int) x, (int) z);
            location = new Location(world, x + 0.5, y + 1, z + 0.5);

            Material blockBelow = world.getBlockAt((int) x, y - 1, (int) z).getType();

            if (isSafeBlock(blockBelow)) {
                boolean tooClose = false;

                for (Location usedLoc : usedLocations) {
                    if (usedLoc.distance(location) < minDistance) {
                        tooClose = true;
                        break;
                    }
                }

                if (!tooClose) {
                    return location;
                }
            }

            attempts++;
        } while (attempts < maxAttempts);

        int y = world.getHighestBlockYAt(0, 0);
        return new Location(world, 0.5, y + 1, 0.5);
    }

    private static boolean isSafeBlock(Material material) {
        return material.isSolid()
                && material != Material.WATER
                && material != Material.STATIONARY_WATER
                && material != Material.LAVA
                && material != Material.STATIONARY_LAVA
                && material != Material.CACTUS
                && material != Material.FIRE;
    }

    public static boolean isSafeLocation(Location location) {
        if (location == null) return false;

        World world = location.getWorld();
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        // Vérifier le bloc actuel et celui au-dessus
        Material current = world.getBlockAt(x, y, z).getType();
        Material above = world.getBlockAt(x, y + 1, z).getType();
        Material below = world.getBlockAt(x, y - 1, z).getType();

        return current == Material.AIR
                && above == Material.AIR
                && isSafeBlock(below);
    }

    public static double distance2D(Location loc1, Location loc2) {
        if (loc1 == null || loc2 == null) return Double.MAX_VALUE;
        if (!loc1.getWorld().equals(loc2.getWorld())) return Double.MAX_VALUE;

        double dx = loc1.getX() - loc2.getX();
        double dz = loc1.getZ() - loc2.getZ();

        return Math.sqrt(dx * dx + dz * dz);
    }

    public static boolean isInRadius(Location center, Location target, double radius) {
        return distance2D(center, target) <= radius;
    }

    public static Location centerOnBlock(Location location) {
        if (location == null) return null;

        return new Location(
                location.getWorld(),
                location.getBlockX() + 0.5,
                location.getBlockY(),
                location.getBlockZ() + 0.5,
                location.getYaw(),
                location.getPitch()
        );
    }

    public static Location safeClone(Location location) {
        return location != null ? location.clone() : null;
    }
}