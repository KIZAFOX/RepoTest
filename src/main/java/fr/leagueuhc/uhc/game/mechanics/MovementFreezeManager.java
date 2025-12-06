package fr.leagueuhc.uhc.game.mechanics;

import lombok.Getter;
import org.bukkit.Location;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MovementFreezeManager {

    private static volatile MovementFreezeManager instance;

    @Getter
    private volatile boolean frozen = false;

    private final Map<UUID, Location> frozenLocations = new ConcurrentHashMap<>();

    private MovementFreezeManager() {}

    public static MovementFreezeManager getInstance() {
        if (instance == null) {
            synchronized (MovementFreezeManager.class) {
                if (instance == null) {
                    instance = new MovementFreezeManager();
                }
            }
        }
        return instance;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;

        if (!frozen) {
            frozenLocations.clear();
        }
    }

    public Location getFrozenLocation(UUID uuid) {
        return frozenLocations.get(uuid);
    }

    public void setFrozenLocation(UUID uuid, Location location) {
        if (location != null) {
            frozenLocations.put(uuid, location.clone());
        }
    }

    public void removeFrozenLocation(UUID uuid) {
        frozenLocations.remove(uuid);
    }

    public boolean hasFrozenLocation(UUID uuid) {
        return frozenLocations.containsKey(uuid);
    }

    public void clearAll() {
        frozen = false;
        frozenLocations.clear();
    }

    public int getFrozenCount() {
        return frozenLocations.size();
    }
}