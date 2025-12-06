package fr.leagueuhc.uhc.api.champions.abilities;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public class AbilityContext {

    public static final AbilityContext EMPTY = new AbilityContext(null);

    private final Event event;
    private final Map<String, Object> data;
    private final long timestamp;

    public AbilityContext(Event event) {
        this.event = event;
        this.data = new HashMap<>();
        this.timestamp = System.currentTimeMillis();
    }

    public Optional<PlayerInteractEvent> asPlayerInteract() {
        return event instanceof PlayerInteractEvent
                ? Optional.of((PlayerInteractEvent) event)
                : Optional.empty();
    }

    public Optional<BlockPlaceEvent> asBlockPlace() {
        return event instanceof BlockPlaceEvent
                ? Optional.of((BlockPlaceEvent) event)
                : Optional.empty();
    }

    public Optional<ProjectileLaunchEvent> asProjectileLaunch() {
        return event instanceof ProjectileLaunchEvent
                ? Optional.of((ProjectileLaunchEvent) event)
                : Optional.empty();
    }

    public Optional<EntityDamageByEntityEvent> asDamageEvent() {
        return event instanceof EntityDamageByEntityEvent
                ? Optional.of((EntityDamageByEntityEvent) event)
                : Optional.empty();
    }

    public Optional<Event> getEvent() {
        return Optional.ofNullable(event);
    }

    public void setData(String key, Object value) {
        data.put(key, value);
    }

    public <T> T getData(String key) {
        return (T) data.get(key);
    }

    public <T> T getData(String key, T defaultValue) {
        T value = getData(key);
        return value != null ? value : defaultValue;
    }

    public boolean hasData(String key) {
        return data.containsKey(key);
    }

    public Optional<Location> getLocation() {
        if (event instanceof PlayerInteractEvent) {
            PlayerInteractEvent pie = (PlayerInteractEvent) event;
            return Optional.ofNullable(pie.getClickedBlock())
                    .map(Block::getLocation);
        }
        return Optional.empty();
    }

    public Optional<Entity> getTargetEntity() {
        if (event instanceof EntityDamageByEntityEvent) {
            return Optional.of(((EntityDamageByEntityEvent) event).getEntity());
        }
        return Optional.empty();
    }

    public boolean isCancelled() {
        if (event instanceof PlayerInteractEvent) {
            return ((PlayerInteractEvent) event).isCancelled();
        }
        return false;
    }

    public void setCancelled(boolean cancelled) {
        if (event instanceof PlayerInteractEvent) {
            ((PlayerInteractEvent) event).setCancelled(cancelled);
        } else if (event instanceof BlockPlaceEvent) {
            ((BlockPlaceEvent) event).setCancelled(cancelled);
        } else if (event instanceof EntityDamageByEntityEvent) {
            ((EntityDamageByEntityEvent) event).setCancelled(cancelled);
        }
    }
}