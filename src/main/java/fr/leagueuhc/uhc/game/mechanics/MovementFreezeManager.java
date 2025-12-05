package fr.leagueuhc.uhc.game.mechanics;

import fr.leagueuhc.uhc.game.GameManager;
import fr.leagueuhc.uhc.game.event.GameEventBus;
import fr.leagueuhc.uhc.game.event.events.MovementFreezeEvent;
import lombok.Getter;
import org.bukkit.Location;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MovementFreezeManager {
    private final GameManager gameManager;
    @Getter private boolean frozen = false;
    private final Map<UUID, Location> frozenLocations = new ConcurrentHashMap<>();

    public MovementFreezeManager(GameManager gameManager) {
        this.gameManager = gameManager;
        GameEventBus.getInstance().subscribe(MovementFreezeEvent.class, event -> {
            this.frozen = event.isFrozen();
            if (!event.isFrozen()) frozenLocations.clear();
        });
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
        GameEventBus.getInstance().publish(new MovementFreezeEvent(frozen));
    }

    public Location getFrozenLocation(UUID uuid) {
        return frozenLocations.get(uuid);
    }

    public void setFrozenLocation(UUID uuid, Location location) {
        frozenLocations.put(uuid, location);
    }
}