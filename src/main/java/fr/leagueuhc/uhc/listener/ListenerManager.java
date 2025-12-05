package fr.leagueuhc.uhc.listener;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.listener.impl.*;
import org.bukkit.Bukkit;

/**
 * Gestionnaire centralisé des listeners
 */
public class ListenerManager {

    private final LeagueUHC plugin;

    public ListenerManager(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    /**
     * Enregistre tous les listeners
     */
    public void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new PlayerListener(plugin), plugin);
        Bukkit.getPluginManager().registerEvents(new CombatListener(plugin), plugin);
        Bukkit.getPluginManager().registerEvents(new WorldListener(plugin), plugin);

        plugin.getLogger().info("  → Event listeners registered");
    }
}