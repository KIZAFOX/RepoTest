package fr.leagueuhc.uhc.listener.impl;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.game.state.GameState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;

/**
 * Listener pour les événements du monde
 */
public class WorldListener implements Listener {

    private final LeagueUHC plugin;

    public WorldListener(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onBlockBreak(BlockBreakEvent event) {
        String state = plugin.getGameManager().getCurrentState();

        if (!GameState.PLAYING.getName().equals(state)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onBlockPlace(BlockPlaceEvent event) {
        String state = plugin.getGameManager().getCurrentState();

        if (!GameState.PLAYING.getName().equals(state)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWeatherChange(WeatherChangeEvent event) {
        if (event.toWeatherState()) {
            event.setCancelled(true);
            event.getWorld().setStorm(false);
            event.getWorld().setWeatherDuration(Integer.MAX_VALUE);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onThunderChange(ThunderChangeEvent event) {
        if (event.toThunderState()) {
            event.setCancelled(true);
            event.getWorld().setThundering(false);
            event.getWorld().setWeatherDuration(Integer.MAX_VALUE);
        }
    }
}